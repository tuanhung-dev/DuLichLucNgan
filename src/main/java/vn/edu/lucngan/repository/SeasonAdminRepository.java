package vn.edu.lucngan.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.SeasonSchedule;

@Repository
public class SeasonAdminRepository {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm", Locale.forLanguageTag("vi-VN"));
    private final ObjectProvider<JdbcTemplate> jdbc;

    public SeasonAdminRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public List<ScheduleRow> schedules() {
        return jdbc.getObject().query("""
                SELECT schedule_id, starts_on, ends_on, source_url, published
                FROM dbo.SeasonSchedules ORDER BY starts_on DESC, schedule_id DESC
                """, (rs, row) -> new ScheduleRow(rs.getInt("schedule_id"),
                rs.getDate("starts_on").toLocalDate(), rs.getDate("ends_on").toLocalDate(),
                rs.getNString("source_url"), rs.getBoolean("published")));
    }

    public int saveSchedule(Integer id, LocalDate start, LocalDate end, String source) {
        var db = jdbc.getObject();
        if (id == null) {
            return db.update("INSERT INTO dbo.SeasonSchedules (starts_on, ends_on, source_url) VALUES (?, ?, ?)",
                    Date.valueOf(start), Date.valueOf(end), source);
        }
        return db.update("""
                UPDATE dbo.SeasonSchedules SET starts_on = ?, ends_on = ?, source_url = ?, published = 0
                WHERE schedule_id = ?
                """, Date.valueOf(start), Date.valueOf(end), source, id);
    }

    public int setSchedulePublished(int id, boolean published) {
        return jdbc.getObject().update("UPDATE dbo.SeasonSchedules SET published = ? WHERE schedule_id = ?",
                published, id);
    }

    public List<InquiryRow> inquiries(String view, int offset) {
        var filter = switch (view) {
            case "processed" -> "archived_at IS NULL AND status = 'PROCESSED'";
            case "archived" -> "archived_at IS NOT NULL";
            default -> "archived_at IS NULL AND status = 'NEW'";
        };
        return jdbc.getObject().query("""
                SELECT message_id, full_name, email, phone, message, status, created_at, archived_at
                FROM dbo.ContactMessages
                WHERE subject = ? AND
                """ + filter + " ORDER BY created_at DESC, message_id DESC OFFSET ? ROWS FETCH NEXT 26 ROWS ONLY",
                (rs, row) -> new InquiryRow(
                        rs.getLong("message_id"), rs.getNString("full_name"), rs.getNString("email"),
                        rs.getNString("phone"), rs.getNString("message"), rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime(), rs.getTimestamp("archived_at") != null),
                SeasonVisitRepository.SEASON_SUBJECT, offset);
    }

    public int processInquiry(long id, String operator) {
        return jdbc.getObject().update("""
                UPDATE dbo.ContactMessages
                SET status = 'PROCESSED', processed_at = SYSUTCDATETIME(),
                    processed_by = (SELECT user_id FROM dbo.Users WHERE email = ?)
                WHERE message_id = ? AND subject = ? AND archived_at IS NULL AND status = 'NEW'
                """, operator, id, SeasonVisitRepository.SEASON_SUBJECT);
    }

    public int archiveInquiry(long id) {
        return jdbc.getObject().update("""
                UPDATE dbo.ContactMessages SET archived_at = SYSUTCDATETIME()
                WHERE message_id = ? AND subject = ? AND archived_at IS NULL
                """, id, SeasonVisitRepository.SEASON_SUBJECT);
    }

    public record ScheduleRow(int id, LocalDate start, LocalDate end, String source, boolean published) {
        public String displayDates() {
            return new SeasonSchedule(start, end, source).displayDates();
        }
    }
    public record InquiryRow(long id, String fullName, String email, String phone, String message,
                             String status, LocalDateTime createdAt, boolean archived) {
        public String displayTime() {
            return createdAt.atOffset(ZoneOffset.UTC).atZoneSameInstant(VIETNAM).format(DISPLAY_TIME);
        }
    }
}
