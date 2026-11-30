package vn.edu.lucngan.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.dto.TopicContentSupport;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SpecialtyTopicRepository;

@Service
public class SpecialtyTopicCatalog {
    private static final ConcurrentHashMap<String, SpecialtyTopicPage> IN_MEMORY_PAGES = new ConcurrentHashMap<>();

    static {
        reset();
    }

    public static synchronized void reset() {
        IN_MEMORY_PAGES.clear();
        for (var page : SpecialtyTopicDemo.PAGES) {
            IN_MEMORY_PAGES.put(page.slug(), page);
        }
    }

    private final SpecialtyTopicRepository repository;

    public SpecialtyTopicCatalog(SpecialtyTopicRepository repository) {
        this.repository = repository;
    }

    public boolean databaseReady() {
        return repository.available();
    }

    public List<SpecialtyTopicPage> publishedPages() {
        if (databaseReady()) {
            return repository.findPublished();
        }
        return IN_MEMORY_PAGES.values().stream()
                .filter(page -> page.status() == PublicationStatus.PUBLISHED)
                .sorted(Comparator.comparingInt(SpecialtyTopicPage::sortOrder))
                .toList();
    }

    public List<SpecialtyTopicPage> readingFor(String specialtySlug) {
        if (repository.databaseConfigured() && !repository.available()) {
            return List.of();
        }
        List<SpecialtyTopicPage> pages = databaseReady() ? repository.findPublished()
                : IN_MEMORY_PAGES.values().stream().filter(page -> page.status() == PublicationStatus.PUBLISHED).toList();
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
        if (databaseReady()) {
            return repository.findPublishedBySlug(slug);
        }
        return IN_MEMORY_PAGES.values().stream()
                .filter(page -> page.slug().equals(slug) && page.status() == PublicationStatus.PUBLISHED)
                .findFirst();
    }

    public List<SpecialtyTopicPage> allForAdmin() {
        if (databaseReady()) {
            return repository.findAll();
        }
        return IN_MEMORY_PAGES.values().stream()
                .sorted(Comparator.comparingInt(SpecialtyTopicPage::sortOrder))
                .toList();
    }

    public Optional<SpecialtyTopicPage> findForAdmin(String slug) {
        if (!TopicContentSupport.isValidSlug(slug)) {
            return Optional.empty();
        }
        if (databaseReady()) {
            return repository.findBySlug(slug);
        }
        return Optional.ofNullable(IN_MEMORY_PAGES.get(slug));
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
        if (databaseReady()) {
            if (repository.update(updated) == 0) {
                throw new IllegalArgumentException("Không lưu được trang thông tin đặc sản. Hãy tải lại trang.");
            }
        } else {
            IN_MEMORY_PAGES.put(slug, updated);
        }
    }
}
