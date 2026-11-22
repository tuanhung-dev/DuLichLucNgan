package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SpecialtyForm(
        @Size(max = 100, message = "Slug tối đa 100 ký tự.") String slug,
        @NotBlank(message = "Hãy nhập tên đặc sản.")
        @Size(max = 180, message = "Tên đặc sản tối đa 180 ký tự.") String title,
        @NotNull(message = "Hãy chọn nhóm đặc sản.") SpecialtyCategory category,
        @NotBlank(message = "Hãy nhập nguồn gốc.")
        @Size(max = 220, message = "Nguồn gốc tối đa 220 ký tự.") String origin,
        @NotBlank(message = "Hãy nhập mô tả ngắn.")
        @Size(max = 400, message = "Mô tả ngắn tối đa 400 ký tự.") String summary,
        @NotBlank(message = "Hãy nhập nội dung chi tiết.")
        @Size(max = 2000, message = "Nội dung tối đa 2.000 ký tự.") String description,
        @Size(max = 1500, message = "URL nguồn tối đa 1.500 ký tự.") String sourceUrl,
        @Size(max = 24, message = "Nhập giá tối đa 12 chữ số.") String referencePrice,
        @Size(max = 32, message = "Đơn vị tối đa 32 ký tự.") String priceUnit,
        @Size(max = 1500, message = "URL nguồn giá tối đa 1.500 ký tự.") String priceSourceUrl,
        @NotNull(message = "Hãy nhập thứ tự hiển thị.")
        @Min(value = 0, message = "Thứ tự hiển thị phải từ 0 trở lên.") Integer sortOrder,
        Boolean featured,
        @Size(max = 240, message = "Chứng nhận tối đa 240 ký tự.") String certification,
        @Size(max = 160, message = "Mùa vụ tối đa 160 ký tự.") String seasonWindow,
        @Size(max = 32, message = "Các tháng thu hoạch tối đa 32 ký tự.") String harvestMonths,
        @Size(max = 2500, message = "Câu chuyện sản vật tối đa 2.500 ký tự.") String story,
        @Size(max = 1500, message = "Đặc điểm nhận diện tối đa 1.500 ký tự.") String characteristics,
        @Size(max = 1500, message = "Quy trình làm / thu hoạch tối đa 1.500 ký tự.") String processSteps,
        @Size(max = 1500, message = "Thưởng thức & chế biến tối đa 1.500 ký tự.") String culinaryUses,
        @Size(max = 1500, message = "Bảo quản & đóng gói tối đa 1.500 ký tự.") String storageGuide,
        @Size(max = 100, message = "Đường dẫn điểm đến tối đa 100 ký tự.") String relatedDestinationSlug
) {
    public SpecialtyForm(
            String slug, String title, SpecialtyCategory category, String origin, String summary, String description,
            String sourceUrl, String referencePrice, String priceUnit, String priceSourceUrl,
            Integer sortOrder, Boolean featured
    ) {
        this(slug, title, category, origin, summary, description, sourceUrl, referencePrice, priceUnit, priceSourceUrl,
                sortOrder, featured, "", "", "", "", "", "", "", "", "");
    }

    public static SpecialtyForm empty() {
        return new SpecialtyForm("", "", null, "", "", "", "", "", "", "", 50, false);
    }

    public static SpecialtyForm from(ManagedSpecialty product) {
        var item = product.item();
        var profile = item.effectiveProfile();
        return new SpecialtyForm(item.slug(), item.title(), item.category(), item.origin(), item.summary(),
                item.description(), item.sourceUrl(), item.price() == null ? "" : item.price().toPlainString(),
                item.priceUnit(), item.priceSourceUrl(), product.sortOrder(), item.featured(),
                nullToEmpty(profile.certification()), nullToEmpty(profile.seasonWindow()),
                nullToEmpty(profile.harvestMonths()), nullToEmpty(profile.story()),
                nullToEmpty(profile.characteristics()), nullToEmpty(profile.processSteps()),
                nullToEmpty(profile.culinaryUses()), nullToEmpty(profile.storageGuide()),
                nullToEmpty(profile.relatedDestinationSlug()));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
