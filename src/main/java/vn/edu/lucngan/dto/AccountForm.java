package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record AccountForm(
        @NotBlank(message = "Nhập tên hiển thị.") @Size(max = 120) String name,
        @NotBlank(message = "Nhập email.") @Email(message = "Email chưa đúng định dạng.") @Size(max = 254) String email,
        @NotNull(message = "Chọn vai trò.") ManagedAccount.Role role,
        Boolean enabled
) {
    public AccountForm {
        name = name == null ? "" : name.strip();
        email = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    public static AccountForm empty() {
        return new AccountForm("", "", ManagedAccount.Role.USER, true);
    }

    public static AccountForm from(ManagedAccount account) {
        return new AccountForm(account.name(), account.email(), account.role(), account.enabled());
    }

    public boolean active() { return Boolean.TRUE.equals(enabled); }
}
