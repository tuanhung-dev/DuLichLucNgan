package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.SeasonPhoto;

@Repository
public class SeasonContentRepository {
    private static final String PHOTO_COLUMNS = """
            SELECT photo_id, asset_name, content_type, caption, alt_text, source_url,
                   sort_order, status, uploaded, is_cover, illustration
            FROM dbo.SeasonImages
            """;
    private static final RowMapper<SeasonPhoto> PHOTO = (rs, row) -> new SeasonPhoto(
            rs.getLong("photo_id"), rs.getString("asset_name"), rs.getString("content_type"),
            rs.getString("caption"), rs.getString("alt_text"), rs.getString("source_url"),
            rs.getInt("sort_order"), rs.getString("status"), rs.getBoolean("uploaded"),
            rs.getBoolean("is_cover"), rs.getBoolean("illustration"));

    private final ObjectProvider<JdbcTemplate> jdbc;

    public SeasonContentRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean editorAvailable() {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            return true;
        }
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.SeasonDrafts', N'U') IS NOT NULL
                                AND OBJECT_ID(N'dbo.SeasonImages', N'U') IS NOT NULL
                                AND OBJECT_ID(N'dbo.SeasonSchedules', N'U') IS NOT NULL
                                AND COL_LENGTH(N'dbo.ContactMessages', N'processed_by') IS NOT NULL
                           THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public Optional<List<SeasonPhoto>> publishedPhotos() {
        var db = jdbc.getIfAvailable();
        if (db == null || !Boolean.TRUE.equals(db.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.SeasonImages', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class))) {
            return Optional.empty();
        }
        return Optional.of(db.query(PHOTO_COLUMNS
                + " WHERE status = 'PUBLISHED' ORDER BY sort_order, photo_id", PHOTO));
    }

    public List<SeasonPhoto> allPhotos() {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            return vn.edu.lucngan.service.SeasonContentService.SAMPLE_IMAGES;
        }
        return db.query(PHOTO_COLUMNS + " ORDER BY sort_order, photo_id", PHOTO);
    }

    public Optional<SeasonPhoto> uploadedPhoto(long id, boolean publishedOnly) {
        var db = jdbc.getIfAvailable();
        if (db == null || !Boolean.TRUE.equals(db.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.SeasonImages', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class))) {
            return Optional.empty();
        }
        String condition = publishedOnly ? " AND status = 'PUBLISHED'" : "";
        return db.query(PHOTO_COLUMNS + " WHERE photo_id = ? AND uploaded = 1" + condition, PHOTO, id)
                .stream().findFirst();
    }

    public void addPhoto(String asset, String type, String caption, String alt, String source,
                         int sortOrder, boolean illustration) {
        jdbc.getObject().update("""
                INSERT INTO dbo.SeasonImages
                    (asset_name, content_type, caption, alt_text, source_url, sort_order, uploaded, illustration)
                VALUES (?, ?, ?, ?, ?, ?, 1, ?)
                """, asset, type, caption, alt, source, sortOrder, illustration);
    }

    public int editPhoto(long id, String caption, String alt, String source, int sortOrder, boolean illustration) {
        return jdbc.getObject().update("""
                UPDATE dbo.SeasonImages
                SET caption = ?, alt_text = ?, source_url = ?, sort_order = ?, illustration = ?
                WHERE photo_id = ?
                """, caption, alt, source, sortOrder, illustration, id);
    }

    public int changePhotoStatus(long id, String status) {
        return jdbc.getObject().update("""
                UPDATE dbo.SeasonImages SET status = ?, is_cover = CASE WHEN ? = 'PUBLISHED' THEN is_cover ELSE 0 END
                WHERE photo_id = ?
                """, status, status, id);
    }

    public int selectCover(long id) {
        var db = jdbc.getObject();
        db.update("UPDATE dbo.SeasonImages SET is_cover = 0 WHERE is_cover = 1 AND photo_id <> ?", id);
        return db.update("""
                UPDATE dbo.SeasonImages SET is_cover = 1 WHERE photo_id = ? AND status = 'PUBLISHED'
                """, id);
    }
}
