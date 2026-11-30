package vn.edu.lucngan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vn.edu.lucngan.entity.SessionSlot;

public record CustomerProfileForm(
        @NotBlank(message = "Vui lòng nhập họ và tên.")
        @Size(max = 120, message = "Họ và tên tối đa 120 ký tự.")
        String name,
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự.")
        String phone,
        SessionSlot preferredSlot,
        boolean defaultPrivate,
        @Size(max = 400, message = "Ghi chú mặc định tối đa 400 ký tự.")
        String defaultNote
) {
    public CustomerProfileForm {
        name = name == null ? "" : name.strip();
        phone = phone == null ? "" : phone.strip();
        preferredSlot = preferredSlot == null ? SessionSlot.MORNING : preferredSlot;
        defaultNote = defaultNote == null ? "" : defaultNote.strip();
    }

    public static CustomerProfileForm fromProfile(CustomerProfile profile) {
        return new CustomerProfileForm(
                profile.name(),
                profile.phone(),
                profile.preferredSlot(),
                profile.defaultPrivate(),
                profile.defaultNote()
        );
    }
}
