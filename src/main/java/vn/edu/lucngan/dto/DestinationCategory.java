package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.Optional;

public enum DestinationCategory {
    ORCHARD("vuon-cay", "Vườn cây ăn quả"),
    LANDSCAPE("canh-quan", "Hồ & Cảnh quan"),
    CRAFT("lang-nghe", "Làng nghề truyền thống"),
    HERITAGE("di-tich", "Di tích & Tâm linh"),
    CULTURE("van-hoa", "Văn hóa & Chợ phiên");

    private final String code;
    private final String label;

    DestinationCategory(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public static Optional<DestinationCategory> fromCode(String code) {
        return Arrays.stream(values()).filter(category -> category.code.equals(code)).findFirst();
    }
}
