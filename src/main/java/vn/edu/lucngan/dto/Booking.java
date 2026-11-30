package vn.edu.lucngan.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.entity.SessionSlot;

public record Booking(
        long id,
        String reference,
        String fullName,
        String phone,
        String email,
        LocalDate visitDate,
        int groupSize,
        String note,
        Integer tourId,
        Integer destinationId,
        String targetTitle,
        BookingStatus status,
        int revision,
        LocalDateTime createdAt,
        LocalDateTime changedAt,
        LocalDateTime archivedAt,
        SessionSlot sessionSlot,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter VIETNAM_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    public Booking(long id, String reference, String fullName, String phone, String email, LocalDate visitDate,
                   int groupSize, String note, Integer tourId, Integer destinationId, String targetTitle,
                   BookingStatus status, int revision, LocalDateTime createdAt, LocalDateTime changedAt,
                   LocalDateTime archivedAt) {
        this(id, reference, fullName, phone, email, visitDate, groupSize, note, tourId, destinationId, targetTitle,
                status, revision, createdAt, changedAt, archivedAt, SessionSlot.MORNING, null, null);
    }

    public String visitDateLabel() {
        return visitDate.format(DATE);
    }

    public String createdLabel() {
        return localTime(createdAt);
    }

    public String archivedLabel() {
        return localTime(archivedAt);
    }

    public String targetKind() {
        return tourId != null ? "Tour" : destinationId != null ? "Địa điểm" : "Tư vấn chung";
    }

    public String slotLabel() {
        return sessionSlot == null ? SessionSlot.MORNING.label() : sessionSlot.label();
    }

    public String totalPriceLabel() {
        return totalPrice == null ? null : Tour.Content.formatVnd(totalPrice);
    }

    public String unitPriceLabel() {
        return unitPrice == null ? null : Tour.Content.formatVnd(unitPrice);
    }

    public boolean archived() {
        return archivedAt != null;
    }

    public boolean canArchive() {
        return !archived() && status.terminal();
    }

    public boolean hasTarget() {
        return tourId != null || destinationId != null;
    }

    public List<BookingStatus> nextStatuses() {
        return archived() ? List.of() : status.nextStatuses();
    }

    public List<BookingStatus> nextStatuses(LocalDate today) {
        return nextStatuses().stream()
                .filter(next -> switch (next) {
                    case CONFIRMED -> !visitDate.isBefore(today);
                    case COMPLETED -> !visitDate.isAfter(today);
                    default -> true;
                }).toList();
    }

    private static String localTime(LocalDateTime utc) {
        return utc == null ? "" : VIETNAM_TIME.format(utc.toInstant(ZoneOffset.UTC));
    }

    public record NewRequest(
            String reference,
            UUID token,
            String fullName,
            String phone,
            String email,
            LocalDate visitDate,
            int groupSize,
            String note,
            Target target,
            SessionSlot sessionSlot,
            BigDecimal unitPrice,
            BigDecimal totalPrice,
            BookingStatus initialStatus,
            Long customerUserId
    ) {}

    public record Target(Integer tourId, Integer destinationId, String title) {}

    public record Choice(String value, String label, int minGroup, BigDecimal price, String priceUnit) {
        public Choice(String value, String label, int minGroup) {
            this(value, label, minGroup, null, null);
        }
    }

    public record Selection(String kind, String title, String detailPath, String meta,
                            String scheduleDates, int minGroup, Integer maxGroup,
                            BigDecimal price, String priceUnit) {
        public Selection(String kind, String title, String detailPath, String meta,
                         String scheduleDates, int minGroup, Integer maxGroup) {
            this(kind, title, detailPath, meta, scheduleDates, minGroup, maxGroup, null, null);
        }

        public String basePriceLabel() {
            return price == null ? null : Tour.Content.formatVnd(price) + " / " + (priceUnit == null ? "khách" : priceUnit);
        }
    }

    public record Choices(List<Choice> tours, List<Choice> destinations) {
        public boolean contains(String value) {
            return value.isEmpty() || tours.stream().anyMatch(choice -> choice.value().equals(value))
                    || destinations.stream().anyMatch(choice -> choice.value().equals(value));
        }

        public int suggestedGroup(String value) {
            return tours.stream().filter(choice -> choice.value().equals(value))
                    .mapToInt(Choice::minGroup).findFirst().orElse(1);
        }
    }

    public record Link(String slug, PublicationStatus status) {
        public boolean published() {
            return status == PublicationStatus.PUBLISHED;
        }
    }

    public enum EventType { RECEIVED, STATUS_CHANGED, ARCHIVED }

    public record Event(EventType type, BookingStatus from, BookingStatus to, String actorEmail,
                        String note, LocalDateTime time) {
        public String label() {
            return switch (type) {
                case RECEIVED -> "Đã tiếp nhận yêu cầu";
                case STATUS_CHANGED -> (from == null ? "" : from.label() + " → ") + to.label();
                case ARCHIVED -> "Đã lưu trữ yêu cầu";
            };
        }

        public String timeLabel() {
            return localTime(time);
        }
    }

    public record ReceiptView(
            String reference,
            String targetTitle,
            LocalDate visitDate,
            SessionSlot sessionSlot,
            int groupSize,
            BigDecimal totalPrice,
            BookingStatus status
    ) {
        public String visitDateLabel() {
            return visitDate.format(DATE);
        }

        public String totalPriceLabel() {
            return totalPrice == null ? null : Tour.Content.formatVnd(totalPrice);
        }
    }

    public record PublicLookupView(
            String reference,
            String targetTitle,
            LocalDate visitDate,
            SessionSlot sessionSlot,
            int groupSize,
            BigDecimal unitPrice,
            BigDecimal totalPrice,
            BookingStatus status
    ) {
        public String visitDateLabel() {
            return visitDate.format(DATE);
        }

        public String totalPriceLabel() {
            return totalPrice == null ? null : Tour.Content.formatVnd(totalPrice);
        }

        public String unitPriceLabel() {
            return unitPrice == null ? null : Tour.Content.formatVnd(unitPrice);
        }
    }

    public record CustomerBookingView(
            long id,
            String reference,
            String fullName,
            String phone,
            String targetTitle,
            Integer tourId,
            LocalDate visitDate,
            SessionSlot sessionSlot,
            int groupSize,
            BigDecimal unitPrice,
            BigDecimal totalPrice,
            BookingStatus status,
            boolean archived,
            boolean canSelfCancel,
            String cancelBlockReason
    ) {
        public String visitDateLabel() {
            return visitDate.format(DATE);
        }

        public String totalPriceLabel() {
            return totalPrice == null ? null : Tour.Content.formatVnd(totalPrice);
        }

        public String unitPriceLabel() {
            return unitPrice == null ? null : Tour.Content.formatVnd(unitPrice);
        }
    }

    public record Detail(Booking booking, String targetPath, List<Event> history, List<Action> actions,
                         LocalDate today, String confirmationIssue) {
        public boolean canArchive() {
            return booking.canArchive();
        }
    }

    public record Action(BookingStatus target, String label, String description, boolean primary) {}
}
