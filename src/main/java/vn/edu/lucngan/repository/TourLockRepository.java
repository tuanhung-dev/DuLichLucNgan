package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.TourLockState;

@Repository
public class TourLockRepository {
    private final ObjectProvider<JdbcTemplate> jdbc;

    public TourLockRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean settingsAvailable() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.SiteSettings', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public boolean tourLockColumnsAvailable() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Tours', N'booking_locked') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Tours', N'lock_reason') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Tours', N'locked_at') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean available() {
        return settingsAvailable() && tourLockColumnsAvailable();
    }

    public TourLockState.GlobalLock loadGlobalLock() {
        if (!settingsAvailable()) {
            return TourLockState.GlobalLock.unlocked();
        }
        var rows = jdbc.getObject().query("""
                SELECT bool_value, text_value, updated_at
                FROM dbo.SiteSettings
                WHERE setting_key = 'GLOBAL_BOOKING_LOCK'
                """, (rs, row) -> new TourLockState.GlobalLock(
                rs.getBoolean("bool_value"),
                rs.getNString("text_value"),
                dateTime(rs, "updated_at")));
        return rows.isEmpty() ? TourLockState.GlobalLock.unlocked() : rows.get(0);
    }

    public void saveGlobalSettings(boolean globalLocked, String reason, long adminId) {
        var db = jdbc.getObject();
        db.update("""
                IF EXISTS (SELECT 1 FROM dbo.SiteSettings WITH (UPDLOCK, HOLDLOCK) WHERE setting_key = 'GLOBAL_BOOKING_LOCK')
                    UPDATE dbo.SiteSettings
                    SET bool_value = ?, text_value = ?, updated_by = ?, updated_at = SYSUTCDATETIME(), revision = revision + 1
                    WHERE setting_key = 'GLOBAL_BOOKING_LOCK'
                ELSE
                    INSERT INTO dbo.SiteSettings (setting_key, bool_value, int_value, text_value, updated_by)
                    VALUES ('GLOBAL_BOOKING_LOCK', ?, NULL, ?, ?)
                """, globalLocked, reason, adminId, globalLocked, reason, adminId);
    }

    public Optional<TourLockState.TourLock> findTourLock(int tourId) {
        if (!tourLockColumnsAvailable()) {
            return Optional.empty();
        }
        return jdbc.getObject().query("""
                SELECT tour_id, slug, title, booking_locked, lock_reason, locked_at
                FROM dbo.Tours
                WHERE tour_id = ?
                """, (rs, row) -> mapTourLock(rs), tourId).stream().findFirst();
    }

    public List<TourLockState.TourLock> listAllTourLocks() {
        if (!tourLockColumnsAvailable()) {
            return List.of();
        }
        return jdbc.getObject().query("""
                SELECT tour_id, slug, title, booking_locked, lock_reason, locked_at
                FROM dbo.Tours
                ORDER BY tour_id
                """, (rs, row) -> mapTourLock(rs));
    }

    public int updateTourLock(int tourId, boolean locked, String reason, long adminId) {
        return jdbc.getObject().update("""
                UPDATE dbo.Tours
                SET booking_locked = ?,
                    lock_reason = ?,
                    locked_until = NULL,
                    locked_at = CASE WHEN ? = 1 THEN SYSUTCDATETIME() ELSE NULL END,
                    locked_by = CASE WHEN ? = 1 THEN ? ELSE NULL END
                WHERE tour_id = ?
                """,
                locked,
                locked ? reason : null,
                locked ? 1 : 0,
                locked ? 1 : 0,
                adminId,
                tourId);
    }

    private static TourLockState.TourLock mapTourLock(ResultSet rs) throws SQLException {
        return new TourLockState.TourLock(
                rs.getInt("tour_id"),
                rs.getString("slug"),
                rs.getNString("title"),
                rs.getBoolean("booking_locked"),
                rs.getNString("lock_reason"),
                dateTime(rs, "locked_at"));
    }

    private static LocalDateTime dateTime(ResultSet rs, String col) throws SQLException {
        Timestamp ts = rs.getTimestamp(col);
        return ts == null ? null : ts.toLocalDateTime();
    }
}
