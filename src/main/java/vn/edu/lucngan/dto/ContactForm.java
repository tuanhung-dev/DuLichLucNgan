package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactForm(
        @NotBlank(message = "Nhập họ tên.") @Size(max = 120) String fullName,
        @NotBlank(message = "Nhập email.") @Email(message = "Email chưa đúng định dạng.") @Size(max = 254) String email,
        @Pattern(regexp = "[+0-9(). -]{0,24}", message = "Nhập số điện thoại hợp lệ.") String phone,
        @NotBlank(message = "Nhập tiêu đề.") @Size(max = 160) String subject,
        @NotBlank(message = "Nhập nội dung.") @Size(max = 1500) String message
) {
    public ContactForm {
        fullName = trim(fullName);
        email = trim(email);
        phone = trim(phone);
        subject = trim(subject);
        message = trim(message);
    }

    public static ContactForm empty() {
        return new ContactForm("", "", "", "", "");
    }

    private static String trim(String value) {
        return value == null ? "" : value.strip();
    }
}
