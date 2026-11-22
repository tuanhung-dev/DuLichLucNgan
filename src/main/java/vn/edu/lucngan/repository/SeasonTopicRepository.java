package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.repository.TopicPageQueries.TopicTable;

@Repository
public class SeasonTopicRepository {
    private static final TopicPageQueries.RowFactory<SeasonTopicPage> FACTORY = SeasonTopicPage::new;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public SeasonTopicRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return TopicPageQueries.databaseConfigured(jdbc);
    }

    public boolean available() {
        return TopicPageQueries.available(jdbc, TopicTable.SEASON);
    }

    public List<SeasonTopicPage> findPublished() {
        return TopicPageQueries.findPublished(jdbc, TopicTable.SEASON, FACTORY);
    }

    public Optional<SeasonTopicPage> findPublishedBySlug(String slug) {
        return TopicPageQueries.findPublishedBySlug(jdbc, TopicTable.SEASON, FACTORY, slug);
    }

    public List<SeasonTopicPage> findAll() {
        return TopicPageQueries.findAll(jdbc, TopicTable.SEASON, FACTORY);
    }

    public Optional<SeasonTopicPage> findBySlug(String slug) {
        return TopicPageQueries.findBySlug(jdbc, TopicTable.SEASON, FACTORY, slug);
    }

    public int update(SeasonTopicPage page) {
        return TopicPageQueries.update(jdbc, TopicTable.SEASON,
                page.eyebrow(), page.title(), page.subtitle(), page.keyFacts(),
                page.deepDiveTitle(), page.deepDiveBody(), page.checklistTitle(), page.checklistItems(),
                page.linkedDestinations(), page.linkedSpecialties(), page.linkedArticles(),
                page.status(), page.slug());
    }
}
