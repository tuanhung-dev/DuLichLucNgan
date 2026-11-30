package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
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
import vn.edu.lucngan.dto.ArticleTopicForm;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.ArticleTopicCatalog;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SpecialtyCatalog;

@Controller
@RequestMapping("/admin/{section:bai-viet|thu-vien}")
public class EditorialAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(EditorialAdminController.class);
    private static final String FORM_VIEW = "admin/editorial/form";
    private final EditorialService editor;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final ArticleTopicCatalog articleTopics;

    public EditorialAdminController(EditorialService editor, DestinationCatalog destinations,
                                    SpecialtyCatalog specialties, ArticleTopicCatalog articleTopics) {
        this.editor = editor;
        this.destinations = destinations;
        this.specialties = specialties;
        this.articleTopics = articleTopics;
    }

    @ModelAttribute("editorial")
    public Module module(@PathVariable("section") String section, Model model) {
        var module = Module.fromPath(section);
        model.addAttribute("isArticle", module == Module.ARTICLE);
        return module;
    }

    @GetMapping
    public String index(@ModelAttribute(binding = false, name = "editorial") Module module,
                        @RequestParam(name = "q", defaultValue = "") String query,
                        @RequestParam(name = "status", required = false) PublicationStatus status,
                        @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        boolean ready = editor.available(module);
        boolean databaseReady = editor.databaseReady(module);
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", databaseReady);
        if (ready) {
            String search = query.length() <= 120 ? query.strip() : query.substring(0, 120).strip();
            model.addAttribute("result", editor.manage(module, search, status, page));
            model.addAttribute("query", search);
            model.addAttribute("status", status);
        }
        return "admin/editorial/index";
    }

    @GetMapping("/chuyen-de")
    public String topics(@ModelAttribute(binding = false, name = "editorial") Module module, Model model) {
        requireArticleModule(module);
        boolean databaseReady = articleTopics.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        model.addAttribute("topics", articleTopics.allForAdmin());
        return "admin/editorial/topics";
    }

    @GetMapping("/chuyen-de/{slug}")
    public String editTopic(@ModelAttribute(binding = false, name = "editorial") Module module,
                            @PathVariable("slug") String slug, Model model) {
        var topicPage = requireTopicPage(module, slug);
        populateTopicForm(topicPage, ArticleTopicForm.from(topicPage), model);
        return "admin/editorial/topic-form";
    }

    @PostMapping("/chuyen-de/{slug}")
    public String saveTopic(@ModelAttribute(binding = false, name = "editorial") Module module,
                            @PathVariable("slug") String slug,
                            @Valid @ModelAttribute("form") ArticleTopicForm form,
                            BindingResult errors, Model model, RedirectAttributes flash) {
        var topicPage = requireTopicPage(module, slug);
        if (!errors.hasErrors()) {
            try {
                articleTopics.update(slug, form);
                flash.addFlashAttribute("notice", "Đã cập nhật trang thông tin cẩm nang.");
                return "redirect:/admin/bai-viet/chuyen-de/" + slug;
            } catch (IllegalArgumentException failure) {
                errors.reject("topic.invalid", failure.getMessage());
            }
        }
        populateTopicForm(topicPage, form, model);
        return "admin/editorial/topic-form";
    }

    @GetMapping("/moi")
    public String createForm(@ModelAttribute(binding = false, name = "editorial") Module module, Model model) {
        requireModule(module);
        model.addAttribute("form", new EditorialForm());
        prepareArticleLinks(module, model);
        return FORM_VIEW;
    }

    @PostMapping("/moi")
    public String create(@ModelAttribute(binding = false, name = "editorial") Module module,
                         @Valid @ModelAttribute("form") EditorialForm form, BindingResult errors,
                         @RequestParam(name = "image", required = false) MultipartFile image,
                         Model model, RedirectAttributes flash) {
        requireModule(module);
        if (!errors.hasErrors()) {
            try {
                long id = editor.create(module, form, image);
                flash.addFlashAttribute("notice", "Đã tạo bản nháp. Kiểm tra nội dung trước khi công bố.");
                return redirect(module, id);
            } catch (EditorialService.InvalidField failure) {
                errors.rejectValue(failure.field(), "invalid", failure.getMessage());
            } catch (DuplicateKeyException failure) {
                errors.rejectValue("slug", "duplicate", "Đường dẫn này đã được dùng. Nhập một đường dẫn khác.");
            } catch (IllegalArgumentException failure) {
                errors.reject("image.invalid", failure.getMessage());
            } catch (IOException failure) {
                LOGGER.warn("Could not store uploaded editorial image: {}", failure.getClass().getSimpleName());
                errors.reject("image.unavailable", "Chưa lưu được ảnh. Kiểm tra thư mục tải ảnh rồi thử lại.");
            }
        }
        prepareArticleLinks(module, model);
        return FORM_VIEW;
    }

    @GetMapping("/{id}")
    public String editForm(@ModelAttribute(binding = false, name = "editorial") Module module,
                           @PathVariable("id") long id, Model model) {
        var entry = requireEntry(module, id);
        model.addAttribute("entry", entry);
        model.addAttribute("form", EditorialForm.from(entry.editable()));
        prepareArticleLinks(module, model);
        return FORM_VIEW;
    }

    @PostMapping("/{id}/nhap")
    public String saveDraft(@ModelAttribute(binding = false, name = "editorial") Module module,
                            @PathVariable("id") long id, @RequestParam("revision") int revision,
                            @Valid @ModelAttribute("form") EditorialForm form, BindingResult errors,
                            @RequestParam(name = "image", required = false) MultipartFile image,
                            Model model, RedirectAttributes flash) {
        var entry = requireEntry(module, id);
        if (entry.revision() != revision) {
            return stale(module, id, flash, "Nội dung đã thay đổi. Trang đang hiển thị dữ liệu mới nhất.");
        }
        model.addAttribute("entry", entry);
        if (!errors.hasErrors()) {
            try {
                editor.saveDraft(entry, revision, form, image);
                flash.addFlashAttribute("notice", "Đã lưu bản nháp.");
                return redirect(module, id);
            } catch (EditorialService.StaleEntry failure) {
                return stale(module, id, flash, failure.getMessage());
            } catch (EditorialService.InvalidField failure) {
                errors.rejectValue(failure.field(), "invalid", failure.getMessage());
            } catch (IllegalArgumentException failure) {
                errors.reject("image.invalid", failure.getMessage());
            } catch (IOException failure) {
                LOGGER.warn("Could not store updated editorial image: {}", failure.getClass().getSimpleName());
                errors.reject("image.unavailable", "Chưa lưu được ảnh. Kiểm tra thư mục tải ảnh rồi thử lại.");
            }
        }
        prepareArticleLinks(module, model);
        return FORM_VIEW;
    }

    private void prepareArticleLinks(Module module, Model model) {
        if (module != Module.ARTICLE) {
            return;
        }
        model.addAttribute("richLinksAvailable", editor.richLinksAvailable(module));
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
    }

    @PostMapping("/{id}/cong-bo")
    public String publish(@ModelAttribute(binding = false, name = "editorial") Module module,
                          @PathVariable("id") long id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        var entry = requireEntry(module, id);
        if (entry.status() == PublicationStatus.PUBLISHED && entry.draft() == null && entry.revision() == revision) {
            flash.addFlashAttribute("notice", "Nội dung đã được công bố.");
        } else {
            try {
                editor.publish(entry, revision);
                flash.addFlashAttribute("notice", "Đã công bố trên website.");
            } catch (EditorialService.StaleEntry failure) {
                flash.addFlashAttribute("error", failure.getMessage());
            }
        }
        return redirect(module, id);
    }

    @PostMapping("/{id}/luu-tru")
    public String archive(@ModelAttribute(binding = false, name = "editorial") Module module,
                          @PathVariable("id") long id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        var entry = requireEntry(module, id);
        if (entry.status() == PublicationStatus.ARCHIVED && entry.revision() == revision) {
            flash.addFlashAttribute("notice", "Nội dung đã được đưa vào lưu trữ.");
        } else {
            try {
                editor.archive(entry, revision);
                flash.addFlashAttribute("notice", "Đã ẩn nội dung và đưa vào lưu trữ.");
            } catch (EditorialService.StaleEntry failure) {
                flash.addFlashAttribute("error", failure.getMessage());
            }
        }
        return redirect(module, id);
    }

    private static void requireArticleModule(Module module) {
        if (module != Module.ARTICLE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private ArticleTopicPage requireTopicPage(Module module, String slug) {
        requireArticleModule(module);
        if (!articleTopics.databaseReady()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return articleTopics.findForAdmin(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateTopicForm(ArticleTopicPage topicPage, ArticleTopicForm form, Model model) {
        model.addAttribute("topicPage", topicPage);
        model.addAttribute("form", form);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        model.addAttribute("articleSuggestions", editor.browse(Module.ARTICLE, "", null, 1).items());
    }

    private EditorialEntry requireEntry(Module module, long id) {
        requireModule(module);
        return editor.edit(module, id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireModule(Module module) {
        if (!editor.available(module)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static String stale(Module module, long id, RedirectAttributes flash, String message) {
        flash.addFlashAttribute("error", message);
        return redirect(module, id);
    }

    private static String redirect(Module module, long id) {
        return "redirect:" + module.adminPath() + "/" + id;
    }
}
