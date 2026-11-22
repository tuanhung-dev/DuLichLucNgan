package vn.edu.lucngan.config;

import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import vn.edu.lucngan.repository.AdminAccountRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminSessionFilterTest {
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsOldAdminSessionAfterPasswordOrAccessChange() throws Exception {
        var repo = mock(AdminAccountRepository.class);
        var old = new AdminAccountRepository.Account("admin@example.org", "hash", "ADMIN", true, 2);
        var principal = new WebsitePrincipal(old);
        var authentication = UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(repo.find(old.email())).thenReturn(Optional.of(
                new AdminAccountRepository.Account(old.email(), "hash2", "ADMIN", true, 3)));
        var request = new MockHttpServletRequest("GET", "/admin");
        var response = new MockHttpServletResponse();

        new AdminSessionFilter(repo).doFilter(request, response, new MockFilterChain());

        assertThat(response.getRedirectedUrl()).isEqualTo("/admin/login?sessionExpired");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
