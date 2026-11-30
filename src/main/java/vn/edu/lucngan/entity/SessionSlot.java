package vn.edu.lucngan.entity;

public enum SessionSlot {
    MORNING("Ca sáng (07:30)", "07:30"),
    AFTERNOON("Ca chiều (13:30)", "13:30");

    private final String label;
    private final String defaultTime;

    SessionSlot(String label, String defaultTime) {
        this.label = label;
        this.defaultTime = defaultTime;
    }

    public String label() {
        return label;
    }

    public String defaultTime() {
        return defaultTime;
    }

    public static SessionSlot fromValue(String value) {
        return "AFTERNOON".equalsIgnoreCase(value == null ? "" : value.strip()) ? AFTERNOON : MORNING;
    }
}
