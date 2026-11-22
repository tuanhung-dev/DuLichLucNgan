package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.Optional;

public enum SpecialtyCategory {
    FRUIT("trai-cay", "Trái cây theo mùa"),
    PROCESSED("che-bien", "Chế biến & Quà tặng"),
    NOODLES("mi-gao", "Mì gạo & Làng nghề"),
    HONEY("mat-ong", "Mật ong tự nhiên"),
    CUISINE("am-thuc", "Ẩm thực bản địa");

    private final String code;
    private final String label;

    SpecialtyCategory(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public static Optional<SpecialtyCategory> fromCode(String code) {
        return Arrays.stream(values()).filter(category -> category.code.equals(code)).findFirst();
    }
}
