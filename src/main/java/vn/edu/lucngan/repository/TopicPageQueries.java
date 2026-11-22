package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Shared JDBC query and update execution for topic information page tables.
 */
final class TopicPageQueries {
    enum TopicTable {
        HOME("dbo.HomeTopicPages"),
        SEASON("dbo.SeasonTopicPages"),
        SPECIALTY("dbo.SpecialtyTopicPages"),
        DESTINATION("dbo.DestinationTopicPages"),
        ARTICLE("dbo.ArticleTopicPages");

        private final String tableName;

        TopicTable(String tableName) {
            this.tableName = tableName;
        }

        String tableName() {
            return tableName;
        }
    }

    @FunctionalInterface
    interface RowFactory<T> {
        T create(
                String topicKey,
                String slug,
                String eyebrow,
                String title,
                String subtitle,
                String coverImage,
                String coverAlt,
                String keyFacts,
                String deepDiveTitle,
                String deepDiveBody,
                String checklistTitle,
                String checklistItems,
                String linkedDestinations,
                String linkedSpecialties,
                String linkedArticles,
                int sortOrder,
                PublicationStatus status
        );
    }

    private static final String COLUMNS = """
            topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
            key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
            linked_destinations, linked_specialties, linked_articles, sort_order, status
            """;

    private TopicPageQueries() {}

    static boolean databaseConfigured(ObjectProvider<JdbcTemplate> jdbc) {
        return jdbc.getIfAvailable() != null;
    }

    static boolean available(ObjectProvider<JdbcTemplate> jdbc, TopicTable table) {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(?, N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class, table.tableName()));
    }

    static <T> List<T> findPublished(ObjectProvider<JdbcTemplate> jdbc, TopicTable table, RowFactory<T> factory) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM " + table.tableName()
                        + " WHERE status = 'PUBLISHED' ORDER BY sort_order, topic_key",
                mapper(factory));
    }

    static <T> Optional<T> findPublishedBySlug(ObjectProvider<JdbcTemplate> jdbc, TopicTable table,
                                               RowFactory<T> factory, String slug) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM " + table.tableName()
                        + " WHERE status = 'PUBLISHED' AND slug = ?",
                mapper(factory), slug).stream().findFirst();
    }

    static <T> List<T> findAll(ObjectProvider<JdbcTemplate> jdbc, TopicTable table, RowFactory<T> factory) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM " + table.tableName() + " ORDER BY sort_order, topic_key",
                mapper(factory));
    }

    static <T> Optional<T> findBySlug(ObjectProvider<JdbcTemplate> jdbc, TopicTable table,
                                      RowFactory<T> factory, String slug) {
        return jdbc.getObject().query(
                "SELECT " + COLUMNS + " FROM " + table.tableName() + " WHERE slug = ?",
                mapper(factory), slug).stream().findFirst();
    }

    static int update(ObjectProvider<JdbcTemplate> jdbc, TopicTable table,
                      String eyebrow, String title, String subtitle, String keyFacts,
                      String deepDiveTitle, String deepDiveBody, String checklistTitle, String checklistItems,
                      String linkedDestinations, String linkedSpecialties, String linkedArticles,
                      PublicationStatus status, String slug) {
        return jdbc.getObject().update(
                "UPDATE " + table.tableName() + " " + """
                        SET eyebrow = ?, title = ?, subtitle = ?, key_facts = ?,
                            deep_dive_title = ?, deep_dive_body = ?, checklist_title = ?, checklist_items = ?,
                            linked_destinations = ?, linked_specialties = ?, linked_articles = ?,
                            status = ?, updated_at = SYSUTCDATETIME()
                        WHERE slug = ?
                        """,
                eyebrow, title, subtitle, keyFacts,
                deepDiveTitle, deepDiveBody, checklistTitle, checklistItems,
                linkedDestinations, linkedSpecialties, linkedArticles,
                status.name(), slug);
    }

    private static <T> RowMapper<T> mapper(RowFactory<T> factory) {
        return (ResultSet rs, int row) -> mapRow(rs, factory);
    }

    private static <T> T mapRow(ResultSet rs, RowFactory<T> factory) throws SQLException {
        return factory.create(
                rs.getString("topic_key"),
                rs.getString("slug"),
                rs.getNString("eyebrow"),
                rs.getNString("title"),
                rs.getNString("subtitle"),
                rs.getString("cover_image"),
                rs.getNString("cover_alt"),
                rs.getNString("key_facts"),
                rs.getNString("deep_dive_title"),
                rs.getNString("deep_dive_body"),
                rs.getNString("checklist_title"),
                rs.getNString("checklist_items"),
                rs.getString("linked_destinations"),
                rs.getString("linked_specialties"),
                rs.getString("linked_articles"),
                rs.getInt("sort_order"),
                PublicationStatus.valueOf(rs.getString("status"))
        );
    }
}
