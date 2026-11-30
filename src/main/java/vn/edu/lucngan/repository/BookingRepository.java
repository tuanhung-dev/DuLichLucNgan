package vn.edu.lucngan.repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingFilter;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.entity.SessionSlot;

@Repository
public class BookingRepository {
    private final ObjectProvider<JdbcTemplate> jdbc;

    public BookingRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Bookings', N'U') IS NOT NULL
                    AND OBJECT_ID(N'dbo.BookingHistory', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean extendedColumnsAvailable() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Bookings', N'session_slot') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Bookings', N'total_price') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean customerColumnAvailable() {
        var template = jdbc.getIfAvailable();
        return template != null && Boolean.TRUE.equals(template.queryForObject(
                "SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Bookings', N'customer_user_id') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public Optional<String> referenceForUpdate(UUID token) {
        return jdbc.getObject().query("""
                SELECT reference_code FROM dbo.Bookings WITH (UPDLOCK, HOLDLOCK)
                WHERE submission_token = CONVERT(uniqueidentifier, ?)
                """, (rs, row) -> rs.getString("reference_code"), token.toString()).stream().findFirst();
    }

    public boolean referenceExists(String reference) {
        return Boolean.TRUE.equals(jdbc.getObject().queryForObject("""
                SELECT CAST(CASE WHEN EXISTS (SELECT 1 FROM dbo.Bookings WHERE reference_code = ?)
                    THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class, reference));
    }

    public Optional<Booking.ReceiptView> receiptView(String reference) {
        if (!available()) {
            return Optional.empty();
        }
        if (extendedColumnsAvailable()) {
            return jdbc.getObject().query("""
                    SELECT reference_code, target_title, visit_date, session_slot, group_size, total_price, status
                    FROM dbo.Bookings WHERE reference_code = ?
                    """, (rs, row) -> new Booking.ReceiptView(
                    rs.getString("reference_code"),
                    rs.getNString("target_title"),
                    rs.getDate("visit_date").toLocalDate(),
                    SessionSlot.fromValue(rs.getString("session_slot")),
                    rs.getInt("group_size"),
                    rs.getBigDecimal("total_price"),
                    BookingStatus.valueOf(rs.getString("status"))), reference).stream().findFirst();
        }
        return jdbc.getObject().query("""
                SELECT reference_code, target_title, visit_date, group_size, status
                FROM dbo.Bookings WHERE reference_code = ?
                """, (rs, row) -> new Booking.ReceiptView(
                rs.getString("reference_code"),
                rs.getNString("target_title"),
                rs.getDate("visit_date").toLocalDate(),
                SessionSlot.MORNING,
                rs.getInt("group_size"),
                null,
                BookingStatus.valueOf(rs.getString("status"))), reference).stream().findFirst();
    }

    public Optional<Booking.PublicLookupView> lookupPublic(String reference, String normalizedPhoneDigits) {
        if (!available()) {
            return Optional.empty();
        }
        if (extendedColumnsAvailable()) {
            return jdbc.getObject().query("""
                    SELECT reference_code, target_title, visit_date, session_slot, group_size,
                           applied_unit_price, total_price, status
                    FROM dbo.Bookings
                    WHERE reference_code = ? AND REPLACE(phone, '+', '') = ?
                    """, (rs, row) -> new Booking.PublicLookupView(
                    rs.getString("reference_code"),
                    rs.getNString("target_title"),
                    rs.getDate("visit_date").toLocalDate(),
                    SessionSlot.fromValue(rs.getString("session_slot")),
                    rs.getInt("group_size"),
                    rs.getBigDecimal("applied_unit_price"),
                    rs.getBigDecimal("total_price"),
                    BookingStatus.valueOf(rs.getString("status"))), reference, normalizedPhoneDigits).stream().findFirst();
        }
        return jdbc.getObject().query("""
                SELECT reference_code, target_title, visit_date, group_size, status
                FROM dbo.Bookings
                WHERE reference_code = ? AND REPLACE(phone, '+', '') = ?
                """, (rs, row) -> new Booking.PublicLookupView(
                rs.getString("reference_code"),
                rs.getNString("target_title"),
                rs.getDate("visit_date").toLocalDate(),
                SessionSlot.MORNING,
                rs.getInt("group_size"),
                null,
                null,
                BookingStatus.valueOf(rs.getString("status"))), reference, normalizedPhoneDigits).stream().findFirst();
    }

    public long create(Booking.NewRequest entry) {
        var target = entry.target();
        if (extendedColumnsAvailable()) {
            if (customerColumnAvailable()) {
                return jdbc.getObject().queryForObject("""
                        INSERT INTO dbo.Bookings (
                            reference_code, submission_token, full_name, phone, email, visit_date,
                            group_size, note, tour_id, destination_id, target_title, status,
                            session_slot, is_private, surcharge_percent, base_unit_price, applied_unit_price,
                            total_price, auto_approved, customer_user_id
                        )
                        OUTPUT inserted.booking_id
                        VALUES (?, CONVERT(uniqueidentifier, ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, ?, ?, 0, ?)
                        """, Long.class,
                        entry.reference(), entry.token().toString(), entry.fullName(), entry.phone(),
                        entry.email(), Date.valueOf(entry.visitDate()), entry.groupSize(), entry.note(),
                        target.tourId(), target.destinationId(), target.title(),
                        entry.initialStatus().name(), entry.sessionSlot().name(),
                        entry.unitPrice(), entry.unitPrice(), entry.totalPrice(), entry.customerUserId());
            }
            return jdbc.getObject().queryForObject("""
                    INSERT INTO dbo.Bookings (
                        reference_code, submission_token, full_name, phone, email, visit_date,
                        group_size, note, tour_id, destination_id, target_title, status,
                        session_slot, is_private, surcharge_percent, base_unit_price, applied_unit_price,
                        total_price, auto_approved
                    )
                    OUTPUT inserted.booking_id
                    VALUES (?, CONVERT(uniqueidentifier, ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, ?, ?, 0)
                    """, Long.class,
                    entry.reference(), entry.token().toString(), entry.fullName(), entry.phone(),
                    entry.email(), Date.valueOf(entry.visitDate()), entry.groupSize(), entry.note(),
                    target.tourId(), target.destinationId(), target.title(),
                    entry.initialStatus().name(), entry.sessionSlot().name(),
                    entry.unitPrice(), entry.unitPrice(), entry.totalPrice());
        }
        return jdbc.getObject().queryForObject("""
                INSERT INTO dbo.Bookings (reference_code, submission_token, full_name, phone, email, visit_date,
                    group_size, note, tour_id, destination_id, target_title)
                OUTPUT inserted.booking_id
                VALUES (?, CONVERT(uniqueidentifier, ?), ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, Long.class, entry.reference(), entry.token().toString(), entry.fullName(), entry.phone(), entry.email(),
                Date.valueOf(entry.visitDate()), entry.groupSize(), entry.note(), target.tourId(), target.destinationId(), target.title());
    }

    public Optional<Long> findCustomerUserId(long bookingId) {
        if (!customerColumnAvailable()) {
            return Optional.empty();
        }
        return jdbc.getObject().query(
                "SELECT customer_user_id FROM dbo.Bookings WHERE booking_id = ? AND customer_user_id IS NOT NULL",
                (rs, row) -> rs.getLong("customer_user_id"), bookingId).stream().findFirst();
    }

    public List<Booking.CustomerBookingView> findByCustomer(long customerUserId, LocalDate today) {
        if (!customerColumnAvailable() || !extendedColumnsAvailable()) {
            return List.of();
        }
        return jdbc.getObject().query("""
                SELECT booking_id, reference_code, full_name, phone, target_title, tour_id,
                       visit_date, session_slot, group_size, applied_unit_price, total_price, status, archived_at
                FROM dbo.Bookings
                WHERE customer_user_id = ?
                ORDER BY created_at DESC, booking_id DESC
                """, (rs, row) -> {
            LocalDate visitDate = rs.getDate("visit_date").toLocalDate();
            BookingStatus status = BookingStatus.valueOf(rs.getString("status"));
            boolean archived = dateTime(rs, "archived_at") != null;
            boolean canCancel = !archived && !status.terminal();
            String blockReason = !canCancel ? "Đơn đã kết thúc hoặc đã hủy." : "";
            return new Booking.CustomerBookingView(
                    rs.getLong("booking_id"),
                    rs.getString("reference_code"),
                    rs.getNString("full_name"),
                    rs.getString("phone"),
                    rs.getNString("target_title"),
                    nullableInt(rs, "tour_id"),
                    visitDate,
                    SessionSlot.fromValue(rs.getString("session_slot")),
                    rs.getInt("group_size"),
                    rs.getBigDecimal("applied_unit_price"),
                    rs.getBigDecimal("total_price"),
                    status,
                    archived,
                    canCancel,
                    blockReason);
        }, customerUserId);
    }

    public CatalogPage<Booking> search(BookingFilter filter, int requestedPage, int size) {
        var db = jdbc.getObject();
        boolean extended = extendedColumnsAvailable();
        var where = new StringBuilder(" FROM dbo.Bookings AS b WHERE b.archived_at ");
        where.append(filter.archived() ? "IS NOT NULL" : "IS NULL");
        var parameters = new ArrayList<Object>();
        if (filter.status() != null) {
            where.append(" AND b.status = ?");
            parameters.add(filter.status().name());
        }
        if (filter.from() != null) {
            where.append(" AND b.visit_date >= ?");
            parameters.add(Date.valueOf(filter.from()));
        }
        if (filter.to() != null) {
            where.append(" AND b.visit_date <= ?");
            parameters.add(Date.valueOf(filter.to()));
        }
        if (!filter.search().isEmpty()) {
            where.append("""
                     AND (CHARINDEX(?, REPLACE(LOWER(b.full_name) COLLATE Latin1_General_100_BIN2,
                        N'đ', N'd') COLLATE Latin1_General_100_CI_AI) > 0
                        OR CHARINDEX(?, b.reference_code COLLATE Latin1_General_100_CI_AS) > 0
                    """);
            parameters.add(filter.search());
            parameters.add(filter.search());
            if (!filter.digits().isEmpty()) {
                where.append(" OR CHARINDEX(?, REPLACE(b.phone, '+', '')) > 0");
                parameters.add(filter.digits());
            }
            where.append(")");
        }
        int count = db.queryForObject("SELECT COUNT(*)" + where, Integer.class, parameters.toArray());
        int pages = CatalogPage.pages(count, size);
        int page = CatalogPage.number(requestedPage, pages);
        if (count == 0) {
            return new CatalogPage<>(List.of(), 0, page, pages);
        }
        parameters.add((page - 1) * size);
        parameters.add(size);
        var rows = db.query("SELECT b.*" + where + """
                 ORDER BY b.created_at DESC, b.booking_id DESC
                 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """, (rs, row) -> booking(rs, extended), parameters.toArray());
        return new CatalogPage<>(rows, count, page, pages);
    }

    public Optional<Booking> find(long id) {
        boolean extended = extendedColumnsAvailable();
        return jdbc.getObject().query("SELECT * FROM dbo.Bookings WITH (HOLDLOCK) WHERE booking_id = ?",
                (rs, row) -> booking(rs, extended), id).stream().findFirst();
    }

    public Optional<Booking> lock(long id) {
        boolean extended = extendedColumnsAvailable();
        return jdbc.getObject().query("SELECT * FROM dbo.Bookings WITH (UPDLOCK, HOLDLOCK) WHERE booking_id = ?",
                (rs, row) -> booking(rs, extended), id).stream().findFirst();
    }

    public Optional<Booking.Link> targetLink(Booking booking) {
        if (booking.tourId() != null) {
            return link("SELECT slug, status FROM dbo.Tours WHERE tour_id = ?", booking.tourId());
        }
        if (booking.destinationId() != null) {
            return link("SELECT slug, status FROM dbo.Destinations WHERE destination_id = ?", booking.destinationId());
        }
        return Optional.empty();
    }

    private Optional<Booking.Link> link(String sql, int id) {
        return jdbc.getObject().query(sql, (rs, row) -> new Booking.Link(rs.getString("slug"),
                PublicationStatus.valueOf(rs.getString("status"))), id).stream().findFirst();
    }

    public List<Booking.Event> history(long id) {
        return jdbc.getObject().query("""
                SELECT event_type, from_status, to_status, actor_email, note, event_at
                FROM dbo.BookingHistory WHERE booking_id = ? ORDER BY history_id
                """, (rs, row) -> {
            var from = rs.getString("from_status");
            var rawEvent = rs.getString("event_type");
            Booking.EventType evt = switch (rawEvent) {
                case "ARCHIVED" -> Booking.EventType.ARCHIVED;
                case "STATUS_CHANGED", "AUTO_APPROVED", "DEPARTURE_CHANGED" -> Booking.EventType.STATUS_CHANGED;
                default -> Booking.EventType.RECEIVED;
            };
            return new Booking.Event(evt,
                    from == null ? null : BookingStatus.valueOf(from),
                    BookingStatus.valueOf(rs.getString("to_status")),
                    rs.getNString("actor_email"),
                    rs.getNString("note"),
                    dateTime(rs, "event_at"));
        }, id);
    }

    public int transition(Booking previous, BookingStatus target, long actor) {
        return jdbc.getObject().update("""
                UPDATE dbo.Bookings SET status = ?, revision = revision + 1, changed_at = SYSUTCDATETIME(), changed_by = ?
                WHERE booking_id = ? AND revision = ? AND status = ? AND archived_at IS NULL
                """, target.name(), actor, previous.id(), previous.revision(), previous.status().name());
    }

    public int archive(Booking previous, long actor) {
        return jdbc.getObject().update("""
                UPDATE dbo.Bookings SET archived_at = SYSUTCDATETIME(), archived_by = ?,
                    changed_at = SYSUTCDATETIME(), changed_by = ?, revision = revision + 1
                WHERE booking_id = ? AND revision = ? AND status IN ('CANCELLED', 'COMPLETED') AND archived_at IS NULL
                """, actor, actor, previous.id(), previous.revision());
    }

    public void log(long id, Booking.EventType event, BookingStatus from, Long actor, String actorEmail, String note) {
        String safeNote = note != null && note.length() > 400 ? note.substring(0, 400) : note;
        int rows = jdbc.getObject().update("""
                INSERT INTO dbo.BookingHistory (booking_id, event_type, from_status, to_status, actor_id, actor_email, note, event_at)
                SELECT booking_id, ?, ?, status, ?, ?, ?,
                    CASE WHEN ? = 'ARCHIVED' THEN archived_at ELSE COALESCE(changed_at, created_at) END
                FROM dbo.Bookings WHERE booking_id = ?
                """, event.name(), from == null ? null : from.name(), actor, actorEmail, safeNote, event.name(), id);
        if (rows != 1) {
            throw new IllegalStateException("Could not write booking history");
        }
    }

    private static Booking booking(ResultSet rs, boolean extended) throws SQLException {
        if (!extended) {
            return new Booking(rs.getLong("booking_id"), rs.getString("reference_code"), rs.getNString("full_name"),
                    rs.getString("phone"), rs.getNString("email"), rs.getDate("visit_date").toLocalDate(),
                    rs.getInt("group_size"), rs.getNString("note"), nullableInt(rs, "tour_id"),
                    nullableInt(rs, "destination_id"), rs.getNString("target_title"),
                    BookingStatus.valueOf(rs.getString("status")),
                    rs.getInt("revision"), dateTime(rs, "created_at"), dateTime(rs, "changed_at"),
                    dateTime(rs, "archived_at"));
        }
        return new Booking(rs.getLong("booking_id"), rs.getString("reference_code"), rs.getNString("full_name"),
                rs.getString("phone"), rs.getNString("email"), rs.getDate("visit_date").toLocalDate(),
                rs.getInt("group_size"), rs.getNString("note"), nullableInt(rs, "tour_id"),
                nullableInt(rs, "destination_id"), rs.getNString("target_title"),
                BookingStatus.valueOf(rs.getString("status")),
                rs.getInt("revision"), dateTime(rs, "created_at"), dateTime(rs, "changed_at"),
                dateTime(rs, "archived_at"),
                SessionSlot.fromValue(rs.getString("session_slot")),
                rs.getBigDecimal("applied_unit_price"),
                rs.getBigDecimal("total_price"));
    }

    private static Integer nullableInt(ResultSet rs, String name) throws SQLException {
        int value = rs.getInt(name);
        return rs.wasNull() ? null : value;
    }

    private static LocalDateTime dateTime(ResultSet rs, String name) throws SQLException {
        var value = rs.getTimestamp(name);
        return value == null ? null : value.toLocalDateTime();
    }
}
