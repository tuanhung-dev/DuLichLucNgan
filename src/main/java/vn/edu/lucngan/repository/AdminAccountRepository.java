package vn.edu.lucngan.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.AccountForm;
import vn.edu.lucngan.dto.ManagedAccount;

@Repository
public class AdminAccountRepository {
    private static final String DEFAULT_ADMIN_HASH = new BCryptPasswordEncoder().encode("Admin123");
    private static final Map<String, Account> PREVIEW_ACCOUNTS = new ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicLong IN_MEMORY_ID_SEQ = new java.util.concurrent.atomic.AtomicLong(10);
    private static final List<ManagedAccount> IN_MEMORY_MANAGED = new java.util.concurrent.CopyOnWriteArrayList<>();

    static {
        resetPreviewAccounts();
    }

    public static void resetPreviewAccounts() {
        PREVIEW_ACCOUNTS.clear();
        PREVIEW_ACCOUNTS.put("admin@lucngan.vn",
                new Account("admin@lucngan.vn", DEFAULT_ADMIN_HASH, "ADMIN", true, 1));
        IN_MEMORY_MANAGED.clear();
        IN_MEMORY_MANAGED.add(
                new ManagedAccount(1L, "admin@lucngan.vn", "Admin điều hành", ManagedAccount.Role.ADMIN, true, 1, "0987654321", true, "Quản trị hệ thống")
        );
        IN_MEMORY_ID_SEQ.set(10);
    }

    private final ObjectProvider<JdbcTemplate> jdbc;

    public AdminAccountRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public void registerPreviewAccount(String email, String passwordHash, String role) {
        registerPreviewAccount(0L, null, email, null, passwordHash, role);
    }

    public void registerPreviewAccount(long userId, String displayName, String email, String phone, String passwordHash, String role) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalized = email.strip().toLowerCase(Locale.ROOT);
        int nextVersion = PREVIEW_ACCOUNTS.containsKey(normalized) ? PREVIEW_ACCOUNTS.get(normalized).authVersion() + 1 : 1;
        PREVIEW_ACCOUNTS.put(normalized, new Account(normalized, passwordHash, role, true, nextVersion));

        long managedId = userId > 0 ? userId : IN_MEMORY_ID_SEQ.incrementAndGet();
        String cleanName = (displayName == null || displayName.isBlank()) ? normalized : displayName.strip();
        String cleanPhone = (phone == null || phone.isBlank()) ? null : phone.strip();
        ManagedAccount.Role managedRole;
        try {
            managedRole = ManagedAccount.Role.valueOf(role);
        } catch (Exception e) {
            managedRole = ManagedAccount.Role.USER;
        }
        IN_MEMORY_MANAGED.removeIf(acc -> acc.email().equalsIgnoreCase(normalized) || acc.id() == managedId);
        IN_MEMORY_MANAGED.add(new ManagedAccount(
                managedId, normalized, cleanName, managedRole, true, nextVersion, cleanPhone, false, null));
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Users', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean adminExists() {
        if (!available()) {
            return false;
        }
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

