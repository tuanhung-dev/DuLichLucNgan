package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.FieldHubForm;
import vn.edu.lucngan.dto.ManagedFieldHub;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.FieldHubCatalog;
import vn.edu.lucngan.service.SpecialtyCatalog;

@Controller
@RequestMapping("/admin/htx")
public class FieldHubAdminController {
    private static final String ROOT = "redirect:/admin/htx";
    private final FieldHubCatalog hubs;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;

    public FieldHubAdminController(FieldHubCatalog hubs, DestinationCatalog destinations,
                                   SpecialtyCatalog specialties) {
        this.hubs = hubs;
        this.destinations = destinations;
        this.specialties = specialties;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "status", defaultValue = "") String status, Model model) {
        boolean databaseReady = hubs.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        var query = q.strip();
        if (query.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var filter = parseStatus(status);
        var all = hubs.allForAdmin("", Optional.empty());
        var filtered = hubs.allForAdmin(query, filter);
        long publishedCount = all.stream().filter(ManagedFieldHub::published).count();
        model.addAttribute("items", filtered);
        model.addAttribute("query", query);
        model.addAttribute("selectedStatus", filter.map(PublicationStatus::name).orElse(""));
        model.addAttribute("publishedCount", publishedCount);
        model.addAttribute("draftCount", all.size() - publishedCount);
        return "admin/fieldhubs/index";
    }

    @GetMapping("/moi")
    public String newItem(Model model) {
        model.addAttribute("form", FieldHubForm.empty());
        return renderForm(null, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") FieldHubForm form, BindingResult errors,
                         Model model, RedirectAttributes flash) {
        if (!errors.hasErrors()) {
            try {
                int id = hubs.create(form);
                flash.addFlashAttribute("notice",
                        form.getStatus() == PublicationStatus.PUBLISHED
                                ? "Đã tạo và công bố hồ sơ HTX / vùng nguyên liệu."
                                : "Đã tạo bản nháp HTX / vùng nguyên liệu. Kiểm tra kỹ rồi chọn Công bố.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException exception) {
                errors.rejectValue("slug", "fieldhub.slug", "Đường dẫn (slug) đã tồn tại. Hãy chọn slug khác.");
            } catch (IllegalArgumentException exception) {
                errors.reject("fieldhub.invalid", exception.getMessage());
            }
        }
        return renderForm(null, model);
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        var record = requireRecord(id);
        model.addAttribute("form", FieldHubForm.from(record));
        return renderForm(record, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") int id, @Valid @ModelAttribute("form") FieldHubForm form,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        var record = requireRecord(id);
        if (!errors.hasErrors()) {
            try {
                hubs.update(id, form);
                flash.addFlashAttribute("notice",
                        form.getStatus() == PublicationStatus.PUBLISHED
                                ? "Đã cập nhật và công bố hồ sơ HTX / vùng nguyên liệu."
                                : "Đã lưu bản nháp HTX / vùng nguyên liệu (đang ẩn trên trang công khai).");
                return ROOT + "/" + id;
            } catch (IllegalArgumentException exception) {
                errors.reject("fieldhub.invalid", exception.getMessage());
            }
        }
        return renderForm(record, model);
    }

    @PostMapping("/{id}/trang-thai")
    public String changeStatus(@PathVariable("id") int id,
                               @RequestParam("target") PublicationStatus target,
                               RedirectAttributes flash) {
        requireRecord(id);
        try {
            hubs.changeStatus(id, target);
            flash.addFlashAttribute("notice", target == PublicationStatus.PUBLISHED
                    ? "Đã công bố hồ sơ HTX lên cả trang Đặc sản và trang Địa điểm."
                    : "Đã chuyển hồ sơ HTX về Bản nháp (ẩn khỏi trang khách).");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT + "/" + id;
    }

    private String renderForm(ManagedFieldHub record, Model model) {
        model.addAttribute("record", record);
        model.addAttribute("statuses", List.of(PublicationStatus.DRAFT, PublicationStatus.PUBLISHED));
        model.addAttribute("destinationSuggestions", destinations.references());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
        return "admin/fieldhubs/form";
    }

    private ManagedFieldHub requireRecord(int id) {
        return hubs.findForAdmin(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static Optional<PublicationStatus> parseStatus(String raw) {
        if ("DRAFT".equals(raw)) {
            return Optional.of(PublicationStatus.DRAFT);
        }
        if ("PUBLISHED".equals(raw)) {
            return Optional.of(PublicationStatus.PUBLISHED);
        }
        return Optional.empty();
    }
}
