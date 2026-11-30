package vn.edu.lucngan.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.edu.lucngan.repository.AdminAccountRepository;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(AdminAccountRepository accounts) {
        return email -> accounts.find(email)
                .map(WebsitePrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Account unavailable"));
    }

    @Bean
    @org.springframework.core.annotation.Order(1)
    SecurityFilterChain adminSecurity(HttpSecurity http, AdminAccountRepository accounts) throws Exception {
        return http
                .securityMatcher("/admin", "/admin/**")
                .addFilterAfter(eagerCsrfFilter(), CsrfFilter.class)
                .addFilterBefore(new AdminSessionFilter(accounts), AuthorizationFilter.class)
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/admin/login", "/admin/logout", "/admin/dang-xuat").permitAll()
                        .requestMatchers("/admin/tai-khoan/mat-khau", "/admin/mua-vai-chin/mat-khau")
                        .hasAnyRole("ADMIN", "OPERATOR")
                        .requestMatchers("/admin/tai-khoan", "/admin/tai-khoan/**",
                                "/admin/khoa-tour", "/admin/khoa-tour/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/admin", "/admin/**").hasAnyRole("ADMIN", "OPERATOR")
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            var staff = authentication.getAuthorities().stream()
                                    .anyMatch(role -> "ROLE_ADMIN".equals(role.getAuthority())
                                            || "ROLE_OPERATOR".equals(role.getAuthority()));
                            response.sendRedirect(request.getContextPath() + (staff ? "/admin" : "/"));
                        })
                        .permitAll())
                .logout(logout -> logout
                        .logoutRequestMatcher(new org.springframework.security.web.util.matcher.OrRequestMatcher(
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/admin/logout"),
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/admin/dang-xuat"),
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/dang-xuat")
                        ))
                        .logoutSuccessUrl("/admin/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .build();
    }

    @Bean
    @org.springframework.core.annotation.Order(2)
    SecurityFilterChain publicSecurity(HttpSecurity http, AdminAccountRepository accounts) throws Exception {
        var requestCache = new org.springframework.security.web.savedrequest.HttpSessionRequestCache();
        return http
                .addFilterAfter(eagerCsrfFilter(), CsrfFilter.class)
                .addFilterBefore(new CustomerSessionFilter(accounts), AuthorizationFilter.class)
                .requestCache(cache -> cache.requestCache(requestCache))
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/dang-xuat", "/logout", "/admin/logout", "/admin/dang-xuat").permitAll()
                        .requestMatchers("/tai-khoan", "/tai-khoan/**").authenticated()
                        .anyRequest().permitAll())
                .formLogin(form -> form.loginPage("/dang-nhap")
                        .loginProcessingUrl("/dang-nhap")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            String next = safeLocalNext(request.getParameter("next"));
                            if (next != null) {
                                requestCache.removeRequest(request, response);
                                response.sendRedirect(request.getContextPath() + next);
                                return;
                            }
                            var saved = requestCache.getRequest(request, response);
                            if (saved != null) {
                                String redirectUrl = saved.getRedirectUrl();
                                if (redirectUrl != null && !redirectUrl.contains("/admin")) {
                                    requestCache.removeRequest(request, response);
                                    response.sendRedirect(redirectUrl);
                                    return;
                                }
                            }
                            boolean staff = authentication.getAuthorities().stream()
                                    .anyMatch(role -> "ROLE_ADMIN".equals(role.getAuthority())
                                            || "ROLE_OPERATOR".equals(role.getAuthority()));
                            response.sendRedirect(request.getContextPath() + (staff ? "/admin" : "/tai-khoan"));
                        })
                        .failureHandler((request, response, exception) -> {
                            String next = safeLocalNext(request.getParameter("next"));
                            if (next != null) {
                                response.sendRedirect(request.getContextPath() + "/dang-nhap?error&next="
                                        + java.net.URLEncoder.encode(next, java.nio.charset.StandardCharsets.UTF_8));
                            } else {
                                response.sendRedirect(request.getContextPath() + "/dang-nhap?error");
                            }
                        })
                        .permitAll())
                .logout(logout -> logout
                        .logoutRequestMatcher(new org.springframework.security.web.util.matcher.OrRequestMatcher(
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/dang-xuat"),
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/logout"),
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/admin/logout"),
                                new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/admin/dang-xuat")
                        ))
                        .logoutSuccessUrl("/dang-nhap?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .build();
    }

    public static String safeLocalNext(String next) {
        if (next == null) {
            return null;
        }
        String trimmed = next.strip();
        if (trimmed.isEmpty()
                || !trimmed.startsWith("/")
                || trimmed.startsWith("//")
                || trimmed.startsWith("/\\")
                || trimmed.contains("\\")
                || trimmed.contains("://")
                || trimmed.contains("\r")
                || trimmed.contains("\n")) {
            return null;
        }
        try {
            java.net.URI uri = java.net.URI.create(trimmed);
            if (uri.isAbsolute() || uri.getHost() != null || uri.getAuthority() != null) {
                return null;
            }
        } catch (IllegalArgumentException invalid) {
            return null;
        }
        if (trimmed.startsWith("/admin")) {
            return null;
        }
        return trimmed;
    }

    private static OncePerRequestFilter eagerCsrfFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                if ("GET".equalsIgnoreCase(request.getMethod())) {
                    String path = request.getRequestURI();
                    String ctx = request.getContextPath() == null ? "" : request.getContextPath();
                    String rel = (!ctx.isEmpty() && path.startsWith(ctx)) ? path.substring(ctx.length()) : path;
                    if (rel.equals("/dang-nhap")
                            || rel.equals("/dang-ky")
                            || rel.equals("/dat-tour")
                            || rel.equals("/dang-ky-tham-quan")
                            || rel.equals("/lien-he")
                            || rel.equals("/admin/login")
                            || rel.startsWith("/tai-khoan")
                            || rel.startsWith("/admin")) {
                        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
                        if (csrf != null) {
                            csrf.getToken();
                        }
                    }
                }
                chain.doFilter(request, response);
            }
        };
    }
}
