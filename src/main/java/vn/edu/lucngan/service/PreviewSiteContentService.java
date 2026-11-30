package vn.edu.lucngan.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.AboutSection;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.SeasonBlock;

@Service
@Profile("preview")
public class PreviewSiteContentService implements SiteContentService {
    private static final Map<String, PageContent> PAGES = new ConcurrentHashMap<>(initialPages());

    private static Map<String, PageContent> initialPages() {
        var pages = new HashMap<>(Map.ofEntries(
                Map.entry("HOME", new PageContent(
                        "Khám phá Lục Ngạn – mùa vải chín",
                        "Trải nghiệm mùa quả ngọt, khám phá vẻ đẹp thiên nhiên và thưởng thức đặc sản vùng đất Lục Ngạn.")),
                Map.entry("SPECIALTIES", new PageContent(
                        "Đặc sản Lục Ngạn",
                        "Từ biểu tượng vải thiều chín đỏ, mì gạo Chũ Thủ Dương, mật ong hoa vải đến cam lòng vàng, rượu men lá và ẩm thực dân tộc — khám phá câu chuyện, mùa vụ, cách chọn mua và bảo quản trọn vị Lục Ngạn.")),
                Map.entry(AboutSection.HERO.key(), AboutSection.HERO.sample()),
                Map.entry(AboutSection.LANDSCAPE.key(), AboutSection.LANDSCAPE.sample()),
                Map.entry(AboutSection.CULTURE.key(), AboutSection.CULTURE.sample()),
                Map.entry(AboutSection.LYCHEE.key(), AboutSection.LYCHEE.sample()),
                Map.entry("HOME_KHUON_THAN", new PageContent(
                        "Hồ Khuôn Thần",
                        "Một điểm dừng ngắm mặt nước và cảnh đồi xanh khi bạn muốn dành thêm thời gian ngoài vườn vải.")),
                Map.entry("HOME_CAM_SON", new PageContent(
                        "Hồ Cấm Sơn",
                        "Gợi ý cho chuyến đi có thêm thời gian khám phá cảnh quan hồ và các sườn đồi quanh vùng.")),
                Map.entry("HOME_LYCHEE", new PageContent(
                        "Vải thiều",
                        "Thưởng thức vải tươi tại vườn khi có hoạt động trải nghiệm. Nếu muốn mua mang về, hãy hỏi nhà vườn cách chọn và bảo quản quả.")),
                Map.entry("HOME_MI_CHU", new PageContent(
                        "Mì Chũ",
                        "Món mì gạo khô gắn với nghề làm mì ở vùng Chũ. Có thể mua mang về để nấu món nước hoặc làm mì xào.")),
                Map.entry("HOME_HALF_DAY", new PageContent(
                        "Ghé vườn vải trong nửa ngày",
                        "Dành buổi sáng để tham quan vườn, tìm hiểu cách thu hoạch và thưởng thức vải khi nhà vườn có tổ chức. Dành thời gian cuối buổi để chọn đặc sản mang về.")),
                Map.entry("HOME_FULL_DAY", new PageContent(
                        "Một ngày từ vườn vải đến ven hồ",
                        "Bắt đầu ở vườn vải, dùng bữa trưa với món địa phương, rồi chọn một điểm dừng ngắm hồ vào buổi chiều nếu thời tiết và đường đi phù hợp.")),
                Map.entry("HOME_GUIDE_ORCHARD", new PageContent(
                        "Hỏi gì trước khi đến vườn?",
                        "Xác nhận giờ đón khách, tình trạng thu hoạch, chi phí trải nghiệm và lối đi vào vườn. Hỏi trước xem có thể tự hái vải hay cần người hướng dẫn.")),
                Map.entry("HOME_GUIDE_GIFTS", new PageContent(
                        "Chọn đặc sản mang về",
                        "Hỏi thời điểm hái và cách giữ vải tươi trên đường về. Với mì Chũ đóng gói, kiểm tra ngày sản xuất, hạn dùng và hướng dẫn bảo quản.")),
                Map.entry("CONTACT_ADDRESS", new PageContent("Địa chỉ", "Trục Quốc lộ 31, xã Lục Ngạn, tỉnh Bắc Ninh")),
                Map.entry("CONTACT_PHONE", new PageContent("Điện thoại", "0987 654 321")),
                Map.entry("CONTACT_EMAIL", new PageContent("Email", "dulich@lucngan.vn")),
                Map.entry("CONTACT_FACEBOOK", new PageContent("Facebook", "https://facebook.com/dulichlucngan")),
                Map.entry("CONTACT_ZALO", new PageContent("Zalo", "https://zalo.me/0987654321"))
        ));
        for (var block : SeasonBlock.values()) {
            pages.putIfAbsent(block.key(), block.sample());
        }
        return pages;
    }

    public static void publish(String key, PageContent content) {
        if (key != null && content != null) {
            PAGES.put(key, content);
        }
    }

    public static void reset() {
        PAGES.clear();
        PAGES.putAll(initialPages());
    }

    @Override
    public Optional<PageContent> findPublished(String key) {
        return Optional.ofNullable(PAGES.get(key));
    }

    @Override
    public Map<String, PageContent> findPublished(Collection<String> keys) {
        return keys.stream().distinct().filter(PAGES::containsKey)
                .collect(Collectors.toUnmodifiableMap(Function.identity(), PAGES::get));
    }
}
