package vn.edu.lucngan.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Content;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.entity.PublicationStatus;

@Repository
public class EditorialRepository {
    private static final String BASE_PUBLIC_COLUMNS = """
            entry_id, slug, title, topic, summary, image_key, static_image,
            image_alt, image_credit, featured, sort_order, status, revision, updated_at, published_at
            """;
    private static final String LINK_COLUMNS = ", linked_destinations, linked_specialties, source_title, source_url";
    private static final String LEGACY_LINK_COLUMNS = """
            , CAST(NULL AS VARCHAR(300)) AS linked_destinations,
              CAST(NULL AS VARCHAR(300)) AS linked_specialties,
              CAST(NULL AS NVARCHAR(240)) AS source_title,
              CAST(NULL AS NVARCHAR(1500)) AS source_url
            """;

    private final ObjectProvider<JdbcTemplate> jdbc;
    private final ObjectMapper json;

    public EditorialRepository(ObjectProvider<JdbcTemplate> jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean available(Module module) {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(?, N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class, module.table()));
    }

    public boolean richLinksAvailable(Module module) {
        var db = jdbc.getIfAvailable();
        return module == Module.ARTICLE && available(module) && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Articles', N'linked_destinations') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Articles', N'linked_specialties') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Articles', N'source_url') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public List<EditorialEntry> published(Module module) {
        String order = module == Module.ARTICLE
                ? "published_at DESC, entry_id DESC"
                : "sort_order, published_at DESC, entry_id DESC";
        boolean links = richLinksAvailable(module);
        return jdbc.getObject().query("""
                SELECT %s, N'' AS body %s
                FROM %s WHERE status = 'PUBLISHED' ORDER BY %s
                """.formatted(BASE_PUBLIC_COLUMNS, links ? LINK_COLUMNS : LEGACY_LINK_COLUMNS, module.table(), order),
                mapper(module, false));
    }

    public Optional<EditorialEntry> publishedDetail(Module module, String slug) {
        boolean links = richLinksAvailable(module);
        return jdbc.getObject().query("""
                SELECT %s, body %s FROM %s WHERE slug = ? AND status = 'PUBLISHED'
                """.formatted(BASE_PUBLIC_COLUMNS, links ? LINK_COLUMNS : LEGACY_LINK_COLUMNS, module.table()),
                mapper(module, false), slug).stream().findFirst();
    }

    public Optional<String> publishedImage(Module module, long id) {
        return jdbc.getObject().query("SELECT image_key FROM " + module.table()
                + " WHERE entry_id = ? AND status = 'PUBLISHED' AND image_key IS NOT NULL",
                (rs, row) -> rs.getString(1), id).stream().findFirst();
    }

    public List<EditorialEntry> entries(Module module) {
        boolean links = richLinksAvailable(module);
        return jdbc.getObject().query("SELECT " + BASE_PUBLIC_COLUMNS + ", body, draft_payload"
                + (links ? LINK_COLUMNS : LEGACY_LINK_COLUMNS)
                + " FROM " + module.table()
                + " ORDER BY updated_at DESC, entry_id DESC", mapper(module, true));
    }

    public Optional<EditorialEntry> find(Module module, long id) {
        boolean links = richLinksAvailable(module);
        return jdbc.getObject().query("SELECT " + BASE_PUBLIC_COLUMNS + ", body, draft_payload"
                + (links ? LINK_COLUMNS : LEGACY_LINK_COLUMNS)
                + " FROM " + module.table() + " WHERE entry_id = ?",
                mapper(module, true), id).stream().findFirst();
    }

    @Transactional
    public long insert(Module module, String slug, Content content) {
        var key = new GeneratedKeyHolder();
        boolean links = richLinksAvailable(module);
        jdbc.getObject().update(connection -> {
            if (links) {
                var statement = connection.prepareStatement("""
                        INSERT INTO %s (title, topic, summary, body, image_key, static_image, image_alt, image_credit,
                                        featured, sort_order, linked_destinations, linked_specialties, source_title, source_url, slug, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')
                        """.formatted(module.table()), Statement.RETURN_GENERATED_KEYS);
                bindContent(statement, content);
                statement.setString(11, content.linkedDestinations());
                statement.setString(12, content.linkedSpecialties());
                statement.setNString(13, content.sourceTitle());
                statement.setNString(14, content.sourceUrl());
                statement.setString(15, slug);
                return statement;
            }
            var statement = connection.prepareStatement("""
                    INSERT INTO %s (title, topic, summary, body, image_key, static_image, image_alt, image_credit,
                                    featured, sort_order, slug, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')
                    """.formatted(module.table()), Statement.RETURN_GENERATED_KEYS);
            bindContent(statement, content);
            statement.setString(11, slug);
            return statement;
        }, key);
        return key.getKey().longValue();
    }

    public boolean saveDraft(Module module, long id, int revision, Content content) {
        String payload;
        try {
            payload = json.writeValueAsString(content);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Could not encode editorial content", failure);
        }
        return jdbc.getObject().update("""
                UPDATE %s SET draft_payload = ?, updated_at = SYSUTCDATETIME(), revision = revision + 1
                WHERE entry_id = ? AND revision = ?
                """.formatted(module.table()), (PreparedStatement statement) -> {
            statement.setNString(1, payload);
            statement.setLong(2, id);
            statement.setInt(3, revision);
        }) == 1;
    }

    public boolean publish(Module module, long id, int revision, Content content) {
        boolean links = richLinksAvailable(module);
        if (links) {
            return jdbc.getObject().update("""
                    UPDATE %s SET title = ?, topic = ?, summary = ?, body = ?, image_key = ?, static_image = ?,
                        image_alt = ?, image_credit = ?, featured = ?, sort_order = ?,
                        linked_destinations = ?, linked_specialties = ?, source_title = ?, source_url = ?,
                        draft_payload = NULL, status = 'PUBLISHED', published_at = SYSUTCDATETIME(),
                        updated_at = SYSUTCDATETIME(), revision = revision + 1
                    WHERE entry_id = ? AND revision = ? AND (status <> 'PUBLISHED' OR draft_payload IS NOT NULL)
                    """.formatted(module.table()), (PreparedStatement statement) -> {
                bindContent(statement, content);
                statement.setString(11, content.linkedDestinations());
                statement.setString(12, content.linkedSpecialties());
                statement.setNString(13, content.sourceTitle());
                statement.setNString(14, content.sourceUrl());
                statement.setLong(15, id);
                statement.setInt(16, revision);
            }) == 1;
        }
        return jdbc.getObject().update("""
                UPDATE %s SET title = ?, topic = ?, summary = ?, body = ?, image_key = ?, static_image = ?,
                    image_alt = ?, image_credit = ?, featured = ?, sort_order = ?, draft_payload = NULL,
                    status = 'PUBLISHED', published_at = SYSUTCDATETIME(), updated_at = SYSUTCDATETIME(),
                    revision = revision + 1
                WHERE entry_id = ? AND revision = ? AND (status <> 'PUBLISHED' OR draft_payload IS NOT NULL)
                """.formatted(module.table()), (PreparedStatement statement) -> {
            bindContent(statement, content);
            statement.setLong(11, id);
            statement.setInt(12, revision);
        }) == 1;
    }

    public boolean archive(Module module, long id, int revision) {
        return jdbc.getObject().update("""
                UPDATE %s SET status = 'ARCHIVED', updated_at = SYSUTCDATETIME(), revision = revision + 1
                WHERE entry_id = ? AND revision = ? AND status <> 'ARCHIVED'
                """.formatted(module.table()), id, revision) == 1;
    }

    private static void bindContent(PreparedStatement statement, Content value) throws SQLException {
        statement.setNString(1, value.title());
        statement.setString(2, value.topic().name());
        statement.setNString(3, value.summary());
        statement.setNString(4, value.body());
        statement.setString(5, value.imageKey());
        statement.setString(6, value.staticImage());
        statement.setNString(7, value.imageAlt());
        statement.setNString(8, value.imageCredit());
        statement.setBoolean(9, value.featured());
        statement.setInt(10, value.position());
    }

    private RowMapper<EditorialEntry> mapper(Module module, boolean includeDraft) {
        return (rs, row) -> {
            Content copy = new Content(rs.getNString("title"), Topic.valueOf(rs.getString("topic")),
                    rs.getNString("summary"), rs.getNString("body"), rs.getString("image_key"),
                    rs.getString("static_image"), rs.getNString("image_alt"),
                    rs.getNString("image_credit"), rs.getBoolean("featured"), rs.getInt("sort_order"),
                    rs.getString("linked_destinations"), rs.getString("linked_specialties"),
                    rs.getNString("source_title"), rs.getNString("source_url"));
            Timestamp published = rs.getTimestamp("published_at");
            return new EditorialEntry(rs.getLong("entry_id"), module, rs.getString("slug"), copy,
                    PublicationStatus.valueOf(rs.getString("status")), includeDraft ? readDraft(rs) : null,
                    rs.getInt("revision"),
                    rs.getTimestamp("updated_at").toLocalDateTime(), published == null ? null : published.toLocalDateTime());
        };
    }

    private Content readDraft(ResultSet rs) throws SQLException {
        var payload = rs.getNString("draft_payload");
        if (payload == null) {
            return null;
        }
        try {
            return json.readValue(payload, Content.class);
        } catch (JsonProcessingException failure) {
            throw new SQLException("Could not read editorial draft", failure);
        }
    }
}
