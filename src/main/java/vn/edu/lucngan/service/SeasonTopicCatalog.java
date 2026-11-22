package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SeasonTopicForm;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.dto.TopicContentSupport;
import vn.edu.lucngan.repository.SeasonTopicRepository;

@Service
public class SeasonTopicCatalog {
    private final SeasonTopicRepository repository;

    public SeasonTopicCatalog(SeasonTopicRepository repository) {
        this.repository = repository;
    }

    public boolean databaseReady() {
        return repository.available();
    }

    public List<SeasonTopicPage> publishedPages() {
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublished();
        }
        return SeasonTopicDemo.PAGES;
    }

    public Optional<SeasonTopicPage> findPublished(String slug) {
        if (!TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublishedBySlug(slug);
        }
        return SeasonTopicDemo.PAGES.stream()
                .filter(page -> page.slug().equals(slug))
                .findFirst();
    }

    public List<SeasonTopicPage> allForAdmin() {
        return repository.available() ? repository.findAll() : List.of();
    }

    public Optional<SeasonTopicPage> findForAdmin(String slug) {
        if (!repository.available() || !TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        return repository.findBySlug(slug);
    }

    public void update(String slug, SeasonTopicForm form) {
        var existing = findForAdmin(slug)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trang thông tin mùa vải."));
        var updated = new SeasonTopicPage(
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
            throw new IllegalArgumentException("Không lưu được trang thông tin mùa vải. Hãy tải lại trang.");
        }
    }
}
