package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.config.SecurityConfig;
import vn.edu.lucngan.dto.CustomerRegisterForm;
import vn.edu.lucngan.service.CustomerAccountService;

@Controller
public class CustomerAuthController {
    private final CustomerAccountService customers;

    @Autowired
    public CustomerAuthController(CustomerAccountService customers) {
        this.customers = customers;
    }

    @GetMapping("/dang-nhap")
    public String login(@RequestParam(name = "next", defaultValue = "") String next,
                        Authentication authentication,
                        Model model) {
        String safeNext = safeLocalNext(next);
        if (isSignedIn(authentication)) {
            return "redirect:" + (!safeNext.isEmpty() ? safeNext : "/tai-khoan");
        }
        model.addAttribute("accountsAvailable", customers.available());
        model.addAttribute("next", safeNext);
        model.addAttribute("nextBookingHint", safeNext.startsWith("/dat-tour") || safeNext.startsWith("/dang-ky-tham-quan"));
        return "auth/login";
    }

    @GetMapping("/dang-ky")
    public String registerPage(@RequestParam(name = "next", defaultValue = "") String next,
                               Authentication authentication,
                               Model model) {
        String safeNext = safeLocalNext(next);
        if (isSignedIn(authentication)) {
            return "redirect:" + (!safeNext.isEmpty() ? safeNext : "/tai-khoan");
        }
        model.addAttribute("form", CustomerRegisterForm.empty());
        model.addAttribute("accountsAvailable", customers.available());
        model.addAttribute("next", safeNext);
        return "auth/register";
    }

    @PostMapping("/dang-ky")
    public String register(@RequestParam(name = "next", defaultValue = "") String next,
                           @Valid @ModelAttribute("form") CustomerRegisterForm form,
                           BindingResult errors,
                           Authentication authentication,
                           Model model,
                           RedirectAttributes flash) {
        String safeNext = safeLocalNext(next);
        if (isSignedIn(authentication)) {
            return "redirect:" + (!safeNext.isEmpty() ? safeNext : "/tai-khoan");
        }
        model.addAttribute("accountsAvailable", customers.available());
        model.addAttribute("next", safeNext);
        if (!errors.hasErrors()) {
            try {
                customers.register(form);
                flash.addFlashAttribute("registeredEmail", form.email());
                if (!safeNext.isEmpty()) {
                    return "redirect:/dang-nhap?registered&next="
                            + URLEncoder.encode(safeNext, StandardCharsets.UTF_8);
                }
                return "redirect:/dang-nhap?registered";
            } catch (CustomerAccountService.InvalidRegistration exception) {
                errors.rejectValue(exception.field(), "register." + exception.field(), exception.getMessage());
                model.addAttribute("errorMessage", exception.getMessage());
            } catch (IllegalArgumentException | IllegalStateException exception) {
                errors.reject("register.error", exception.getMessage());
                model.addAttribute("errorMessage", exception.getMessage());
            }
        }
        return "auth/register";
    }

    private static boolean isSignedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private static String safeLocalNext(String next) {
        String safe = SecurityConfig.safeLocalNext(next);
        return safe == null ? "" : safe;
    }

    @GetMapping({"/dang-xuat", "/logout"})
    public String logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/dang-nhap?logout";
    }

    @PostMapping({"/dang-xuat", "/logout"})
    public String postLogout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/dang-nhap?logout";
    }
}
