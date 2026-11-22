package vn.edu.lucngan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.repository.TopicPageQueries.TopicTable;

@Repository
public class ArticleTopicRepository {
    private static final TopicPageQueries.RowFactory<ArticleTopicPage> FACTORY = ArticleTopicPage::new;

    private final ObjectProvider<JdbcTemplate> jdbc;

    public ArticleTopicRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return TopicPageQueries.databaseConfigured(jdbc);
    }

    public boolean available() {
        return TopicPageQueries.available(jdbc, TopicTable.ARTICLE);
    }

    public List<ArticleTopicPage> findPublished() {
        return TopicPageQueries.findPublished(jdbc, TopicTable.ARTICLE, FACTORY);
    }

    public Optional<ArticleTopicPage> findPublishedBySlug(String slug) {
        return TopicPageQueries.findPublishedBySlug(jdbc, TopicTable.ARTICLE, FACTORY, slug);
    }

    public List<ArticleTopicPage> findAll() {
        return TopicPageQueries.findAll(jdbc, TopicTable.ARTICLE, FACTORY);
    }

    public Optional<ArticleTopicPage> findBySlug(String slug) {
        return TopicPageQueries.findBySlug(jdbc, TopicTable.ARTICLE, FACTORY, slug);
    }

    public int update(ArticleTopicPage page) {
        return TopicPageQueries.update(jdbc, TopicTable.ARTICLE,
                page.eyebrow(), page.title(), page.subtitle(), page.keyFacts(),
                page.deepDiveTitle(), page.deepDiveBody(), page.checklistTitle(), page.checklistItems(),
                page.linkedDestinations(), page.linkedSpecialties(), page.linkedArticles(),
                page.status(), page.slug());
    }
}
