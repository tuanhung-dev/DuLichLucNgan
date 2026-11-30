package vn.edu.lucngan.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.entity.PublicationStatus;

@Repository
public class TourRepository {
    private static final String PHOTO_COLUMNS =
            "p.photo_id, p.asset_name, p.is_uploaded, p.alt, p.caption, p.is_illustration, p.sort_order AS photo_order";
    private static final String TOUR_COLUMNS = """
            t.tour_id, t.slug, t.title, t.summary, t.description, t.duration_minutes, t.min_group, t.max_group,
            t.lychee_only, t.price, t.price_unit, t.price_source_url,
            CAST(CASE WHEN NOT EXISTS (SELECT 1 FROM dbo.TourItineraryItems i
                    WHERE i.tour_id = t.tour_id AND i.destination_id IS NOT NULL)
                OR EXISTS (SELECT 1 FROM dbo.TourItineraryItems i
                    JOIN dbo.Destinations d ON i.destination_id = d.destination_id
                    WHERE i.tour_id = t.tour_id AND d.status <> 'PUBLISHED')
                THEN 1 ELSE 0 END AS BIT) AS itinerary_unavailable
            """;
    private static final String COVER = """
            OUTER APPLY (
                SELECT TOP (1) p.* FROM dbo.TourImages AS p WHERE p.tour_id = t.tour_id AND p.published = 1
                ORDER BY CASE WHEN p.photo_id = t.cover_photo_id THEN 0 ELSE 1 END, p.sort_order, p.photo_id
            ) AS p
            """;
    private static final String ADMIN_PHOTOS = "SELECT " + PHOTO_COLUMNS + """
            , p.selected, p.published FROM dbo.TourImages AS p WHERE p.tour_id = ?
            """;

    private final ObjectProvider<JdbcTemplate> jdbc;
    private final ObjectMapper json;

