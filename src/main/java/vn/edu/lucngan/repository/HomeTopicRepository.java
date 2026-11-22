package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.repository.TopicPageQueries.TopicTable;

@Repository
public class HomeTopicRepository {
    private static final TopicPageQueries.RowFactory<HomeTopicPage> FACTORY = HomeTopicPage::new;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public HomeTopicRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return TopicPageQueries.databaseConfigured(jdbc);
    }

    public boolean available() {
        return TopicPageQueries.available(jdbc, TopicTable.HOME);
    }

    public List<HomeTopicPage> findPublished() {
        return TopicPageQueries.findPublished(jdbc, TopicTable.HOME, FACTORY);
    }

    public Optional<HomeTopicPage> findPublishedBySlug(String slug) {
        return TopicPageQueries.findPublishedBySlug(jdbc, TopicTable.HOME, FACTORY, slug);
    }

    public List<HomeTopicPage> findAll() {
        return TopicPageQueries.findAll(jdbc, TopicTable.HOME, FACTORY);
    }

    public Optional<HomeTopicPage> findBySlug(String slug) {
        return TopicPageQueries.findBySlug(jdbc, TopicTable.HOME, FACTORY, slug);
    }

    public int update(HomeTopicPage page) {
        return TopicPageQueries.update(jdbc, TopicTable.HOME,
                page.eyebrow(), page.title(), page.subtitle(), page.keyFacts(),
                page.deepDiveTitle(), page.deepDiveBody(), page.checklistTitle(), page.checklistItems(),
                page.linkedDestinations(), page.linkedSpecialties(), page.linkedArticles(),
                page.status(), page.slug());
    }
}
