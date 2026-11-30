package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.TourForm;
import vn.edu.lucngan.dto.TourStopForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.TourRepository.DestinationChoice;
import vn.edu.lucngan.service.TourEditor;

@Controller
@RequestMapping("/admin/tour")
public class TourAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(TourAdminController.class);
    private static final String ROOT = "redirect:/admin/tour";
    private final TourEditor editor;

    public TourAdminController(TourEditor editor) {
        this.editor = editor;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "status", defaultValue = "") String status,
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
            model.addAttribute("query", query);
            model.addAttribute("selectedStatus", selected);
            model.addAttribute("results", CatalogPage.from(editor.search(query, selected), page, 12));
        }
        return "admin/tours/index";
    }

    @GetMapping("/moi")
    public String newItem(Model model) {
        requireEditor();
        model.addAttribute("form", TourForm.empty());
        return render(null, null, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") TourForm form, BindingResult errors,
                         Model model, RedirectAttributes flash) {
        requireEditor();
        if (!errors.hasErrors()) {
            try {
                int id = editor.create(form);
                flash.addFlashAttribute("notice", "Đã tạo bản nháp. Thêm chặng và chọn địa điểm trước khi công bố.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException exception) {
                errors.rejectValue("slug", "tour.slug", "Đường dẫn này đã được sử dụng.");
            } catch (IllegalArgumentException exception) {
                errors.reject("tour.invalid", exception.getMessage());
            }
        }
        return render(null, null, model);
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") int id, @RequestParam(name = "chang", required = false) Integer index, Model model) {
        return render(current(id), index, model);
    }

    @PostMapping("/{id}/nhap")
    public String saveContent(@PathVariable("id") int id, @RequestParam("revision") int revision,
                              @Valid @ModelAttribute("form") TourForm form, BindingResult errors,
                              Model model, RedirectAttributes flash) {
        var tour = current(id);
        if (!errors.hasErrors()) {
            try {
                editor.saveContent(id, revision, form);
                flash.addFlashAttribute("notice", "Đã lưu nội dung nháp.");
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

    @PostMapping("/{id}/chang")
    public String saveStop(@PathVariable("id") int id, @RequestParam("revision") int revision,
                           @RequestParam(name = "index", required = false) Integer index,
                           @Valid @ModelAttribute("stopForm") TourStopForm form, BindingResult errors,
                           Model model, RedirectAttributes flash) {
        var tour = current(id);
        if (!errors.hasErrors()) {
            try {
                editor.saveStop(id, revision, index, form);
                flash.addFlashAttribute("notice", "Đã cập nhật lịch trình nháp.");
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

    @PostMapping("/{id}/chang/{index}/xoa")
    public String removeStop(@PathVariable("id") int id, @PathVariable("index") int index,
                             @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.removeStop(id, revision, index), "Đã bỏ chặng khỏi bản nháp.")
                + "#lich-trinh-tour";
    }

    @PostMapping("/{id}/cong-bo")
    public String publish(@PathVariable("id") int id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.publish(id, revision), "Đã công bố tour, lịch trình và album.");
    }

    @PostMapping("/{id}/trang-thai")
    public String status(@PathVariable("id") int id, @RequestParam("revision") int revision,
                         @RequestParam("target") PublicationStatus target, RedirectAttributes flash) {
        return update(id, flash, () -> editor.changeStatus(id, revision, target),
                target == PublicationStatus.ARCHIVED ? "Đã lưu trữ tour." : "Tour đã chuyển về bản nháp.");
    }

    @PostMapping("/{id}/anh")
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

    @PostMapping("/{id}/anh/{photoId}/chon")
    public String selectPhoto(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, @RequestParam("selected") boolean selected,
                              RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectPhoto(id, revision, photoId, selected), "Đã cập nhật album nháp.") + "#album";
    }

    @PostMapping("/{id}/anh/{photoId}/bia")
    public String selectCover(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectCover(id, revision, photoId), "Đã chọn ảnh đại diện nháp.") + "#album";
    }

    private String render(ManagedTour tour, Integer index, Model model) {
        model.addAttribute("entry", tour);
        if (tour == null) {
            return "admin/tours/form";
        }
        var stops = editor.editingStops(tour);
        var photos = editor.photos(tour.id());
        if (index != null && (index < 0 || index >= stops.size())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var places = editor.destinations();
        model.addAttribute("places", places);
        model.addAttribute("publishedPlaceNames", places.stream()
                .collect(Collectors.toUnmodifiableMap(DestinationChoice::id, DestinationChoice::title)));
        model.addAttribute("stops", stops);
        model.addAttribute("photos", photos);
        model.addAttribute("hasChanges", tour.hasChanges(photos));
        model.addAttribute("stopIndex", index);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", TourForm.from(tour.slug(), tour.editingContent()));
        }
        if (!model.containsAttribute("stopForm")) {
            int nextOrder = stops.stream().filter(stop -> stop.day() == 1).mapToInt(stop -> stop.order()).max().orElse(0) + 10;
            model.addAttribute("stopForm", index == null
                    ? new TourStopForm(1, Math.min(nextOrder, 10000), null, "", "")
                    : TourStopForm.from(stops.get(index)));
        }
        return "admin/tours/form";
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
}
