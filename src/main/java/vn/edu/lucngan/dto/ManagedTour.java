package vn.edu.lucngan.dto;

import java.util.List;
import java.util.Objects;
import vn.edu.lucngan.entity.PublicationStatus;

public record ManagedTour(
        int id, String slug, PublicationStatus status, int revision, Tour.Content content,
        Tour.Draft draft, Long coverId, Long draftCoverId
) {
    public Tour.Content editingContent() {
        return draft == null ? content : draft.content();
    }

    public boolean editable() {
        return status != PublicationStatus.ARCHIVED;
    }

    public boolean published() {
        return status == PublicationStatus.PUBLISHED;
    }

    public boolean hasChanges(List<Photo> photos) {
        return draft != null || !Objects.equals(coverId, draftCoverId)
                || photos.stream().anyMatch(photo -> photo.selected() != photo.published());
    }

    public String statusLabel() {
        return switch (status) {
            case DRAFT -> "Bản nháp";
            case PUBLISHED -> "Đang công bố";
            case ARCHIVED -> "Đã lưu trữ";
        };
    }

    public record Photo(Tour.Photo image, boolean selected, boolean published) {}
}
