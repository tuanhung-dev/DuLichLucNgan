package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactInfo(
        @Size(max = 300) String address,
        @Pattern(regexp = "[+0-9(). -]{0,24}", message = "Nhập số điện thoại hợp lệ.") String phone,
        @Email(message = "Email chưa đúng định dạng.") @Size(max = 254) String email,
        @Size(max = 800) String facebook,
        @Size(max = 800) String zalo
) {
    public ContactInfo {
        address = trim(address);
        phone = trim(phone);
        email = trim(email);
        facebook = trim(facebook);
        zalo = trim(zalo);
    }

    public boolean configured() {
        return !address.isEmpty() || !phone.isEmpty() || !email.isEmpty() || !facebook.isEmpty() || !zalo.isEmpty();
    }

    public String phoneLink() {
        return phone.replaceAll("[^+0-9]", "");
    }

    private static String trim(String value) {
        return value == null ? "" : value.strip();
    }
}
