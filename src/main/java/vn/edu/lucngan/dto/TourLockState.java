package vn.edu.lucngan.dto;

import java.time.LocalDateTime;

public final class TourLockState {
    public static final String DEFAULT_GLOBAL_REASON =
            "Hệ thống hiện đang tạm khóa nhận đặt tour. Quý khách vẫn có thể xem thông tin du lịch Lục Ngạn.";
    public static final String DEFAULT_TOUR_REASON =
            "Tour hiện đang tạm khóa nhận đặt mới. Quý khách vui lòng chọn hành trình khác hoặc quay lại sau.";

    private TourLockState() {}

    public record GlobalLock(
            boolean locked,
            String reason,
            LocalDateTime updatedAt
    ) {
        public static GlobalLock unlocked() {
            return new GlobalLock(false, DEFAULT_GLOBAL_REASON, null);
        }

        public String effectiveReason() {
            return reason == null || reason.isBlank() ? DEFAULT_GLOBAL_REASON : reason.strip();
        }
    }

    public record TourLock(
            int tourId,
            String slug,
            String title,
            boolean locked,
            String reason,
            LocalDateTime lockedAt
    ) {
        public String effectiveReason() {
            return reason == null || reason.isBlank() ? DEFAULT_TOUR_REASON : reason.strip();
        }

        public String displayReason() {
            return effectiveReason();
        }
    }

    public record LockDecision(
            boolean locked,
            String scope,
            String reason
    ) {
        public static LockDecision open() {
            return new LockDecision(false, "OPEN", "");
        }
    }
}
