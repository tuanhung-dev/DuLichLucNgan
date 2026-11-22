package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.repository.TopicPageQueries.TopicTable;

@Repository
public class SpecialtyTopicRepository {
    private static final TopicPageQueries.RowFactory<SpecialtyTopicPage> FACTORY = SpecialtyTopicPage::new;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public SpecialtyTopicRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return TopicPageQueries.databaseConfigured(jdbc);
    }

    public boolean available() {
        return TopicPageQueries.available(jdbc, TopicTable.SPECIALTY);
    }

    public List<SpecialtyTopicPage> findPublished() {
        return TopicPageQueries.findPublished(jdbc, TopicTable.SPECIALTY, FACTORY);
    }

    public Optional<SpecialtyTopicPage> findPublishedBySlug(String slug) {
        return TopicPageQueries.findPublishedBySlug(jdbc, TopicTable.SPECIALTY, FACTORY, slug);
    }

    public List<SpecialtyTopicPage> findAll() {
        return TopicPageQueries.findAll(jdbc, TopicTable.SPECIALTY, FACTORY);
    }

    public Optional<SpecialtyTopicPage> findBySlug(String slug) {
        return TopicPageQueries.findBySlug(jdbc, TopicTable.SPECIALTY, FACTORY, slug);
    }

    public int update(SpecialtyTopicPage page) {
        return TopicPageQueries.update(jdbc, TopicTable.SPECIALTY,
                page.eyebrow(), page.title(), page.subtitle(), page.keyFacts(),
                page.deepDiveTitle(), page.deepDiveBody(), page.checklistTitle(), page.checklistItems(),
                page.linkedDestinations(), page.linkedSpecialties(), page.linkedArticles(),
                page.status(), page.slug());
    }
}
