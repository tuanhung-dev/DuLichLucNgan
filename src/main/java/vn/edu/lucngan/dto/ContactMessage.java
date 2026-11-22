package vn.edu.lucngan.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public record ContactMessage(
        long id, String fullName, String email, String phone, String subject, String message, Source source,
        String status, LocalDateTime createdAt, LocalDateTime processedAt, LocalDateTime archivedAt,
        String processor, String archivist
) {
    public enum Source {
        GENERAL("Liên hệ chung"), SEASON("Tư vấn mùa vải");
        private final String label;
        Source(String label) { this.label = label; }
        public String label() { return label; }
    }

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    public boolean archived() { return archivedAt != null; }
    public boolean canProcess() { return !archived() && "NEW".equals(status); }
    public String statusLabel() { return archived() ? "Đã lưu trữ" : canProcess() ? "Mới" : "Đã xử lý"; }
    public String createdLabel() { return time(createdAt); }
    public String processedLabel() { return time(processedAt); }
    public String archivedLabel() { return time(archivedAt); }

    private static String time(LocalDateTime date) {
        return date == null ? "" : TIME.format(date.toInstant(ZoneOffset.UTC));
    }
}
