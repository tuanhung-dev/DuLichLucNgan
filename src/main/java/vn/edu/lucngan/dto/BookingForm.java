package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.edu.lucngan.entity.SessionSlot;

public record BookingForm(
        @Size(max = 110, message = "Lựa chọn tham quan không hợp lệ.") String target,
        @NotBlank(message = "Nhập họ và tên.") @Size(max = 120, message = "Họ tên tối đa 120 ký tự.") String fullName,
        @NotBlank(message = "Nhập số điện thoại.") @Size(max = 32, message = "Số điện thoại tối đa 32 ký tự.") String phone,
        @Email(message = "Email chưa đúng định dạng.") @Size(max = 254, message = "Email tối đa 254 ký tự.") String email,
        @NotBlank(message = "Chọn ngày tham quan.")
        @Pattern(regexp = "[0-9]{4}-[0-9]{2}-[0-9]{2}", message = "Ngày tham quan chưa đúng định dạng.") String visitDate,
        @NotNull(message = "Nhập số người.")
        @Min(value = 1, message = "Số người cần từ 1 trở lên.")
        @Max(value = 50, message = "Số người tối đa 50 khách mỗi đơn.")
        Integer groupSize,
        @Size(max = 1500, message = "Ghi chú tối đa 1.500 ký tự.") String note,
        @NotBlank(message = "Tải lại biểu mẫu rồi gửi yêu cầu.")
        @Pattern(regexp = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
                message = "Tải lại biểu mẫu rồi gửi yêu cầu.") String token,
        String sessionSlot
) {
    public BookingForm {
        target = trim(target);
        fullName = trim(fullName);
        phone = trim(phone);
        email = trim(email);
        visitDate = trim(visitDate);
        note = trim(note);
        token = trim(token);
        sessionSlot = "AFTERNOON".equalsIgnoreCase(trim(sessionSlot)) ? "AFTERNOON" : "MORNING";
    }

    public BookingForm(String target, String fullName, String phone, String email,
                       String visitDate, Integer groupSize, String note, String token) {
        this(target, fullName, phone, email, visitDate, groupSize, note, token, "MORNING");
    }

    public SessionSlot slot() {
        return SessionSlot.fromValue(sessionSlot);
    }

    private static String trim(String value) {
        return value == null ? "" : value.strip();
    }
}
