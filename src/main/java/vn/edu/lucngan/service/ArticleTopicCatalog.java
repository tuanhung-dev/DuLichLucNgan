package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.ArticleTopicForm;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.dto.TopicContentSupport;
import vn.edu.lucngan.repository.ArticleTopicRepository;

@Service
public class ArticleTopicCatalog {
    private final ArticleTopicRepository repository;

    public ArticleTopicCatalog(ArticleTopicRepository repository) {
        this.repository = repository;
    }

    public boolean databaseReady() {
        return repository.available();
    }

    public List<ArticleTopicPage> publishedPages() {
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublished();
        }
        return ArticleTopicDemo.PAGES;
    }

    public Optional<ArticleTopicPage> findPublished(String slug) {
        if (!TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublishedBySlug(slug);
        }
        return ArticleTopicDemo.PAGES.stream()
                .filter(page -> page.slug().equals(slug))
                .findFirst();
    }

    public List<ArticleTopicPage> allForAdmin() {
        return repository.available() ? repository.findAll() : List.of();
    }

    public Optional<ArticleTopicPage> findForAdmin(String slug) {
        if (!repository.available() || !TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        return repository.findBySlug(slug);
    }

    public void update(String slug, ArticleTopicForm form) {
        var existing = findForAdmin(slug)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trang thông tin cẩm nang."));
        var updated = new ArticleTopicPage(
                existing.topicKey(),
                existing.slug(),
                form.eyebrow().strip(),
                form.title().strip(),
                form.subtitle().strip(),
                existing.coverImage(),
                existing.coverAlt(),
                TopicContentSupport.clean(form.keyFacts()),
                form.deepDiveTitle().strip(),
                form.deepDiveBody().strip(),
                form.checklistTitle().strip(),
                form.checklistItems().strip(),
                TopicContentSupport.normalizeSlugs(form.linkedDestinations(),
                        "Slug địa điểm chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).", 300),
                TopicContentSupport.normalizeSlugs(form.linkedSpecialties(),
                        "Slug đặc sản chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).", 300),
                TopicContentSupport.normalizeSlugs(form.linkedArticles(),
                        "Slug bài viết chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).", 400),
                existing.sortOrder(),
                form.status()
        );
        if (repository.update(updated) == 0) {
            throw new IllegalArgumentException("Không lưu được trang thông tin cẩm nang. Hãy tải lại trang.");
        }
    }
}
