package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SeasonInquiryForm(
        @NotBlank(message = "Hãy nhập họ và tên.")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự.")
        String fullName,

        @NotBlank(message = "Hãy nhập email để nhận phản hồi.")
        @Email(message = "Email chưa đúng định dạng.")
        @Size(max = 254, message = "Email tối đa 254 ký tự.")
        String email,

        @Pattern(regexp = "[0-9+(). -]{0,24}", message = "Số điện thoại chưa đúng định dạng.")
        String phone,

        @NotBlank(message = "Hãy nhập nội dung cần tư vấn.")
        @Size(max = 1500, message = "Nội dung tối đa 1.500 ký tự.")
        String message
) {
}
