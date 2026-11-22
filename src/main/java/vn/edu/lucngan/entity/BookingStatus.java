package vn.edu.lucngan.entity;

import java.util.List;

public enum BookingStatus {
    PENDING("Chờ xác nhận"), CONFIRMED("Đã xác nhận"),
    COMPLETED("Hoàn thành"), CANCELLED("Đã hủy");

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public List<BookingStatus> nextStatuses() {
        return switch (this) {
            case PENDING -> List.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> List.of(COMPLETED, CANCELLED);
            case COMPLETED, CANCELLED -> List.of();
        };
    }

    public boolean terminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    public String actionLabel() {
        return switch (this) {
            case PENDING -> label;
            case CONFIRMED -> "Xác nhận yêu cầu";
            case COMPLETED -> "Đánh dấu hoàn thành";
            case CANCELLED -> "Hủy yêu cầu";
        };
    }
}
