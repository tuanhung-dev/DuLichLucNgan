package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TourStopForm(
        @NotNull(message = "Nhập ngày trong tour.") @Min(1) @Max(30) Integer day,
        @NotNull(message = "Nhập thứ tự chặng.") @Min(1) @Max(10000) Integer order,
        @Min(1) Integer destinationId,
        @NotBlank(message = "Nhập tên chặng.") @Size(max = 160) String title,
        @Size(max = 800) String note
) {
    public static TourStopForm from(Tour.Stop stop) {
        return new TourStopForm(stop.day(), stop.order(), stop.destinationId(), stop.title(), stop.note());
    }
}
