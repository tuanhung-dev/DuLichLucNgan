package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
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
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.EditorialService;

@Controller
@RequestMapping("/admin/thu-vien")
public class EditorialAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(EditorialAdminController.class);
    private static final String FORM_VIEW = "admin/editorial/form";
    private final EditorialService editor;

    public EditorialAdminController(EditorialService editor) {
        this.editor = editor;
    }

    @ModelAttribute("editorial")
    public Module module(Model model) {
        model.addAttribute("isArticle", false);
        return Module.GALLERY;
    }

    @GetMapping
    public String index(@RequestParam(name = "q", defaultValue = "") String query,
                        @RequestParam(name = "status", required = false) PublicationStatus status,
                        @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        var module = Module.GALLERY;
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

    @GetMapping("/moi")
    public String createForm(Model model) {
        requireModule(Module.GALLERY);
        model.addAttribute("form", new EditorialForm());
        return FORM_VIEW;
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") EditorialForm form, BindingResult errors,
                         @RequestParam(name = "image", required = false) MultipartFile image,
                         RedirectAttributes flash) {
        var module = Module.GALLERY;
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
        return FORM_VIEW;
    }

    @GetMapping("/{id:[0-9]+}")
    public String editForm(@PathVariable("id") long id, Model model) {
        var entry = requireEntry(Module.GALLERY, id);
        model.addAttribute("entry", entry);
        model.addAttribute("form", EditorialForm.from(entry.editable()));
        return FORM_VIEW;
    }

    @PostMapping("/{id:[0-9]+}/nhap")
    public String saveDraft(@PathVariable("id") long id, @RequestParam("revision") int revision,
                            @Valid @ModelAttribute("form") EditorialForm form, BindingResult errors,
                            @RequestParam(name = "image", required = false) MultipartFile image,
                            Model model, RedirectAttributes flash) {
        var module = Module.GALLERY;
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
        return FORM_VIEW;
    }

    @PostMapping("/{id:[0-9]+}/cong-bo")
    public String publish(@PathVariable("id") long id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        var module = Module.GALLERY;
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

    @PostMapping("/{id:[0-9]+}/luu-tru")
    public String archive(@PathVariable("id") long id, @RequestParam("revision") int revision, RedirectAttributes flash) {
        var module = Module.GALLERY;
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
