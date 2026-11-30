package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Arrays;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.AccountForm;
import vn.edu.lucngan.dto.ManagedAccount;
import vn.edu.lucngan.service.AccountManagementService;
import vn.edu.lucngan.service.AdminAccountService;

@Controller
@RequestMapping("/admin/tai-khoan")
public class AccountManagementController {
    private static final String ROOT = "redirect:/admin/tai-khoan";
    private final AccountManagementService management;
    private final AdminAccountService accounts;

    public AccountManagementController(AccountManagementService management, AdminAccountService accounts) {
        this.management = management;
        this.accounts = accounts;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String query,
                       @RequestParam(name = "vaiTro", defaultValue = "") String role,
                       @RequestParam(name = "trangThai", defaultValue = "") String state,
                       @RequestParam(name = "trang", defaultValue = "1") int page,
                       Principal principal, Model model) {
        boolean ready = management.available();
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", management.databaseReady());
        if (ready) {
            accounts.requireActiveAdmin(principal.getName());
            query = query.strip();
            if (query.length() > 120) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            var selected = Arrays.stream(ManagedAccount.Role.values()).filter(option -> option.name().equals(role))
                    .findFirst().orElse(null);
            String chosenState = "enabled".equals(state) || "disabled".equals(state) ? state : "";
            model.addAttribute("query", query);
            model.addAttribute("roles", ManagedAccount.Role.values());
            model.addAttribute("role", selected == null ? "" : selected.name());
            model.addAttribute("state", chosenState);
            model.addAttribute("guideProfileReady", management.guideProfileAvailable());
            model.addAttribute("results", management.list(query, selected, chosenState, page));
        }
        return "admin/accounts/index";
    }

    @GetMapping("/moi")
    public String newAccount(Principal principal, Model model) {
        requireReady();
        accounts.requireActiveAdmin(principal.getName());
        model.addAttribute("form", AccountForm.empty());
        return form(null, principal, model);
    }

    @PostMapping("/moi")
    public String create(@Valid @ModelAttribute("form") AccountForm form, BindingResult errors,
                         @RequestParam(name = "password", defaultValue = "") String password,
                         @RequestParam(name = "confirmation", defaultValue = "") String confirmation,
                         Principal principal, Model model, RedirectAttributes flash) {
        requireReady();
        accounts.requireActiveAdmin(principal.getName());
        if (!errors.hasErrors()) {
            try {
                long id = management.create(form, password, confirmation, principal.getName());
                flash.addFlashAttribute("notice", "Đã tạo tài khoản.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException duplicate) {
                errors.rejectValue("email", "account.email", "Email đã được sử dụng.");
            } catch (IllegalArgumentException invalid) {
                errors.reject("account.invalid", invalid.getMessage());
            }
        }
        return form(null, principal, model);
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") long id, Principal principal, Model model) {
        var account = current(id, principal);
        model.addAttribute("form", AccountForm.from(account));
        return form(account, principal, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") long id, @RequestParam("revision") int revision,
                         @Valid @ModelAttribute("form") AccountForm form, BindingResult errors,
                         Principal principal, Model model, RedirectAttributes flash) {
        var account = current(id, principal);
        if (!errors.hasErrors()) {
            try {
                management.update(id, revision, form, principal.getName());
                flash.addFlashAttribute("notice", "Đã cập nhật tài khoản.");
                return ROOT + "/" + id;
            } catch (DuplicateKeyException duplicate) {
                errors.rejectValue("email", "account.email", "Email đã được sử dụng.");
            } catch (OptimisticLockingFailureException conflict) {
                flash.addFlashAttribute("error", conflict.getMessage());
                return ROOT + "/" + id;
            } catch (IllegalArgumentException invalid) {
                errors.reject("account.invalid", invalid.getMessage());
            }
        }
        model.addAttribute("submittedRevision", revision);
        return form(account, principal, model);
    }

    @PostMapping("/{id}/dat-lai-mat-khau")
    public String reset(@PathVariable("id") long id, @RequestParam("revision") int revision,
                        @RequestParam("password") String password, @RequestParam("confirmation") String confirmation,
                        Principal principal, RedirectAttributes flash) {
        requireReady();
        try {
            management.reset(id, revision, password, confirmation, principal.getName());
            flash.addFlashAttribute("notice", "Đã đặt lại mật khẩu. Tài khoản cần đăng nhập lại.");
        } catch (OptimisticLockingFailureException | IllegalArgumentException invalid) {
            flash.addFlashAttribute("error", invalid.getMessage());
        }
        return ROOT + "/" + id;
    }

    private String form(ManagedAccount account, Principal principal, Model model) {
        model.addAttribute("account", account);
        model.addAttribute("self", account != null && account.email().equalsIgnoreCase(principal.getName()));
        model.addAttribute("roles", ManagedAccount.Role.values());
        model.addAttribute("guideProfileReady", management.guideProfileAvailable());
        return "admin/accounts/form";
    }

    private ManagedAccount current(long id, Principal principal) {
        requireReady();
        accounts.requireActiveAdmin(principal.getName());
        return management.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireReady() {
        if (!management.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
