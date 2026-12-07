package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.dto.TourForm;
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.dto.TourStopForm;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.TourRepository.DestinationChoice;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.TourEditor;
import vn.edu.lucngan.service.TourLockService;

@Controller
@RequestMapping({"/admin/tour", "/admin/bai-viet"})
public class TourAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(TourAdminController.class);
    private static final String ROOT = "redirect:/admin/tour";
    private final TourEditor editor;
    private final ObjectProvider<TourLockService> locksProvider;
    private final ObjectProvider<BookingService> bookingsProvider;

    public TourAdminController(TourEditor editor) {
        this(editor, null, null);
    }

    @Autowired
    public TourAdminController(TourEditor editor,
                               ObjectProvider<TourLockService> locksProvider,
                               ObjectProvider<BookingService> bookingsProvider) {
        this.editor = editor;
        this.locksProvider = locksProvider;
        this.bookingsProvider = bookingsProvider;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "status", defaultValue = "") String status,
                       @RequestParam(name = "mua", defaultValue = "") String season,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        boolean ready = editor.available();
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", editor.databaseReady());
        if (ready) {
            var query = q.strip();
            if (query.length() > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            var selected = Arrays.stream(PublicationStatus.values()).map(Enum::name)
                    .filter(status::equals).findFirst().orElse("");
            var seasonFilter = ("vai".equals(season) || "quanh-nam".equals(season)) ? season : "";

            var allManaged = editor.allManaged();
            var matched = editor.search(query, selected, seasonFilter);
            var results = CatalogPage.from(matched, page, 12);

            var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
            var globalLock = locks != null ? locks.globalLock() : TourLockState.GlobalLock.unlocked();
            Map<Integer, TourLockState.TourLock> activeLocks = locks != null
                    ? locks.activeTourLocksByTourId()
                    : Map.of();

            var bookingService = bookingsProvider == null ? null : bookingsProvider.getIfAvailable();

            int publishedCount = 0;
            int draftCount = 0;
            int archivedCount = 0;
            int totalStopsCount = 0;
            for (var t : allManaged) {
                if (t.status() == PublicationStatus.PUBLISHED) publishedCount++;
                else if (t.status() == PublicationStatus.DRAFT) draftCount++;
                else if (t.status() == PublicationStatus.ARCHIVED) archivedCount++;
                totalStopsCount += editor.editingStops(t).size();
            }

            List<TourAdminRow> rows = new ArrayList<>();
            Map<Integer, Integer> stopCounts = new java.util.LinkedHashMap<>();
            for (var t : results.items()) {
                var stops = editor.editingStops(t);
                var photos = editor.photos(t.id());
                stopCounts.put(t.id(), stops.size());
                String coverPath = resolveCoverPath(t, photos);
                var tLock = activeLocks.get(t.id());
                boolean isLocked = globalLock.locked() || (tLock != null && tLock.locked());
                String lockReason = globalLock.locked()
                        ? globalLock.effectiveReason()
                        : (tLock != null ? tLock.displayReason() : "");
                List<Booking> tourBookings = bookingService != null ? bookingService.bookingsForTour(t.id()) : List.of();
                int pendingBookings = (int) tourBookings.stream().filter(b -> b.status() == BookingStatus.PENDING).count();
                int activeGuests = tourBookings.stream()
                        .filter(b -> b.status() != BookingStatus.CANCELLED)
                        .mapToInt(Booking::groupSize).sum();
                BigDecimal revenue = tourBookings.stream()
                        .filter(b -> b.status() != BookingStatus.CANCELLED && b.totalPrice() != null)
                        .map(Booking::totalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                String revenueLabel = revenue.signum() > 0 ? Tour.Content.formatVnd(revenue) : "0 ₫";

                rows.add(new TourAdminRow(
                        t,
                        coverPath,
                        stops,
                        photos.size(),
                        t.hasChanges(photos),
                        isLocked,
                        tLock != null && tLock.locked(),
                        lockReason,
                        tourBookings.size(),
                        pendingBookings,
                        activeGuests,
                        revenueLabel
                ));
            }

            model.addAttribute("query", query);
            model.addAttribute("selectedStatus", selected);
            model.addAttribute("selectedSeason", seasonFilter);
            model.addAttribute("results", results);
            model.addAttribute("rows", rows);
            model.addAttribute("stopCounts", stopCounts);
            model.addAttribute("globalLock", globalLock);
            model.addAttribute("totalTours", allManaged.size());
            model.addAttribute("publishedCount", publishedCount);
            model.addAttribute("draftCount", draftCount);
            model.addAttribute("archivedCount", archivedCount);
            model.addAttribute("lockedCount", activeLocks.size());
            model.addAttribute("totalStopsCount", totalStopsCount);
        }
        return "admin/tours/index";
    }

    @GetMapping("/chuyen-de")
    public String legacyTopicsRedirect() {
        return ROOT;
    }

    @GetMapping("/moi")
    public String newItem(Model model) {
        requireEditor();
        model.addAttribute("form", TourForm.empty());
        model.addAttribute("builtInImages", editor.builtInImages());
        return render(null, null, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") TourForm form,
                         BindingResult errors,
                         @RequestParam(name = "publishNow", defaultValue = "false") boolean publishNow,
                         @RequestParam(name = "initialStopTitle", defaultValue = "") String initialStopTitle,
                         @RequestParam(name = "initialStopNote", defaultValue = "") String initialStopNote,
                         @RequestParam(name = "initialDestinationId", required = false) Integer initialDestinationId,
                         @RequestParam(name = "coverAsset", defaultValue = "tour-vuon-vai.webp") String coverAsset,
                         Model model, RedirectAttributes flash) {
        requireEditor();
        if (!errors.hasErrors()) {
            try {
                int id = editor.create(form);
                var created = current(id);
                if (coverAsset != null && !coverAsset.isBlank() && !"tour-vuon-vai.webp".equals(coverAsset)) {
                    editor.addStaticPhoto(id, created.revision(), coverAsset.strip(), form.title(), form.title(), true);
                    created = current(id);
                }
                if (initialStopTitle != null && !initialStopTitle.isBlank()) {
                    editor.saveStop(id, created.revision(), null,
                            new TourStopForm(1, 10, initialDestinationId, initialStopTitle.strip(), initialStopNote.strip()));
                    created = current(id);
                } else if (publishNow) {
                    var defaultDest = editor.destinations().stream().findFirst().map(DestinationChoice::id).orElse(null);
                    editor.saveStop(id, created.revision(), null,
                            new TourStopForm(1, 10, defaultDest,
                                    "Chặng 1: Đón đoàn & khởi hành tham quan " + form.title().strip(),
                                    "08:00 – 11:30: Hướng dẫn viên bản địa đón đoàn, giới thiệu lịch trình và trải nghiệm thực tế."));
                    created = current(id);
                }
                if (publishNow) {
                    editor.publish(id, created.revision());
                    flash.addFlashAttribute("notice", "Đã tạo và công bố khóa tour đồng bộ lên trang Cẩm nang & Đặt tour.");
                } else {
                    flash.addFlashAttribute("notice", "Đã tạo khóa tour nháp. Bạn có thể thêm các chặng lịch trình rồi bấm Công bố.");
                }
                return ROOT + "/" + id;
            } catch (DuplicateKeyException exception) {
                errors.rejectValue("slug", "tour.slug", "Đường dẫn này đã được sử dụng.");
            } catch (IllegalArgumentException exception) {
                errors.reject("tour.invalid", exception.getMessage());
            }
        }
        return render(null, null, model);
    }

    @GetMapping("/{id:[0-9]+}")
    public String edit(@PathVariable("id") int id, @RequestParam(name = "chang", required = false) Integer index, Model model) {
        return render(current(id), index, model);
    }

    @PostMapping("/{id:[0-9]+}/nhap")
    public String saveContent(@PathVariable("id") int id,
                              @RequestParam("revision") int revision,
                              @RequestParam(name = "publishNow", defaultValue = "false") boolean publishNow,
                              @Valid @ModelAttribute("form") TourForm form,
                              BindingResult errors,
                              Model model, RedirectAttributes flash) {
        var tour = current(id);
        if (!errors.hasErrors()) {
            try {
                if (publishNow) {
                    editor.saveAndPublish(id, revision, form);
                    flash.addFlashAttribute("notice", "Đã lưu và công bố đồng bộ khóa tour lên trang Cẩm nang & Đặt tour.");
                } else {
                    editor.saveContent(id, revision, form);
                    flash.addFlashAttribute("notice", "Đã lưu thông tin khóa tour.");
                }
                return ROOT + "/" + id;
            } catch (OptimisticLockingFailureException exception) {
                flash.addFlashAttribute("error", exception.getMessage());
                return ROOT + "/" + id;
            } catch (IllegalArgumentException exception) {
                errors.reject("tour.invalid", exception.getMessage());
            }
        }
        model.addAttribute("contentRevision", revision);
        return render(tour, null, model);
    }

    @PostMapping("/{id:[0-9]+}/chang")
    public String saveStop(@PathVariable("id") int id,
                           @RequestParam("revision") int revision,
                           @RequestParam(name = "index", required = false) Integer index,
                           @RequestParam(name = "publishNow", defaultValue = "false") boolean publishNow,
                           @Valid @ModelAttribute("stopForm") TourStopForm form,
                           BindingResult errors,
                           Model model, RedirectAttributes flash) {
        var tour = current(id);
        if (!errors.hasErrors()) {
            try {
                editor.saveStop(id, revision, index, form);
                if (publishNow) {
                    var afterStop = current(id);
                    editor.publish(id, afterStop.revision());
                    flash.addFlashAttribute("notice", "Đã lưu chặng và công bố đồng bộ lịch trình lên trang Cẩm nang & Đặt tour.");
                } else {
                    flash.addFlashAttribute("notice", "Đã cập nhật chặng lịch trình.");
                }
                return ROOT + "/" + id + "#lich-trinh-tour";
            } catch (OptimisticLockingFailureException exception) {
                flash.addFlashAttribute("error", exception.getMessage());
                return ROOT + "/" + id + "#lich-trinh-tour";
            } catch (IllegalArgumentException exception) {
                errors.reject("tour.stop", exception.getMessage());
            }
        }
        model.addAttribute("stopRevision", revision);
        return render(tour, index, model);
    }

    @PostMapping("/{id:[0-9]+}/chang/{index}/di-chuyen")
    public String moveStop(@PathVariable("id") int id,
                           @PathVariable("index") int index,
                           @RequestParam("revision") int revision,
                           @RequestParam("direction") int direction,
                           RedirectAttributes flash) {
        return update(id, flash, () -> editor.moveStop(id, revision, index, direction),
                "Đã đổi thứ tự chặng lịch trình.") + "#lich-trinh-tour";
    }

    @PostMapping("/{id:[0-9]+}/chang/{index}/xoa")
    public String removeStop(@PathVariable("id") int id, @PathVariable("index") int index,
                             @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.removeStop(id, revision, index), "Đã bỏ chặng khỏi lịch trình.")
                + "#lich-trinh-tour";
    }

    @PostMapping("/{id:[0-9]+}/cong-bo")
    public String publish(@PathVariable("id") int id,
                          @RequestParam("revision") int revision,
                          @RequestParam(name = "returnToList", defaultValue = "false") boolean returnToList,
                          RedirectAttributes flash) {
        String target = update(id, flash, () -> editor.publish(id, revision),
                "Đã công bố khóa tour, lịch trình và album đồng bộ với Cẩm nang & Đặt tour.");
        return returnToList ? ROOT : target;
    }

    @PostMapping("/{id:[0-9]+}/trang-thai")
    public String status(@PathVariable("id") int id,
                         @RequestParam("revision") int revision,
                         @RequestParam("target") PublicationStatus target,
                         @RequestParam(name = "returnToList", defaultValue = "false") boolean returnToList,
                         RedirectAttributes flash) {
        String next = update(id, flash, () -> editor.changeStatus(id, revision, target),
                target == PublicationStatus.ARCHIVED ? "Đã lưu trữ khóa tour." : "Khóa tour đã chuyển về bản nháp.");
        return returnToList ? ROOT : next;
    }

    @PostMapping("/{id:[0-9]+}/khoa")
    public String toggleLock(@PathVariable("id") int id,
                             @RequestParam("locked") boolean locked,
                             @RequestParam(name = "reason", defaultValue = "") String reason,
                             @RequestParam(name = "returnToList", defaultValue = "false") boolean returnToList,
                             Principal principal,
                             RedirectAttributes flash) {
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        if (locks != null) {
            try {
                String email = principal != null ? principal.getName() : "admin@lucngan.vn";
                locks.updateTourLock(id, locked, reason, email);
                flash.addFlashAttribute("notice", locked
                        ? "Đã tạm khóa nhận đặt cho khóa tour này (đồng bộ trang Cẩm nang & Đặt tour)."
                        : "Đã mở lại nhận đặt cho khóa tour này.");
            } catch (RuntimeException exception) {
                flash.addFlashAttribute("error", exception.getMessage());
            }
        }
        return returnToList ? ROOT : (ROOT + "/" + id);
    }

    @PostMapping("/{id:[0-9]+}/nhan-ban")
    public String duplicate(@PathVariable("id") int id, RedirectAttributes flash) {
        requireEditor();
        try {
            int newId = editor.duplicate(id);
            flash.addFlashAttribute("notice", "Đã nhân bản khóa tour và toàn bộ các chặng lịch trình. Kiểm tra và bấm Công bố khi sẵn sàng.");
            return ROOT + "/" + newId;
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
            return ROOT;
        }
    }

    @PostMapping("/{id:[0-9]+}/xoa")
    public String delete(@PathVariable("id") int id, RedirectAttributes flash) {
        requireEditor();
        try {
            editor.delete(id);
            flash.addFlashAttribute("notice", "Đã xóa khóa tour khỏi danh sách.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT;
    }

    @PostMapping("/{id:[0-9]+}/anh-co-san")
    public String addStaticPhoto(@PathVariable("id") int id,
                                 @RequestParam("revision") int revision,
                                 @RequestParam("asset") String asset,
                                 @RequestParam(name = "alt", defaultValue = "") String alt,
                                 @RequestParam(name = "caption", defaultValue = "") String caption,
                                 @RequestParam(name = "makeCover", defaultValue = "true") boolean makeCover,
                                 RedirectAttributes flash) {
        return update(id, flash, () -> editor.addStaticPhoto(id, revision, asset, alt, caption, makeCover),
                "Đã thêm ảnh vào album khóa tour.") + "#album";
    }

    @PostMapping("/{id:[0-9]+}/anh")
    public String upload(@PathVariable("id") int id, @RequestParam("revision") int revision,
                         @RequestParam("image") MultipartFile image, @RequestParam("alt") String alt,
                         @RequestParam(name = "caption", defaultValue = "") String caption,
                         @RequestParam(name = "sortOrder", defaultValue = "50") int sortOrder,
                         @RequestParam(name = "illustrative", defaultValue = "false") boolean illustrative,
                         RedirectAttributes flash) {
        requireEditor();
        try {
            editor.upload(id, revision, image, alt, caption, sortOrder, illustrative);
            flash.addFlashAttribute("notice", "Đã thêm ảnh vào album nháp.");
        } catch (OptimisticLockingFailureException | IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (IOException exception) {
            LOGGER.warn("Tour image could not be stored: {}", exception.getClass().getSimpleName());
            flash.addFlashAttribute("error", "Không lưu được ảnh. Kiểm tra tệp và quyền ghi vào thư mục tải lên.");
        }
        return ROOT + "/" + id + "#album";
    }

    @PostMapping("/{id:[0-9]+}/anh/{photoId}/chon")
    public String selectPhoto(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, @RequestParam("selected") boolean selected,
                              RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectPhoto(id, revision, photoId, selected), "Đã cập nhật album nháp.") + "#album";
    }

    @PostMapping("/{id:[0-9]+}/anh/{photoId}/bia")
    public String selectCover(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectCover(id, revision, photoId), "Đã chọn ảnh đại diện.") + "#album";
    }

    private String render(ManagedTour tour, Integer index, Model model) {
        model.addAttribute("entry", tour);
        var places = editor.destinations();
        model.addAttribute("places", places);
        model.addAttribute("builtInImages", editor.builtInImages());
        if (tour == null) {
            return "admin/tours/form";
        }
        var stops = editor.editingStops(tour);
        var photos = editor.photos(tour.id());
        if (index != null && (index < 0 || index >= stops.size())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("publishedPlaceNames", places.stream()
                .collect(Collectors.toUnmodifiableMap(DestinationChoice::id, DestinationChoice::title)));
        model.addAttribute("stops", stops);
        model.addAttribute("photos", photos);
        model.addAttribute("coverPath", resolveCoverPath(tour, photos));
        model.addAttribute("hasChanges", tour.hasChanges(photos));
        model.addAttribute("stopIndex", index);

        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        var globalLock = locks != null ? locks.globalLock() : TourLockState.GlobalLock.unlocked();
        var tourLock = locks != null ? locks.tourLock(tour.id()).orElse(null) : null;
        model.addAttribute("globalLock", globalLock);
        model.addAttribute("tourLock", tourLock);

        var bookingService = bookingsProvider == null ? null : bookingsProvider.getIfAvailable();
        List<Booking> tourBookings = bookingService != null ? bookingService.bookingsForTour(tour.id()) : List.of();
        int pendingCount = (int) tourBookings.stream().filter(b -> b.status() == BookingStatus.PENDING).count();
        int totalGuests = tourBookings.stream()
                .filter(b -> b.status() != BookingStatus.CANCELLED)
                .mapToInt(Booking::groupSize).sum();
        model.addAttribute("tourBookings", tourBookings);
        model.addAttribute("tourPendingBookings", pendingCount);
        model.addAttribute("tourTotalGuests", totalGuests);

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", TourForm.from(tour.slug(), tour.editingContent()));
        }
        if (!model.containsAttribute("stopForm")) {
            int nextOrder = stops.stream().filter(stop -> stop.day() == 1).mapToInt(Tour.Stop::order).max().orElse(0) + 10;
            model.addAttribute("stopForm", index == null
                    ? new TourStopForm(1, Math.min(nextOrder, 10000), null, "", "")
                    : TourStopForm.from(stops.get(index)));
        }
        return "admin/tours/form";
    }

    private static String resolveCoverPath(ManagedTour tour, List<ManagedTour.Photo> photos) {
        Long coverId = tour.draftCoverId() != null ? tour.draftCoverId() : tour.coverId();
        var chosen = photos.stream()
                .filter(p -> coverId != null && p.image().id() == coverId)
                .findFirst()
                .or(() -> photos.stream().filter(ManagedTour.Photo::selected).findFirst())
                .or(() -> photos.stream().findFirst());
        if (chosen.isPresent()) {
            String path = chosen.get().image().adminPath(tour.id());
            if (path != null) {
                return path;
            }
        }
        return "/images/tour-vuon-vai.webp";
    }

    private String update(int id, RedirectAttributes flash, Runnable action, String success) {
        requireEditor();
        try {
            action.run();
            flash.addFlashAttribute("notice", success);
        } catch (OptimisticLockingFailureException | IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT + "/" + id;
    }

    private ManagedTour current(int id) {
        requireEditor();
        return editor.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireEditor() {
        if (!editor.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public record TourAdminRow(
            ManagedTour tour,
            String coverPath,
            List<Tour.Stop> stops,
            int photoCount,
            boolean hasChanges,
            boolean effectiveLocked,
            boolean tourLocked,
            String lockReason,
            int bookingCount,
            int pendingBookingCount,
            int activeGuests,
            String revenueLabel
    ) {}
}
