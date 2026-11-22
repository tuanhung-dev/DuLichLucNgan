package vn.edu.lucngan.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.Destination.Profile;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.ManagedDestination;
import vn.edu.lucngan.entity.PublicationStatus;

@Repository
public class DestinationRepository {
    private static final String BASE_PLACE_COLUMNS = """
            d.destination_id, d.slug, d.title, d.category, d.area, d.summary, d.description,
            d.source_url, d.map_url, d.sort_order, d.is_featured
            """;
    private static final String PROFILE_COLUMNS = """
            , d.best_season, d.ideal_hours, d.suggested_duration, d.distance_from_center,
              d.landscape_story, d.highlights, d.getting_there, d.visitor_notes, d.specialty_slugs
            """;
    private static final String LEGACY_PROFILE_COLUMNS = """
            , CAST(NULL AS NVARCHAR(160)) AS best_season,
              CAST(NULL AS NVARCHAR(120)) AS ideal_hours,
              CAST(NULL AS NVARCHAR(100)) AS suggested_duration,
              CAST(NULL AS NVARCHAR(180)) AS distance_from_center,
              CAST(NULL AS NVARCHAR(2500)) AS landscape_story,
              CAST(NULL AS NVARCHAR(1500)) AS highlights,
              CAST(NULL AS NVARCHAR(1500)) AS getting_there,
              CAST(NULL AS NVARCHAR(1500)) AS visitor_notes,
              CAST(NULL AS VARCHAR(300)) AS specialty_slugs
            """;
    private static final String COORDINATE_COLUMNS = ", d.latitude, d.longitude";
    private static final String LEGACY_COORDINATE_COLUMNS = """
            , CAST(NULL AS DECIMAL(9,6)) AS latitude,
              CAST(NULL AS DECIMAL(9,6)) AS longitude
            """;
    private static final String PHOTO_COLUMNS = """
            p.photo_id, p.asset_name, p.is_uploaded, p.alt, p.caption, p.is_illustration,
            p.sort_order AS photo_order
            """;
    private static final String PHOTO_ORDER = """
            ORDER BY CASE WHEN p.photo_id = d.cover_photo_id THEN 0 ELSE 1 END, p.sort_order, p.photo_id
            """;
    private static final String WITH_COVER = """
            FROM dbo.Destinations AS d
            OUTER APPLY (
                SELECT TOP (1) p.*
                FROM dbo.DestinationImages AS p
                WHERE p.destination_id = d.destination_id AND p.published = 1
            """ + PHOTO_ORDER + ") AS p\n";
    private static final String SEARCH_FILTER = """
            WHERE d.status = 'PUBLISHED'
                AND (? = '' OR d.category = ?)
                AND (? = '' OR CHARINDEX(?, REPLACE(LOWER(CONCAT(
                    d.title, N' ', d.area, N' ', d.summary, N' ', REPLACE(d.slug, '-', ' ') COLLATE DATABASE_DEFAULT
                )) COLLATE Latin1_General_100_BIN2, N'đ', N'd')
                    COLLATE Latin1_General_100_CI_AI) > 0)
            """;
    private static final String PLACE_ORDER = "ORDER BY d.sort_order, d.destination_id\n";

    private final ObjectProvider<JdbcTemplate> jdbc;
    private final ObjectMapper json;

