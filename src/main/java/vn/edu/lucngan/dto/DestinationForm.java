package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.Locale;

public record DestinationForm(
        @Size(max = 100, message = "Đường dẫn tối đa 100 ký tự.") String slug,
        @NotBlank(message = "Hãy nhập tên địa điểm.")
        @Size(max = 160, message = "Tên địa điểm tối đa 160 ký tự.") String title,
        @NotNull(message = "Hãy chọn nhóm địa điểm.") DestinationCategory category,
        @NotBlank(message = "Hãy nhập khu vực hoặc địa chỉ.")
        @Size(max = 180, message = "Khu vực tối đa 180 ký tự.") String area,
        @NotBlank(message = "Hãy nhập mô tả ngắn.")
        @Size(max = 800, message = "Mô tả ngắn tối đa 800 ký tự.") String summary,
        @NotBlank(message = "Hãy nhập nội dung chi tiết.")
        @Size(max = 3000, message = "Nội dung tối đa 3.000 ký tự.") String description,
        @Size(max = 1500, message = "URL nguồn tối đa 1.500 ký tự.") String sourceUrl,
        @Size(max = 1500, message = "URL bản đồ tối đa 1.500 ký tự.") String mapUrl,
        @NotNull(message = "Hãy nhập thứ tự hiển thị.")
        @Min(value = 0, message = "Thứ tự cần từ 0 trở lên.")
        @Max(value = 10000, message = "Thứ tự tối đa 10.000.") Integer sortOrder,
        Boolean featured,
        @Size(max = 160, message = "Thời điểm đẹp nhất tối đa 160 ký tự.") String bestSeason,
        @Size(max = 120, message = "Khung giờ lý tưởng tối đa 120 ký tự.") String idealHours,
        @Size(max = 100, message = "Thời lượng gợi ý tối đa 100 ký tự.") String suggestedDuration,
        @Size(max = 180, message = "Khoảng cách tối đa 180 ký tự.") String distanceFromCenter,
        @Size(max = 2500, message = "Câu chuyện cảnh quan tối đa 2.500 ký tự.") String landscapeStory,
        @Size(max = 1500, message = "Điểm nhấn trải nghiệm tối đa 1.500 ký tự.") String highlights,
        @Size(max = 1500, message = "Hướng dẫn đường đi tối đa 1.500 ký tự.") String gettingThere,
        @Size(max = 1500, message = "Lưu ý tham quan tối đa 1.500 ký tự.") String visitorNotes,
        @Size(max = 300, message = "Danh sách slug đặc sản tối đa 300 ký tự.") String specialtySlugs,
        @Size(max = 24, message = "Vĩ độ tối đa 24 ký tự.") String latitude,
        @Size(max = 24, message = "Kinh độ tối đa 24 ký tự.") String longitude
) {
    public DestinationForm(
            String slug, String title, DestinationCategory category, String area, String summary, String description,
            String sourceUrl, String mapUrl, Integer sortOrder, Boolean featured
    ) {
        this(slug, title, category, area, summary, description, sourceUrl, mapUrl, sortOrder, featured,
                "", "", "", "", "", "", "", "", "", "", "");
    }

    public DestinationForm(
            String slug, String title, DestinationCategory category, String area, String summary, String description,
            String sourceUrl, String mapUrl, Integer sortOrder, Boolean featured,
            String bestSeason, String idealHours, String suggestedDuration, String distanceFromCenter,
            String landscapeStory, String highlights, String gettingThere, String visitorNotes, String specialtySlugs
    ) {
        this(slug, title, category, area, summary, description, sourceUrl, mapUrl, sortOrder, featured,
                bestSeason, idealHours, suggestedDuration, distanceFromCenter, landscapeStory, highlights,
                gettingThere, visitorNotes, specialtySlugs, "", "");
    }

    public static DestinationForm empty() {
        return new DestinationForm("", "", null, "", "", "", "", "", 50, false);
    }

    public static DestinationForm from(String slug, Destination.Content content) {
        var profile = content.effectiveProfile();
        return new DestinationForm(slug, content.title(), content.category(), content.area(), content.summary(),
                content.description(), content.sourceUrl(), content.mapUrl(), content.sortOrder(), content.featured(),
                nullToEmpty(profile.bestSeason()), nullToEmpty(profile.idealHours()),
                nullToEmpty(profile.suggestedDuration()), nullToEmpty(profile.distanceFromCenter()),
                nullToEmpty(profile.landscapeStory()), nullToEmpty(profile.highlights()),
                nullToEmpty(profile.gettingThere()), nullToEmpty(profile.visitorNotes()),
                nullToEmpty(profile.specialtySlugs()),
                formatCoordinate(profile.latitude()), formatCoordinate(profile.longitude()));
    }

    private static String formatCoordinate(Double value) {
        return value == null ? "" : String.format(Locale.ROOT, "%.6f", value);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public static String googleMapsUrl(String value) {
        var secureUrl = Specialty.httpsUrl(value);
        if (secureUrl == null) {
            return null;
        }
        var uri = URI.create(secureUrl);
        var host = uri.getHost().toLowerCase(Locale.ROOT);
        var path = uri.getPath();
        boolean googleMaps = switch (host) {
            case "www.google.com", "google.com" -> path.equals("/maps") || path.startsWith("/maps/");
            case "maps.google.com" -> path.isEmpty() || path.equals("/") || path.equals("/maps") || path.startsWith("/maps/");
            case "maps.app.goo.gl" -> path.length() > 1;
            case "goo.gl" -> path.startsWith("/maps/");
            default -> false;
        };
        return googleMaps && (uri.getPort() == -1 || uri.getPort() == 443) ? secureUrl : null;
    }
}
