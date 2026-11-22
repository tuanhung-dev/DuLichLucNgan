package vn.edu.lucngan.controller.admin;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.AboutSection;
import vn.edu.lucngan.service.SiteContentEditor;

@Controller
@RequestMapping("/admin/gioi-thieu")
public class AboutAdminController {
    private static final String REDIRECT = "redirect:/admin/gioi-thieu?muc=";
    private final SiteContentEditor editor;

    public AboutAdminController(SiteContentEditor editor) {
        this.editor = editor;
    }

    @GetMapping
    public String edit(@RequestParam(name = "muc", defaultValue = "HERO") AboutSection section, Model model) {
        boolean ready = editor.available();
        model.addAttribute("ready", ready);
        if (ready) {
            var published = editor.publicCopy(section.key());
            var draft = editor.draft(section.key());
            model.addAttribute("sections", AboutSection.values());
            model.addAttribute("section", section);
            model.addAttribute("published", published.orElse(null));
            model.addAttribute("hasDraft", draft.isPresent());
            model.addAttribute("copy", draft.orElseGet(() -> published.orElse(section.sample())));
        }
        return "admin/about/index";
    }

    @PostMapping("/{section}/nhap")
    public String draft(@PathVariable("section") AboutSection section,
                        @RequestParam("title") String title,
                        @RequestParam("description") String description,
                        RedirectAttributes flash) {
        requireEditor();
        if (title.isBlank() || title.length() > 160 || description.isBlank() || description.length() > 800) {
            flash.addFlashAttribute("error", "Nhập tiêu đề tối đa 160 ký tự và nội dung tối đa 800 ký tự.");
            flash.addFlashAttribute("draftTitle", title.length() <= 160 ? title : null);
            flash.addFlashAttribute("draftDescription", description.length() <= 800 ? description : null);
        } else {
            editor.saveDraft(section.key(), title, description);
            flash.addFlashAttribute("notice", "Đã lưu bản nháp.");
        }
        return REDIRECT + section.name();
    }

    @PostMapping("/{section}/cong-bo")
    public String publish(@PathVariable("section") AboutSection section, RedirectAttributes flash) {
        requireEditor();
        if (editor.publishDraft(section.key())) {
            flash.addFlashAttribute("notice", "Đã công bố nội dung trên trang Giới thiệu.");
        } else {
            flash.addFlashAttribute("error", "Hãy lưu bản nháp trước khi công bố.");
        }
        return REDIRECT + section.name();
    }

    private void requireEditor() {
        if (!editor.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
