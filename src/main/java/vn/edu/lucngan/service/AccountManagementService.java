package vn.edu.lucngan.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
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
    private final AdminAuditService audit;

    public AccountManagementService(AdminAccountRepository repository, AdminAccountService accounts, PasswordEncoder encoder) {
        this(repository, accounts, encoder, null);
    }

    @Autowired
    public AccountManagementService(AdminAccountRepository repository, AdminAccountService accounts,
                                    PasswordEncoder encoder, AdminAuditService audit) {
        this.repository = repository;
        this.accounts = accounts;
        this.encoder = encoder;
        this.audit = audit;
    }

    public boolean available() {
        return true;
    }

    public boolean databaseReady() {
        return repository.managementAvailable();
    }

    public boolean guideProfileAvailable() {
        return repository.guideProfileAvailable();
    }

    public CatalogPage<ManagedAccount> list(String query, ManagedAccount.Role role, String state, int page) {
        var normalized = SpecialtyCatalog.normalize(query);
        var matches = repository.managed().stream()
                .filter(user -> role == null || role == user.role())
                .filter(user -> switch (state) {
                    case "enabled" -> user.enabled();
                    case "disabled" -> !user.enabled();
                    default -> true;
                })
                .filter(user -> SpecialtyCatalog.normalize(user.name() + " " + user.email()
                        + (user.phone() == null ? "" : " " + user.phone())).contains(normalized))
                .toList();
        return CatalogPage.from(matches, page, 12);
    }

    public Optional<ManagedAccount> find(long id) {
        return repository.managed(id);
    }

    @Transactional
    public long create(AccountForm form, String password, String confirmation, String operator) {
        requirePassword(password, confirmation);
        var normalizedForm = withNormalizedPhone(form);
        var hash = encoder.encode(password);
        repository.lockActiveAdmins();
        long actorId = accounts.requireActiveAdmin(operator);
        long createdId = repository.create(normalizedForm, hash);
        logAudit(actorId, operator, "ACCOUNT_CREATED", createdId, normalizedForm.email(),
                "Tạo tài khoản " + normalizedForm.email() + " với vai trò " + normalizedForm.role().label(),
                normalizedForm.guideEnabled() ? "Tham gia dẫn tour" : "Không dẫn tour");
        return createdId;
    }

    @Transactional
    public void update(long id, int revision, AccountForm form, String operator) {
        var active = repository.lockActiveAdmins();
        long actorId = accounts.requireActiveAdmin(operator);
        var normalizedForm = withNormalizedPhone(form);
        var current = current(id, revision);
        boolean dropsAdmin = normalizedForm.role() != ManagedAccount.Role.ADMIN || !normalizedForm.active();
        if (current.activeAdmin() && dropsAdmin && active.size() <= 1) {
            throw new IllegalArgumentException("Cần giữ ít nhất một Admin điều hành đang hoạt động.");
        }
        boolean changedAccess = current.role() != normalizedForm.role() || current.enabled() != normalizedForm.active()
                || !current.email().equals(normalizedForm.email());
        if (repository.update(current, normalizedForm, changedAccess) != 1) {
            throw changed();
        }
        logAudit(actorId, operator, "ACCOUNT_UPDATED", id, normalizedForm.email(),
                "Cập nhật tài khoản " + current.email() + " (" + current.role().name() + " → " + normalizedForm.role().name()
                        + ", " + (normalizedForm.active() ? "Hoạt động" : "Vô hiệu hóa") + ")",
                null);
    }

    @Transactional
    public void reset(long id, int revision, String password, String confirmation, String operator) {
        requirePassword(password, confirmation);
        var hash = encoder.encode(password);
        repository.lockActiveAdmins();
        long actorId = accounts.requireActiveAdmin(operator);
        if (actorId == id) {
            throw new IllegalArgumentException("Dùng mục Đổi mật khẩu để đổi mật khẩu của chính bạn.");
        }
        var current = current(id, revision);
        if (repository.resetPassword(current, hash) != 1) {
            throw changed();
        }
        logAudit(actorId, operator, "ACCOUNT_PASSWORD_RESET", id, current.email(),
                "Đặt lại mật khẩu cho tài khoản " + current.email(), null);
    }

    private ManagedAccount current(long id, int revision) {
        var account = find(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        if (account.revision() != revision) {
            throw changed();
        }
        return account;
    }

    private static AccountForm withNormalizedPhone(AccountForm form) {
        if (form.phone().isEmpty()) {
            return form;
        }
        String digits = form.phone().replaceAll("[^0-9]", "");
        if (!form.phone().matches("\\+?[0-9(). -]+") || digits.length() < 8 || digits.length() > 15) {
            throw new IllegalArgumentException("Số điện thoại cần 8–15 chữ số, có thể dùng dấu + ở đầu.");
        }
        String cleanPhone = form.phone().startsWith("+") ? "+" + digits : digits;
        return new AccountForm(form.name(), form.email(), form.role(), form.enabled(),
                cleanPhone, form.canGuide(), form.guideSpecialty());
    }

    private static void requirePassword(String password, String confirmation) {
        if (!AdminAccountService.validPassword(password) || !password.equals(confirmation)) {
            throw new IllegalArgumentException("Nhập mật khẩu từ 8 ký tự, tối đa 72 byte và xác nhận trùng khớp.");
        }
    }

    private static OptimisticLockingFailureException changed() {
        return new OptimisticLockingFailureException("Tài khoản vừa được cập nhật. Hãy tải lại trang rồi thử lại.");
    }

    private void logAudit(long actorId, String operator, String action, long targetId, String targetCode,
                          String summary, String detail) {
        if (audit != null) {
            audit.record(actorId, operator, ManagedAccount.Role.ADMIN.name(), action, "ACCOUNT",
                    targetId, targetCode, summary, detail);
        }
    }
}
