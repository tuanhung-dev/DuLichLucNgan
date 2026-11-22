package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TourForm(
        @Size(max = 100, message = "Đường dẫn tối đa 100 ký tự.") String slug,
        @NotBlank(message = "Nhập tên tour.") @Size(max = 160) String title,
        @NotBlank(message = "Nhập mô tả ngắn.") @Size(max = 800) String summary,
        @NotBlank(message = "Nhập nội dung chi tiết.") @Size(max = 3000) String description,
        @NotNull(message = "Nhập thời lượng.") @Min(1) @Max(43200) Integer durationMinutes,
        @NotNull(message = "Nhập số khách tối thiểu.") @Min(1) Integer minGroup,
        @Min(1) Integer maxGroup,
        Boolean lycheeOnly,
        @Size(max = 16) String referencePrice,
        @Size(max = 32) String priceUnit,
        @Size(max = 1500) String priceSourceUrl
) {
    public static TourForm empty() {
        return new TourForm("", "", "", "", 240, 1, null, false, "", "", "");
    }

    public static TourForm from(String slug, Tour.Content content) {
        return new TourForm(slug, content.title(), content.summary(), content.description(), content.durationMinutes(),
                content.minGroup(), content.maxGroup(), content.lycheeOnly(),
                content.price() == null ? "" : content.price().toPlainString(), content.priceUnit(), content.priceSourceUrl());
    }
}
