package vn.edu.lucngan.repository;

import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.CustomerProfile;
import vn.edu.lucngan.dto.CustomerProfileForm;
import vn.edu.lucngan.entity.SessionSlot;

@Repository
public class CustomerAccountRepository {
    private static final java.util.Map<String, CustomerProfile> PREVIEW_CUSTOMERS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicLong PREVIEW_USER_ID = new java.util.concurrent.atomic.AtomicLong(100);

    static {
        PREVIEW_CUSTOMERS.put("khachhang@lucngan.vn", new CustomerProfile(
                1L, "Khách hàng mẫu", "khachhang@lucngan.vn", "0912345678", "USER",
                true, SessionSlot.MORNING, false, ""));
    }

    private final ObjectProvider<JdbcTemplate> jdbc;

    public CustomerAccountRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean available() {
        var template = jdbc.getIfAvailable();
        if (template == null) {
            return false;
        }
        return Boolean.TRUE.equals(template.queryForObject(
                "SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.Users', N'U') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public boolean phoneColumnAvailable() {
        var template = jdbc.getIfAvailable();
        if (template == null) {
            return false;
        }
        return Boolean.TRUE.equals(template.queryForObject(
                "SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'phone') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public boolean profileColumnsAvailable() {
        var template = jdbc.getIfAvailable();
        if (template == null) {
            return false;
        }
        return Boolean.TRUE.equals(template.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'preferred_slot') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'default_private') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'default_note') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean revisionColumnsAvailable() {
        var template = jdbc.getIfAvailable();
        if (template == null) {
            return false;
        }
        return Boolean.TRUE.equals(template.queryForObject("""
                SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'revision') IS NOT NULL
                    AND COL_LENGTH(N'dbo.Users', N'auth_version') IS NOT NULL THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public boolean updatedAtColumnAvailable() {
        var template = jdbc.getIfAvailable();
        if (template == null) {
            return false;
        }
        return Boolean.TRUE.equals(template.queryForObject(
                "SELECT CAST(CASE WHEN COL_LENGTH(N'dbo.Users', N'updated_at') IS NOT NULL THEN 1 ELSE 0 END AS BIT)",
                Boolean.class));
    }

    public boolean emailExists(String email) {
        var template = jdbc.getIfAvailable();
        if (template == null || !available()) {
            return PREVIEW_CUSTOMERS.containsKey(email.toLowerCase(java.util.Locale.ROOT));
        }
        return Boolean.TRUE.equals(template.queryForObject(
                "SELECT CAST(CASE WHEN EXISTS (SELECT 1 FROM dbo.Users WHERE email = ?) THEN 1 ELSE 0 END AS BIT)",
                Boolean.class, email));
    }

    public Optional<CustomerProfile> findByEmail(String email) {
        var template = jdbc.getIfAvailable();
        if (template == null || !available()) {
            return Optional.ofNullable(PREVIEW_CUSTOMERS.get(email.toLowerCase(java.util.Locale.ROOT)))
                    .filter(CustomerProfile::enabled);
        }
        boolean hasPhone = phoneColumnAvailable();
        boolean hasProfile = profileColumnsAvailable();
        String phoneSelect = hasPhone ? "phone" : "CAST(NULL AS VARCHAR(20)) AS phone";
        String prefSelect = hasProfile
                ? "preferred_slot, default_private, default_note"
                : "'MORNING' AS preferred_slot, CAST(0 AS BIT) AS default_private, CAST(NULL AS NVARCHAR(400)) AS default_note";
        String sql = "SELECT user_id, display_name, email, role, is_enabled, "
                + phoneSelect + ", " + prefSelect + " FROM dbo.Users WHERE email = ?";
        return template.query(sql, (rs, row) -> new CustomerProfile(
                rs.getLong("user_id"),
                rs.getNString("display_name"),
                rs.getString("email"),
                rs.getString("phone") == null ? "" : rs.getString("phone"),
                rs.getString("role"),
                rs.getBoolean("is_enabled"),
                SessionSlot.fromValue(rs.getString("preferred_slot")),
                rs.getBoolean("default_private"),
                rs.getNString("default_note") == null ? "" : rs.getNString("default_note")
        ), email).stream().findFirst();
    }

    public Optional<Long> findActiveUserIdByEmail(String email) {
        var template = jdbc.getIfAvailable();
        if (template == null || !available()) {
            var profile = PREVIEW_CUSTOMERS.get(email.toLowerCase(java.util.Locale.ROOT));
            return profile != null && profile.enabled() ? Optional.of(profile.id()) : Optional.empty();
        }
        return template.query("SELECT user_id FROM dbo.Users WHERE email = ? AND is_enabled = 1",
                (rs, row) -> rs.getLong("user_id"), email).stream().findFirst();
    }

    public long registerCustomer(String name, String email, String phone, String passwordHash) {
        if (!available()) {
            long newId = PREVIEW_USER_ID.incrementAndGet();
            PREVIEW_CUSTOMERS.put(email.toLowerCase(java.util.Locale.ROOT), new CustomerProfile(
                    newId, name, email.toLowerCase(java.util.Locale.ROOT), phone, "USER",
                    true, SessionSlot.MORNING, false, ""));
            return newId;
        }
        var template = jdbc.getObject();
        boolean hasPhone = phoneColumnAvailable();
        boolean hasProfile = profileColumnsAvailable();
        if (hasPhone && hasProfile) {
            return template.queryForObject("""
                    INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled, phone, preferred_slot, default_private)
                    OUTPUT inserted.user_id
                    VALUES (?, ?, ?, 'USER', 1, ?, 'MORNING', 0)
                    """, Long.class, email, name, passwordHash, phone.isEmpty() ? null : phone);
        }
        if (hasPhone) {
            return template.queryForObject("""
                    INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled, phone)
                    OUTPUT inserted.user_id
                    VALUES (?, ?, ?, 'USER', 1, ?)
                    """, Long.class, email, name, passwordHash, phone.isEmpty() ? null : phone);
        }
        return template.queryForObject("""
                INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled)
                OUTPUT inserted.user_id
                VALUES (?, ?, ?, 'USER', 1)
                """, Long.class, email, name, passwordHash);
    }

    public int updateProfile(long userId, CustomerProfileForm form) {
        if (!available()) {
            var existing = PREVIEW_CUSTOMERS.values().stream().filter(p -> p.id() == userId).findFirst();
            if (existing.isPresent()) {
                var p = existing.get();
                PREVIEW_CUSTOMERS.put(p.email(), new CustomerProfile(
                        p.id(), form.name(), p.email(), form.phone(), p.role(), p.enabled(),
                        form.preferredSlot() == null ? SessionSlot.MORNING : form.preferredSlot(),
                        form.defaultPrivate(), form.defaultNote()));
                return 1;
            }
            return 0;
        }
        var template = jdbc.getObject();
        boolean hasPhone = phoneColumnAvailable();
        boolean hasProfile = profileColumnsAvailable();
        boolean hasRevision = revisionColumnsAvailable();
        boolean hasUpdatedAt = updatedAtColumnAvailable();

        StringBuilder sql = new StringBuilder("UPDATE dbo.Users SET display_name = ?");
        var args = new java.util.ArrayList<Object>();
        args.add(form.name());
        if (hasPhone) {
            sql.append(", phone = ?");
            args.add(form.phone().isEmpty() ? null : form.phone());
        }
        if (hasProfile) {
            sql.append(", preferred_slot = ?, default_private = ?, default_note = ?");
            args.add(form.preferredSlot().name());
            args.add(form.defaultPrivate());
            args.add(form.defaultNote().isEmpty() ? null : form.defaultNote());
        }
        if (hasRevision) {
            sql.append(", revision = revision + 1");
        }
        if (hasUpdatedAt) {
            sql.append(", updated_at = SYSUTCDATETIME()");
        }
        sql.append(" WHERE user_id = ? AND is_enabled = 1");
        args.add(userId);
        return template.update(sql.toString(), args.toArray());
    }

    public int changePassword(String email, String newHash) {
        if (!available()) {
            return 1;
        }
        var template = jdbc.getObject();
        StringBuilder sql = new StringBuilder("UPDATE dbo.Users SET password_hash = ?");
        if (revisionColumnsAvailable()) {
            sql.append(", revision = revision + 1, auth_version = auth_version + 1");
        }
        if (updatedAtColumnAvailable()) {
            sql.append(", updated_at = SYSUTCDATETIME()");
        }
        sql.append(" WHERE email = ? AND is_enabled = 1 AND role IN ('ADMIN', 'OPERATOR', 'USER')");
        return template.update(sql.toString(), newHash, email);
    }
}
