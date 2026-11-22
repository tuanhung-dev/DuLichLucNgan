package vn.edu.lucngan.service;

import java.nio.charset.StandardCharsets;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.repository.AdminAccountRepository;

@Service
public class AdminAccountService {
    private final AdminAccountRepository repository;
    private final PasswordEncoder encoder;

    public AdminAccountService(AdminAccountRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public static boolean validPassword(String password) {
        return password != null && !password.isBlank() && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public long requireActiveAdmin(String email) {
        return repository.activeAdminId(email).orElseThrow(() -> new AccessDeniedException("Quyền quản trị đã thay đổi."));
    }

    public void changePassword(String email, String current, String next, String confirmation) {
        if (!validPassword(next) || !next.equals(confirmation)) {
            throw new IllegalArgumentException("Nhập mật khẩu mới từ 8 ký tự, tối đa 72 byte và xác nhận trùng khớp.");
        }
        var account = repository.find(email)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản quản trị không còn khả dụng."));
        if (current.getBytes(StandardCharsets.UTF_8).length > 72 || !encoder.matches(current, account.passwordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại chưa chính xác.");
        }
        if (repository.changePassword(account.email(), account.passwordHash(), encoder.encode(next)) == 0) {
            throw new IllegalArgumentException("Tài khoản đã thay đổi. Hãy đăng nhập lại và thử lại.");
        }
    }
}