    public TourRepository(ObjectProvider<JdbcTemplate> jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Tours', N'U') IS NOT NULL
                    AND OBJECT_ID(N'dbo.TourItineraryItems', N'U') IS NOT NULL
                    AND OBJECT_ID(N'dbo.TourImages', N'U') IS NOT NULL
                    AND OBJECT_ID(N'dbo.Destinations', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public List<Tour> published(String destinationSlug) {
        return jdbc.getObject().query("SELECT " + TOUR_COLUMNS + ", " + PHOTO_COLUMNS
                + "\nFROM dbo.Tours AS t\n" + COVER + """
                WHERE t.status = 'PUBLISHED'
                    AND (? = '' OR EXISTS (
                        SELECT 1 FROM dbo.TourItineraryItems AS i
                        JOIN dbo.Destinations AS d ON d.destination_id = i.destination_id
                        WHERE i.tour_id = t.tour_id AND d.slug = ? AND d.status = 'PUBLISHED'
                    ))
                ORDER BY t.tour_id
                """, (rs, row) -> publicTour(rs), destinationSlug, destinationSlug);
    }

    @Transactional(readOnly = true)
    public Optional<Tour.Detail> detail(String slug) {
        var db = jdbc.getObject();
        return db.query("SELECT " + TOUR_COLUMNS + ", " + PHOTO_COLUMNS
                        + "\nFROM dbo.Tours AS t WITH (HOLDLOCK)\n" + COVER + "WHERE t.status = 'PUBLISHED' AND t.slug = ?",
                (rs, row) -> publicTour(rs), slug).stream().findFirst().map(tour -> {
            var stops = db.query("""
                    SELECT i.day_number, i.sort_order, i.destination_id, i.title, i.note,
                           d.slug AS destination_slug, d.title AS destination_title
                    FROM dbo.TourItineraryItems AS i
                    LEFT JOIN dbo.Destinations AS d WITH (HOLDLOCK)
                        ON d.destination_id = i.destination_id AND d.status = 'PUBLISHED'
                    WHERE i.tour_id = ? ORDER BY i.day_number, i.sort_order
                    """, (rs, row) -> new Tour.StopView(stop(rs), rs.getString("destination_slug"),
                    rs.getNString("destination_title")), tour.id());
            var photos = db.query("SELECT " + PHOTO_COLUMNS + "\n" + """
                    FROM dbo.TourImages AS p WHERE p.tour_id = ? AND p.published = 1
                    ORDER BY p.sort_order, p.photo_id
                    """, (rs, row) -> photo(rs), tour.id());
            boolean itineraryUnavailable = stops.stream().noneMatch(stop -> stop.stop().destinationId() != null)
                    || stops.stream().anyMatch(Tour.StopView::unavailable);
            var live = new Tour(tour.id(), tour.slug(), tour.content(), tour.cover(), itineraryUnavailable);
            return new Tour.Detail(live, stops, photos);
        });
    }

    public Optional<Tour.Photo> publicPhoto(String slug, long photoId) {
        return jdbc.getObject().query("SELECT " + PHOTO_COLUMNS + "\n" + """
                FROM dbo.Tours AS t JOIN dbo.TourImages AS p ON p.tour_id = t.tour_id
                WHERE t.slug = ? AND t.status = 'PUBLISHED' AND p.photo_id = ?
                    AND p.published = 1 AND p.is_uploaded = 1
                """, (rs, row) -> photo(rs), slug, photoId).stream().findFirst();
    }

    public List<ManagedTour> list() {
        return jdbc.getObject().query("SELECT * FROM dbo.Tours ORDER BY updated_at DESC, tour_id DESC",
                (rs, row) -> managed(rs));
    }

    public Optional<ManagedTour> find(int id) {
        return jdbc.getObject().query("SELECT * FROM dbo.Tours WHERE tour_id = ?",
                (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public Optional<ManagedTour> lock(int id) {
        return jdbc.getObject().query("SELECT * FROM dbo.Tours WITH (UPDLOCK, HOLDLOCK) WHERE tour_id = ?",
                (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public List<Tour.Stop> stops(int id) {
        return jdbc.getObject().query("""
                SELECT day_number, sort_order, destination_id, title, note FROM dbo.TourItineraryItems
                WHERE tour_id = ? ORDER BY day_number, sort_order
                """, (rs, row) -> stop(rs), id);
    }

    public List<DestinationChoice> publishedDestinations() {
        return jdbc.getObject().query("""
                SELECT destination_id, title FROM dbo.Destinations WHERE status = 'PUBLISHED'
                ORDER BY title, destination_id
                """, (rs, row) -> new DestinationChoice(rs.getInt("destination_id"), rs.getNString("title")));
    }

    public boolean isPublishedDestination(int id) {
        return Boolean.TRUE.equals(jdbc.getObject().queryForObject("""
                SELECT CAST(CASE WHEN EXISTS (SELECT 1 FROM dbo.Destinations WITH (HOLDLOCK)
                    WHERE destination_id = ? AND status = 'PUBLISHED') THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class, id));
    }

    public int create(String slug, Tour.Content content) {
        return jdbc.getObject().queryForObject("""
                INSERT INTO dbo.Tours (slug, title, summary, description, duration_minutes,
                    min_group, max_group, lychee_only, price, price_unit, price_source_url)
                OUTPUT inserted.tour_id VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, Integer.class, slug, content.title(), content.summary(), content.description(),
                content.durationMinutes(), content.minGroup(), content.maxGroup(), content.lycheeOnly(), content.price(),
                content.priceUnit(), content.priceSourceUrl());
    }

    public void saveDraft(int id, Tour.Draft draft) {
        jdbc.getObject().update("""
                UPDATE dbo.Tours SET draft_content = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE tour_id = ?
                """, encode(draft), id);
    }

    public void publish(int id, Tour.Draft snapshot, Long coverId) {
        var db = jdbc.getObject();
        var content = snapshot.content();
        db.update("""
                UPDATE dbo.Tours
                SET title = ?, summary = ?, description = ?, duration_minutes = ?, min_group = ?, max_group = ?,
                    lychee_only = ?, price = ?, price_unit = ?, price_source_url = ?,
                    cover_photo_id = ?, draft_cover_id = ?, draft_content = NULL, status = 'PUBLISHED',
                    revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE tour_id = ?
                """, content.title(), content.summary(), content.description(), content.durationMinutes(),
                content.minGroup(), content.maxGroup(), content.lycheeOnly(), content.price(), content.priceUnit(),
                content.priceSourceUrl(), coverId, coverId, id);
        db.update("DELETE FROM dbo.TourItineraryItems WHERE tour_id = ?", id);
        for (var stop : snapshot.stops()) {
            db.update("""
                    INSERT INTO dbo.TourItineraryItems (tour_id, day_number, sort_order, destination_id, title, note)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, stop.day(), stop.order(), stop.destinationId(), stop.title(), stop.note());
        }
        db.update("UPDATE dbo.TourImages SET published = selected WHERE tour_id = ? AND published <> selected", id);
    }

    public void changeStatus(int id, PublicationStatus status) {
        jdbc.getObject().update("""
                UPDATE dbo.Tours SET status = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE tour_id = ?
                """, status.name(), id);
    }

    public List<ManagedTour.Photo> photos(int id) {
        return jdbc.getObject().query(ADMIN_PHOTOS + " ORDER BY p.sort_order, p.photo_id",
                (rs, row) -> managedPhoto(rs), id);
    }

    public Optional<ManagedTour.Photo> photo(int id, long photoId) {
        return jdbc.getObject().query(ADMIN_PHOTOS + " AND p.photo_id = ?",
                (rs, row) -> managedPhoto(rs), id, photoId).stream().findFirst();
    }

    public void addPhoto(int id, String asset, String alt, String caption, int order, boolean illustrative) {
        jdbc.getObject().update("""
                INSERT INTO dbo.TourImages (tour_id, asset_name, is_uploaded, alt, caption, sort_order, is_illustration)
                VALUES (?, ?, 1, ?, ?, ?, ?)
                """, id, asset, alt, caption, order, illustrative);
    }

    public void selectPhoto(int id, long photoId, boolean selected) {
        jdbc.getObject().update("UPDATE dbo.TourImages SET selected = ? WHERE tour_id = ? AND photo_id = ?",
                selected, id, photoId);
    }

    public void setDraftCover(int id, Long photoId) {
        jdbc.getObject().update("""
                UPDATE dbo.Tours SET draft_cover_id = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE tour_id = ?
                """, photoId, id);
    }

    private static Tour publicTour(ResultSet rs) throws SQLException {
        return new Tour(rs.getInt("tour_id"), rs.getString("slug"), content(rs), photo(rs),
                rs.getBoolean("itinerary_unavailable"));
    }

    private ManagedTour managed(ResultSet rs) throws SQLException {
        return new ManagedTour(rs.getInt("tour_id"), rs.getString("slug"), PublicationStatus.valueOf(rs.getString("status")),
                rs.getInt("revision"), content(rs), decode(rs.getNString("draft_content")),
                nullableLong(rs, "cover_photo_id"), nullableLong(rs, "draft_cover_id"));
    }

    private static Tour.Content content(ResultSet rs) throws SQLException {
        int max = rs.getInt("max_group");
        Integer maxGroup = rs.wasNull() ? null : max;
        return new Tour.Content(rs.getNString("title"), rs.getNString("summary"), rs.getNString("description"),
                rs.getInt("duration_minutes"), rs.getInt("min_group"), maxGroup, rs.getBoolean("lychee_only"),
                rs.getBigDecimal("price"), rs.getNString("price_unit"), rs.getNString("price_source_url"));
    }

    private static Tour.Stop stop(ResultSet rs) throws SQLException {
        int id = rs.getInt("destination_id");
        Integer destination = rs.wasNull() ? null : id;
        return new Tour.Stop(rs.getInt("day_number"), rs.getInt("sort_order"), destination, rs.getNString("title"),
                rs.getNString("note"));
    }

    private static Tour.Photo photo(ResultSet rs) throws SQLException {
        var id = nullableLong(rs, "photo_id");
        return id == null ? null : new Tour.Photo(id, rs.getString("asset_name"), rs.getBoolean("is_uploaded"),
                rs.getNString("alt"), rs.getNString("caption"), rs.getBoolean("is_illustration"), rs.getInt("photo_order"));
    }

    private static ManagedTour.Photo managedPhoto(ResultSet rs) throws SQLException {
        return new ManagedTour.Photo(photo(rs), rs.getBoolean("selected"), rs.getBoolean("published"));
    }

    private static Long nullableLong(ResultSet rs, String name) throws SQLException {
        long id = rs.getLong(name);
        return rs.wasNull() ? null : id;
    }

    private String encode(Tour.Draft draft) {
        try {
            return json.writeValueAsString(draft);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize tour draft", exception);
        }
    }

    private Tour.Draft decode(String draft) {
        try {
            return draft == null ? null : json.readValue(draft, Tour.Draft.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not deserialize tour draft", exception);
        }
    }

    public record DestinationChoice(int id, String title) {}
}
