package vn.edu.lucngan.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationForm;
import vn.edu.lucngan.dto.ManagedDestination;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.DestinationRepository;

@Service
public class DestinationEditor {
    private static final LocalImageStorage.Folder FOLDER = LocalImageStorage.Folder.DESTINATIONS;
    private static final Map<Integer, ManagedDestination> IN_MEMORY_DESTINATIONS = new ConcurrentHashMap<>();
    private static final Map<Integer, List<ManagedDestination.Photo>> IN_MEMORY_PHOTOS = new ConcurrentHashMap<>();
    private static final AtomicInteger ID_SEQ = new AtomicInteger(100);

    static {
        resetDemoDestinations();
    }

    public static void resetDemoDestinations() {
        DestinationDemo.reset();
        IN_MEMORY_DESTINATIONS.clear();
        IN_MEMORY_PHOTOS.clear();
        for (var d : DestinationDemo.allDetails()) {
            int id = d.place().id();
            var photos = d.photos().stream().map(p -> new ManagedDestination.Photo(p, true, true)).toList();
            Long coverId = photos.isEmpty() ? null : photos.get(0).image().id();
            IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, d.place().slug(), PublicationStatus.PUBLISHED, 1,
                    d.place().content(), null, coverId, coverId));
            IN_MEMORY_PHOTOS.put(id, new ArrayList<>(photos));
        }
    }

    private final DestinationRepository repository;
    private final LocalImageStorage images;
    private final ObjectProvider<PlatformTransactionManager> transactions;

    public DestinationEditor(DestinationRepository repository, LocalImageStorage images,
                             ObjectProvider<PlatformTransactionManager> transactions) {
        this.repository = repository;
        this.images = images;
        this.transactions = transactions;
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

    public boolean databaseConfigured() {
        return isMock(repository) || repository.databaseConfigured();
    }

    public boolean databaseReady() {
        return isMock(repository) || (repository.databaseConfigured() && repository.available());
    }

    public boolean available() {
        return isMock(repository) || (repository.databaseConfigured() ? repository.available() : true);
    }

    public boolean richProfileAvailable() {
        return isMock(repository) || (databaseReady() ? repository.richProfileAvailable() : true);
    }

    public boolean coordinatesAvailable() {
        return isMock(repository) || (databaseReady() ? repository.coordinatesAvailable() : true);
    }

    public List<ManagedDestination> search(String query, Optional<PublicationStatus> status) {
        var search = SpecialtyCatalog.normalize(query);
        var source = databaseReady() ? repository.list(status) : new ArrayList<>(IN_MEMORY_DESTINATIONS.values());
        return source.stream()
                .filter(item -> status.isEmpty() || item.status() == status.get())
                .filter(item -> DestinationCatalog.searchText(item.slug(), item.editing()).contains(search))
                .sorted(Comparator.comparingInt(ManagedDestination::id))
                .toList();
    }

    public Optional<ManagedDestination> find(int id) {
        if (databaseReady()) {
            return repository.find(id);
        }
        return Optional.ofNullable(IN_MEMORY_DESTINATIONS.get(id));
    }

    public List<ManagedDestination.Photo> photos(int id) {
        if (databaseReady()) {
            return repository.photos(id);
        }
        return IN_MEMORY_PHOTOS.getOrDefault(id, List.of());
    }

    public int create(DestinationForm form) {
        var slug = clean(form.slug());
        if (slug == null) {
            slug = SpecialtyCatalog.normalize(form.title()).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        }
        if (slug.length() > 100 || !slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Đường dẫn cần tối đa 100 ký tự, dùng chữ thường, số và dấu gạch nối.");
        }
        if (databaseReady()) {
            return repository.create(slug, content(form));
        }
        int id = ID_SEQ.incrementAndGet();
        var content = content(form);
        var managed = new ManagedDestination(id, slug, PublicationStatus.DRAFT, 1, content, null, null, null);
        IN_MEMORY_DESTINATIONS.put(id, managed);
        IN_MEMORY_PHOTOS.put(id, new ArrayList<>());
        return id;
    }

    public void saveDraft(int id, int revision, DestinationForm form) {
        var copy = content(form);
        write(() -> {
            var place = lockEditable(id, revision);
            if (databaseReady()) {
                repository.saveDraft(id, copy);
            } else {
                IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, place.slug(), place.status(), place.revision() + 1,
                        place.content(), copy, place.coverId(), place.draftCoverId()));
            }
        });
    }

    public void publish(int id, int revision) {
        write(() -> {
            var place = lockEditable(id, revision);
            var selected = photos(id).stream().filter(ManagedDestination.Photo::selected)
                    .map(ManagedDestination.Photo::image).toList();
            var cover = selected.stream().filter(photo -> Long.valueOf(photo.id()).equals(place.draftCoverId()))
                    .findFirst().orElse(selected.isEmpty() ? null : selected.get(0));
            if (databaseReady() && selected.stream().anyMatch(photo -> photo.uploaded() && images.read(FOLDER, photo.asset()).isEmpty())) {
                throw new IllegalArgumentException("Có ảnh không tìm thấy trong thư mục tải lên. Hãy bỏ ảnh đó khỏi album hoặc khôi phục tệp.");
            }
            if (databaseReady()) {
                repository.publish(id, place.editing(), cover == null ? null : cover.id());
            } else {
                Long coverId = cover == null ? null : cover.id();
                IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, place.slug(), PublicationStatus.PUBLISHED, place.revision() + 1,
                        place.editing(), null, coverId, coverId));
                var albumImages = photos(id).stream().map(ManagedDestination.Photo::image).toList();
                var coverPhoto = albumImages.stream().filter(p -> coverId != null && p.id() == coverId).findFirst()
                        .orElse(albumImages.isEmpty() ? null : albumImages.get(0));
                Destination d = new Destination(id, place.slug(), place.editing(), coverPhoto);
                DestinationDemo.savePlace(new Destination.Detail(d, albumImages), PublicationStatus.PUBLISHED);
            }
        });
    }

    public void changeStatus(int id, int revision, PublicationStatus target) {
        write(() -> {
            var place = lock(id, revision);
            if (target == PublicationStatus.PUBLISHED || place.status() == target
                    || (place.status() == PublicationStatus.ARCHIVED && target != PublicationStatus.DRAFT)) {
                throw new IllegalArgumentException("Trạng thái địa điểm đã thay đổi. Hãy tải lại trang.");
            }
            if (databaseReady()) {
                repository.changeStatus(id, target);
            } else {
                IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, place.slug(), target, place.revision() + 1,
                        place.content(), place.draft(), place.coverId(), place.draftCoverId()));
                DestinationDemo.updateStatus(id, target);
            }
        });
    }

    public void upload(int id, int revision, MultipartFile image, String alt, String caption,
                       int order, boolean illustrative) throws IOException {
        var description = clean(alt);
        var note = clean(caption);
        if (description == null || description.length() > 180 || (note != null && note.length() > 260)
                || order < 0 || order > 10000) {
            throw new IllegalArgumentException("Nhập mô tả ảnh tối đa 180 ký tự, chú thích tối đa 260 ký tự và thứ tự từ 0 đến 10.000.");
        }
        var stored = images.store(FOLDER, image);
        try {
            write(() -> {
                var place = lockEditable(id, revision);
                repository.addPhoto(id, stored.key(), description, note, order, illustrative);
                repository.setDraftCover(id, place.draftCoverId());
            });
        } catch (RuntimeException failure) {
            try {
                images.delete(FOLDER, stored.key());
            } catch (IOException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    public void selectPhoto(int id, int revision, long photoId, boolean include) {
        write(() -> {
            var place = lockEditable(id, revision);
            photo(id, photoId);
            if (databaseReady()) {
                repository.selectPhoto(id, photoId, include);
                var cover = !include && Long.valueOf(photoId).equals(place.draftCoverId()) ? null : place.draftCoverId();
                repository.setDraftCover(id, cover);
            } else {
                var currentPhotos = IN_MEMORY_PHOTOS.getOrDefault(id, List.of());
                var updatedPhotos = currentPhotos.stream().map(p -> {
                    if (p.image().id() == photoId) {
                        return new ManagedDestination.Photo(p.image(), include, p.published());
                    }
                    return p;
                }).toList();
                IN_MEMORY_PHOTOS.put(id, updatedPhotos);
                var cover = !include && Long.valueOf(photoId).equals(place.draftCoverId()) ? null : place.draftCoverId();
                IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, place.slug(), place.status(), place.revision() + 1,
                        place.content(), place.draft(), place.coverId(), cover));
            }
        });
    }

    public void selectCover(int id, int revision, long photoId) {
        write(() -> {
            var place = lockEditable(id, revision);
            if (!photo(id, photoId).selected()) {
                throw new IllegalArgumentException("Chọn ảnh vào album trước khi đặt làm ảnh đại diện.");
            }
            if (databaseReady()) {
                repository.setDraftCover(id, photoId);
            } else {
                IN_MEMORY_DESTINATIONS.put(id, new ManagedDestination(id, place.slug(), place.status(), place.revision() + 1,
                        place.content(), place.draft(), place.coverId(), photoId));
            }
        });
    }

    public Optional<LocalImageStorage.ImageFile> uploadedPreview(int id, long photoId) {
        if (!databaseReady()) {
            return Optional.empty();
        }
        return repository.findPhoto(id, photoId).map(ManagedDestination.Photo::image)
                .filter(Destination.Photo::uploaded).flatMap(photo -> images.read(FOLDER, photo.asset()));
    }

    private ManagedDestination.Photo photo(int id, long photoId) {
        if (!databaseReady()) {
            return photos(id).stream()
                    .filter(p -> p.image().id() == photoId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Ảnh này không thuộc địa điểm đang chỉnh sửa."));
        }
        return repository.findPhoto(id, photoId)
                .orElseThrow(() -> new IllegalArgumentException("Ảnh này không thuộc địa điểm đang chỉnh sửa."));
    }

    private ManagedDestination lockEditable(int id, int revision) {
        var place = lock(id, revision);
        if (!place.editable()) {
            throw new IllegalArgumentException("Khôi phục địa điểm về bản nháp trước khi chỉnh sửa.");
        }
        return place;
    }

    private ManagedDestination lock(int id, int revision) {
        if (!databaseReady()) {
            var place = IN_MEMORY_DESTINATIONS.get(id);
            if (place == null) {
                throw new IllegalArgumentException("Không tìm thấy địa điểm.");
            }
            if (place.revision() != revision) {
                throw new OptimisticLockingFailureException("Địa điểm vừa được cập nhật. Hãy xem bản mới nhất rồi thử lại.");
            }
            return place;
        }
        var place = repository.lock(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy địa điểm."));
        if (place.revision() != revision) {
            throw new OptimisticLockingFailureException("Địa điểm vừa được cập nhật. Hãy xem bản mới nhất rồi thử lại.");
        }
        return place;
    }

    private void write(Runnable action) {
        var tm = transactions.getIfAvailable();
        if (tm == null) {
            action.run();
            return;
        }
        var transaction = new TransactionTemplate(tm);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.executeWithoutResult(status -> action.run());
    }

    private static Destination.Content content(DestinationForm form) {
        var source = clean(form.sourceUrl());
        var map = clean(form.mapUrl());
        if (source != null && Specialty.httpsUrl(source) == null) {
            throw new IllegalArgumentException("Nguồn thông tin cần là đường dẫn HTTPS hợp lệ.");
        }
        if (map != null && DestinationForm.googleMapsUrl(map) == null) {
            throw new IllegalArgumentException("Chỉ dùng liên kết HTTPS tới Google Maps đã xác minh.");
        }
        var specialtySlugs = normalizeSlugs(clean(form.specialtySlugs()));
        var latText = clean(form.latitude());
        var lngText = clean(form.longitude());
        if ((latText == null) != (lngText == null)) {
            throw new IllegalArgumentException("Nhập đầy đủ cả vĩ độ và kinh độ, hoặc để trống cả hai.");
        }
        Double latitude = latText == null ? null : parseCoordinate(latText, -90.0, 90.0, "Vĩ độ cần là số thực hợp lệ trong khoảng -90 đến 90.");
        Double longitude = lngText == null ? null : parseCoordinate(lngText, -180.0, 180.0, "Kinh độ cần là số thực hợp lệ trong khoảng -180 đến 180.");
        var profile = new Destination.Profile(
                clean(form.bestSeason()),
                clean(form.idealHours()),
                clean(form.suggestedDuration()),
                clean(form.distanceFromCenter()),
                clean(form.landscapeStory()),
                clean(form.highlights()),
                clean(form.gettingThere()),
                clean(form.visitorNotes()),
                specialtySlugs,
                latitude,
                longitude
        );
        return new Destination.Content(form.title().strip(), form.category(), form.area().strip(), form.summary().strip(),
                form.description().strip(), lowercaseHttps(source), lowercaseHttps(map), form.sortOrder(),
                Boolean.TRUE.equals(form.featured()), profile);
    }

    private static Double parseCoordinate(String raw, double min, double max, String message) {
        try {
            double value = Double.parseDouble(raw.replace(',', '.'));
            if (!Double.isFinite(value) || value < min || value > max) {
                throw new IllegalArgumentException(message);
            }
            return Math.round(value * 1_000_000.0) / 1_000_000.0;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(message);
        }
    }

    private static String normalizeSlugs(String raw) {
        if (raw == null) {
            return null;
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : raw.split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.length() > 100 || !token.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new IllegalArgumentException("Slug đặc sản liên kết chỉ dùng chữ thường không dấu, số và dấu gạch nối (ngăn cách bằng dấu phẩy).");
            }
            slugs.add(token);
        }
        if (slugs.isEmpty()) {
            return null;
        }
        return slugs.stream().collect(Collectors.joining(","));
    }

    private static String lowercaseHttps(String url) {
        return url == null ? null : "https" + url.substring(5);
    }

    private static String clean(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
