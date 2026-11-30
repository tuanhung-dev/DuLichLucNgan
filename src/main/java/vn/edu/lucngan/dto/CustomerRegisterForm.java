package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record CustomerRegisterForm(
        @NotBlank(message = "Vui lòng nhập họ và tên.")
        @Size(max = 120, message = "Họ và tên tối đa 120 ký tự.")
        String name,
        @NotBlank(message = "Vui lòng nhập email.")
        @Email(message = "Email chưa đúng định dạng.")
        @Size(max = 254, message = "Email tối đa 254 ký tự.")
        String email,
        @NotBlank(message = "Vui lòng nhập số điện thoại liên hệ.")
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự.")
        String phone,
        @NotBlank(message = "Vui lòng nhập mật khẩu.")
        String password,
        @NotBlank(message = "Vui lòng xác nhận lại mật khẩu.")
        String confirmation
) {
    public CustomerRegisterForm {
        name = name == null ? "" : name.strip();
        email = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        phone = phone == null ? "" : phone.strip();
        password = password == null ? "" : password;
        confirmation = confirmation == null ? "" : confirmation;
    }

    public static CustomerRegisterForm empty() {
        return new CustomerRegisterForm("", "", "", "", "");
    }
}
