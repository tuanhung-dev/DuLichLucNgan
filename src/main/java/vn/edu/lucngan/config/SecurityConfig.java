package vn.edu.lucngan.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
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
    SecurityFilterChain websiteSecurity(HttpSecurity http, AdminAccountRepository accounts) throws Exception {
        return http
                .addFilterBefore(new AdminSessionFilter(accounts), AuthorizationFilter.class)
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/admin/login").permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .formLogin(form -> form.loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            var admin = authentication.getAuthorities().stream()
                                    .anyMatch(role -> "ROLE_ADMIN".equals(role.getAuthority()));
                            response.sendRedirect(request.getContextPath() + (admin ? "/admin" : "/"));
                        })
                        .permitAll())
                .logout(logout -> logout.logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout").permitAll())
                .build();
    }
}
