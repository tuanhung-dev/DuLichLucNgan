package vn.edu.lucngan.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.CustomerProfile;
import vn.edu.lucngan.dto.CustomerProfileForm;
import vn.edu.lucngan.dto.CustomerRegisterForm;
import vn.edu.lucngan.entity.SessionSlot;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.CustomerAccountRepository;

@Service
public class CustomerAccountService {
    private static final Map<String, CustomerProfile> PREVIEW_PROFILES = new ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicLong PREVIEW_USER_SEQ = new java.util.concurrent.atomic.AtomicLong(100);

    public static void resetPreviewProfiles() {
        PREVIEW_PROFILES.clear();
        PREVIEW_USER_SEQ.set(100);
    }

    private final CustomerAccountRepository customers;
    private final AdminAccountRepository accounts;
    private final PasswordEncoder encoder;

    @Autowired
    public CustomerAccountService(CustomerAccountRepository customers,
                                  AdminAccountRepository accounts,
                                  PasswordEncoder encoder) {
        this.customers = customers;
        this.accounts = accounts;
        this.encoder = encoder;
    }

    public boolean available() {
        return customers.available();
    }

    public Optional<CustomerProfile> findProfile(String email) {
        String normalized = normalizeEmail(email);
        if (normalized.isEmpty()) {
            return Optional.empty();
        }
        if (!customers.available()) {
            return Optional.ofNullable(PREVIEW_PROFILES.get(normalized)).filter(CustomerProfile::enabled);
        }
        return customers.findByEmail(normalized).filter(CustomerProfile::enabled);
    }

    public Optional<Long> resolveActiveUserId(String email) {
        String normalized = normalizeEmail(email);
        if (normalized.isEmpty()) {
            return Optional.empty();
        }
        if (!customers.available()) {
            var profile = PREVIEW_PROFILES.get(normalized);
            return profile != null && profile.enabled() ? Optional.of(profile.id()) : Optional.empty();
        }
        return customers.findActiveUserIdByEmail(normalized);
    }

    @Transactional
    public long register(CustomerRegisterForm form) {
        if (form.name().isBlank()) {
            throw invalidField("name", "Vui lòng nhập họ và tên.");
        }
        String email = normalizeEmail(form.email());
        if (email.isEmpty() || email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw invalidField("email", "Email chưa đúng định dạng.");
        }
        String cleanPhone = normalizePhoneForField(form.phone(), true);
        if (!validSimplePassword(form.password())) {
            throw invalidField("password", "Mật khẩu phải từ 6 đến 72 ký tự.");
        }
        if (!form.password().equals(form.confirmation())) {
            throw invalidField("confirmation", "Xác nhận mật khẩu chưa khớp.");
        }

        if (!customers.available()) {
            if (PREVIEW_PROFILES.containsKey(email) || accounts.find(email).isPresent()) {
                throw invalidField("email", "Email này đã được đăng ký tài khoản.");
            }
            long userId = PREVIEW_USER_SEQ.incrementAndGet();
            String hash = encoder.encode(form.password());
            accounts.registerPreviewAccount(userId, form.name(), email, cleanPhone, hash, "USER");
            PREVIEW_PROFILES.put(email, new CustomerProfile(
                    userId, form.name(), email, cleanPhone, "USER",
                    true, SessionSlot.MORNING, false, ""));
            BookingService.linkDemoBookingsToCustomer(email, userId);
            return userId;
        }

        if (customers.emailExists(email)) {
            throw invalidField("email", "Email này đã được đăng ký tài khoản.");
        }
        String hash = encoder.encode(form.password());
        try {
            return customers.registerCustomer(form.name(), email, cleanPhone, hash);
        } catch (DataIntegrityViolationException duplicate) {
            throw invalidField("email", "Email này đã được đăng ký tài khoản.");
        }
    }

    @Transactional
    public void updateProfile(String email, CustomerProfileForm form) {
        var current = findProfile(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản đang hoạt động."));
        if (form.name().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên.");
        }
        String cleanPhone = normalizePhone(form.phone(), false);
        var normalizedForm = new CustomerProfileForm(
                form.name(),
                cleanPhone,
                form.preferredSlot() == null ? SessionSlot.MORNING : form.preferredSlot(),
                form.defaultPrivate(),
                form.defaultNote()
        );
        if (!customers.available()) {
            PREVIEW_PROFILES.put(current.email(), new CustomerProfile(
                    current.id(), normalizedForm.name(), current.email(), normalizedForm.phone(),
                    current.role(), current.enabled(), normalizedForm.preferredSlot(),
                    normalizedForm.defaultPrivate(), normalizedForm.defaultNote()));
            return;
        }
        if (customers.updateProfile(current.id(), normalizedForm) != 1) {
            throw new IllegalArgumentException("Không thể cập nhật thông tin tài khoản lúc này.");
        }
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String nextPassword, String confirmation) {
        String normalizedEmail = normalizeEmail(email);
        var account = accounts.find(normalizedEmail)
                .filter(AdminAccountRepository.Account::enabled)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không khả dụng."));
        if (currentPassword == null || !encoder.matches(currentPassword, account.passwordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại chưa đúng.");
        }
        if (!validSimplePassword(nextPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        if (!nextPassword.equals(confirmation)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới chưa khớp.");
        }
        if (!customers.available()) {
            accounts.registerPreviewAccount(normalizedEmail, encoder.encode(nextPassword), account.role());
            return;
        }
        if (customers.changePassword(normalizedEmail, encoder.encode(nextPassword)) != 1) {
            throw new IllegalArgumentException("Không thể đổi mật khẩu lúc này.");
        }
    }

    private static boolean validSimplePassword(String password) {
        return password != null && !password.isBlank() && password.length() >= 6
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    static String normalizePhone(String raw, boolean required) {
        String value = raw == null ? "" : raw.strip();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Vui lòng nhập số điện thoại liên hệ.");
            }
            return "";
        }
        String digits = value.replaceAll("[^0-9]", "");
        if (!value.matches("\\+?[0-9(). -]+") || digits.length() < 8 || digits.length() > 15) {
            throw new IllegalArgumentException("Số điện thoại cần 8–15 chữ số.");
        }
        return value.startsWith("+") ? "+" + digits : digits;
    }

    private static String normalizePhoneForField(String raw, boolean required) {
        try {
            return normalizePhone(raw, required);
        } catch (IllegalArgumentException exception) {
            throw invalidField("phone", exception.getMessage());
        }
    }

    private static InvalidRegistration invalidField(String field, String message) {
        return new InvalidRegistration(field, message);
    }

    public static class InvalidRegistration extends IllegalArgumentException {
        private final String field;

        public InvalidRegistration(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() {
            return field;
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
