package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.ContactForm;
import vn.edu.lucngan.dto.ContactMessage;

@Repository
public class ContactRepository {
    private static final String DETAILS = """
            SELECT m.*, processor.email AS processor, archivist.email AS archivist
            FROM dbo.ContactMessages AS m
            LEFT JOIN dbo.Users AS processor ON processor.user_id = m.processed_by
            LEFT JOIN dbo.Users AS archivist ON archivist.user_id = m.archived_by
            """;
    private static final List<ContactMessage> IN_MEMORY_MESSAGES = new java.util.concurrent.CopyOnWriteArrayList<>(List.of(
            new ContactMessage(1L, "Nguyễn Văn An", "an.nguyen@example.com", "0912345678", "Hỏi thăm tour mùa vải", "Tôi muốn đăng ký tour mùa vải chín cho đoàn 15 người.", ContactMessage.Source.GENERAL, "NEW", LocalDateTime.now().minusHours(2), null, null, null, null),
            new ContactMessage(2L, "Trần Thị Mai", "mai.tran@example.com", "0987654321", "Liên hệ mua đặc sản", "Cần tư vấn đặt mua 50 hộp mì Chũ OCOP và mật ong làm quà tặng doanh nghiệp.", ContactMessage.Source.GENERAL, "PROCESSED", LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1), null, "admin@lucngan.vn", null),
            new ContactMessage(3L, "Lê Hoàng Long", "long.le@example.com", "0909123456", "Đăng ký trải nghiệm HTX", "Muốn kết nối HTX Mì Chũ Trại Lâm để đưa học sinh trải nghiệm thực tế.", ContactMessage.Source.SEASON, "NEW", LocalDateTime.now().minusDays(3), null, null, null, null)
    ));

    private final ObjectProvider<JdbcTemplate> jdbc;

    public ContactRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        return databaseReady();
    }

    public boolean databaseReady() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.ContactMessages', N'source_type') IS NOT NULL
                    AND COL_LENGTH(N'dbo.ContactMessages', N'archived_by') IS NOT NULL
                    AND COL_LENGTH(N'dbo.ContactMessages', N'processed_by') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public void receive(ContactForm form, String phone) {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            long newId = IN_MEMORY_MESSAGES.size() + 1;
            IN_MEMORY_MESSAGES.add(0, new ContactMessage(newId, form.fullName(), form.email(), phone, form.subject(), form.message(), ContactMessage.Source.GENERAL, "NEW", LocalDateTime.now(), null, null, null, null));
            return;
        }
        db.update("""
                INSERT INTO dbo.ContactMessages (full_name, email, phone, subject, message, source_type)
                VALUES (?, ?, ?, ?, ?, 'GENERAL')
                """, form.fullName(), form.email(), phone, form.subject(), form.message());
    }

    public CatalogPage<ContactMessage> inbox(String view, ContactMessage.Source source, String query, int requested, int size) {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            var filtered = IN_MEMORY_MESSAGES.stream()
                    .filter(m -> switch (view) {
                        case "processed" -> m.archivedAt() == null && "PROCESSED".equals(m.status());
                        case "archived" -> m.archivedAt() != null;
                        default -> m.archivedAt() == null && "NEW".equals(m.status());
                    })
                    .filter(m -> source == null || m.source() == source)
                    .filter(m -> query.isEmpty() || (m.fullName() + " " + m.subject() + " " + m.message()).toLowerCase().contains(query.toLowerCase()))
                    .toList();
            int count = filtered.size();
            int pages = CatalogPage.pages(count, size);
            int page = CatalogPage.number(requested, pages);
            var pageItems = filtered.stream().skip((long) (page - 1) * size).limit(size).toList();
            return new CatalogPage<>(pageItems, count, page, pages);
        }
        String state = switch (view) {
            case "processed" -> "m.archived_at IS NULL AND m.status = 'PROCESSED'";
            case "archived" -> "m.archived_at IS NOT NULL";
            default -> "m.archived_at IS NULL AND m.status = 'NEW'";
        };
        var where = new StringBuilder(" WHERE ").append(state);
        var parameters = new ArrayList<Object>();
        if (source != null) {
            where.append(" AND m.source_type = ?");
            parameters.add(source.name());
        }
        if (!query.isEmpty()) {
            where.append("""
                     AND CHARINDEX(?, REPLACE(LOWER(CONCAT(m.full_name, N' ',m.subject)) COLLATE Latin1_General_100_BIN2,
                        N'đ',N'd') COLLATE Latin1_General_100_CI_AI) > 0
                    """);
            parameters.add(query);
        }
        int count = db.queryForObject("SELECT COUNT(*) FROM dbo.ContactMessages AS m" + where, Integer.class, parameters.toArray());
        int pages = CatalogPage.pages(count, size);
        int page = CatalogPage.number(requested, pages);
        if (count == 0) {
            return new CatalogPage<>(List.of(), 0, page, pages);
        }
        parameters.add((page - 1) * size);
        parameters.add(size);
        var rows = db.query(DETAILS + where + " ORDER BY m.created_at DESC, m.message_id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY",
                (rs, row) -> message(rs), parameters.toArray());
        return new CatalogPage<>(rows, count, page, pages);
    }

    public Optional<ContactMessage> find(long id) {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            return IN_MEMORY_MESSAGES.stream().filter(m -> m.id() == id).findFirst();
        }
        return db.query(DETAILS + " WHERE m.message_id = ?", (rs, row) -> message(rs), id).stream().findFirst();
    }

    public boolean process(long id, long actor, ContactMessage.Source source) {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            for (int i = 0; i < IN_MEMORY_MESSAGES.size(); i++) {
                var m = IN_MEMORY_MESSAGES.get(i);
                if (m.id() == id && m.archivedAt() == null && "NEW".equals(m.status()) && (source == null || m.source() == source)) {
                    IN_MEMORY_MESSAGES.set(i, new ContactMessage(m.id(), m.fullName(), m.email(), m.phone(), m.subject(), m.message(), m.source(), "PROCESSED", m.createdAt(), LocalDateTime.now(), null, "admin@lucngan.vn", null));
                    return true;
                }
            }
            return false;
        }
        return update("""
                UPDATE dbo.ContactMessages SET status = 'PROCESSED', processed_at = SYSUTCDATETIME(), processed_by = ?
                WHERE message_id = ? AND archived_at IS NULL AND status = 'NEW'
                """, id, actor, source);
    }

    public boolean archive(long id, long actor, ContactMessage.Source source) {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            for (int i = 0; i < IN_MEMORY_MESSAGES.size(); i++) {
                var m = IN_MEMORY_MESSAGES.get(i);
                if (m.id() == id && m.archivedAt() == null && (source == null || m.source() == source)) {
                    IN_MEMORY_MESSAGES.set(i, new ContactMessage(m.id(), m.fullName(), m.email(), m.phone(), m.subject(), m.message(), m.source(), m.status(), m.createdAt(), m.processedAt(), LocalDateTime.now(), m.processor(), "admin@lucngan.vn"));
                    return true;
                }
            }
            return false;
        }
        return update("""
                UPDATE dbo.ContactMessages SET archived_at = SYSUTCDATETIME(), archived_by = ?
                WHERE message_id = ? AND archived_at IS NULL
                """, id, actor, source);
    }

    private boolean update(String sql, long id, long actor, ContactMessage.Source source) {
        var db = jdbc.getObject();
        return (source == null ? db.update(sql, actor, id) : db.update(sql + " AND source_type = ?", actor, id, source.name())) == 1;
    }

    private static ContactMessage message(ResultSet rs) throws SQLException {
        return new ContactMessage(rs.getLong("message_id"), rs.getNString("full_name"), rs.getNString("email"),
                rs.getNString("phone"), rs.getNString("subject"), rs.getNString("message"),
                ContactMessage.Source.valueOf(rs.getString("source_type")), rs.getString("status"),
                time(rs, "created_at"), time(rs, "processed_at"), time(rs, "archived_at"),
                rs.getNString("processor"), rs.getNString("archivist"));
    }

    private static LocalDateTime time(ResultSet rs, String column) throws SQLException {
        var value = rs.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }
}
