package vn.edu.lucngan.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.SeasonInquiryForm;
import vn.edu.lucngan.dto.SeasonSchedule;

@Repository
public class SeasonVisitRepository {
    public static final String SEASON_SUBJECT = "Tư vấn mùa vải chín";
    private final ObjectProvider<JdbcTemplate> jdbc;

    public SeasonVisitRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<SeasonSchedule> findPublishedSchedule(LocalDate today) {
        return findPublishedSchedule(today, false);
    }

    public Optional<SeasonSchedule> findPublishedScheduleAt(LocalDate date) {
        return findPublishedSchedule(date, true);
    }

    private Optional<SeasonSchedule> findPublishedSchedule(LocalDate date, boolean exact) {
        var query = jdbc.getIfAvailable();
        if (query == null || !tableAvailable(query, "dbo.SeasonSchedules")) {
            return Optional.empty();
        }

        return query.query("""
                SELECT starts_on, ends_on, source_url
                FROM dbo.SeasonSchedules WITH (HOLDLOCK)
                WHERE published = 1 AND ends_on >= ? AND (? = 0 OR starts_on <= ?)
                ORDER BY starts_on, ends_on, schedule_id
                """, (rs, row) -> new SeasonSchedule(
                rs.getDate("starts_on").toLocalDate(),
                rs.getDate("ends_on").toLocalDate(),
                rs.getString("source_url")
        ), Date.valueOf(date), exact ? 1 : 0, Date.valueOf(date))
                .stream().filter(schedule -> SeasonSchedule.isHttpsSource(schedule.sourceUrl())).findFirst();
    }

    public boolean acceptsInquiries() {
        var query = jdbc.getIfAvailable();
        return query != null && tableAvailable(query, "dbo.ContactMessages");
    }

    public void saveInquiry(SeasonInquiryForm form) {
        jdbc.getObject().update("""
                INSERT INTO dbo.ContactMessages (full_name, email, phone, subject, message)
                VALUES (?, ?, ?, ?, ?)
                """, form.fullName().strip(), form.email().strip(),
                form.phone() == null || form.phone().isBlank() ? null : form.phone().strip(),
                SEASON_SUBJECT, form.message().strip());
    }

    private static boolean tableAvailable(JdbcTemplate jdbc, String tableName) {
        var available = jdbc.queryForObject(
                "SELECT CASE WHEN OBJECT_ID(?, N'U') IS NULL THEN 0 ELSE 1 END",
                Integer.class, tableName);
        return Integer.valueOf(1).equals(available);
    }

}
