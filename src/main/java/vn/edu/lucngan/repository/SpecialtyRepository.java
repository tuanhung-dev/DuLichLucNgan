package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.ManagedSpecialty;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Specialty.Profile;
import vn.edu.lucngan.dto.SpecialtyCategory;
import vn.edu.lucngan.entity.PublicationStatus;

@Repository
public class SpecialtyRepository {
    private static final String PRODUCT_COLUMNS = """
            slug, title, category, origin, summary, description, image_file,
            source_url, reference_price, price_unit, price_source_url
            """;
    private static final String ADMIN_COLUMNS = ", image_key, is_featured";
    private static final String PROFILE_COLUMNS = """
            , certification, season_window, harvest_months, story, characteristics,
              process_steps, culinary_uses, storage_guide, related_destination_slug
            """;
    private static final String LEGACY_ADMIN_COLUMNS = """
            , CAST(NULL AS VARCHAR(100)) AS image_key,
              CAST(CASE WHEN slug IN ('vai-thieu', 'mi-chu') THEN 1 ELSE 0 END AS BIT) AS is_featured
            """;
    private static final String LEGACY_PROFILE_COLUMNS = """
            , CAST(NULL AS NVARCHAR(240)) AS certification,
              CAST(NULL AS NVARCHAR(160)) AS season_window,
              CAST(NULL AS VARCHAR(32)) AS harvest_months,
              CAST(NULL AS NVARCHAR(2500)) AS story,
              CAST(NULL AS NVARCHAR(1500)) AS characteristics,
              CAST(NULL AS NVARCHAR(1500)) AS process_steps,
              CAST(NULL AS NVARCHAR(1500)) AS culinary_uses,
              CAST(NULL AS NVARCHAR(1500)) AS storage_guide,
              CAST(NULL AS VARCHAR(100)) AS related_destination_slug
            """;

    private static final RowMapper<Specialty> PRODUCT = SpecialtyRepository::mapProduct;
    private static final RowMapper<ManagedSpecialty> MANAGED = (rs, row) -> new ManagedSpecialty(
            rs.getInt("specialty_id"), mapProduct(rs, row), PublicationStatus.valueOf(rs.getString("status")),
            rs.getInt("sort_order"), rs.getInt("revision"), rs.getTimestamp("updated_at").toLocalDateTime());

    private final ObjectProvider<JdbcTemplate> jdbc;

    public SpecialtyRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean editorAvailable() {
        return schema(jdbc.getIfAvailable()) >= 2;
    }

    public boolean richProfileAvailable() {
        return schema(jdbc.getIfAvailable()) >= 3;
    }

    public Optional<List<Specialty>> findPublished() {
        var db = jdbc.getIfAvailable();
        int mode = schema(db);
        if (mode == 0) {
            return Optional.empty();
        }
        return Optional.of(db.query("SELECT " + selectColumns(mode)
                + " FROM dbo.Specialties WHERE status = 'PUBLISHED' ORDER BY sort_order, specialty_id", PRODUCT));
    }

    public List<ManagedSpecialty> listManaged(Optional<PublicationStatus> status) {
        var db = jdbc.getObject();
        int mode = schema(db);
        var order = " ORDER BY updated_at DESC, specialty_id DESC";
        String base = "SELECT specialty_id, revision, sort_order, status, updated_at, "
                + selectColumns(mode) + " FROM dbo.Specialties";
        return status.isPresent()
                ? db.query(base + " WHERE status = ?" + order, MANAGED, status.get().name())
                : db.query(base + order, MANAGED);
    }

    public Optional<ManagedSpecialty> findManaged(int id) {
        var db = jdbc.getObject();
        int mode = schema(db);
        String base = "SELECT specialty_id, revision, sort_order, status, updated_at, "
                + selectColumns(mode) + " FROM dbo.Specialties WHERE specialty_id = ?";
        return db.query(base, MANAGED, id).stream().findFirst();
    }

    public Optional<Specialty> findPublishedUpload(String slug) {
        var db = jdbc.getIfAvailable();
        int mode = schema(db);
        if (mode < 2) {
            return Optional.empty();
        }
        return db.query("SELECT " + selectColumns(mode)
                        + " FROM dbo.Specialties WHERE slug = ? AND status = 'PUBLISHED' AND image_key IS NOT NULL",
                PRODUCT, slug).stream().findFirst();
    }

