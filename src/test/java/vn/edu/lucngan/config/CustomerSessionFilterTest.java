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

class CustomerSessionFilterTest {
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void invalidatesStaleCustomerSessionAndRedirectsAccountRoutesToCustomerLogin() throws Exception {
        var repo = mock(AdminAccountRepository.class);
        var old = new AdminAccountRepository.Account("khach@example.org", "hash1", "USER", true, 1);
        var principal = new WebsitePrincipal(old);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
        when(repo.find(old.email())).thenReturn(Optional.of(
                new AdminAccountRepository.Account(old.email(), "hash2", "USER", true, 2)));

        var request = new MockHttpServletRequest("GET", "/tai-khoan");
        var response = new MockHttpServletResponse();

        new CustomerSessionFilter(repo).doFilter(request, response, new MockFilterChain());

        assertThat(response.getRedirectedUrl()).isEqualTo("/dang-nhap?sessionExpired");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
