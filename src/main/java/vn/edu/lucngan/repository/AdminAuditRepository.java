package vn.edu.lucngan.repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.CatalogPage;

@Repository
public class AdminAuditRepository {
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VIETNAM_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss").withZone(VIETNAM_ZONE);
    private final ObjectProvider<JdbcTemplate> jdbc;

    public AdminAuditRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.AdminAuditLogs', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public void append(Long actorId, String actorEmail, String actorRole, String actionType, String targetType,
                       Long targetId, String targetCode, String summary, String detailNote) {
        if (!available()) {
            return;
        }
        jdbc.getObject().update("""
                INSERT INTO dbo.AdminAuditLogs (actor_id, actor_email, actor_role, action_type, target_type,
                    target_id, target_code, summary, detail_note)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, actorId, truncate(actorEmail, 254), actorRole, actionType, targetType, targetId,
                truncate(targetCode, 80), truncate(summary, 500), truncate(detailNote, 1000));
    }

    public CatalogPage<AuditEntry> search(String query, String actionType, LocalDate from, LocalDate to,
                                          int requestedPage, int size) {
        if (!available()) {
            return CatalogPage.from(List.of(), requestedPage, size);
        }
        var db = jdbc.getObject();
        var where = new StringBuilder(" FROM dbo.AdminAuditLogs WHERE 1=1");
        var params = new ArrayList<Object>();
        if (actionType != null && !actionType.isBlank()) {
            where.append(" AND action_type = ?");
            params.add(actionType.strip());
        }
        if (from != null && from.getYear() >= 1 && from.getYear() <= 9999) {
            where.append(" AND created_at >= ?");
            LocalDateTime fromUtc = from.atStartOfDay(VIETNAM_ZONE)
                    .withZoneSameInstant(ZoneOffset.UTC)
                    .toLocalDateTime();
            if (fromUtc.getYear() < 1) {
                fromUtc = LocalDateTime.of(1, 1, 1, 0, 0);
            }
            params.add(Timestamp.valueOf(fromUtc));
        }
        if (to != null && to.getYear() >= 1 && to.getYear() <= 9999) {
            if (to.equals(LocalDate.of(9999, 12, 31))) {
                where.append(" AND created_at <= ?");
                params.add(Timestamp.valueOf(LocalDateTime.of(9999, 12, 31, 23, 59, 59)));
            } else {
                where.append(" AND created_at < ?");
                LocalDateTime toUtc = to.plusDays(1).atStartOfDay(VIETNAM_ZONE)
                        .withZoneSameInstant(ZoneOffset.UTC)
                        .toLocalDateTime();
                params.add(Timestamp.valueOf(toUtc));
            }
        }
        if (query != null && !query.isBlank()) {
            String q = query.strip();
            where.append(" AND (CHARINDEX(?, actor_email) > 0 OR CHARINDEX(?, COALESCE(target_code, '')) > 0 OR CHARINDEX(?, summary) > 0)");
            params.add(q);
            params.add(q);
            params.add(q);
        }
        int total = db.queryForObject("SELECT COUNT(*)" + where, Integer.class, params.toArray());
        int pages = CatalogPage.pages(total, size);
        int page = CatalogPage.number(requestedPage, pages);
        if (total == 0) {
            return new CatalogPage<>(List.of(), 0, page, pages);
        }
        params.add((page - 1) * size);
        params.add(size);
        var items = db.query("SELECT *" + where + """
                 ORDER BY created_at DESC, audit_id DESC
                 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """, (rs, row) -> {
            long tid = rs.getLong("target_id");
            Long targetId = rs.wasNull() ? null : tid;
            return new AuditEntry(
                    rs.getLong("audit_id"),
                    rs.getNString("actor_email"),
                    rs.getString("actor_role"),
                    rs.getString("action_type"),
                    rs.getString("target_type"),
                    targetId,
                    rs.getNString("target_code"),
                    rs.getNString("summary"),
                    rs.getNString("detail_note"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }, params.toArray());
        return new CatalogPage<>(items, total, page, pages);
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }

    public record AuditEntry(
            long id,
            String actorEmail,
            String actorRole,
            String actionType,
            String targetType,
            Long targetId,
            String targetCode,
            String summary,
            String detailNote,
            LocalDateTime createdAt
    ) {
        public String createdLabel() {
            return createdAt == null ? "" : VIETNAM_TIME.format(createdAt.toInstant(ZoneOffset.UTC));
        }

        public String roleLabel() {
            return switch (actorRole) {
                case "ADMIN" -> "Admin điều hành";
                case "OPERATOR" -> "Quản trị viên";
                case "USER" -> "Khách hàng";
                default -> "Hệ thống";
            };
        }

        public String actionLabel() {
            return switch (actionType) {
                case "AUTO_APPROVED" -> "Tự động duyệt đơn ≥ 5 khách";
                case "AUTO_EXPIRED_BOOKING" -> "Tự động đóng đơn quá hạn";
                case "UNDER_MIN_APPROVAL" -> "Duyệt đoàn dưới 3 người";
                case "DEPARTURE_CREATED" -> "Mở đoàn mới";
                case "DEPARTURE_APPROVED" -> "Chốt & duyệt khởi hành";
                case "DEPARTURE_LOGISTICS" -> "Cập nhật hậu cần đoàn";
                case "DEPARTURE_CANCELLED" -> "Hủy đoàn";
                case "DEPARTURE_LOCKED" -> "Khóa sổ đoàn";
                case "DEPARTURE_UNLOCKED" -> "Mở khóa sổ đoàn";
                case "BOOKING_MERGED" -> "Ghép nhóm vào đoàn";
                case "BOOKING_UNMERGED" -> "Tách nhóm khỏi đoàn";
                case "GUIDE_ASSIGNED" -> "Phân công hướng dẫn viên";
                case "TRIP_STARTED" -> "Bắt đầu dẫn tour";
                case "TRIP_COMPLETED" -> "Báo hoàn thành chuyến";
                case "DEPARTURE_AUDITED" -> "Admin kiểm tra & khóa hồ sơ";
                case "BOOKING_STATUS_CHANGED" -> "Đổi trạng thái đơn";
                case "BOOKING_PAYMENT_RECORDED" -> "Ghi nhận thanh toán / cọc";
                case "BOOKING_REFUND_SETTLED" -> "Xác nhận hoàn tiền";
                case "BOOKING_ARCHIVED" -> "Lưu trữ đơn";
                case "CUSTOMER_REGISTERED" -> "Khách đăng ký tài khoản";
                case "CUSTOMER_PROFILE_UPDATED" -> "Khách cập nhật hồ sơ";
                case "CUSTOMER_BOOKING_CANCELLED" -> "Khách tự hủy đơn";
                case "GLOBAL_BOOKING_LOCKED" -> "Khóa đặt tour toàn hệ thống";
                case "GLOBAL_BOOKING_UPDATED" -> "Cập nhật khóa toàn hệ thống";
                case "TOUR_LOCKED" -> "Khóa nhận đặt tour";
                case "TOUR_UNLOCKED" -> "Mở lại nhận đặt tour";
                case "BLACKOUT_ADDED" -> "Thêm lịch khóa ngày/ca";
                case "BLACKOUT_REMOVED" -> "Gỡ lịch khóa ngày/ca";
                case "PROMO_CREATED" -> "Tạo mã ưu đãi";
                case "PROMO_UPDATED" -> "Cập nhật mã ưu đãi";
                case "PROMO_ENABLED" -> "Kích hoạt mã ưu đãi";
                case "PROMO_DISABLED" -> "Tạm khóa mã ưu đãi";
                case "REVIEW_MODERATED" -> "Kiểm duyệt đánh giá tour";
                case "AUTOMATION_RUN" -> "Chạy tác vụ tự động";
                case "OUTBOX_RETRIED" -> "Gửi lại email hàng đợi";
                case "ACCOUNT_CREATED" -> "Tạo tài khoản";
                case "ACCOUNT_UPDATED" -> "Cập nhật quyền / tài khoản";
                case "ACCOUNT_PASSWORD_RESET" -> "Đặt lại mật khẩu";
                default -> actionType;
            };
        }
    }
}
