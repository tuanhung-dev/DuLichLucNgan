package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.HomeTopicForm;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.dto.TopicContentSupport;
import vn.edu.lucngan.repository.HomeTopicRepository;

@Service
public class HomeTopicCatalog {
    private final HomeTopicRepository repository;

    public HomeTopicCatalog(HomeTopicRepository repository) {
        this.repository = repository;
    }

    public boolean databaseReady() {
        return repository.available();
    }

    public List<HomeTopicPage> publishedPages() {
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublished();
        }
        return HomeTopicDemo.PAGES;
    }

    public Optional<HomeTopicPage> findPublished(String slug) {
        if (!TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublishedBySlug(slug);
        }
        return HomeTopicDemo.PAGES.stream()
                .filter(page -> page.slug().equals(slug))
                .findFirst();
    }

    public List<HomeTopicPage> allForAdmin() {
        return repository.available() ? repository.findAll() : List.of();
    }

    public Optional<HomeTopicPage> findForAdmin(String slug) {
        if (!repository.available() || !TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        return repository.findBySlug(slug);
    }

    public void update(String slug, HomeTopicForm form) {
        var existing = findForAdmin(slug)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trang thông tin trang chủ."));
        var updated = new HomeTopicPage(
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
            throw new IllegalArgumentException("Không lưu được trang thông tin trang chủ. Hãy tải lại trang.");
        }
    }
}