    public boolean guideProfileAvailable() {
        var db = jdbc.getIfAvailable();
        return db != null && Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'phone') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'can_guide') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'guide_specialty') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public Optional<Account> find(String email) {
        if (!available()) {
            if (email == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(PREVIEW_ACCOUNTS.get(email.strip().toLowerCase(Locale.ROOT)));
        }
        String version = managementAvailable() ? "auth_version" : "0 AS auth_version";
        return jdbc.getObject().query("SELECT email, password_hash, role, is_enabled, " + version
                        + " FROM dbo.Users WHERE email = ?", (rs, row) -> new Account(rs.getNString("email"),
                        rs.getString("password_hash"), rs.getString("role"), rs.getBoolean("is_enabled"),
                        rs.getInt("auth_version")), email.strip().toLowerCase(Locale.ROOT))
                .stream().findFirst();
    }

    public Optional<Long> activeAdminId(String email) {
        if (!available() || email == null || email.isBlank()) {
            if (email != null && !email.isBlank()) {
                return Optional.of(1L);
            }
            return Optional.empty();
        }
        return jdbc.getObject().query("""
                SELECT user_id FROM dbo.Users WITH (HOLDLOCK)
                WHERE email = ? AND role = 'ADMIN' AND is_enabled = 1
                """, (rs, row) -> rs.getLong("user_id"), email.strip().toLowerCase(Locale.ROOT)).stream().findFirst();
    }

    public Optional<StaffIdentity> activeStaff(String email) {
        if (!available()) {
            if (email != null && !email.isBlank()) {
                String clean = email.strip();
                return Optional.of(new StaffIdentity(1L, clean,
                        "admin@lucngan.vn".equalsIgnoreCase(clean) ? "Quản trị viên mẫu" : clean,
                        ManagedAccount.Role.ADMIN, "0987654321", true, "Đặc sản & Mùa vải"));
            }
            return Optional.empty();
        }
        String normalized = email.strip().toLowerCase(Locale.ROOT);
        if (guideProfileAvailable()) {
            return jdbc.getObject().query("""
                    SELECT user_id, email, display_name, role, phone, can_guide, guide_specialty
                    FROM dbo.Users WITH (HOLDLOCK)
                    WHERE email = ? AND role IN ('ADMIN', 'OPERATOR') AND is_enabled = 1
                    """, (rs, row) -> new StaffIdentity(rs.getLong("user_id"), rs.getNString("email"),
                    rs.getNString("display_name"), ManagedAccount.Role.valueOf(rs.getString("role")),
                    rs.getString("phone"), rs.getBoolean("can_guide"), rs.getNString("guide_specialty")), normalized)
                    .stream().findFirst();
        }
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role
                FROM dbo.Users WITH (HOLDLOCK)
                WHERE email = ? AND role IN ('ADMIN', 'OPERATOR') AND is_enabled = 1
                """, (rs, row) -> new StaffIdentity(rs.getLong("user_id"), rs.getNString("email"),
                rs.getNString("display_name"), ManagedAccount.Role.valueOf(rs.getString("role")),
                null, true, null), normalized).stream().findFirst();
    }

    public Optional<Long> activeStaffId(String email) {
        if (!available() || email == null || email.isBlank()) {
            if (email != null && !email.isBlank()) {
                return Optional.of(1L);
            }
            return Optional.empty();
        }
        return jdbc.getObject().query("""
                SELECT user_id FROM dbo.Users WITH (HOLDLOCK)
                WHERE email = ? AND role IN ('ADMIN', 'OPERATOR') AND is_enabled = 1
                """, (rs, row) -> rs.getLong("user_id"), email.strip().toLowerCase(Locale.ROOT)).stream().findFirst();
    }

    public List<GuideOption> activeGuides() {
        if (!available()) {
            return List.of();
        }
        if (guideProfileAvailable()) {
            return jdbc.getObject().query("""
                    SELECT user_id, email, display_name, role, phone, guide_specialty
                    FROM dbo.Users
                    WHERE is_enabled = 1 AND role IN ('ADMIN', 'OPERATOR') AND can_guide = 1
                    ORDER BY CASE WHEN role = 'ADMIN' THEN 0 ELSE 1 END, display_name, user_id
                    """, (rs, row) -> new GuideOption(rs.getLong("user_id"), rs.getNString("email"),
                    rs.getNString("display_name"), ManagedAccount.Role.valueOf(rs.getString("role")),
                    rs.getString("phone"), rs.getNString("guide_specialty")));
        }
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role
                FROM dbo.Users
                WHERE is_enabled = 1 AND role IN ('ADMIN', 'OPERATOR')
                ORDER BY display_name, user_id
                """, (rs, row) -> new GuideOption(rs.getLong("user_id"), rs.getNString("email"),
                rs.getNString("display_name"), ManagedAccount.Role.valueOf(rs.getString("role")),
                null, null));
    }

    public int bootstrap(String email, String passwordHash) {
        return jdbc.getObject().update("""
                INSERT INTO dbo.Users (email, display_name, password_hash, role)
                SELECT ?, N'Admin điều hành', ?, 'ADMIN'
                WHERE NOT EXISTS (SELECT 1 FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                                  WHERE role = 'ADMIN')
                  AND NOT EXISTS (SELECT 1 FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                                  WHERE email = ?)
                """, email, passwordHash, email);
    }

    public int repairPasswordIfInvalid(String email, String validPasswordHash) {
        if (!available() || email == null || email.isBlank()) {
            return 0;
        }
        String version = managementAvailable() ? ", revision = revision + 1, auth_version = auth_version + 1" : "";
        return jdbc.getObject().update("UPDATE dbo.Users SET password_hash = ?, is_enabled = 1" + version + """
                 WHERE email = ?
                   AND (password_hash IS NULL
                        OR (password_hash NOT LIKE '$2a$%' AND password_hash NOT LIKE '$2b$%' AND password_hash NOT LIKE '$2y$%'))
                """, validPasswordHash, email.strip().toLowerCase(Locale.ROOT));
    }

    public int changePassword(String email, String previousHash, String newHash) {
        if (!available()) {
            if (email == null) {
                return 0;
            }
            String normalized = email.strip().toLowerCase(Locale.ROOT);
            Account existing = PREVIEW_ACCOUNTS.get(normalized);
            if (existing != null) {
                PREVIEW_ACCOUNTS.put(normalized, new Account(normalized, newHash, existing.role(), existing.enabled(), existing.authVersion() + 1));
                return 1;
            }
            return 0;
        }
        String version = managementAvailable() ? ", revision = revision + 1, auth_version = auth_version + 1" : "";
        return jdbc.getObject().update("UPDATE dbo.Users SET password_hash = ?" + version + """

                WHERE email = ? AND password_hash COLLATE Latin1_General_100_BIN2 = ?
                  AND role IN ('ADMIN', 'OPERATOR') AND is_enabled = 1
                """, newHash, email, previousHash);
    }

    public List<Long> lockActiveAdmins() {
        if (!available()) {
            return IN_MEMORY_MANAGED.stream()
                    .filter(ManagedAccount::activeAdmin)
                    .map(ManagedAccount::id)
                    .toList();
        }
        return jdbc.getObject().query("""
                SELECT user_id FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
                WHERE role = 'ADMIN' AND is_enabled = 1 ORDER BY user_id
                """, (rs, row) -> rs.getLong("user_id"));
    }

    public List<ManagedAccount> managed() {
        if (!available()) {
            return List.copyOf(IN_MEMORY_MANAGED);
        }
        if (guideProfileAvailable()) {
            return jdbc.getObject().query("""
                    SELECT user_id, email, display_name, role, is_enabled, revision, phone, can_guide, guide_specialty
                    FROM dbo.Users ORDER BY display_name, user_id
                    """, (rs, row) -> managedWithGuide(rs));
        }
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role, is_enabled, revision
                FROM dbo.Users ORDER BY display_name, user_id
                """, (rs, row) -> managed(rs));
    }

    public Optional<ManagedAccount> managed(long id) {
        if (!available()) {
            return IN_MEMORY_MANAGED.stream().filter(a -> a.id() == id).findFirst();
        }
        if (guideProfileAvailable()) {
            return jdbc.getObject().query("""
                    SELECT user_id, email, display_name, role, is_enabled, revision, phone, can_guide, guide_specialty
                    FROM dbo.Users WHERE user_id = ?
                    """, (rs, row) -> managedWithGuide(rs), id).stream().findFirst();
        }
        return jdbc.getObject().query("""
                SELECT user_id, email, display_name, role, is_enabled, revision FROM dbo.Users WHERE user_id = ?
                """, (rs, row) -> managed(rs), id).stream().findFirst();
    }

    public long create(AccountForm form, String passwordHash) {
        if (guideProfileAvailable()) {
            return jdbc.getObject().queryForObject("""
                    INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled, phone, can_guide, guide_specialty)
                    OUTPUT inserted.user_id VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, Long.class, form.email(), form.name(), passwordHash, form.role().name(), form.active(),
                    nullable(form.phone()), form.guideEnabled(), nullable(form.guideSpecialty()));
        }
        return jdbc.getObject().queryForObject("""
                INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled)
                OUTPUT inserted.user_id VALUES (?, ?, ?, ?, ?)
                """, Long.class, form.email(), form.name(), passwordHash, form.role().name(), form.active());
    }

    public int update(ManagedAccount current, AccountForm form, boolean expireSessions) {
        if (guideProfileAvailable()) {
            return jdbc.getObject().update("""
                    UPDATE dbo.Users SET email = ?, display_name = ?, role = ?, is_enabled = ?,
                        phone = ?, can_guide = ?, guide_specialty = ?,
                        revision = revision + 1, auth_version = auth_version + ?
                    WHERE user_id = ? AND revision = ?
                    """, form.email(), form.name(), form.role().name(), form.active(),
                    nullable(form.phone()), form.guideEnabled(), nullable(form.guideSpecialty()),
                    expireSessions ? 1 : 0, current.id(), current.revision());
        }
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

    private static ManagedAccount managedWithGuide(ResultSet rs) throws SQLException {
        return new ManagedAccount(rs.getLong("user_id"), rs.getNString("email"), rs.getNString("display_name"),
                ManagedAccount.Role.valueOf(rs.getString("role")), rs.getBoolean("is_enabled"), rs.getInt("revision"),
                rs.getString("phone"), rs.getBoolean("can_guide"), rs.getNString("guide_specialty"));
    }

    private static String nullable(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    public record Account(String email, String passwordHash, String role, boolean enabled, int authVersion) {
        public Account(String email, String passwordHash, String role, boolean enabled) {
            this(email, passwordHash, role, enabled, 0);
        }
    }

    public record StaffIdentity(long id, String email, String name, ManagedAccount.Role role,
                                String phone, boolean canGuide, String guideSpecialty) {
        public boolean admin() {
            return role == ManagedAccount.Role.ADMIN;
        }
    }

    public record GuideOption(long id, String email, String name, ManagedAccount.Role role,
                              String phone, String guideSpecialty) {}
}
