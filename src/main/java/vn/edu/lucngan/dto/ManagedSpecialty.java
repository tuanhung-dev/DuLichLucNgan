package vn.edu.lucngan.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import vn.edu.lucngan.entity.PublicationStatus;

public record ManagedSpecialty(int id, Specialty item, PublicationStatus status, int sortOrder,
                               int revision, LocalDateTime updatedAt) {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    public String updatedLabel() {
        return DISPLAY_TIME.format(updatedAt.toInstant(ZoneOffset.UTC));
    }

    public String adminImagePath() {
        return item.hasUploadedImage() ? "/admin/dac-san/" + id + "/anh" : item.imagePath();
    }

    public String statusLabel() {
        return switch (status) {
            case DRAFT -> "Bản nháp";
            case PUBLISHED -> "Đã công bố";
            case ARCHIVED -> "Đã lưu trữ";
        };
    }
}
