package vn.edu.lucngan.dto;

public record ManagedAccount(long id, String email, String name, Role role, boolean enabled, int revision) {
    public enum Role {
        ADMIN("Quản trị viên"), USER("Người dùng");
        private final String label;
        Role(String label) { this.label = label; }
        public String label() { return label; }
    }

    public boolean activeAdmin() { return role == Role.ADMIN && enabled; }
    public String statusLabel() { return enabled ? "Hoạt động" : "Đã vô hiệu hóa"; }
}
