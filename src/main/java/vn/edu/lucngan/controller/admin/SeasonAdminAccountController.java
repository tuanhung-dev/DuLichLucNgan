package vn.edu.lucngan.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.service.AdminAccountService;

@Controller
public class SeasonAdminAccountController {
    private final AdminAccountRepository repository;
    private final AdminAccountService accounts;

    public SeasonAdminAccountController(AdminAccountRepository repository, AdminAccountService accounts) {
        this.repository = repository;
        this.accounts = accounts;
    }

    @GetMapping("/admin/login")
    public String login(Model model, Principal principal) {
        if (principal instanceof Authentication session
                && session.getAuthorities().stream().anyMatch(role ->
                "ROLE_ADMIN".equals(role.getAuthority()) || "ROLE_OPERATOR".equals(role.getAuthority()))) {
            return "redirect:/admin";
        }
        model.addAttribute("accountsAvailable", repository.available());
        return "admin/season/login";
    }

    @GetMapping({"/admin/tai-khoan/mat-khau", "/admin/mua-vai-chin/mat-khau"})
    public String password() {
        return "admin/season/password";
    }

    @PostMapping({"/admin/tai-khoan/mat-khau", "/admin/mua-vai-chin/mat-khau"})
    public String changePassword(@RequestParam("current") String current,
                                 @RequestParam("next") String next,
                                 @RequestParam("confirmation") String confirmation,
                                 Authentication authentication, HttpServletRequest request,
                                 HttpServletResponse response, RedirectAttributes flash) {
        try {
            accounts.changePassword(authentication.getName(), current, next, confirmation);
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/tai-khoan/mat-khau";
        }

        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/admin/login?changed";
    }

    @GetMapping({"/admin/logout", "/admin/dang-xuat"})
    public String logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/admin/login?logout";
    }

    @PostMapping({"/admin/logout", "/admin/dang-xuat"})
    public String postLogout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/admin/login?logout";
    }
}
