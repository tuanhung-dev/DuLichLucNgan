package vn.edu.lucngan.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Administrative projection of a {@link FieldHub} stored in {@code dbo.FieldHubs}.
 */
public record ManagedFieldHub(
        int id,
        FieldHub hub,
        int sortOrder,
        PublicationStatus status,
        LocalDateTime updatedAt
) {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    public boolean published() {
        return status == PublicationStatus.PUBLISHED;
    }

    public String statusLabel() {
        return status == PublicationStatus.PUBLISHED ? "Đang công bố" : "Bản nháp";
    }

    public String updatedLabel() {
        return updatedAt == null ? "" : DISPLAY_TIME.format(updatedAt.toInstant(ZoneOffset.UTC));
    }

    public String destinationSlugText() {
        return hub.destinationSlugs() == null ? "" : String.join(", ", hub.destinationSlugs());
    }

    public String specialtySlugText() {
        return hub.specialtySlugs() == null ? "" : String.join(", ", hub.specialtySlugs());
    }

    public record Draft(
            String slug,
            String name,
            String roleBadge,
            String location,
            String highlight,
            String visitorGuide,
            String destinationSlugs,
            String specialtySlugs,
            String sourceLabel,
            String sourceUrl,
            int sortOrder,
            PublicationStatus status
    ) {}
}
