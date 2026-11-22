package vn.edu.lucngan.config;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import vn.edu.lucngan.repository.AdminAccountRepository.Account;

final class WebsitePrincipal extends User {
    private final int authVersion;
    private final String role;

    WebsitePrincipal(Account account) {
        super(account.email(), account.passwordHash(), account.enabled(), true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + account.role())));
        authVersion = account.authVersion();
        role = account.role();
    }

    boolean matches(Account account) {
        return account.enabled() && authVersion == account.authVersion() && role.equals(account.role());
    }
}
