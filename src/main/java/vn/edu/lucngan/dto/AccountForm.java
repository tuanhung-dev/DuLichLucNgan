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
        Boolean enabled,
        @Size(max = 32, message = "Số điện thoại tối đa 32 ký tự.") String phone,
        Boolean canGuide,
        @Size(max = 200, message = "Tuyến sở trường tối đa 200 ký tự.") String guideSpecialty
) {
    public AccountForm {
        name = name == null ? "" : name.strip();
        email = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        phone = phone == null ? "" : phone.strip();
        guideSpecialty = guideSpecialty == null ? "" : guideSpecialty.strip();
    }

    public AccountForm(String name, String email, ManagedAccount.Role role, Boolean enabled) {
        this(name, email, role, enabled, "", Boolean.TRUE, "");
    }

    public static AccountForm empty() {
        return new AccountForm("", "", ManagedAccount.Role.OPERATOR, true, "", true, "");
    }

    public static AccountForm from(ManagedAccount account) {
        return new AccountForm(account.name(), account.email(), account.role(), account.enabled(),
                account.phone(), account.canGuide(), account.guideSpecialty());
    }

    public boolean active() {
        return Boolean.TRUE.equals(enabled);
    }

    public boolean guideEnabled() {
        return role != null && role.staff() && (canGuide == null || Boolean.TRUE.equals(canGuide));
    }
}
