package vn.edu.lucngan.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.FieldHub;
import vn.edu.lucngan.dto.ManagedFieldHub;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * JDBC repository for {@code dbo.FieldHubs} created by {@code database/30_field_hubs_and_cooperatives.sql}.
 */
@Repository
public class FieldHubRepository {
    private static final String COLUMNS = """
            hub_id, slug, name, role_badge, location, highlight, visitor_guide,
            destination_slugs, specialty_slugs, source_label, source_url,
            sort_order, status, updated_at
            """;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public FieldHubRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.FieldHubs', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public List<FieldHub> findPublished() {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM dbo.FieldHubs WHERE status = 'PUBLISHED' ORDER BY sort_order, hub_id",
                (rs, row) -> mapManaged(rs).hub());
    }

    public List<ManagedFieldHub> findAll() {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM dbo.FieldHubs ORDER BY sort_order, hub_id",
                (rs, row) -> mapManaged(rs));
    }

    public Optional<ManagedFieldHub> findById(int id) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM dbo.FieldHubs WHERE hub_id = ?",
                (rs, row) -> mapManaged(rs), id).stream().findFirst();
    }

    public Optional<ManagedFieldHub> findBySlug(String slug) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM dbo.FieldHubs WHERE slug COLLATE Latin1_General_100_BIN2 = ?",
                (rs, row) -> mapManaged(rs), slug).stream().findFirst();
    }

    public int insert(ManagedFieldHub.Draft draft) {
        var keys = new GeneratedKeyHolder();
        jdbc.getObject().update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO dbo.FieldHubs (
                        slug, name, role_badge, location, highlight, visitor_guide,
                        destination_slugs, specialty_slugs, source_label, source_url,
                        sort_order, status, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SYSUTCDATETIME())
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, draft.slug());
            ps.setNString(2, draft.name());
            ps.setNString(3, draft.roleBadge());
            ps.setNString(4, draft.location());
            ps.setNString(5, draft.highlight());
            ps.setNString(6, draft.visitorGuide());
            ps.setString(7, draft.destinationSlugs());
            ps.setString(8, draft.specialtySlugs());
            ps.setNString(9, draft.sourceLabel());
            ps.setNString(10, draft.sourceUrl());
            ps.setInt(11, draft.sortOrder());
            ps.setString(12, draft.status().name());
            return ps;
        }, keys);
        Number key = keys.getKey();
        return key == null ? 0 : key.intValue();
    }

    public int update(int id, ManagedFieldHub.Draft draft) {
        return jdbc.getObject().update("""
                UPDATE dbo.FieldHubs
                SET name = ?, role_badge = ?, location = ?, highlight = ?, visitor_guide = ?,
                    destination_slugs = ?, specialty_slugs = ?, source_label = ?, source_url = ?,
                    sort_order = ?, status = ?, updated_at = SYSUTCDATETIME()
                WHERE hub_id = ?
                """,
                draft.name(), draft.roleBadge(), draft.location(), draft.highlight(), draft.visitorGuide(),
                draft.destinationSlugs(), draft.specialtySlugs(), draft.sourceLabel(), draft.sourceUrl(),
                draft.sortOrder(), draft.status().name(), id);
    }

    public int updateStatus(int id, PublicationStatus status) {
        return jdbc.getObject().update("""
                UPDATE dbo.FieldHubs
                SET status = ?, updated_at = SYSUTCDATETIME()
                WHERE hub_id = ?
                """, status.name(), id);
    }

    private static ManagedFieldHub mapManaged(ResultSet rs) throws SQLException {
        Timestamp updated = rs.getTimestamp("updated_at");
        var hub = new FieldHub(
                rs.getString("slug"),
                rs.getNString("name"),
                rs.getNString("role_badge"),
                rs.getNString("location"),
                rs.getNString("highlight"),
                rs.getNString("visitor_guide"),
                parseSlugs(rs.getString("destination_slugs")),
                parseSlugs(rs.getString("specialty_slugs")),
                rs.getNString("source_label"),
                rs.getNString("source_url")
        );
        return new ManagedFieldHub(
                rs.getInt("hub_id"),
                hub,
                rs.getInt("sort_order"),
                PublicationStatus.valueOf(rs.getString("status")),
                updated == null ? null : updated.toLocalDateTime()
        );
    }

    private static List<String> parseSlugs(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : raw.split("[,\\s]+")) {
            var trimmed = token.strip();
            if (trimmed.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                slugs.add(trimmed);
            }
        }
        return List.copyOf(slugs);
    }
}
