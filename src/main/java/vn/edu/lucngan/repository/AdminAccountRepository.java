package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.AccountForm;
import vn.edu.lucngan.dto.ManagedAccount;

@Repository
public class AdminAccountRepository {
    private final ObjectProvider<JdbcTemplate> jdbc;

    public AdminAccountRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Users', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean adminExists() {
        return Boolean.TRUE.equals(jdbc.getObject().queryForObject("""
                SELECT CAST(CASE WHEN EXISTS (SELECT 1 FROM dbo.Users WHERE role = 'ADMIN')
                            THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean managementAvailable() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'revision') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'auth_version') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public Optional<Account> find(String email) {
        if (!available()) {
            return Optional.empty();
        }
        String version = managementAvailable() ? "auth_version" : "0 AS auth_version";
        return jdbc.getObject().query("SELECT email, password_hash, role, is_enabled, " + version
                + " FROM dbo.Users WHERE email = ?", (rs, row) -> new Account(rs.getNString("email"), rs.getString("password_hash"),
                rs.getString("role"), rs.getBoolean("is_enabled"), rs.getInt("auth_version")), email.strip().toLowerCase(Locale.ROOT))
                .stream().findFirst();
    }

    public Optional<Long> activeAdminId(String email) {
        return jdbc.getObject().query("""
                SELECT user_id FROM dbo.Users WITH (HOLDLOCK)
                WHERE email = ? AND role = 'ADMIN' AND is_enabled = 1
                """, (rs, row) -> rs.getLong("user_id"), email.strip().toLowerCase(Locale.ROOT)).stream().findFirst();
    }

    public int bootstrap(String email, String passwordHash) {
        return jdbc.getObject().update("""
                INSERT INTO dbo.Users (email, display_name, password_hash, role)
                SELECT ?, N'Quản trị viên', ?, 'ADMIN'
                WHERE NOT EXISTS (SELECT 1 FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                                  WHERE role = 'ADMIN')
                  AND NOT EXISTS (SELECT 1 FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                                  WHERE email = ?)
                """, email, passwordHash, email);
    }

    public int changePassword(String email, String previousHash, String newHash) {
        String version = managementAvailable() ? ", revision = revision + 1, auth_version = auth_version + 1" : "";
        return jdbc.getObject().update("UPDATE dbo.Users SET password_hash = ?" + version + """

                WHERE email = ? AND password_hash COLLATE Latin1_General_100_BIN2 = ?
                  AND role = 'ADMIN' AND is_enabled = 1
                """, newHash, email, previousHash);
    }

    public List<Long> lockActiveAdmins() {
        return jdbc.getObject().query("""
                SELECT user_id FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                WHERE role = 'ADMIN' AND is_enabled = 1 ORDER BY user_id
                """, (rs, row) -> rs.getLong("user_id"));
    }

    public List<ManagedAccount> managed() {
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role, is_enabled, revision
                FROM dbo.Users ORDER BY display_name, user_id
                """, (rs, row) -> managed(rs));
    }

    public Optional<ManagedAccount> managed(long id) {
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role, is_enabled, revision FROM dbo.Users WHERE user_id = ?
                """, (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public long create(AccountForm form, String passwordHash) {
        return jdbc.getObject().queryForObject("""
                INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled)
                OUTPUT inserted.user_id VALUES (?, ?, ?, ?, ?)
                """, Long.class, form.email(), form.name(), passwordHash, form.role().name(), form.active());
    }

    public int update(ManagedAccount current, AccountForm form, boolean expireSessions) {
        return jdbc.getObject().update("""
                UPDATE dbo.Users SET email = ?, display_name = ?, role = ?, is_enabled = ?,
                    revision = revision + 1, auth_version = auth_version + ?
                WHERE user_id = ? AND revision = ?
                """, form.email(), form.name(), form.role().name(), form.active(), expireSessions ? 1 : 0,
                current.id(), current.revision());
    }

    public int resetPassword(ManagedAccount current, String passwordHash) {
        return jdbc.getObject().update("""
                UPDATE dbo.Users SET password_hash = ?, revision = revision + 1, auth_version = auth_version + 1
                WHERE user_id = ? AND revision = ?
                """, passwordHash, current.id(), current.revision());
    }

    private static ManagedAccount managed(ResultSet rs) throws SQLException {
        return new ManagedAccount(rs.getLong("user_id"), rs.getNString("email"), rs.getNString("display_name"),
                ManagedAccount.Role.valueOf(rs.getString("role")), rs.getBoolean("is_enabled"), rs.getInt("revision"));
    }

    public record Account(String email, String passwordHash, String role, boolean enabled, int authVersion) {
        public Account(String email, String passwordHash, String role, boolean enabled) {
            this(email, passwordHash, role, enabled, 0);
        }
    }
}
