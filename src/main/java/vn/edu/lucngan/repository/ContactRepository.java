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
    private final ObjectProvider<JdbcTemplate> jdbc;

    public ContactRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.ContactMessages', N'source_type') IS NOT NULL
                    AND COL_LENGTH(N'dbo.ContactMessages', N'archived_by') IS NOT NULL
                    AND COL_LENGTH(N'dbo.ContactMessages', N'processed_by') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public void receive(ContactForm form, String phone) {
        jdbc.getObject().update("""
                INSERT INTO dbo.ContactMessages (full_name, email, phone, subject, message, source_type)
                VALUES (?, ?, ?, ?, ?, 'GENERAL')
                """, form.fullName(), form.email(), phone, form.subject(), form.message());
    }

    public CatalogPage<ContactMessage> inbox(String view, ContactMessage.Source source, String query, int requested, int size) {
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
        var db = jdbc.getObject();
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
        return jdbc.getObject().query(DETAILS + " WHERE m.message_id = ?", (rs, row) -> message(rs), id).stream().findFirst();
    }

    public boolean process(long id, long actor, ContactMessage.Source source) {
        return update("""
                UPDATE dbo.ContactMessages SET status = 'PROCESSED', processed_at = SYSUTCDATETIME(), processed_by = ?
                WHERE message_id = ? AND archived_at IS NULL AND status = 'NEW'
                """, id, actor, source);
    }

    public boolean archive(long id, long actor, ContactMessage.Source source) {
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
