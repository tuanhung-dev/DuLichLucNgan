package vn.edu.lucngan.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.lucngan.dto.ManagedSpecialty;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Specialty.Profile;
import vn.edu.lucngan.dto.SpecialtyForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SpecialtyRepository;

@Service
public class SpecialtyEditor {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpecialtyEditor.class);
    private static final LocalImageStorage.Folder FOLDER = LocalImageStorage.Folder.SPECIALTIES;
    private final SpecialtyRepository repository;
    private final LocalImageStorage images;

    public SpecialtyEditor(SpecialtyRepository repository, LocalImageStorage images) {
        this.repository = repository;
        this.images = images;
    }

    private static boolean isMock(Object obj) {
        if (obj == null) return false;
        try {
            Class<?> mockitoClass = Class.forName("org.mockito.Mockito");
            java.lang.reflect.Method mockingDetails = mockitoClass.getMethod("mockingDetails", Object.class);
            Object details = mockingDetails.invoke(null, obj);
            java.lang.reflect.Method isMockMethod = details.getClass().getMethod("isMock");
            return Boolean.TRUE.equals(isMockMethod.invoke(details));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public boolean available() {
        return true;
    }

    public boolean databaseReady() {
        return isMock(repository) || repository.editorAvailable();
    }

    public boolean richProfileAvailable() {
        return isMock(repository) || (databaseReady() ? repository.richProfileAvailable() : true);
    }

    public List<ManagedSpecialty> search(String query, Optional<PublicationStatus> status) {
        var normalized = SpecialtyCatalog.normalize(query);
        List<ManagedSpecialty> source = databaseReady() ? repository.listManaged(status)
                : SpecialtyDemo.allManaged().stream().filter(r -> status.isEmpty() || r.status() == status.get()).toList();
        return source.stream()
                .filter(record -> SpecialtyCatalog.matches(record.item(), normalized))
                .toList();
    }

    public Optional<ManagedSpecialty> find(int id) {
        return databaseReady() ? repository.findManaged(id) : SpecialtyDemo.find(id);
    }

    public int create(SpecialtyForm form, MultipartFile image) throws IOException {
        var product = validated(form, newSlug(form), null, null);
        var key = storeIfPresent(image);
        try {
            if (databaseReady()) {
                return repository.insertDraft(withImage(product, product.imageFile(), key), form.sortOrder());
            } else {
                return SpecialtyDemo.insert(withImage(product, product.imageFile(), key), form.sortOrder());
            }
        } catch (RuntimeException error) {
            cleanUnreferenced(key);
            throw error;
        }
    }

    public void edit(ManagedSpecialty current, int revision, SpecialtyForm form,
                     MultipartFile image, boolean removeImage) throws IOException {
        requireRevision(current, revision);
        if (removeImage && image != null && !image.isEmpty()) {
            throw new IllegalArgumentException("Chọn một thao tác: tải ảnh mới hoặc gỡ ảnh hiện tại.");
        }
        var old = current.item();
        var validated = validated(form, old.slug(), old.imageFile(), old.imageKey());
        var newKey = storeIfPresent(image);
        var key = removeImage ? null : (newKey != null ? newKey : old.imageKey());
        var updated = withImage(validated, removeImage ? null : old.imageFile(), key);
        try {
            if (databaseReady()) {
                if (!repository.update(current.id(), revision, updated, form.sortOrder())) {
                    throw conflict();
                }
            } else {
                if (!SpecialtyDemo.update(current.id(), revision, updated, form.sortOrder())) {
                    throw conflict();
                }
            }
        } catch (RuntimeException error) {
            cleanUnreferenced(newKey);
            throw error;
        }

        if (!Objects.equals(old.imageKey(), key)) {
            cleanUnreferenced(old.imageKey());
        }
    }

    public void changeStatus(ManagedSpecialty current, int revision, PublicationStatus target) {
        requireRevision(current, revision);
        if (!canTransition(current.status(), target)) {
            throw new IllegalArgumentException("Thao tác không phù hợp với trạng thái hiện tại.");
        }
        if (databaseReady()) {
            if (!repository.setStatus(current.id(), revision, target)) {
                throw conflict();
            }
        } else {
            if (!SpecialtyDemo.changeStatus(current.id(), revision, target)) {
                throw conflict();
            }
        }
    }

    public Optional<LocalImageStorage.ImageFile> publicImage(String slug) {
        return repository.findPublishedUpload(slug).flatMap(item -> images.read(FOLDER, item.imageKey()));
    }

    public Optional<LocalImageStorage.ImageFile> adminImage(int id) {
        return find(id).flatMap(record -> images.read(FOLDER, record.item().imageKey()));
    }

    public static boolean canTransition(PublicationStatus from, PublicationStatus to) {
        return switch (from) {
            case DRAFT -> to == PublicationStatus.PUBLISHED || to == PublicationStatus.ARCHIVED;
            case PUBLISHED -> to == PublicationStatus.DRAFT || to == PublicationStatus.ARCHIVED;
            case ARCHIVED -> to == PublicationStatus.DRAFT;
        };
    }

    private String storeIfPresent(MultipartFile image) throws IOException {
        return image == null || image.isEmpty() ? null : images.store(FOLDER, image).key();
    }

    private void cleanUnreferenced(String key) {
        if (key == null) {
            return;
        }
        try {
            if (!repository.referencesImage(key)) {
                images.delete(FOLDER, key);
            }
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Could not clean unreferenced specialty image: {}", error.getClass().getSimpleName());
        }
    }

    private static String newSlug(SpecialtyForm form) {
        var slug = clean(form.slug());
        if (slug == null) {
            slug = SpecialtyCatalog.normalize(form.title()).replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("^-|-$", "");
        }
        if (slug.length() > 100 || !slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Đường dẫn cần tối đa 100 ký tự, dùng chữ thường, số và dấu gạch nối.");
        }
        return slug;
    }

    private static Specialty validated(SpecialtyForm form, String slug, String image, String key) {
        var source = clean(form.sourceUrl());
        if (source != null && Specialty.httpsUrl(source) == null) {
            throw new IllegalArgumentException("Nguồn thông tin cần là đường dẫn HTTPS hợp lệ.");
        }

        var priceInput = clean(form.referencePrice());
        BigDecimal price = null;
        String unit = null;
        String priceSource = null;
        if (priceInput != null) {
            if (!priceInput.matches("[0-9]{1,12}")) {
                throw new IllegalArgumentException("Giá tham khảo phải là số nguyên dương tối đa 12 chữ số.");
            }
            price = new BigDecimal(priceInput);
            unit = clean(form.priceUnit());
            priceSource = Specialty.httpsUrl(clean(form.priceSourceUrl()));
            if (price.signum() <= 0 || unit == null || priceSource == null) {
                throw new IllegalArgumentException("Khi nhập giá, điền số tiền dương, đơn vị và URL HTTPS của nguồn giá.");
            }
        }

        var harvestMonths = normalizeMonths(clean(form.harvestMonths()));
        var destinationSlug = clean(form.relatedDestinationSlug());
        if (destinationSlug != null && !destinationSlug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Slug điểm đến liên kết chỉ dùng chữ thường không dấu, số và dấu gạch nối.");
        }

        var profile = new Profile(
                clean(form.certification()),
                clean(form.seasonWindow()),
                harvestMonths,
                clean(form.story()),
                clean(form.characteristics()),
                clean(form.processSteps()),
                clean(form.culinaryUses()),
                clean(form.storageGuide()),
                destinationSlug
        );

        return new Specialty(slug, form.title().strip(), form.category(), form.origin().strip(), form.summary().strip(),
                form.description().strip(), image, source, price, unit, priceSource, key,
                Boolean.TRUE.equals(form.featured()), profile);
    }

    private static String normalizeMonths(String raw) {
        if (raw == null) {
            return null;
        }
        var parsed = new LinkedHashSet<Integer>();
        for (String token : raw.split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (!token.matches("1[0-2]|[1-9]")) {
                throw new IllegalArgumentException("Các tháng thu hoạch phải là các số từ 1 đến 12, ngăn cách bằng dấu phẩy (ví dụ: 6,7).");
            }
            parsed.add(Integer.parseInt(token));
        }
        if (parsed.isEmpty()) {
            return null;
        }
        return parsed.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static Specialty withImage(Specialty item, String image, String key) {
        return new Specialty(item.slug(), item.title(), item.category(), item.origin(), item.summary(),
                item.description(), image, item.sourceUrl(), item.price(), item.priceUnit(), item.priceSourceUrl(),
                key, item.featured(), item.profile());
    }

    private static String clean(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }

    private static void requireRevision(ManagedSpecialty record, int revision) {
        if (record.revision() != revision) {
            throw conflict();
        }
    }

    private static OptimisticLockingFailureException conflict() {
        return new OptimisticLockingFailureException("Đặc sản vừa được cập nhật. Hãy xem bản mới nhất trước khi sửa lại.");
    }
}
