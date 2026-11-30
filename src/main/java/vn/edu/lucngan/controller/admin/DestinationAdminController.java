package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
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
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.DestinationForm;
import vn.edu.lucngan.dto.DestinationTopicForm;
import vn.edu.lucngan.dto.DestinationTopicPage;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.ManagedDestination;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.DestinationEditor;
import vn.edu.lucngan.service.DestinationTopicCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SpecialtyCatalog;

@Controller
@RequestMapping("/admin/dia-diem")
public class DestinationAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(DestinationAdminController.class);
    private static final String ROOT = "redirect:/admin/dia-diem";
    private static final int PAGE_SIZE = 12;
    private final DestinationEditor editor;
    private final SpecialtyCatalog specialties;
    private final DestinationCatalog destinations;
    private final EditorialService editorial;
    private final DestinationTopicCatalog destinationTopics;

    public DestinationAdminController(DestinationEditor editor, SpecialtyCatalog specialties,
                                      DestinationCatalog destinations, EditorialService editorial,
                                      DestinationTopicCatalog destinationTopics) {
        this.editor = editor;
        this.specialties = specialties;
        this.destinations = destinations;
        this.editorial = editorial;
        this.destinationTopics = destinationTopics;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "status", defaultValue = "") String status,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        boolean available = editor.available();
        model.addAttribute("ready", available);
        model.addAttribute("databaseReady", editor.databaseReady());
        if (available) {
            var query = q.strip();
            if (query.length() > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            var filter = Arrays.stream(PublicationStatus.values()).filter(value -> value.name().equals(status)).findFirst();
            model.addAttribute("query", query);
            model.addAttribute("selectedStatus", filter.map(PublicationStatus::name).orElse(""));
            model.addAttribute("results", CatalogPage.from(editor.search(query, filter), page, PAGE_SIZE));
        }
        return "admin/destinations/index";
    }

    @GetMapping("/chuyen-de")
    public String topics(Model model) {
        boolean databaseReady = destinationTopics.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        model.addAttribute("topics", destinationTopics.allForAdmin());
        return "admin/destinations/topics";
    }

    @GetMapping("/chuyen-de/{slug}")
    public String editTopic(@PathVariable("slug") String slug, Model model) {
        var topicPage = requireTopicPage(slug);
        populateTopicForm(topicPage, DestinationTopicForm.from(topicPage), model);
        return "admin/destinations/topic-form";
    }

    @PostMapping("/chuyen-de/{slug}")
    public String saveTopic(@PathVariable("slug") String slug,
                            @Valid @ModelAttribute("form") DestinationTopicForm form,
                            BindingResult errors, Model model, RedirectAttributes flash) {
        var topicPage = requireTopicPage(slug);
        if (!errors.hasErrors()) {
            try {
                destinationTopics.update(slug, form);
                flash.addFlashAttribute("notice", "Đã cập nhật trang thông tin địa điểm.");
                return ROOT + "/chuyen-de/" + slug;
            } catch (IllegalArgumentException failure) {
                errors.reject("topic.invalid", failure.getMessage());
            }
        }
        populateTopicForm(topicPage, form, model);
        return "admin/destinations/topic-form";
    }

    @GetMapping("/moi")
    public String newItem(Model model) {
        requireEditor();
        model.addAttribute("form", DestinationForm.empty());
        return form(null, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") DestinationForm form, BindingResult errors,
                         Model model, RedirectAttributes flash) {
        requireEditor();
        if (!errors.hasErrors()) {
            try {
                int id = editor.create(form);
                flash.addFlashAttribute("notice", "Đã tạo bản nháp. Bạn có thể thêm ảnh trước khi công bố.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException exception) {
                errors.rejectValue("slug", "destination.slug", "Đường dẫn đã được sử dụng. Hãy chọn đường dẫn khác.");
            } catch (IllegalArgumentException exception) {
                errors.reject("destination.invalid", exception.getMessage());
            }
        }
        return form(null, model);
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        var place = current(id);
        model.addAttribute("form", DestinationForm.from(place.slug(), place.editing()));
        return form(place, model);
    }

    @PostMapping("/{id}/nhap")
    public String save(@PathVariable("id") int id, @RequestParam("revision") int revision,
                       @Valid @ModelAttribute("form") DestinationForm form, BindingResult errors,
                       Model model, RedirectAttributes flash) {
        var place = current(id);
        if (!errors.hasErrors()) {
            try {
                editor.saveDraft(id, revision, form);
                flash.addFlashAttribute("notice", "Đã lưu bản nháp. Chọn Công bố để cập nhật trang khách.");
                return ROOT + "/" + id;
            } catch (OptimisticLockingFailureException exception) {
                flash.addFlashAttribute("error", exception.getMessage());
                return ROOT + "/" + id;
            } catch (IllegalArgumentException exception) {
                errors.reject("destination.invalid", exception.getMessage());
            }
        }
        model.addAttribute("submittedRevision", revision);
        return form(place, model);
    }

    @PostMapping("/{id}/cong-bo")
    public String publish(@PathVariable("id") int id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.publish(id, revision), "Đã công bố địa điểm và album.");
    }

    @PostMapping("/{id}/trang-thai")
    public String changeStatus(@PathVariable("id") int id, @RequestParam("revision") int revision,
                               @RequestParam("target") PublicationStatus target, RedirectAttributes flash) {
        return update(id, flash, () -> editor.changeStatus(id, revision, target),
                target == PublicationStatus.ARCHIVED ? "Đã lưu trữ địa điểm." : "Địa điểm đã chuyển về nháp.");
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
            LOGGER.warn("Destination image could not be stored: {}", exception.getClass().getSimpleName());
            flash.addFlashAttribute("error", "Không lưu được ảnh. Kiểm tra tệp và quyền ghi thư mục tải lên.");
        }
        return ROOT + "/" + id + "#album";
    }

    @PostMapping("/{id}/anh/{photoId}/chon")
    public String selectPhoto(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, @RequestParam("included") boolean included,
                              RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectPhoto(id, revision, photoId, included), "Đã cập nhật album nháp.") + "#album";
    }

    @PostMapping("/{id}/anh/{photoId}/bia")
    public String selectCover(@PathVariable("id") int id, @PathVariable("photoId") long photoId,
                              @RequestParam("revision") int revision, RedirectAttributes flash) {
        return update(id, flash, () -> editor.selectCover(id, revision, photoId), "Đã chọn ảnh đại diện cho bản nháp.") + "#album";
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

    private DestinationTopicPage requireTopicPage(String slug) {
        if (!destinationTopics.databaseReady()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return destinationTopics.findForAdmin(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateTopicForm(DestinationTopicPage topicPage, DestinationTopicForm form, Model model) {
        model.addAttribute("topicPage", topicPage);
        model.addAttribute("form", form);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        model.addAttribute("articleSuggestions", editorial.browse(Module.ARTICLE, "", null, 1).items());
    }

    private String form(ManagedDestination place, Model model) {
        model.addAttribute("categories", DestinationCategory.values());
        model.addAttribute("place", place);
        model.addAttribute("richProfileAvailable", editor.richProfileAvailable());
        model.addAttribute("coordinatesAvailable", editor.coordinatesAvailable());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        if (place != null) {
            var photos = editor.photos(place.id());
            model.addAttribute("photos", photos);
            model.addAttribute("hasChanges", place.hasChanges(photos));
        }
        return "admin/destinations/form";
    }

    private ManagedDestination current(int id) {
        requireEditor();
        return editor.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireEditor() {
        if (!editor.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
