package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.edu.lucngan.service.CustomerAccountService;
import vn.edu.lucngan.service.SeoHelper;

@ControllerAdvice
public class PublicShellAdvice {
    private final ObjectProvider<CustomerAccountService> customersProvider;

    public PublicShellAdvice(ObjectProvider<CustomerAccountService> customersProvider) {
        this.customersProvider = customersProvider;
    }

    @ModelAttribute("siteBaseUrl")
    public String siteBaseUrl(HttpServletRequest request) {
        return SeoHelper.baseUrl(request);
    }

    @ModelAttribute("canonicalUrl")
    public String canonicalUrl(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String base = SeoHelper.baseUrl(request);
        String ctx = request.getContextPath() == null ? "" : request.getContextPath();
        String uri = request.getRequestURI() == null ? "/" : request.getRequestURI();
        String relative = (!ctx.isEmpty() && uri.startsWith(ctx)) ? uri.substring(ctx.length()) : uri;
        return SeoHelper.absoluteUrl(base, relative.isEmpty() ? "/" : relative);
    }

    @ModelAttribute("currentVisitor")
    public VisitorSummary currentVisitor(Authentication authentication, Principal principal, HttpServletRequest request) {
        if (request != null && request.getRequestURI().startsWith(request.getContextPath() + "/admin")) {
            return null;
        }
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken || principal == null) {
            return null;
        }
        String email = principal.getName();
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority())
                        || "ROLE_OPERATOR".equals(auth.getAuthority()));
        boolean customer = authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_USER".equals(auth.getAuthority()));
        String displayName = email;
        var customers = customersProvider.getIfAvailable();
        if (customers != null) {
            try {
                displayName = customers.findProfile(email)
                        .map(profile -> profile.name())
                        .orElse(email);
            } catch (RuntimeException ignored) {
                // Keep header rendering resilient.
            }
        }
        return new VisitorSummary(displayName, email, customer, staff, 0);
    }

    public record VisitorSummary(String name, String email, boolean customerRole, boolean staffRole, int unreadCount) {
        public VisitorSummary(String name, String email, boolean customerRole, boolean staffRole) {
            this(name, email, customerRole, staffRole, 0);
        }
    }
}
