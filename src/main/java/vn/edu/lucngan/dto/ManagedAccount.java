package vn.edu.lucngan.dto;

public record ManagedAccount(
        long id,
        String email,
        String name,
        Role role,
        boolean enabled,
        int revision,
        String phone,
        boolean canGuide,
        String guideSpecialty
) {
    public ManagedAccount(long id, String email, String name, Role role, boolean enabled, int revision) {
        this(id, email, name, role, enabled, revision, null, true, null);
    }

    public enum Role {
        ADMIN("Admin điều hành"),
        OPERATOR("Quản trị viên"),
        USER("Người dùng");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public boolean staff() {
            return this == ADMIN || this == OPERATOR;
        }
    }

    public boolean activeAdmin() {
        return role == Role.ADMIN && enabled;
    }

    public boolean activeStaff() {
        return role.staff() && enabled;
    }

    public String statusLabel() {
        return enabled ? "Hoạt động" : "Đã vô hiệu hóa";
    }

    public String guideStatusLabel() {
        if (!role.staff()) {
            return "Không dẫn tour";
        }
        return canGuide ? "Tham gia dẫn tour" : "Chỉ điều phối";
    }
}
