package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.util.Optional;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.HomeTopicForm;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.HomeTopicCatalog;
import vn.edu.lucngan.service.SiteContentEditor;
import vn.edu.lucngan.service.SpecialtyCatalog;

@Controller
@RequestMapping("/admin/trang-chu")
public class HomeAdminController {
    private static final String KEY = "HOME";
    private static final String REDIRECT = "redirect:/admin/trang-chu";
    private final SiteContentEditor editor;
    private final HomeTopicCatalog homeTopics;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;

    public HomeAdminController(SiteContentEditor editor, HomeTopicCatalog homeTopics,
                               DestinationCatalog destinations, SpecialtyCatalog specialties,
                               EditorialService editorial) {
        this.editor = editor;
        this.homeTopics = homeTopics;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
    }

    @GetMapping
    public String index(Model model) {
        boolean ready = editor.available();
        model.addAttribute("ready", ready);
        if (ready) {
            var published = editor.publicCopy(KEY);
            var draft = editor.draft(KEY);
            model.addAttribute("published", published.orElse(null));
            model.addAttribute("hasDraft", draft.isPresent());
            model.addAttribute("copy", draft.orElseGet(() -> published.orElse(new PageContent("", ""))));
        }
        return "admin/editorial/home";
    }

    @PostMapping("/nhap")
    public String save(@RequestParam("title") String title, @RequestParam("description") String description,
                       RedirectAttributes flash) {
        requireEditor();
        if (title.isBlank() || title.length() > 160 || description.isBlank() || description.length() > 800) {
            flash.addFlashAttribute("error", "Nhập tiêu đề tối đa 160 ký tự và mô tả tối đa 800 ký tự.");
            flash.addFlashAttribute("draftTitle", title.length() <= 160 ? title : null);
            flash.addFlashAttribute("draftDescription", description.length() <= 800 ? description : null);
        } else {
            editor.saveDraft(KEY, title, description);
            flash.addFlashAttribute("notice", "Đã lưu bản nháp trang chủ.");
        }
        return REDIRECT;
    }

    @PostMapping("/cong-bo")
    public String publish(RedirectAttributes flash) {
        requireEditor();
        if (editor.publishDraft(KEY)) {
            flash.addFlashAttribute("notice", "Đã công bố phần mở đầu trang chủ.");
        } else {
            flash.addFlashAttribute("error", "Hãy lưu bản nháp trước khi công bố.");
        }
        return REDIRECT;
    }

    @GetMapping("/chuyen-de")
    public String topics(Model model) {
        boolean databaseReady = homeTopics.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        model.addAttribute("topics", homeTopics.allForAdmin());
        return "admin/home/topics";
    }

    @GetMapping("/chuyen-de/{slug}")
    public String editTopic(@PathVariable("slug") String slug, Model model) {
        var topicPage = requireTopicPage(slug);
        populateTopicForm(topicPage, HomeTopicForm.from(topicPage), model);
        return "admin/home/topic-form";
    }

    @PostMapping("/chuyen-de/{slug}")
    public String saveTopic(@PathVariable("slug") String slug,
                            @Valid @ModelAttribute("form") HomeTopicForm form,
                            BindingResult errors, Model model, RedirectAttributes flash) {
        var topicPage = requireTopicPage(slug);
        if (!errors.hasErrors()) {
            try {
                homeTopics.update(slug, form);
                flash.addFlashAttribute("notice", "Đã cập nhật trang thông tin trang chủ.");
                return "redirect:/admin/trang-chu/chuyen-de/" + slug;
            } catch (IllegalArgumentException failure) {
                errors.reject("topic.invalid", failure.getMessage());
            }
        }
        populateTopicForm(topicPage, form, model);
        return "admin/home/topic-form";
    }

    private void requireEditor() {
        if (!editor.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private HomeTopicPage requireTopicPage(String slug) {
        if (!homeTopics.databaseReady()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return homeTopics.findForAdmin(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateTopicForm(HomeTopicPage topicPage, HomeTopicForm form, Model model) {
        model.addAttribute("topicPage", topicPage);
        model.addAttribute("form", form);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        model.addAttribute("articleSuggestions", editorial.browse(Module.ARTICLE, "", null, 1).items());
    }
}
