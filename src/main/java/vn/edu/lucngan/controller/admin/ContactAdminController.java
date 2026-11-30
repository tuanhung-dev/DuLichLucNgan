package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Arrays;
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
import vn.edu.lucngan.dto.ContactInfo;
import vn.edu.lucngan.dto.ContactMessage;
import vn.edu.lucngan.service.AdminAccountService;
import vn.edu.lucngan.service.ContactService;

@Controller
@RequestMapping("/admin/lien-he")
public class ContactAdminController {
    private static final String ROOT = "redirect:/admin/lien-he";
    private final ContactService contacts;
    private final AdminAccountService accounts;

    public ContactAdminController(ContactService contacts, AdminAccountService accounts) {
        this.contacts = contacts;
        this.accounts = accounts;
    }

    @GetMapping
    public String inbox(@RequestParam(name = "loc", defaultValue = "new") String filter,
                        @RequestParam(name = "nguon", defaultValue = "") String type,
                        @RequestParam(name = "q", defaultValue = "") String query,
                        @RequestParam(name = "trang", defaultValue = "1") int page,
                        Principal principal, Model model) {
        boolean ready = contacts.adminAvailable();
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", contacts.databaseReady());
        if (ready) {
            accounts.requireActiveStaffId(principal.getName());
            query = query.strip();
            if (query.length() > 120) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            var source = Arrays.stream(ContactMessage.Source.values()).filter(item -> item.name().equals(type))
                    .findFirst().orElse(null);
            var view = ContactService.view(filter);
            model.addAttribute("view", view);
            model.addAttribute("chosenSource", source == null ? "" : source.name());
            model.addAttribute("sources", ContactMessage.Source.values());
            model.addAttribute("query", query);
            model.addAttribute("results", contacts.inbox(view, source, query, page));
        }
        return "admin/contact/index";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") long id, Principal principal, Model model) {
        require(contacts.adminAvailable());
        accounts.requireActiveStaffId(principal.getName());
        model.addAttribute("message", contacts.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "admin/contact/detail";
    }

    @PostMapping("/{id}/xu-ly")
    public String process(@PathVariable("id") long id, Principal principal, RedirectAttributes flash) {
        require(contacts.adminAvailable());
        return result(id, flash, contacts.process(id, principal.getName(), null), "Đã đánh dấu xử lý.");
    }

    @PostMapping("/{id}/luu-tru")
    public String archive(@PathVariable("id") long id, Principal principal, RedirectAttributes flash) {
        require(contacts.adminAvailable());
        return result(id, flash, contacts.archive(id, principal.getName(), null), "Đã lưu trữ tin nhắn.");
    }

    @GetMapping("/cau-hinh")
    public String settings(Principal principal, Model model) {
        require(contacts.settingsAvailable());
        accounts.requireActiveStaffId(principal.getName());
        model.addAttribute("form", contacts.info());
        return "admin/contact/settings";
    }

    @PostMapping("/cau-hinh")
    public String saveSettings(@Valid @ModelAttribute("form") ContactInfo form, BindingResult errors,
                               Principal principal, RedirectAttributes flash) {
        require(contacts.settingsAvailable());
        accounts.requireActiveStaffId(principal.getName());
        if (!errors.hasErrors()) {
            try {
                contacts.saveInfo(form, principal.getName());
                flash.addFlashAttribute("notice", "Đã cập nhật thông tin liên hệ công khai.");
                return ROOT + "/cau-hinh";
            } catch (ContactService.InvalidField invalid) {
                errors.rejectValue(invalid.field(), "contact.invalid", invalid.getMessage());
            }
        }
        return "admin/contact/settings";
    }

    private static void require(boolean ready) {
        if (!ready) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static String result(long id, RedirectAttributes flash, boolean changed, String success) {
        flash.addFlashAttribute(changed ? "notice" : "error",
                changed ? success : "Tin nhắn đã được cập nhật. Hãy kiểm tra trạng thái hiện tại.");
        return ROOT + "/" + id;
    }
}
