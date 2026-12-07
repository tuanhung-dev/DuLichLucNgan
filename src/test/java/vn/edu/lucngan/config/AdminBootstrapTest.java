package vn.edu.lucngan.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import vn.edu.lucngan.repository.AdminAccountRepository;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapTest {
    @Test
    void initializesAndRepairsDefaultAdminWhenEnvNotConfigured() {
        var repo = mock(AdminAccountRepository.class);
        var encoder = new BCryptPasswordEncoder();
        when(repo.available()).thenReturn(true);
        when(repo.adminExists()).thenReturn(false);
        when(repo.repairPasswordIfInvalid(eq("admin@lucngan.vn"), argThat(hash -> encoder.matches("Admin123", hash))))
                .thenReturn(0);

        new AdminBootstrap(repo, encoder, "", "").run(new DefaultApplicationArguments());

        verify(repo).repairPasswordIfInvalid(eq("admin@lucngan.vn"), argThat(hash -> encoder.matches("Admin123", hash)));
        verify(repo).bootstrap(eq("admin@lucngan.vn"), argThat(hash -> encoder.matches("Admin123", hash)));
    }

    @Test
    void usesConfiguredCredentialsWhenProvided() {
        var repo = mock(AdminAccountRepository.class);
        var encoder = new BCryptPasswordEncoder();
        when(repo.available()).thenReturn(true);
        when(repo.adminExists()).thenReturn(false);

        new AdminBootstrap(repo, encoder, "quantri@example.com", "MatKhau123")
                .run(new DefaultApplicationArguments());

        verify(repo).bootstrap(eq("quantri@example.com"), argThat(hash -> encoder.matches("MatKhau123", hash)));
    }
}
