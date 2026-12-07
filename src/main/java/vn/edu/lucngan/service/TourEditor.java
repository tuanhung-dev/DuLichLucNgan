package vn.edu.lucngan.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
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
    private static final AtomicLong PHOTO_SEQ = new AtomicLong(500);

    public record StaticImageChoice(String asset, String label, String defaultAlt) {}

    public static final List<StaticImageChoice> BUILT_IN_IMAGES = List.of(
            new StaticImageChoice("tour-vuon-vai.webp", "Đoàn khách tham quan vườn vải", "Đoàn du khách tham quan vườn vải thiều Lục Ngạn"),
            new StaticImageChoice("vai-tuoi-vuon.webp", "Hái vải chín đỏ tại vườn", "Du khách hái chùm vải chín đỏ trên cành"),
            new StaticImageChoice("doi-ho.webp", "Hồ Khuôn Thần & đồi thông", "Toàn cảnh mặt hồ Khuôn Thần và rừng thông xanh"),
            new StaticImageChoice("mi-gao.webp", "Phơi phên mì gạo Chũ Thủ Dương", "Phơi phên mì gạo Chũ dưới nắng tại làng nghề Thủ Dương"),
            new StaticImageChoice("vuon-cam-tan-moc.webp", "Đồi cam bưởi Nam Dương – Tân Mộc", "Vườn cam vàng chín rộ trên sườn đồi Lục Ngạn"),
            new StaticImageChoice("chua-am-vai.webp", "Cổ tự Chùa Am Vãi trên núi Am Ni", "Chùa Am Vãi mái đỏ cổ kính trên núi Am Ni"),
            new StaticImageChoice("bau-tien-glamping.webp", "Sinh thái & Glamping Hồ Bầu Tiên", "Không gian sinh thái và glamping bên hồ Bầu Tiên"),
            new StaticImageChoice("ban-bac-hoa-tan-son.webp", "Nhà trình tường cổ Bản Bắc Hoa", "Cụm nhà trình tường cổ tại Bản Bắc Hoa xã Tân Sơn"),
            new StaticImageChoice("ho-cam-son.webp", "Quần đảo xanh Hồ Cấm Sơn", "Toàn cảnh mặt nước và đảo nổi Hồ Cấm Sơn"),
            new StaticImageChoice("den-ha-le-hoi.webp", "Di tích Quốc gia Đền Hả", "Không gian lễ hội truyền thống tại Đền Hả Hồng Giang"),
            new StaticImageChoice("cho-phien-tan-son.webp", "Chợ phiên vùng cao Tân Sơn", "Sắc màu văn hóa chợ phiên vùng cao Tân Sơn"),
            new StaticImageChoice("xoi-ngu-sac.webp", "Ẩm thực vùng cao & Xôi ngũ sắc", "Mâm xôi ngũ sắc truyền thống vùng cao Lục Ngạn")
    );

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
        TourLockService.resetDemoLocks();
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

    public List<StaticImageChoice> builtInImages() {
        return BUILT_IN_IMAGES;
    }

    public Optional<ManagedTour> find(int id) {
        if (databaseReady()) {
            return repository.find(id);
        }
        return Optional.ofNullable(IN_MEMORY_TOURS.get(id));
    }

    public List<ManagedTour> allManaged() {
        var source = databaseReady() ? repository.list() : new ArrayList<>(IN_MEMORY_TOURS.values());
        return source.stream()
                .sorted(Comparator.comparingInt(ManagedTour::id))
                .toList();
    }

    public List<ManagedTour> search(String query, String status) {
        return search(query, status, "");
    }

    public List<ManagedTour> search(String query, String status, String season) {
        String normalized = SpecialtyCatalog.normalize(query);
        var source = databaseReady() ? repository.list() : new ArrayList<>(IN_MEMORY_TOURS.values());
        return source.stream()
                .filter(tour -> status.isEmpty() || tour.status().name().equals(status))
                .filter(tour -> switch (season) {
                    case "vai" -> tour.editingContent().lycheeOnly();
                    case "quanh-nam" -> !tour.editingContent().lycheeOnly();
                    default -> true;
                })
                .filter(tour -> SpecialtyCatalog.normalize(
                        tour.editingContent().title() + " " + tour.editingContent().summary() + " " + tour.slug().replace('-', ' '))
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
        var slug = resolveSlug(form);
        var content = content(form);
        if (databaseReady()) {
            return repository.create(slug, content);
        }
        boolean duplicateSlug = IN_MEMORY_TOURS.values().stream()
                .anyMatch(existing -> existing.slug().equalsIgnoreCase(slug));
        if (duplicateSlug) {
            throw new DuplicateKeyException("Đường dẫn này đã được sử dụng.");
        }
        int id = ID_SEQ.incrementAndGet();
        long defaultPhotoId = PHOTO_SEQ.incrementAndGet();
        var defaultPhoto = new Tour.Photo(defaultPhotoId, "tour-vuon-vai.webp", false,
                content.title(), content.title() + " · Du lịch Lục Ngạn", false, 10);
        var managed = new ManagedTour(id, slug, PublicationStatus.DRAFT, 1, content, null,
                defaultPhotoId, defaultPhotoId);
        IN_MEMORY_TOURS.put(id, managed);
        IN_MEMORY_STOPS.put(id, new ArrayList<>());
        IN_MEMORY_PHOTOS.put(id, new ArrayList<>(List.of(new ManagedTour.Photo(defaultPhoto, true, true))));
        TourLockService.syncInMemoryTour(id, slug, content.title());
        return id;
    }

    public int duplicate(int sourceId) {
        var source = find(sourceId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa tour để nhân bản."));
        var srcContent = source.editingContent();
        String baseSlug = source.slug() + "-ban-sao";
        String candidateSlug = baseSlug;
        int suffix = 2;
        while (slugExists(candidateSlug)) {
            candidateSlug = baseSlug + "-" + suffix++;
        }
        var copiedContent = new Tour.Content(
                srcContent.title() + " (Bản sao)",
                srcContent.summary(),
                srcContent.description(),
                srcContent.durationMinutes(),
                srcContent.minGroup(),
                srcContent.maxGroup(),
                srcContent.lycheeOnly(),
                srcContent.price(),
                srcContent.priceUnit(),
                srcContent.priceSourceUrl()
        );
        if (databaseReady()) {
            int newId = repository.create(candidateSlug, copiedContent);
            var stops = editingStops(source);
            if (!stops.isEmpty()) {
                repository.saveDraft(newId, new Tour.Draft(copiedContent, List.copyOf(stops)));
            }
            return newId;
        }
        int newId = ID_SEQ.incrementAndGet();
        var copiedStops = new ArrayList<>(editingStops(source));
        var copiedPhotos = new ArrayList<ManagedTour.Photo>();
        Long coverId = null;
        for (var p : photos(sourceId)) {
            long newPhotoId = PHOTO_SEQ.incrementAndGet();
            var img = p.image();
            var copiedImg = new Tour.Photo(newPhotoId, img.asset(), img.uploaded(), img.alt(), img.caption(),
                    img.illustrative(), img.sortOrder());
            copiedPhotos.add(new ManagedTour.Photo(copiedImg, p.selected(), false));
            if (coverId == null && p.selected()) {
                coverId = newPhotoId;
            }
        }
        var managed = new ManagedTour(newId, candidateSlug, PublicationStatus.DRAFT, 1,
                copiedContent, new Tour.Draft(copiedContent, List.copyOf(copiedStops)), coverId, coverId);
        IN_MEMORY_TOURS.put(newId, managed);
        IN_MEMORY_STOPS.put(newId, copiedStops);
        IN_MEMORY_PHOTOS.put(newId, copiedPhotos);
        TourLockService.syncInMemoryTour(newId, candidateSlug, copiedContent.title());
        return newId;
    }

    public void delete(int id) {
        var tour = find(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa tour."));
        if (tour.status() == PublicationStatus.PUBLISHED) {
            throw new IllegalArgumentException("Hãy chuyển khóa tour về Bản nháp hoặc Lưu trữ trước khi xóa.");
        }
        if (databaseReady()) {
            repository.changeStatus(id, PublicationStatus.ARCHIVED);
            return;
        }
        IN_MEMORY_TOURS.remove(id);
        IN_MEMORY_STOPS.remove(id);
        IN_MEMORY_PHOTOS.remove(id);
        TourDemo.updateStatus(id, PublicationStatus.ARCHIVED);
        TourLockService.removeInMemoryTour(id);
    }

    private boolean slugExists(String slug) {
        if (databaseReady()) {
            return repository.list().stream().anyMatch(t -> t.slug().equalsIgnoreCase(slug));
        }
        return IN_MEMORY_TOURS.values().stream().anyMatch(t -> t.slug().equalsIgnoreCase(slug));
    }

    private static String resolveSlug(TourForm form) {
        var slug = clean(form.slug());
        if (slug == null) {
            slug = SpecialtyCatalog.normalize(form.title()).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        }
        if (slug.length() > 100 || !slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Đường dẫn cần dùng chữ thường, số và dấu gạch nối, tối đa 100 ký tự.");
        }
        return slug;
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
                TourLockService.syncInMemoryTour(id, tour.slug(), content.title());
            }
        });
    }

    public void saveAndPublish(int id, int revision, TourForm form) {
        saveContent(id, revision, form);
        var updated = find(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa tour."));
        publish(id, updated.revision());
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

    public void moveStop(int id, int revision, int index, int direction) {
        write(() -> {
            var tour = editable(id, revision);
            var stops = new ArrayList<>(editingStops(tour));
            if (index < 0 || index >= stops.size()) {
                throw new IllegalArgumentException("Chặng lịch trình không hợp lệ.");
            }
            int targetIdx = index + (direction < 0 ? -1 : 1);
            if (targetIdx < 0 || targetIdx >= stops.size()) {
                return;
            }
            var a = stops.get(index);
            var b = stops.get(targetIdx);
            if (a.day() != b.day()) {
                return;
            }
            stops.set(index, new Tour.Stop(a.day(), b.order(), a.destinationId(), a.title(), a.note()));
            stops.set(targetIdx, new Tour.Stop(b.day(), a.order(), b.destinationId(), b.title(), b.note()));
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
            var linked = stops.stream().map(Tour.Stop::destinationId).filter(Objects::nonNull)
                    .distinct().sorted().toList();
            if (databaseReady() && linked.isEmpty()) {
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
                IN_MEMORY_STOPS.put(id, new ArrayList<>(stops));
                var updatedPhotos = photos(id).stream()
                        .map(p -> new ManagedTour.Photo(p.image(), p.selected(), p.selected()))
                        .toList();
                IN_MEMORY_PHOTOS.put(id, new ArrayList<>(updatedPhotos));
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
                var albumImages = updatedPhotos.stream().filter(ManagedTour.Photo::published).map(ManagedTour.Photo::image).toList();
                var coverPhoto = albumImages.stream().filter(p -> coverId != null && p.id() == coverId).findFirst()
                        .orElse(albumImages.isEmpty()
                                ? new Tour.Photo(0, "tour-vuon-vai.webp", false, tour.editingContent().title(), tour.editingContent().title(), true, 10)
                                : albumImages.get(0));
                Tour t = new Tour(id, tour.slug(), tour.editingContent(), coverPhoto, false);
                TourDemo.saveTour(new Tour.Detail(t, stopViews, albumImages), PublicationStatus.PUBLISHED);
                TourLockService.syncInMemoryTour(id, tour.slug(), tour.editingContent().title());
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

    public void addStaticPhoto(int id, int revision, String asset, String alt, String caption, boolean makeCover) {
        boolean validAsset = BUILT_IN_IMAGES.stream().anyMatch(img -> img.asset().equals(asset));
        if (!validAsset) {
            throw new IllegalArgumentException("Chọn một ảnh có sẵn hợp lệ trong thư viện Lục Ngạn.");
        }
        var choice = BUILT_IN_IMAGES.stream().filter(img -> img.asset().equals(asset)).findFirst().orElseThrow();
        String text = clean(alt) != null ? clean(alt) : choice.defaultAlt();
        String note = clean(caption) != null ? clean(caption) : choice.label();
        write(() -> {
            var tour = editable(id, revision);
            if (databaseReady()) {
                repository.addPhoto(id, asset, text, note, 30, false);
                return;
            }
            long photoId = PHOTO_SEQ.incrementAndGet();
            var newPhoto = new Tour.Photo(photoId, asset, false, text, note, false, 30);
            var list = new ArrayList<>(photos(id));
            list.add(new ManagedTour.Photo(newPhoto, true, tour.published()));
            IN_MEMORY_PHOTOS.put(id, list);
            Long nextDraftCover = (makeCover || tour.draftCoverId() == null) ? photoId : tour.draftCoverId();
            IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                    tour.content(), tour.draft(), tour.coverId(), nextDraftCover));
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
                if (databaseReady()) {
                    repository.addPhoto(id, stored.key(), text, note, order, illustrative);
                    repository.setDraftCover(id, tour.draftCoverId());
                } else {
                    long photoId = PHOTO_SEQ.incrementAndGet();
                    var newPhoto = new Tour.Photo(photoId, stored.key(), true, text, note, illustrative, order);
                    var list = new ArrayList<>(photos(id));
                    list.add(new ManagedTour.Photo(newPhoto, true, false));
                    IN_MEMORY_PHOTOS.put(id, list);
                    Long nextCover = tour.draftCoverId() != null ? tour.draftCoverId() : photoId;
                    IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                            tour.content(), tour.draft(), tour.coverId(), nextCover));
                }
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
            Long nextCover = !selected && Long.valueOf(photoId).equals(tour.draftCoverId()) ? null : tour.draftCoverId();
            if (databaseReady()) {
                repository.selectPhoto(id, photoId, selected);
                repository.setDraftCover(id, nextCover);
            } else {
                var updated = photos(id).stream()
                        .map(p -> p.image().id() == photoId ? new ManagedTour.Photo(p.image(), selected, p.published()) : p)
                        .toList();
                IN_MEMORY_PHOTOS.put(id, new ArrayList<>(updated));
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                        tour.content(), tour.draft(), tour.coverId(), nextCover));
            }
        });
    }

    public void selectCover(int id, int revision, long photoId) {
        write(() -> {
            var tour = editable(id, revision);
            if (!photo(id, photoId).selected()) {
                throw new IllegalArgumentException("Đưa ảnh vào album nháp trước khi chọn làm ảnh đại diện.");
            }
            if (databaseReady()) {
                repository.setDraftCover(id, photoId);
            } else {
                IN_MEMORY_TOURS.put(id, new ManagedTour(id, tour.slug(), tour.status(), tour.revision() + 1,
                        tour.content(), tour.draft(), tour.coverId(), photoId));
            }
        });
    }

    public Optional<LocalImageStorage.ImageFile> uploadedPreview(int tourId, long photoId) {
        if (databaseReady()) {
            return repository.photo(tourId, photoId).map(ManagedTour.Photo::image)
                    .filter(Tour.Photo::uploaded).flatMap(photo -> images.read(FOLDER, photo.asset()));
        }
        return photos(tourId).stream().map(ManagedTour.Photo::image)
                .filter(p -> p.id() == photoId && p.uploaded())
                .findFirst()
                .flatMap(photo -> images.read(FOLDER, photo.asset()));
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
