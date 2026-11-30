package vn.edu.lucngan.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.dto.TourForm;
import vn.edu.lucngan.dto.TourStopForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.TourRepository;

@Service
public class TourEditor {
    private static final LocalImageStorage.Folder FOLDER = LocalImageStorage.Folder.TOURS;
    private static final Comparator<Tour.Stop> ITINERARY_ORDER =
            Comparator.comparingInt(Tour.Stop::day).thenComparingInt(Tour.Stop::order);

    private static final Map<Integer, ManagedTour> IN_MEMORY_TOURS = new ConcurrentHashMap<>();
    private static final Map<Integer, List<Tour.Stop>> IN_MEMORY_STOPS = new ConcurrentHashMap<>();
    private static final Map<Integer, List<ManagedTour.Photo>> IN_MEMORY_PHOTOS = new ConcurrentHashMap<>();
    private static final AtomicInteger ID_SEQ = new AtomicInteger(100);

    static {
        resetDemoTours();
    }

    public static void resetDemoTours() {
        TourDemo.reset();
        IN_MEMORY_TOURS.clear();
        IN_MEMORY_STOPS.clear();
        IN_MEMORY_PHOTOS.clear();
        for (var d : TourDemo.allDetails()) {
            int id = d.tour().id();
            var stops = d.stops().stream().map(Tour.StopView::stop).toList();
            var photos = d.photos().stream().map(p -> new ManagedTour.Photo(p, true, true)).toList();
            Long coverId = photos.isEmpty() ? null : photos.get(0).image().id();
            IN_MEMORY_TOURS.put(id, new ManagedTour(id, d.tour().slug(), PublicationStatus.PUBLISHED, 1,
                    d.tour().content(), null, coverId, coverId));
            IN_MEMORY_STOPS.put(id, new ArrayList<>(stops));
            IN_MEMORY_PHOTOS.put(id, new ArrayList<>(photos));
        }
    }

    private final TourRepository repository;
    private final LocalImageStorage images;
    private final ObjectProvider<PlatformTransactionManager> transactions;

    public TourEditor(TourRepository repository, LocalImageStorage images,
                      ObjectProvider<PlatformTransactionManager> transactions) {
        this.repository = repository;
        this.images = images;
        this.transactions = transactions;
    }

    public boolean databaseConfigured() {
        return repository.databaseConfigured();
    }

    public boolean databaseReady() {
        return repository.databaseConfigured() && repository.available();
    }

    public boolean available() {
        return repository.databaseConfigured() ? repository.available() : true;
    }

    public Optional<ManagedTour> find(int id) {
        if (databaseReady()) {
            return repository.find(id);
        }
        return Optional.ofNullable(IN_MEMORY_TOURS.get(id));
    }

    public List<ManagedTour> search(String query, String status) {
        String normalized = SpecialtyCatalog.normalize(query);
        var source = databaseReady() ? repository.list() : new ArrayList<>(IN_MEMORY_TOURS.values());
        return source.stream()
                .filter(tour -> status.isEmpty() || tour.status().name().equals(status))
                .filter(tour -> SpecialtyCatalog.normalize(tour.editingContent().title() + " " + tour.slug().replace('-', ' '))
                        .contains(normalized))
                .sorted(Comparator.comparingInt(ManagedTour::id))
                .toList();
    }

    public List<Tour.Stop> editingStops(ManagedTour tour) {
        if (databaseReady()) {
            return tour.draft() == null ? repository.stops(tour.id()) : tour.draft().stops();
        }
        return tour.draft() == null ? IN_MEMORY_STOPS.getOrDefault(tour.id(), List.of()) : tour.draft().stops();
    }

    public List<TourRepository.DestinationChoice> destinations() {
        if (databaseReady()) {
            return repository.publishedDestinations();
        }
        return DestinationDemo.PLACES.stream()
                .map(d -> new TourRepository.DestinationChoice(d.place().id(), d.place().content().title()))
                .toList();
    }

    public List<ManagedTour.Photo> photos(int id) {
        if (databaseReady()) {
            return repository.photos(id);
        }
        return IN_MEMORY_PHOTOS.getOrDefault(id, List.of());
    }

    public int create(TourForm form) {
        var slug = clean(form.slug());
        if (slug == null) {
            slug = SpecialtyCatalog.normalize(form.title()).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        }
        if (slug.length() > 100 || !slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Đường dẫn cần dùng chữ thường, số và dấu gạch nối, tối đa 100 ký tự.");
        }
        if (databaseReady()) {
            return repository.create(slug, content(form));
        }
        int id = ID_SEQ.incrementAndGet();
        var content = content(form);
        var managed = new ManagedTour(id, slug, PublicationStatus.DRAFT, 1, content, null, null, null);
        IN_MEMORY_TOURS.put(id, managed);
        IN_MEMORY_STOPS.put(id, new ArrayList<>());
        IN_MEMORY_PHOTOS.put(id, new ArrayList<>());
        return id;
    }

