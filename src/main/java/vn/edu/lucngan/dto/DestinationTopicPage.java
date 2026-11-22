package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import vn.edu.lucngan.dto.TopicContentSupport.FactItem;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Dedicated in-depth information page for a Luc Ngan destination topic.
 */
public record DestinationTopicPage(
        String topicKey,
        String slug,
        String eyebrow,
        String title,
        String subtitle,
        String coverImage,
        String coverAlt,
        String keyFacts,
        String deepDiveTitle,
        String deepDiveBody,
        String checklistTitle,
        String checklistItems,
        String linkedDestinations,
        String linkedSpecialties,
        String linkedArticles,
        int sortOrder,
        PublicationStatus status
) {
    public String coverPath() {
        return TopicContentSupport.coverPath(coverImage, "/images/gioi-thieu-luc-ngan.webp");
    }

    public String detailPath() {
        return "/dia-diem/chuyen-de/" + slug;
    }

    public Optional<Topic> topicInfo() {
        if (topicKey == null || topicKey.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(Topic.values())
                .filter(topic -> topic.name().equalsIgnoreCase(topicKey.strip()))
                .findFirst();
    }

    public List<FactItem> factItems() {
        return TopicContentSupport.parseItems(keyFacts);
    }

    public List<String> deepDiveParagraphs() {
        return TopicContentSupport.splitParagraphs(deepDiveBody);
    }

    public List<FactItem> checklistEntries() {
        return TopicContentSupport.parseItems(checklistItems);
    }

    public List<String> destinationSlugs() {
        return TopicContentSupport.parseSlugs(linkedDestinations);
    }

    public List<String> specialtySlugs() {
        return TopicContentSupport.parseSlugs(linkedSpecialties);
    }

    public List<String> articleSlugs() {
        return TopicContentSupport.parseSlugs(linkedArticles);
    }

    public enum Topic {
        LAKES_AND_NATURE("ho-nuoc-va-sinh-thai", "Hồ & Rừng thông", List.of(
                new Source("Cổng du lịch Bắc Ninh về du lịch cộng đồng vùng hồ Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"),
                new Source("Giới thiệu điểm sinh thái Bầu Tiên tại Quý Sơn", "https://dulichbacninh.gov.vn/kham-pha/danh-thang/bau-tien-diem-den-moi-o-bac-giang-809.html")
        )),
        FRUIT_ORCHARDS("vuon-cay-an-qua-bon-mua", "Vườn cây 4 mùa", List.of(
                new Source("Cổng du lịch Bắc Ninh về nhà vườn đón khách tham quan", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html"),
                new Source("Khảo sát điểm đến du lịch vùng cây ăn quả Lục Ngạn", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html")
        )),
        CRAFT_VILLAGES("lang-nghe-thu-duong", "Làng nghề mì Chũ", List.of(
                new Source("Sở Công Thương Bắc Ninh về Mì gạo Chũ", "https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301"),
                new Source("Khảo sát tuyến trải nghiệm gắn với làng nghề Lục Ngạn", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html")
        )),
        HERITAGE_AND_SPIRITUAL("di-tich-den-ha-chua-am-vai", "Di tích & Tâm linh", List.of(
                new Source("Cổng du lịch Bắc Ninh về di sản và cộng đồng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"),
                new Source("Gợi ý tuyến trải nghiệm văn hóa, di tích ở Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html")
        )),
        HIGHLAND_CULTURE("cho-phien-va-van-hoa-vung-cao", "Chợ phiên vùng cao", List.of(
                new Source("Đặc sắc du lịch cộng đồng trải nghiệm vùng cao Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                new Source("Tiềm năng và định hướng phát triển du lịch Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html")
        )),
        ROUTES_AND_LOGISTICS("cung-duong-va-di-chuyen", "Cung đường & Di chuyển", List.of(
                new Source("Thông tin hành chính xã Lục Ngạn", "https://lucngan.bacninh.gov.vn/news/-/details/108525/tom-tat-qua-trinh-hinh-thanh-va-phat-trien-cua-xa-luc-ngan-85944890"),
                new Source("Gợi ý tuyến du lịch cộng đồng kết hợp vùng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html")
        ));

        private final String anchor;
        private final String label;
        private final List<Source> sources;

        Topic(String anchor, String label, List<Source> sources) {
            this.anchor = anchor;
            this.label = label;
            this.sources = sources;
        }

        public String anchor() {
            return anchor;
        }

        public String label() {
            return label;
        }

        public List<Source> sources() {
            return sources;
        }
    }

    public record Source(String label, String url) {}
}
