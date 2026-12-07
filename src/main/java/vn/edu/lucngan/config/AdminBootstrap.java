package vn.edu.lucngan.config;

import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.service.AdminAccountService;

@Component
@Profile("sqlserver")
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final String DEFAULT_ADMIN_EMAIL = "admin@lucngan.vn";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin123";

    private final AdminAccountRepository repository;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminBootstrap(AdminAccountRepository repository, PasswordEncoder encoder,
                          @Value("${APP_ADMIN_EMAIL:}") String email,
                          @Value("${APP_ADMIN_PASSWORD:}") String password) {
        this.repository = repository;
        this.encoder = encoder;
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.available()) {
            LOGGER.warn("Season admin setup requires database/07_season_editor.sql.");
            return;
        }
        if (email.isBlank() && password.isBlank()) {
            String defaultHash = encoder.encode(DEFAULT_ADMIN_PASSWORD);
            if (repository.repairPasswordIfInvalid(DEFAULT_ADMIN_EMAIL, defaultHash) > 0) {
                LOGGER.warn("Repaired invalid password hash for default admin account ({}).", DEFAULT_ADMIN_EMAIL);
            }
            if (!repository.adminExists() && repository.bootstrap(DEFAULT_ADMIN_EMAIL, defaultHash) == 1) {
                LOGGER.info("Default admin account initialized ({}).", DEFAULT_ADMIN_EMAIL);
            }
            return;
        }
        if (repository.adminExists()) {
            return;
        }
        if (email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || !AdminAccountService.validPassword(password)) {
            LOGGER.warn("Set a valid APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD to initialize the admin account.");
            return;
        }
        if (repository.bootstrap(email, encoder.encode(password)) == 1) {
            LOGGER.info("Initial admin account created.");
        } else {
            LOGGER.warn("Initial admin account was not created. Check existing users.");
        }
    }
}