    public void saveContent(int id, int revision, TourForm form) {
        var content = content(form);
        write(() -> {
            var tour = editable(id, revision);
            if (databaseReady()) {
                repository.saveDraft(id, new Tour.Draft(content, editingStops(tour)));
            } else {
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                        tour.content(), new Tour.Draft(content, editingStops(tour)), tour.coverId(), tour.draftCoverId()));
            }
        });
    }

    public void saveStop(int id, int revision, Integer index, TourStopForm form) {
        write(() -> {
            var tour = editable(id, revision);
            var stops = new ArrayList<>(editingStops(tour));
            var item = new Tour.Stop(form.day(), form.order(), form.destinationId(), form.title().strip(), clean(form.note()));
            if (databaseReady() && item.destinationId() != null && !repository.isPublishedDestination(item.destinationId())) {
                throw new IllegalArgumentException("Chọn địa điểm đã công bố hoặc bỏ liên kết ở chặng này.");
            }
            if (index != null) {
                removeAt(stops, index);
            }
            if (stops.stream().anyMatch(stop -> stop.day() == item.day() && stop.order() == item.order())) {
                throw new IllegalArgumentException("Thứ tự này đã được dùng trong ngày đã chọn.");
            }
            stops.add(item);
            stops.sort(ITINERARY_ORDER);
            if (databaseReady()) {
                repository.saveDraft(id, new Tour.Draft(tour.editingContent(), List.copyOf(stops)));
            } else {
                IN_MEMORY_STOPS.put(id, stops);
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                        tour.content(), new Tour.Draft(tour.editingContent(), List.copyOf(stops)), tour.coverId(), tour.draftCoverId()));
            }
        });
    }

    public void removeStop(int id, int revision, int index) {
        write(() -> {
            var tour = editable(id, revision);
            var stops = new ArrayList<>(editingStops(tour));
            removeAt(stops, index);
            if (databaseReady()) {
                repository.saveDraft(id, new Tour.Draft(tour.editingContent(), List.copyOf(stops)));
            } else {
                IN_MEMORY_STOPS.put(id, stops);
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                        tour.content(), new Tour.Draft(tour.editingContent(), List.copyOf(stops)), tour.coverId(), tour.draftCoverId()));
            }
        });
    }

    public void publish(int id, int revision) {
        write(() -> {
            var tour = editable(id, revision);
            var stops = editingStops(tour);
            var linked = stops.stream().map(Tour.Stop::destinationId).filter(value -> value != null)
                    .distinct().sorted().toList();
            if (linked.isEmpty()) {
                throw new IllegalArgumentException("Tour cần ít nhất một chặng gắn với địa điểm đã công bố.");
            }
            if (databaseReady() && linked.stream().anyMatch(destination -> !repository.isPublishedDestination(destination))) {
                throw new IllegalArgumentException("Một điểm dừng đã bị ẩn. Cập nhật chặng đó rồi công bố lại.");
            }
            var album = photos(id).stream().filter(ManagedTour.Photo::selected).map(ManagedTour.Photo::image).toList();
            if (databaseReady() && album.stream().anyMatch(photo -> photo.uploaded() && images.read(FOLDER, photo.asset()).isEmpty())) {
                throw new IllegalArgumentException("Có ảnh chưa tìm thấy. Hãy khôi phục tệp hoặc bỏ ảnh khỏi album nháp.");
            }
            var cover = album.stream().filter(photo -> Long.valueOf(photo.id()).equals(tour.draftCoverId()))
                    .findFirst().orElse(album.isEmpty() ? null : album.get(0));
            if (databaseReady()) {
                repository.publish(id, new Tour.Draft(tour.editingContent(), stops), cover == null ? null : cover.id());
            } else {
                Long coverId = cover == null ? null : cover.id();
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), PublicationStatus.PUBLISHED, tour.revision() + 1,
                        tour.editingContent(), null, coverId, coverId));
                var stopViews = stops.stream().map(s -> {
                    String dSlug = null;
                    String dTitle = null;
                    if (s.destinationId() != null) {
                        var d = DestinationDemo.PLACES.stream().filter(p -> p.place().id() == s.destinationId()).findFirst();
                        if (d.isPresent()) {
                            dSlug = d.get().place().slug();
                            dTitle = d.get().place().content().title();
                        }
                    }
                    return new Tour.StopView(s, dSlug, dTitle);
                }).toList();
                var albumImages = photos(id).stream().map(ManagedTour.Photo::image).toList();
                var coverPhoto = albumImages.stream().filter(p -> coverId != null && p.id() == coverId).findFirst()
                        .orElse(albumImages.isEmpty() ? null : albumImages.get(0));
                Tour t = new Tour(id, tour.slug(), tour.editingContent(), coverPhoto, false);
                TourDemo.saveTour(new Tour.Detail(t, stopViews, albumImages), PublicationStatus.PUBLISHED);
            }
        });
    }

    public void changeStatus(int id, int revision, PublicationStatus target) {
        write(() -> {
            var tour = lock(id, revision);
            if (target == PublicationStatus.PUBLISHED || tour.status() == target
                    || (tour.status() == PublicationStatus.ARCHIVED && target != PublicationStatus.DRAFT)) {
                throw new IllegalArgumentException("Trạng thái tour đã thay đổi. Hãy tải lại trang.");
            }
            if (databaseReady()) {
                repository.changeStatus(id, target);
            } else {
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), target, tour.revision() + 1,
                        tour.content(), tour.draft(), tour.coverId(), tour.draftCoverId()));
                TourDemo.updateStatus(id, target);
            }
        });
    }

    public void upload(int id, int revision, MultipartFile file, String alt, String caption, int order,
                       boolean illustrative) throws IOException {
        var text = clean(alt);
        var note = clean(caption);
        if (text == null || text.length() > 180 || (note != null && note.length() > 260) || order < 0 || order > 10000) {
            throw new IllegalArgumentException("Nhập mô tả tối đa 180 ký tự, chú thích tối đa 260 ký tự và thứ tự từ 0 đến 10.000.");
        }
        var stored = images.store(FOLDER, file);
        try {
            write(() -> {
                var tour = editable(id, revision);
                repository.addPhoto(id, stored.key(), text, note, order, illustrative);
                repository.setDraftCover(id, tour.draftCoverId());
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

    public void selectPhoto(int id, int revision, long photoId, boolean selected) {
        write(() -> {
            var tour = editable(id, revision);
            photo(id, photoId);
            repository.selectPhoto(id, photoId, selected);
            repository.setDraftCover(id,
                    !selected && Long.valueOf(photoId).equals(tour.draftCoverId()) ? null : tour.draftCoverId());
        });
    }

    public void selectCover(int id, int revision, long photoId) {
        write(() -> {
            editable(id, revision);
            if (!photo(id, photoId).selected()) {
                throw new IllegalArgumentException("Đưa ảnh vào album nháp trước khi chọn làm ảnh đại diện.");
            }
            repository.setDraftCover(id, photoId);
        });
    }

    public Optional<LocalImageStorage.ImageFile> uploadedPreview(int tourId, long photoId) {
        return repository.photo(tourId, photoId).map(ManagedTour.Photo::image)
                .filter(Tour.Photo::uploaded).flatMap(photo -> images.read(FOLDER, photo.asset()));
    }

    private ManagedTour.Photo photo(int id, long photoId) {
        if (databaseReady()) {
            return repository.photo(id, photoId).orElseThrow(() -> new IllegalArgumentException("Ảnh này không thuộc tour."));
        }
        return photos(id).stream().filter(p -> p.image().id() == photoId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Ảnh này không thuộc tour."));
    }

    private ManagedTour editable(int id, int revision) {
        var tour = lock(id, revision);
        if (!tour.editable()) {
            throw new IllegalArgumentException("Khôi phục tour về nháp trước khi chỉnh sửa.");
        }
        return tour;
    }

    private ManagedTour lock(int id, int revision) {
        ManagedTour tour;
        if (databaseReady()) {
            tour = repository.lock(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tour."));
        } else {
            tour = IN_MEMORY_TOURS.get(id);
            if (tour == null) {
                throw new IllegalArgumentException("Không tìm thấy tour.");
            }
        }
        if (tour.revision() != revision) {
            throw new OptimisticLockingFailureException("Tour vừa được cập nhật. Hãy tải lại bản mới nhất.");
        }
        return tour;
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

    private static void removeAt(List<Tour.Stop> stops, int index) {
        if (index < 0 || index >= stops.size()) {
            throw new IllegalArgumentException("Chặng đã thay đổi. Hãy tải lại lịch trình.");
        }
        stops.remove(index);
    }

    private static Tour.Content content(TourForm form) {
        if (form.maxGroup() != null && form.maxGroup() < form.minGroup()) {
            throw new IllegalArgumentException("Số khách tối đa phải từ số khách tối thiểu trở lên.");
        }
        String input = clean(form.referencePrice());
        BigDecimal price = null;
        String unit = null;
        String source = null;
        if (input != null) {
            if (!input.matches("[0-9]{1,14}")) {
                throw new IllegalArgumentException("Giá tham khảo nhập bằng số nguyên dương tối đa 14 chữ số.");
            }
            price = new BigDecimal(input);
            unit = clean(form.priceUnit());
            if (unit == null) {
                unit = "người";
            }
            String rawSource = clean(form.priceSourceUrl());
            if (rawSource != null) {
                source = Specialty.httpsUrl(rawSource);
                if (source == null) {
                    throw new IllegalArgumentException("URL nguồn giá cần bắt đầu bằng https:// hoặc để trống.");
                }
                source = "https" + source.substring(5);
            }
            if (price.signum() <= 0) {
                throw new IllegalArgumentException("Giá tour cần lớn hơn 0.");
            }
        }
        return new Tour.Content(form.title().strip(), form.summary().strip(), form.description().strip(),
                form.durationMinutes(), form.minGroup(), form.maxGroup(), Boolean.TRUE.equals(form.lycheeOnly()),
                price, unit, source);
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
