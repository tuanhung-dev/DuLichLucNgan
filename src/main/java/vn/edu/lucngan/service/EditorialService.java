package vn.edu.lucngan.service;

import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Content;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.dto.EditorialForm;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.EditorialRepository;
import vn.edu.lucngan.service.LocalImageStorage.Folder;
import vn.edu.lucngan.service.LocalImageStorage.ImageFile;

@Service
public class EditorialService {
    private static final Logger LOG = LoggerFactory.getLogger(EditorialService.class);
    private static final int PUBLIC_PAGE_SIZE = 6;
    private static final int ADMIN_PAGE_SIZE = 12;

    private final EditorialRepository repository;
    private final LocalImageStorage storage;

    public EditorialService(EditorialRepository repository, LocalImageStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public boolean available(Module module) {
        return repository.available(module);
    }

    public boolean richLinksAvailable(Module module) {
        return repository.richLinksAvailable(module);
    }

    public List<EditorialEntry> articlesForDestination(String destinationSlug) {
        if (destinationSlug == null || destinationSlug.isBlank()) {
            return List.of();
        }
        return published(Module.ARTICLE).stream()
                .filter(entry -> EditorialReading.destinationSlugs(entry).contains(destinationSlug))
                .limit(3)
                .toList();
    }

    public List<EditorialEntry> articlesForSpecialty(String specialtySlug) {
        if (specialtySlug == null || specialtySlug.isBlank()) {
            return List.of();
        }
        return published(Module.ARTICLE).stream()
                .filter(entry -> EditorialReading.specialtySlugs(entry).contains(specialtySlug))
                .limit(3)
                .toList();
    }

    public List<EditorialEntry> articlesForSpecialties() {
        return featuredLinkedArticles(EditorialReading::specialtySlugs);
    }

    public List<EditorialEntry> articlesForDestinations() {
        return featuredLinkedArticles(EditorialReading::destinationSlugs);
    }

    private List<EditorialEntry> featuredLinkedArticles(java.util.function.Function<EditorialEntry, List<String>> linkExtractor) {
        return published(Module.ARTICLE).stream()
                .filter(entry -> !linkExtractor.apply(entry).isEmpty())
                .limit(3)
                .toList();
    }

    public CatalogPage<EditorialEntry> browse(Module module, String query, Topic topic, int page) {
        String search = SpecialtyCatalog.normalize(query);
        var matches = published(module).stream()
                .filter(entry -> topic == null || entry.content().topic() == topic)
                .filter(entry -> matches(entry, entry.content(), search))
                .toList();
        return CatalogPage.from(matches, page, PUBLIC_PAGE_SIZE);
    }

    public List<TopicPreview> topics(Module module) {
        var entries = published(module);
        return module.topics().stream()
                .map(topic -> preview(module, topic, entries))
                .filter(group -> !group.entries().isEmpty())
                .toList();
    }

    private static TopicPreview preview(Module module, Topic topic, List<EditorialEntry> entries) {
        var inTopic = entries.stream().filter(entry -> entry.content().topic() == topic).toList();
        var ordered = inTopic.stream();
        if (module == Module.ARTICLE) {
            ordered = ordered.sorted(Comparator
                    .comparing((EditorialEntry entry) -> !entry.content().featured())
                    .thenComparingInt(entry -> entry.content().featured() ? entry.content().position() : 0));
        }
        return new TopicPreview(topic, ordered.limit(3).toList(), inTopic.size());
    }

    public record TopicPreview(Topic topic, List<EditorialEntry> entries, int total) {}

    public Optional<EditorialEntry> article(String slug) {
        if (repository.databaseConfigured()) {
            return available(Module.ARTICLE) ? repository.publishedDetail(Module.ARTICLE, slug) : Optional.empty();
        }
        return EditorialDemo.entries(Module.ARTICLE).stream().filter(entry -> entry.slug().equals(slug)).findFirst();
    }

    public List<EditorialEntry> related(EditorialEntry article) {
        return published(Module.ARTICLE).stream()
                .filter(entry -> entry.id() != article.id() && entry.content().topic() == article.content().topic())
                .limit(3).toList();
    }

    public List<EditorialEntry> featured(Module module) {
        var publicEntries = published(module);
        var selected = publicEntries.stream().filter(entry -> entry.content().featured())
                .sorted(Comparator.comparingInt(entry -> entry.content().position())).limit(3).toList();
        return module == Module.ARTICLE && selected.isEmpty() ? publicEntries.stream().limit(3).toList() : selected;
    }

    public CatalogPage<EditorialEntry> manage(Module module, String query, PublicationStatus status, int page) {
        String search = SpecialtyCatalog.normalize(query);
        var matches = repository.entries(module).stream()
                .filter(entry -> status == null || status == entry.status())
                .filter(entry -> matches(entry, entry.editable(), search))
                .toList();
        return CatalogPage.from(matches, page, ADMIN_PAGE_SIZE);
    }

    public Optional<EditorialEntry> edit(Module module, long id) {
        return repository.find(module, id);
    }

    public Optional<ImageFile> publicImage(Module module, long id) {
        if (!available(module)) {
            return Optional.empty();
        }
        return repository.publishedImage(module, id).flatMap(key -> storage.read(folder(module), key));
    }

    public Optional<ImageFile> adminImage(Module module, long id) {
        if (!available(module)) {
            return Optional.empty();
        }
        return edit(module, id).flatMap(entry -> storage.read(folder(module), entry.editable().imageKey()));
    }

    public long create(Module module, EditorialForm form, MultipartFile image) throws IOException {
        String slug = module == Module.ARTICLE ? articleSlug(form) : UUID.randomUUID().toString();
        var content = buildContent(module, form, null, image);
        try {
            return repository.insert(module, slug, content);
        } catch (RuntimeException failure) {
            deleteImage(module, content.imageKey());
            throw failure;
        }
    }

    public void saveDraft(EditorialEntry before, int revision, EditorialForm form, MultipartFile image) throws IOException {
        checkRevision(before, revision);
        var module = before.module();
        var content = buildContent(module, form, before.editable(), image);
        try {
            if (!repository.saveDraft(module, before.id(), revision, content)) {
                throw new StaleEntry();
            }
        } catch (RuntimeException failure) {
            if (hasUpload(image)) {
                deleteImage(module, content.imageKey());
            }
            throw failure;
        }
        var previousKey = before.editable().imageKey();
        if (hasUpload(image) && !Objects.equals(previousKey, before.content().imageKey())) {
            deleteImage(module, previousKey);
        }
    }

    public void publish(EditorialEntry before, int revision) {
        checkRevision(before, revision);
        if (!repository.publish(before.module(), before.id(), revision, before.editable())) {
            throw new StaleEntry();
        }
        var previousKey = before.content().imageKey();
        if (!Objects.equals(previousKey, before.editable().imageKey())) {
            deleteImage(before.module(), previousKey);
        }
    }

    public void archive(EditorialEntry before, int revision) {
        checkRevision(before, revision);
        if (!repository.archive(before.module(), before.id(), revision)) {
            throw new StaleEntry();
        }
    }

    private List<EditorialEntry> published(Module module) {
        if (!repository.databaseConfigured()) {
            return EditorialDemo.entries(module);
        }
        return available(module) ? repository.published(module) : List.of();
    }

    private static boolean matches(EditorialEntry entry, Content copy, String query) {
        return query.isEmpty() || SpecialtyCatalog.normalize(copy.title() + " " + copy.summary()
                + " " + copy.topic().label() + " " + entry.slug().replace('-', ' ')).contains(query);
    }

    private static String articleSlug(EditorialForm form) {
        if (!form.getSlug().isBlank()) {
            String slug = form.getSlug().strip();
            if (!slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new InvalidField("slug", "Dùng chữ thường không dấu, số và dấu gạch ngang cho đường dẫn.");
            }
            return slug;
        }
        String slug = SpecialtyCatalog.normalize(form.getTitle()).replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (slug.isEmpty() || slug.length() > 140) {
            throw new InvalidField("slug", "Nhập đường dẫn bằng chữ thường không dấu, tối đa 140 ký tự.");
        }
        return slug;
    }

    private Content buildContent(Module module, EditorialForm form, Content previous, MultipartFile image) throws IOException {
        Topic topic = module.topic(form.getTopic());
        if (topic == null) {
            throw new InvalidField("topic", "Chọn chủ đề trong danh sách.");
        }
        if (module == Module.ARTICLE && form.getBody().isBlank()) {
            throw new InvalidField("body", "Nhập nội dung bài viết.");
        }
        if (module == Module.GALLERY && form.getImageCredit().isBlank()) {
            throw new InvalidField("imageCredit", "Nhập tác giả hoặc nguồn ảnh.");
        }
        String imageKey;
        String staticImage;
        if (hasUpload(image)) {
            imageKey = storage.store(folder(module), image).key();
            staticImage = null;
        } else if (previous != null) {
            imageKey = previous.imageKey();
            staticImage = previous.staticImage();
        } else {
            throw new IllegalArgumentException("Chọn ảnh JPEG hoặc PNG.");
        }
        String linkedDestinations = null;
        String linkedSpecialties = null;
        String sourceTitle = null;
        String sourceUrl = null;
        if (module == Module.ARTICLE) {
            linkedDestinations = normalizeSlugs("linkedDestinations", form.getLinkedDestinations(),
                    "Slug địa điểm chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).");
            linkedSpecialties = normalizeSlugs("linkedSpecialties", form.getLinkedSpecialties(),
                    "Slug đặc sản chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).");
            sourceTitle = clean(form.getSourceTitle());
            sourceUrl = clean(form.getSourceUrl());
            if (sourceUrl != null && Specialty.httpsUrl(sourceUrl) == null) {
                throw new InvalidField("sourceUrl", "Nguồn tham khảo cần là URL HTTPS hợp lệ.");
            }
            if (sourceTitle != null && sourceUrl == null) {
                throw new InvalidField("sourceUrl", "Nhập URL HTTPS khi có tên nguồn tham khảo.");
            }
        }
        return new Content(form.getTitle().strip(), topic, form.getSummary().strip(),
                module == Module.ARTICLE ? form.getBody().strip() : "", imageKey, staticImage,
                form.getImageAlt().strip(), form.getImageCredit().strip(), form.isFeatured(), form.getPosition(),
                linkedDestinations, linkedSpecialties, sourceTitle, sourceUrl);
    }

    private static String normalizeSlugs(String field, String raw, String errorMessage) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : cleaned.split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.length() > 100 || !token.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new InvalidField(field, errorMessage);
            }
            slugs.add(token);
        }
        if (slugs.isEmpty()) {
            return null;
        }
        String joined = slugs.stream().collect(Collectors.joining(","));
        if (joined.length() > 300) {
            throw new InvalidField(field, "Danh sách đường dẫn liên kết tối đa 300 ký tự.");
        }
        return joined;
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static boolean hasUpload(MultipartFile image) {
        return image != null && !image.isEmpty();
    }

    private static Folder folder(Module module) {
        return module == Module.ARTICLE ? Folder.ARTICLES : Folder.GALLERY;
    }

    private void deleteImage(Module module, String key) {
        if (key != null) {
            try {
                storage.delete(folder(module), key);
            } catch (IOException failure) {
                LOG.warn("Could not clean up an obsolete editorial image", failure);
            }
        }
    }

    private static void checkRevision(EditorialEntry before, int revision) {
        if (before.revision() != revision) {
            throw new StaleEntry();
        }
    }

    public static class StaleEntry extends RuntimeException {
        public StaleEntry() {
            super("Nội dung đã thay đổi. Mở lại bản mới nhất rồi thao tác tiếp.");
        }
    }

    public static class InvalidField extends RuntimeException {
        private final String field;

        InvalidField(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() { return field; }
    }
}