    public int insertDraft(Specialty item, int sortOrder) {
        var db = jdbc.getObject();
        if (schema(db) >= 3) {
            var p = item.effectiveProfile();
            return db.queryForObject("""
                    INSERT INTO dbo.Specialties
                        (slug, title, category, origin, summary, description, image_file, source_url,
                         reference_price, price_unit, price_source_url, image_key, is_featured, sort_order, status,
                         certification, season_window, harvest_months, story, characteristics,
                         process_steps, culinary_uses, storage_guide, related_destination_slug)
                    OUTPUT inserted.specialty_id
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT',
                            ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Integer.class, item.slug(), item.title(), item.category().name(), item.origin(),
                    item.summary(), item.description(), item.imageFile(), item.sourceUrl(), item.price(),
                    item.priceUnit(), item.priceSourceUrl(), item.imageKey(), item.featured(), sortOrder,
                    p.certification(), p.seasonWindow(), p.harvestMonths(), p.story(), p.characteristics(),
                    p.processSteps(), p.culinaryUses(), p.storageGuide(), p.relatedDestinationSlug());
        }
        return db.queryForObject("""
                INSERT INTO dbo.Specialties
                    (slug, title, category, origin, summary, description, image_file, source_url,
                     reference_price, price_unit, price_source_url, image_key, is_featured, sort_order, status)
                OUTPUT inserted.specialty_id
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')
                """, Integer.class, item.slug(), item.title(), item.category().name(), item.origin(),
                item.summary(), item.description(), item.imageFile(), item.sourceUrl(), item.price(),
                item.priceUnit(), item.priceSourceUrl(), item.imageKey(), item.featured(), sortOrder);
    }

    public boolean update(int id, int revision, Specialty item, int sortOrder) {
        var db = jdbc.getObject();
        if (schema(db) >= 3) {
            var p = item.effectiveProfile();
            return db.update("""
                    UPDATE dbo.Specialties
                    SET title = ?, category = ?, origin = ?, summary = ?, description = ?, image_file = ?,
                        source_url = ?, reference_price = ?, price_unit = ?, price_source_url = ?,
                        image_key = ?, is_featured = ?, sort_order = ?,
                        certification = ?, season_window = ?, harvest_months = ?, story = ?, characteristics = ?,
                        process_steps = ?, culinary_uses = ?, storage_guide = ?, related_destination_slug = ?,
                        revision = revision + 1, updated_at = SYSUTCDATETIME()
                    WHERE specialty_id = ? AND revision = ?
                    """, item.title(), item.category().name(), item.origin(), item.summary(), item.description(),
                    item.imageFile(), item.sourceUrl(), item.price(), item.priceUnit(), item.priceSourceUrl(),
                    item.imageKey(), item.featured(), sortOrder,
                    p.certification(), p.seasonWindow(), p.harvestMonths(), p.story(), p.characteristics(),
                    p.processSteps(), p.culinaryUses(), p.storageGuide(), p.relatedDestinationSlug(),
                    id, revision) == 1;
        }
        return db.update("""
                UPDATE dbo.Specialties
                SET title = ?, category = ?, origin = ?, summary = ?, description = ?, image_file = ?,
                    source_url = ?, reference_price = ?, price_unit = ?, price_source_url = ?,
                    image_key = ?, is_featured = ?, sort_order = ?, revision = revision + 1,
                    updated_at = SYSUTCDATETIME()
                WHERE specialty_id = ? AND revision = ?
                """, item.title(), item.category().name(), item.origin(), item.summary(), item.description(),
                item.imageFile(), item.sourceUrl(), item.price(), item.priceUnit(), item.priceSourceUrl(),
                item.imageKey(), item.featured(), sortOrder, id, revision) == 1;
    }

    public boolean setStatus(int id, int revision, PublicationStatus status) {
        return jdbc.getObject().update("""
                UPDATE dbo.Specialties
                SET status = ?, revision = revision + 1, updated_at = SYSUTCDATETIME()
                WHERE specialty_id = ? AND revision = ?
                """, status.name(), id, revision) == 1;
    }

    public boolean referencesImage(String key) {
        return Boolean.TRUE.equals(jdbc.getObject().queryForObject("""
                SELECT CAST(CASE WHEN EXISTS (SELECT 1 FROM dbo.Specialties WHERE image_key = ?)
                            THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class, key));
    }

    private static String selectColumns(int mode) {
        String adminCols = mode >= 2 ? ADMIN_COLUMNS : LEGACY_ADMIN_COLUMNS;
        String profileCols = mode >= 3 ? PROFILE_COLUMNS : LEGACY_PROFILE_COLUMNS;
        return PRODUCT_COLUMNS + adminCols + profileCols;
    }

    private static Specialty mapProduct(ResultSet rs, int row) throws SQLException {
        var profile = new Profile(
                rs.getNString("certification"),
                rs.getNString("season_window"),
                rs.getString("harvest_months"),
                rs.getNString("story"),
                rs.getNString("characteristics"),
                rs.getNString("process_steps"),
                rs.getNString("culinary_uses"),
                rs.getNString("storage_guide"),
                rs.getString("related_destination_slug")
        );
        return new Specialty(
                rs.getString("slug"), rs.getNString("title"),
                SpecialtyCategory.valueOf(rs.getString("category")), rs.getNString("origin"),
                rs.getNString("summary"), rs.getNString("description"), rs.getString("image_file"),
                rs.getNString("source_url"), rs.getBigDecimal("reference_price"),
                rs.getNString("price_unit"), rs.getNString("price_source_url"),
                rs.getString("image_key"), rs.getBoolean("is_featured"), profile);
    }

    private static int schema(JdbcTemplate db) {
        if (db == null) {
            return 0;
        }
        return db.queryForObject("""
                SELECT CASE
                    WHEN OBJECT_ID(N'dbo.Specialties', N'U') IS NULL THEN 0
                    WHEN COL_LENGTH(N'dbo.Specialties', N'story') IS NOT NULL
                         AND COL_LENGTH(N'dbo.Specialties', N'season_window') IS NOT NULL
                         AND COL_LENGTH(N'dbo.Specialties', N'certification') IS NOT NULL THEN 3
                    WHEN COL_LENGTH(N'dbo.Specialties', N'image_key') IS NOT NULL
                         AND COL_LENGTH(N'dbo.Specialties', N'is_featured') IS NOT NULL
                         AND COL_LENGTH(N'dbo.Specialties', N'revision') IS NOT NULL THEN 2
                    ELSE 1 END
                """, Integer.class);
    }
}
