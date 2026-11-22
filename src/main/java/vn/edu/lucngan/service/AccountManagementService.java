package vn.edu.lucngan.service;

import java.util.Optional;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.AccountForm;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.ManagedAccount;
import vn.edu.lucngan.repository.AdminAccountRepository;

@Service
public class AccountManagementService {
    private final AdminAccountRepository repository;
    private final AdminAccountService accounts;
    private final PasswordEncoder encoder;

    public AccountManagementService(AdminAccountRepository repository, AdminAccountService accounts, PasswordEncoder encoder) {
        this.repository = repository;
        this.accounts = accounts;
        this.encoder = encoder;
    }

    public boolean available() { return repository.managementAvailable(); }

    public CatalogPage<ManagedAccount> list(String query, ManagedAccount.Role role, String state, int page) {
        var normalized = SpecialtyCatalog.normalize(query);
        var matches = repository.managed().stream()
                .filter(user -> role == null || role == user.role())
                .filter(user -> switch (state) {
                    case "enabled" -> user.enabled();
                    case "disabled" -> !user.enabled();
                    default -> true;
                })
                .filter(user -> SpecialtyCatalog.normalize(user.name() + " " + user.email()).contains(normalized))
                .toList();
        return CatalogPage.from(matches, page, 12);
    }

    public Optional<ManagedAccount> find(long id) {
        return repository.managed(id);
    }

    @Transactional
    public long create(AccountForm form, String password, String confirmation, String operator) {
        requirePassword(password, confirmation);
        var hash = encoder.encode(password);
        repository.lockActiveAdmins();
        accounts.requireActiveAdmin(operator);
        return repository.create(form, hash);
    }

    @Transactional
    public void update(long id, int revision, AccountForm form, String operator) {
        var active = repository.lockActiveAdmins();
        accounts.requireActiveAdmin(operator);
        var current = current(id, revision);
        boolean dropsAdmin = form.role() != ManagedAccount.Role.ADMIN || !form.active();
        if (current.activeAdmin() && dropsAdmin && active.size() <= 1) {
            throw new IllegalArgumentException("Cần giữ ít nhất một quản trị viên đang hoạt động.");
        }
        boolean changedAccess = current.role() != form.role() || current.enabled() != form.active()
                || !current.email().equals(form.email());
        if (repository.update(current, form, changedAccess) != 1) {
            throw changed();
        }
    }

    @Transactional
    public void reset(long id, int revision, String password, String confirmation, String operator) {
        requirePassword(password, confirmation);
        var hash = encoder.encode(password);
        repository.lockActiveAdmins();
        if (accounts.requireActiveAdmin(operator) == id) {
            throw new IllegalArgumentException("Dùng mục Đổi mật khẩu để đổi mật khẩu của chính bạn.");
        }
        var current = current(id, revision);
        if (repository.resetPassword(current, hash) != 1) {
            throw changed();
        }
    }

    private ManagedAccount current(long id, int revision) {
        var account = find(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        if (account.revision() != revision) {
            throw changed();
        }
        return account;
    }

    private static void requirePassword(String password, String confirmation) {
        if (!AdminAccountService.validPassword(password) || !password.equals(confirmation)) {
            throw new IllegalArgumentException("Nhập mật khẩu từ 8 ký tự, tối đa 72 byte và xác nhận trùng khớp.");
        }
    }

    private static OptimisticLockingFailureException changed() {
        return new OptimisticLockingFailureException("Tài khoản vừa được cập nhật. Hãy tải lại trang rồi thử lại.");
    }
}