    public DestinationRepository(ObjectProvider<JdbcTemplate> jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Destinations', N'U') IS NOT NULL
                    AND OBJECT_ID(N'dbo.DestinationImages', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean richProfileAvailable() {
        var db = jdbc.getIfAvailable();
        return available() && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Destinations', N'landscape_story') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Destinations', N'best_season') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Destinations', N'specialty_slugs') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean coordinatesAvailable() {
        var db = jdbc.getIfAvailable();
        return available() && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Destinations', N'latitude') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Destinations', N'longitude') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public List<Destination> mapPoints(String query, Optional<DestinationCategory> category) {
        var db = jdbc.getObject();
        var group = category.map(DestinationCategory::name).orElse("");
        return db.query("SELECT " + placeColumns() + ", " + PHOTO_COLUMNS + WITH_COVER + SEARCH_FILTER + PLACE_ORDER,
                (rs, row) -> publicPlace(rs), group, group, query, query);
    }

    public CatalogPage<Destination> browse(String query, Optional<DestinationCategory> category, int requested, int size) {
        var db = jdbc.getObject();
        var group = category.map(DestinationCategory::name).orElse("");
        int total = db.queryForObject("SELECT COUNT(*) FROM dbo.Destinations AS d\n" + SEARCH_FILTER,
                Integer.class, group, group, query, query);
        int pages = CatalogPage.pages(total, size);
        int page = CatalogPage.number(requested, pages);
        if (total == 0) {
            return new CatalogPage<>(List.of(), total, page, pages);
        }
        var places = db.query("SELECT " + placeColumns() + ", " + PHOTO_COLUMNS + WITH_COVER + SEARCH_FILTER
                        + PLACE_ORDER + "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY",
                (rs, row) -> publicPlace(rs), group, group, query, query, (page - 1) * size, size);
        return new CatalogPage<>(places, total, page, pages);
    }

    public List<Destination> featured(int limit) {
        return jdbc.getObject().query("SELECT TOP (?) " + placeColumns() + ", " + PHOTO_COLUMNS + WITH_COVER
                        + "WHERE d.status = 'PUBLISHED' AND d.is_featured = 1\n" + PLACE_ORDER,
                (rs, row) -> publicPlace(rs), limit);
    }

    public List<Destination> nearby(int excludeId, int limit) {
        return jdbc.getObject().query("SELECT TOP (?) " + placeColumns() + ", " + PHOTO_COLUMNS + WITH_COVER
                        + "WHERE d.status = 'PUBLISHED' AND d.destination_id <> ?\n"
                        + "ORDER BY d.is_featured DESC, d.sort_order, d.destination_id",
                (rs, row) -> publicPlace(rs), limit, excludeId);
    }

    public List<Destination.Reference> references() {
        return jdbc.getObject().query("""
                SELECT destination_id, slug, title FROM dbo.Destinations
                WHERE status = 'PUBLISHED' ORDER BY sort_order, destination_id
                """, (rs, row) -> new Destination.Reference(rs.getInt("destination_id"), rs.getString("slug"), rs.getNString("title")));
    }

    public Optional<Destination.Reference> referenceForBooking(String slug) {
        return jdbc.getObject().query("""
                SELECT destination_id, slug, title FROM dbo.Destinations WITH (HOLDLOCK)
                WHERE status = 'PUBLISHED' AND slug = ?
                """, (rs, row) -> new Destination.Reference(rs.getInt("destination_id"), rs.getString("slug"), rs.getNString("title")),
                slug).stream().findFirst();
    }

    public Optional<Destination.Detail> detail(String slug) {
        var rows = jdbc.getObject().query("SELECT " + placeColumns() + ", " + PHOTO_COLUMNS + """
                FROM dbo.Destinations AS d WITH (HOLDLOCK)
                LEFT JOIN dbo.DestinationImages AS p ON p.destination_id = d.destination_id AND p.published = 1
                WHERE d.status = 'PUBLISHED' AND d.slug = ?
                """ + PHOTO_ORDER, (rs, row) -> publicPlace(rs), slug);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        var photos = rows.stream().map(Destination::cover).filter(photo -> photo != null).toList();
        return Optional.of(new Destination.Detail(rows.get(0), photos));
    }

    public Optional<Destination.Photo> publicPhoto(String slug, long photoId) {
        return jdbc.getObject().query("SELECT " + PHOTO_COLUMNS + """
                FROM dbo.Destinations AS d
                JOIN dbo.DestinationImages AS p ON p.destination_id = d.destination_id
                WHERE d.slug = ? AND d.status = 'PUBLISHED'
                    AND p.photo_id = ? AND p.published = 1 AND p.is_uploaded = 1
                """, (rs, row) -> photo(rs), slug, photoId).stream().findFirst();
    }

    public List<ManagedDestination> list(Optional<PublicationStatus> status) {
        var db = jdbc.getObject();
        String sql = "SELECT " + placeColumns() + ", d.status, d.revision, d.draft_content, d.cover_photo_id, d.draft_cover_id FROM dbo.Destinations AS d\n";
        return status.isPresent()
                ? db.query(sql + "WHERE d.status = ?\n" + PLACE_ORDER, (rs, row) -> managed(rs), status.get().name())
                : db.query(sql + PLACE_ORDER, (rs, row) -> managed(rs));
    }

    public Optional<ManagedDestination> find(int id) {
        String sql = "SELECT " + placeColumns() + ", d.status, d.revision, d.draft_content, d.cover_photo_id, d.draft_cover_id FROM dbo.Destinations AS d WHERE d.destination_id = ?";
        return jdbc.getObject().query(sql, (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public Optional<ManagedDestination> lock(int id) {
        String sql = "SELECT " + placeColumns() + ", d.status, d.revision, d.draft_content, d.cover_photo_id, d.draft_cover_id FROM dbo.Destinations AS d WITH (UPDLOCK, HOLDLOCK) WHERE d.destination_id = ?";
        return jdbc.getObject().query(sql, (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public List<ManagedDestination.Photo> photos(int id) {
        return jdbc.getObject().query("SELECT " + PHOTO_COLUMNS + """
                , p.selected, p.published
                FROM dbo.DestinationImages AS p WHERE p.destination_id = ?
                ORDER BY p.sort_order, p.photo_id
                """, (rs, row) -> new ManagedDestination.Photo(photo(rs),
                rs.getBoolean("selected"), rs.getBoolean("published")), id);
    }

    public Optional<ManagedDestination.Photo> findPhoto(int id, long photoId) {
        return jdbc.getObject().query("SELECT " + PHOTO_COLUMNS + """
                , p.selected, p.published
                FROM dbo.DestinationImages AS p WHERE p.destination_id = ? AND p.photo_id = ?
                """, (rs, row) -> new ManagedDestination.Photo(photo(rs),
                rs.getBoolean("selected"), rs.getBoolean("published")), id, photoId).stream().findFirst();
    }

    public int create(String slug, Destination.Content copy) {
        var db = jdbc.getObject();
        if (richProfileAvailable() && coordinatesAvailable()) {
            var p = copy.effectiveProfile();
            return db.queryForObject("""
                    INSERT INTO dbo.Destinations
                        (slug, title, category, area, summary, description, source_url, map_url, sort_order, is_featured,
                         best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
                         highlights, getting_there, visitor_notes, specialty_slugs, latitude, longitude)
                    OUTPUT inserted.destination_id
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                    """, Integer.class, slug, copy.title(), copy.category().name(), copy.area(), copy.summary(),
                    copy.description(), copy.sourceUrl(), copy.mapUrl(), copy.sortOrder(), copy.featured(),
                    p.bestSeason(), p.idealHours(), p.suggestedDuration(), p.distanceFromCenter(), p.landscapeStory(),
                    p.highlights(), p.gettingThere(), p.visitorNotes(), p.specialtySlugs(),
                    p.latitude(), p.longitude());
        }
        if (richProfileAvailable()) {
            var p = copy.effectiveProfile();
            return db.queryForObject("""
                    INSERT INTO dbo.Destinations
                        (slug, title, category, area, summary, description, source_url, map_url, sort_order, is_featured,
                         best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
                         highlights, getting_there, visitor_notes, specialty_slugs)
                    OUTPUT inserted.destination_id
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                    """, Integer.class, slug, copy.title(), copy.category().name(), copy.area(), copy.summary(),
                    copy.description(), copy.sourceUrl(), copy.mapUrl(), copy.sortOrder(), copy.featured(),
                    p.bestSeason(), p.idealHours(), p.suggestedDuration(), p.distanceFromCenter(), p.landscapeStory(),
                    p.highlights(), p.gettingThere(), p.visitorNotes(), p.specialtySlugs());
        }
        return db.queryForObject("""
                INSERT INTO dbo.Destinations
                    (slug, title, category, area, summary, description, source_url, map_url, sort_order, is_featured)
                OUTPUT inserted.destination_id
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """, Integer.class, slug, copy.title(), copy.category().name(), copy.area(), copy.summary(),
                copy.description(), copy.sourceUrl(), copy.mapUrl(), copy.sortOrder(), copy.featured());
    }

    public void saveDraft(int id, Destination.Content copy) {
        jdbc.getObject().update("""
                UPDATE dbo.Destinations SET draft_content = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE destination_id = ?
                """, encode(copy), id);
    }

    public void publish(int id, Destination.Content copy, Long coverId) {
        var db = jdbc.getObject();
        if (richProfileAvailable() && coordinatesAvailable()) {
            var p = copy.effectiveProfile();
            db.update("""
                    UPDATE dbo.Destinations
                    SET title = ?, category = ?, area = ?, summary = ?, description = ?, source_url = ?, map_url = ?,
                        sort_order = ?, is_featured = ?, cover_photo_id = ?, draft_cover_id = ?,
                        best_season = ?, ideal_hours = ?, suggested_duration = ?, distance_from_center = ?,
                        landscape_story = ?, highlights = ?, getting_there = ?, visitor_notes = ?, specialty_slugs = ?,
                        latitude = ?, longitude = ?,
                        draft_content = NULL, status = 'PUBLISHED', revision = revision + 1, updated_at = SYSUTCDATETIME()
                    WHERE destination_id = ?
                    """, copy.title(), copy.category().name(), copy.area(), copy.summary(), copy.description(), copy.sourceUrl(),
                    copy.mapUrl(), copy.sortOrder(), copy.featured(), coverId, coverId,
                    p.bestSeason(), p.idealHours(), p.suggestedDuration(), p.distanceFromCenter(),
                    p.landscapeStory(), p.highlights(), p.gettingThere(), p.visitorNotes(), p.specialtySlugs(),
                    p.latitude(), p.longitude(), id);
        } else if (richProfileAvailable()) {
            var p = copy.effectiveProfile();
            db.update("""
                    UPDATE dbo.Destinations
                    SET title = ?, category = ?, area = ?, summary = ?, description = ?, source_url = ?, map_url = ?,
                        sort_order = ?, is_featured = ?, cover_photo_id = ?, draft_cover_id = ?,
                        best_season = ?, ideal_hours = ?, suggested_duration = ?, distance_from_center = ?,
                        landscape_story = ?, highlights = ?, getting_there = ?, visitor_notes = ?, specialty_slugs = ?,
                        draft_content = NULL, status = 'PUBLISHED', revision = revision + 1, updated_at = SYSUTCDATETIME()
                    WHERE destination_id = ?
                    """, copy.title(), copy.category().name(), copy.area(), copy.summary(), copy.description(), copy.sourceUrl(),
                    copy.mapUrl(), copy.sortOrder(), copy.featured(), coverId, coverId,
                    p.bestSeason(), p.idealHours(), p.suggestedDuration(), p.distanceFromCenter(),
                    p.landscapeStory(), p.highlights(), p.gettingThere(), p.visitorNotes(), p.specialtySlugs(), id);
        } else {
            db.update("""
                    UPDATE dbo.Destinations
                    SET title = ?, category = ?, area = ?, summary = ?, description = ?, source_url = ?, map_url = ?,
                        sort_order = ?, is_featured = ?, cover_photo_id = ?, draft_cover_id = ?,
                        draft_content = NULL, status = 'PUBLISHED', revision = revision + 1, updated_at = SYSUTCDATETIME()
                    WHERE destination_id = ?
                    """, copy.title(), copy.category().name(), copy.area(), copy.summary(), copy.description(), copy.sourceUrl(),
                    copy.mapUrl(), copy.sortOrder(), copy.featured(), coverId, coverId, id);
        }
        db.update("""
                UPDATE dbo.DestinationImages SET published = selected
                WHERE destination_id = ? AND published <> selected
                """, id);
    }

    public void changeStatus(int id, PublicationStatus status) {
        jdbc.getObject().update("""
                UPDATE dbo.Destinations SET status = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE destination_id = ?
                """, status.name(), id);
    }

    public void addPhoto(int id, String asset, String alt, String caption, int sortOrder, boolean illustrative) {
        jdbc.getObject().update("""
                INSERT INTO dbo.DestinationImages
                    (destination_id, asset_name, is_uploaded, alt, caption, sort_order, is_illustration)
                VALUES (?, ?, 1, ?, ?, ?, ?)
                """, id, asset, alt, caption, sortOrder, illustrative);
    }

    public void selectPhoto(int id, long photoId, boolean selected) {
        jdbc.getObject().update("""
                UPDATE dbo.DestinationImages SET selected = ? WHERE destination_id = ? AND photo_id = ?
                """, selected, id, photoId);
    }

    public void setDraftCover(int id, Long photoId) {
        jdbc.getObject().update("""
                UPDATE dbo.Destinations SET draft_cover_id = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE destination_id = ?
                """, photoId, id);
    }

    private String placeColumns() {
        return BASE_PLACE_COLUMNS
                + (richProfileAvailable() ? PROFILE_COLUMNS : LEGACY_PROFILE_COLUMNS)
                + (coordinatesAvailable() ? COORDINATE_COLUMNS : LEGACY_COORDINATE_COLUMNS);
    }

    private static Destination publicPlace(ResultSet rs) throws SQLException {
        return new Destination(rs.getInt("destination_id"), rs.getString("slug"), content(rs), photo(rs));
    }

    private ManagedDestination managed(ResultSet rs) throws SQLException {
        return new ManagedDestination(rs.getInt("destination_id"), rs.getString("slug"),
                PublicationStatus.valueOf(rs.getString("status")), rs.getInt("revision"), content(rs),
                decode(rs.getNString("draft_content")), nullableLong(rs, "cover_photo_id"), nullableLong(rs, "draft_cover_id"));
    }

    private static Destination.Content content(ResultSet rs) throws SQLException {
        var profile = new Profile(
                rs.getNString("best_season"),
                rs.getNString("ideal_hours"),
                rs.getNString("suggested_duration"),
                rs.getNString("distance_from_center"),
                rs.getNString("landscape_story"),
                rs.getNString("highlights"),
                rs.getNString("getting_there"),
                rs.getNString("visitor_notes"),
                rs.getString("specialty_slugs"),
                nullableDouble(rs, "latitude"),
                nullableDouble(rs, "longitude")
        );
        return new Destination.Content(rs.getNString("title"), DestinationCategory.valueOf(rs.getString("category")),
                rs.getNString("area"), rs.getNString("summary"), rs.getNString("description"), rs.getNString("source_url"),
                rs.getNString("map_url"), rs.getInt("sort_order"), rs.getBoolean("is_featured"), profile);
    }

    private static Double nullableDouble(ResultSet rs, String name) throws SQLException {
        BigDecimal value = rs.getBigDecimal(name);
        return value == null ? null : value.doubleValue();
    }

    private static Destination.Photo photo(ResultSet rs) throws SQLException {
        var id = nullableLong(rs, "photo_id");
        return id == null ? null : new Destination.Photo(id, rs.getString("asset_name"), rs.getBoolean("is_uploaded"),
                rs.getNString("alt"), rs.getNString("caption"), rs.getBoolean("is_illustration"), rs.getInt("photo_order"));
    }

    private static Long nullableLong(ResultSet rs, String name) throws SQLException {
        long value = rs.getLong(name);
        return rs.wasNull() ? null : value;
    }

    private Destination.Content decode(String stored) {
        try {
            return stored == null ? null : json.readValue(stored, Destination.Content.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Invalid destination draft", exception);
        }
    }

    private String encode(Destination.Content copy) {
        try {
            return json.writeValueAsString(copy);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize destination draft", exception);
        }
    }
}
