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
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.ManagedSpecialty;
import vn.edu.lucngan.dto.SpecialtyCategory;
import vn.edu.lucngan.dto.SpecialtyForm;
import vn.edu.lucngan.dto.SpecialtyPage;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.SpecialtyEditor;
import vn.edu.lucngan.service.SpecialtyTopicCatalog;

@Controller
@RequestMapping("/admin/dac-san")
public class SpecialtyAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpecialtyAdminController.class);
    private static final String ROOT = "redirect:/admin/dac-san";
    private final SpecialtyEditor editor;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;
    private final SpecialtyTopicCatalog specialtyTopics;

    public SpecialtyAdminController(SpecialtyEditor editor, DestinationCatalog destinations,
                                    SpecialtyCatalog specialties, EditorialService editorial,
                                    SpecialtyTopicCatalog specialtyTopics) {
        this.editor = editor;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
        this.specialtyTopics = specialtyTopics;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "status", defaultValue = "") String status,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        if (!editor.available()) {
            return "admin/specialties/setup";
        }
        var query = q.strip();
        if (query.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var filter = Arrays.stream(PublicationStatus.values())
                .filter(value -> value.name().equals(status)).findFirst();
        model.addAttribute("results", SpecialtyPage.from(editor.search(query, filter), page, 12));
        model.addAttribute("query", query);
        model.addAttribute("selectedStatus", filter.map(PublicationStatus::name).orElse(""));
        model.addAttribute("databaseReady", editor.databaseReady());
        return "admin/specialties/index";
    }

    @GetMapping("/chuyen-de")
    public String topics(Model model) {
        boolean databaseReady = specialtyTopics.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        model.addAttribute("topics", specialtyTopics.allForAdmin());
        return "admin/specialties/topics";
    }

    @GetMapping("/chuyen-de/{slug}")
    public String editTopic(@PathVariable("slug") String slug, Model model) {
        var topicPage = requireTopicPage(slug);
        populateTopicForm(topicPage, SpecialtyTopicForm.from(topicPage), model);
        return "admin/specialties/topic-form";
    }

    @PostMapping("/chuyen-de/{slug}")
    public String saveTopic(@PathVariable("slug") String slug,
                            @Valid @ModelAttribute("form") SpecialtyTopicForm form,
                            BindingResult errors, Model model, RedirectAttributes flash) {
        var topicPage = requireTopicPage(slug);
        if (!errors.hasErrors()) {
            try {
                specialtyTopics.update(slug, form);
                flash.addFlashAttribute("notice", "Đã cập nhật trang thông tin đặc sản.");
                return ROOT + "/chuyen-de/" + slug;
            } catch (IllegalArgumentException failure) {
                errors.reject("topic.invalid", failure.getMessage());
            }
        }
        populateTopicForm(topicPage, form, model);
        return "admin/specialties/topic-form";
    }

    @GetMapping("/moi")
    public String newItem(Model model) {
        requireEditor();
        model.addAttribute("form", SpecialtyForm.empty());
        return renderForm(null, false, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") SpecialtyForm form, BindingResult errors,
                         @RequestParam(name = "image", required = false) MultipartFile image,
                         Model model, RedirectAttributes flash) {
        requireEditor();
        if (!errors.hasErrors()) {
            try {
                int id = editor.create(form, image);
                flash.addFlashAttribute("notice", "Đã tạo bản nháp. Kiểm tra nội dung rồi chọn Công bố.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException exception) {
                errors.rejectValue("slug", "specialty.slug", "Đường dẫn đã được sử dụng. Hãy chọn đường dẫn khác.");
            } catch (IllegalArgumentException exception) {
                errors.reject("specialty.validation", exception.getMessage());
            } catch (IOException exception) {
                imageError(errors, exception);
            }
        }
        return renderForm(null, false, model);
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        var record = current(id);
        model.addAttribute("record", record);
        model.addAttribute("profile", record.item().effectiveProfile());
        return "admin/specialties/detail";
    }

    @GetMapping("/{id}/sua")
    public String editForm(@PathVariable("id") int id, Model model) {
        var item = current(id);
        model.addAttribute("form", SpecialtyForm.from(item));
        return renderForm(item, false, model);
    }

    @PostMapping("/{id}/sua")
    public String edit(@PathVariable("id") int id, @Valid @ModelAttribute("form") SpecialtyForm form,
                       BindingResult errors, @RequestParam("revision") int revision,
                       @RequestParam(name = "image", required = false) MultipartFile image,
                       @RequestParam(name = "removeImage", defaultValue = "false") boolean removeImage,
                       Model model, RedirectAttributes flash) {
        var item = current(id);
        if (item.revision() != revision) {
            flash.addFlashAttribute("error", "Đặc sản vừa được cập nhật. Hãy xem bản mới nhất trước khi sửa lại.");
            return ROOT + "/" + id + "/sua";
        }
        if (!errors.hasErrors()) {
            try {
                editor.edit(item, revision, form, image, removeImage);
                flash.addFlashAttribute("notice", "Đã lưu thay đổi.");
                return ROOT + "/" + id;
            } catch (OptimisticLockingFailureException exception) {
                flash.addFlashAttribute("error", exception.getMessage());
                return ROOT + "/" + id + "/sua";
            } catch (IllegalArgumentException exception) {
                errors.reject("specialty.validation", exception.getMessage());
            } catch (IOException exception) {
                imageError(errors, exception);
            }
        }
        return renderForm(item, removeImage, model);
    }

    @PostMapping("/{id}/trang-thai")
    public String status(@PathVariable("id") int id, @RequestParam("revision") int revision,
                         @RequestParam("status") PublicationStatus status, RedirectAttributes flash) {
        try {
            editor.changeStatus(current(id), revision, status);
            flash.addFlashAttribute("notice", switch (status) {
                case PUBLISHED -> "Đã công bố đặc sản.";
                case DRAFT -> "Đã chuyển về bản nháp.";
                case ARCHIVED -> "Đã lưu trữ đặc sản.";
            });
        } catch (IllegalArgumentException | OptimisticLockingFailureException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT + "/" + id;
    }

    private ManagedSpecialty current(int id) {
        requireEditor();
        return editor.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireEditor() {
        if (!editor.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private SpecialtyTopicPage requireTopicPage(String slug) {
        if (!specialtyTopics.databaseReady()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return specialtyTopics.findForAdmin(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateTopicForm(SpecialtyTopicPage topicPage, SpecialtyTopicForm form, Model model) {
        model.addAttribute("topicPage", topicPage);
        model.addAttribute("form", form);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        model.addAttribute("articleSuggestions", editorial.browse(Module.ARTICLE, "", null, 1).items());
    }

    private String renderForm(ManagedSpecialty item, boolean removeImage, Model model) {
        model.addAttribute("record", item);
        model.addAttribute("removeImage", removeImage);
        model.addAttribute("categories", SpecialtyCategory.values());
        model.addAttribute("richProfileAvailable", editor.richProfileAvailable());
        model.addAttribute("destinationReferences", destinations.references());
        return "admin/specialties/form";
    }

    private static void imageError(BindingResult errors, IOException exception) {
        LOGGER.warn("Could not save a specialty image: {}", exception.getClass().getSimpleName());
        errors.reject("specialty.image", "Chưa lưu được ảnh. Hãy kiểm tra tệp ảnh và thư mục tải lên.");
    }
}
