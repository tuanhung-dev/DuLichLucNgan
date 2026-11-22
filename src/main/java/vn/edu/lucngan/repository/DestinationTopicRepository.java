package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.DestinationTopicPage;
import vn.edu.lucngan.repository.TopicPageQueries.TopicTable;

@Repository
public class DestinationTopicRepository {
    private static final TopicPageQueries.RowFactory<DestinationTopicPage> FACTORY = DestinationTopicPage::new;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public DestinationTopicRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return TopicPageQueries.databaseConfigured(jdbc);
    }

    public boolean available() {
        return TopicPageQueries.available(jdbc, TopicTable.DESTINATION);
    }

    public List<DestinationTopicPage> findPublished() {
        return TopicPageQueries.findPublished(jdbc, TopicTable.DESTINATION, FACTORY);
    }

    public Optional<DestinationTopicPage> findPublishedBySlug(String slug) {
        return TopicPageQueries.findPublishedBySlug(jdbc, TopicTable.DESTINATION, FACTORY, slug);
    }

    public List<DestinationTopicPage> findAll() {
        return TopicPageQueries.findAll(jdbc, TopicTable.DESTINATION, FACTORY);
    }

    public Optional<DestinationTopicPage> findBySlug(String slug) {
        return TopicPageQueries.findBySlug(jdbc, TopicTable.DESTINATION, FACTORY, slug);
    }

    public int update(DestinationTopicPage page) {
        return TopicPageQueries.update(jdbc, TopicTable.DESTINATION,
                page.eyebrow(), page.title(), page.subtitle(), page.keyFacts(),
                page.deepDiveTitle(), page.deepDiveBody(), page.checklistTitle(), page.checklistItems(),
                page.linkedDestinations(), page.linkedSpecialties(), page.linkedArticles(),
                page.status(), page.slug());
    }
}
