package vn.edu.lucngan.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.service.DashboardService.Module;

@Repository
public class DashboardRepository {
    private final ObjectProvider<JdbcTemplate> jdbc;

    public DashboardRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean exists(String table) {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(?, N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class, table));
    }

    public int countContent(Module module) {
        return jdbc.getObject().queryForObject("SELECT COUNT(*) FROM " + module.table(), Integer.class);
    }

    public int newMessages() {
        return jdbc.getObject().queryForObject("""
                SELECT COUNT(*) FROM dbo.ContactMessages WHERE status = 'NEW' AND archived_at IS NULL
                """, Integer.class);
    }

    public BookingCounts bookingCounts(LocalDate today) {
        var counts = new EnumMap<BookingStatus, Integer>(BookingStatus.class);
        var rows = jdbc.getObject().query("""
                SELECT status, COUNT(CASE WHEN archived_at IS NULL THEN 1 END) AS active_count,
                    COUNT(CASE WHEN archived_at IS NOT NULL THEN 1 END) AS archived_count,
                    COUNT(CASE WHEN archived_at IS NULL AND status = 'PENDING' AND visit_date < ? THEN 1 END)
                        AS overdue_pending,
                    COUNT(CASE WHEN archived_at IS NULL AND status = 'CONFIRMED' AND visit_date = ? THEN 1 END)
                        AS confirmed_today
                FROM dbo.Bookings GROUP BY status
                """, (rs, row) -> new StatusRow(BookingStatus.valueOf(rs.getString("status")),
                rs.getInt("active_count"), rs.getInt("archived_count"),
                rs.getInt("overdue_pending"), rs.getInt("confirmed_today")), Date.valueOf(today), Date.valueOf(today));
        rows.forEach(row -> counts.put(row.status(), row.active()));
        return new BookingCounts(counts, rows.stream().mapToInt(StatusRow::archived).sum(),
                rows.stream().mapToInt(StatusRow::overduePending).sum(),
                rows.stream().mapToInt(StatusRow::confirmedToday).sum());
    }

    public List<RecentBooking> recent() {
        return jdbc.getObject().query("""
                SELECT TOP (6) booking_id, reference_code, target_title, visit_date, group_size, status
                FROM dbo.Bookings WHERE archived_at IS NULL ORDER BY created_at DESC, booking_id DESC
                """, (rs, row) -> new RecentBooking(rs.getLong("booking_id"), rs.getString("reference_code"),
                rs.getNString("target_title"), rs.getDate("visit_date").toLocalDate(),
                rs.getInt("group_size"), BookingStatus.valueOf(rs.getString("status"))));
    }

    public record RecentBooking(long id, String reference, String target, LocalDate date, int guests, BookingStatus status) {}
    public record BookingCounts(Map<BookingStatus, Integer> active, int archived,
                                int overduePending, int confirmedToday) {}

    private record StatusRow(BookingStatus status, int active, int archived,
                             int overduePending, int confirmedToday) {}
}
