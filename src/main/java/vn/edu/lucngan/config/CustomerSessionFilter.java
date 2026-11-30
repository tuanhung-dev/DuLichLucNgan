package vn.edu.lucngan.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.edu.lucngan.repository.AdminAccountRepository;

public class CustomerSessionFilter extends OncePerRequestFilter {
    private final AdminAccountRepository accounts;

    public CustomerSessionFilter(AdminAccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof WebsitePrincipal principal) {
            boolean valid = accounts.find(principal.getUsername())
                    .filter(principal::matches)
                    .isPresent();
            if (!valid) {
                var session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                SecurityContextHolder.clearContext();
                String path = request.getRequestURI();
                String context = request.getContextPath();
                if (path.startsWith(context + "/tai-khoan")) {
                    response.sendRedirect(context + "/dang-nhap?sessionExpired");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
