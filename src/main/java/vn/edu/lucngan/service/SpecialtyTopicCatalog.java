package vn.edu.lucngan.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.dto.TopicContentSupport;
import vn.edu.lucngan.repository.SpecialtyTopicRepository;

@Service
public class SpecialtyTopicCatalog {
    private final SpecialtyTopicRepository repository;

    public SpecialtyTopicCatalog(SpecialtyTopicRepository repository) {
        this.repository = repository;
    }

    public boolean databaseReady() {
        return repository.available();
    }

    public List<SpecialtyTopicPage> publishedPages() {
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublished();
        }
        return SpecialtyTopicDemo.PAGES;
    }

    public List<SpecialtyTopicPage> readingFor(String specialtySlug) {
        List<SpecialtyTopicPage> pages = SpecialtyTopicDemo.PAGES;
        if (repository.databaseConfigured()) {
            if (!repository.available()) {
                return List.of();
            }
            pages = repository.findPublished();
        }
        return pages.stream()
                .filter(page -> page.specialtySlugs().contains(specialtySlug))
                .sorted(Comparator.comparingInt(page -> page.specialtySlugs().size()))
                .limit(3)
                .toList();
    }

    public Optional<SpecialtyTopicPage> findPublished(String slug) {
        if (!TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        if (repository.databaseConfigured() && repository.available()) {
            return repository.findPublishedBySlug(slug);
        }
        return SpecialtyTopicDemo.PAGES.stream()
                .filter(page -> page.slug().equals(slug))
                .findFirst();
    }

    public List<SpecialtyTopicPage> allForAdmin() {
        return repository.available() ? repository.findAll() : List.of();
    }

    public Optional<SpecialtyTopicPage> findForAdmin(String slug) {
        if (!repository.available() || !TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        return repository.findBySlug(slug);
    }

    public void update(String slug, SpecialtyTopicForm form) {
        var existing = findForAdmin(slug)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trang thông tin đặc sản."));
        var updated = new SpecialtyTopicPage(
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
            throw new IllegalArgumentException("Không lưu được trang thông tin đặc sản. Hãy tải lại trang.");
        }
    }
}
