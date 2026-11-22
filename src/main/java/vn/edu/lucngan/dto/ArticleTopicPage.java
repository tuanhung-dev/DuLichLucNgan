package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import vn.edu.lucngan.dto.TopicContentSupport.FactItem;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Dedicated in-depth information page for a Luc Ngan travel guide topic.
 */
public record ArticleTopicPage(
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
        return TopicContentSupport.coverPath(coverImage, "/images/thu-hoach-vai.webp");
    }

    public String detailPath() {
        return "/bai-viet/chuyen-de/" + slug;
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
        HALF_DAY_AND_ONE_DAY("lich-trinh-tu-di-mot-ngay", "Lịch trình 1 ngày", List.of(
                new Source("Gợi ý tuyến du lịch cộng đồng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                new Source("Khảo sát điểm đến du lịch vùng cây ăn quả", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html")
        )),
        WEEKEND_AND_HIGHLAND("hanh-trinh-cuoi-tuan-cam-son", "Cuối tuần 2N1Đ", List.of(
                new Source("Cổng du lịch Bắc Ninh về du lịch cộng đồng vùng hồ", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"),
                new Source("Tuyến trải nghiệm văn hóa vùng cao Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html")
        )),
        FAMILY_AND_SCHOOL_TRIPS("kinh-nghiem-di-cung-gia-dinh-tre-nho", "Gia đình & Nhóm đoàn", List.of(
                new Source("Cổng du lịch Bắc Ninh về nhà vườn đón khách tham quan", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html"),
                new Source("Giới thiệu điểm sinh thái Bầu Tiên", "https://dulichbacninh.gov.vn/kham-pha/danh-thang/bau-tien-diem-den-moi-o-bac-giang-809.html")
        )),
        FOUR_SEASONS_GUIDE("cam-nang-di-luc-ngan-bon-mua", "Cẩm nang 4 mùa", List.of(
                new Source("Tiềm năng và định hướng phát triển du lịch Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html"),
                new Source("Cổng du lịch Bắc Ninh về mùa hoa vải thiều", "https://dulichbacninh.gov.vn/kham-pha/mua-hoa-vai-thieu-luc-ngan.html")
        )),
        PACKING_AND_PHOTO_TIPS("meo-chup-anh-va-mang-qua-ve", "Ảnh đẹp & Đóng quà", List.of(
                new Source("Cổng du lịch Bắc Ninh về trải nghiệm hái vải", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html"),
                new Source("Sở Công Thương Bắc Ninh về sản phẩm Mì gạo Chũ", "https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301")
        )),
        ADMIN_UPDATES_AND_SOURCES("cap-nhat-thong-tin-va-nguon-chinh-thuc", "Tra cứu & Địa giới", List.of(
                new Source("Thông tin hành chính xã Lục Ngạn (tỉnh Bắc Ninh)", "https://lucngan.bacninh.gov.vn/news/-/details/108525/tom-tat-qua-trinh-hinh-thanh-va-phat-trien-cua-xa-luc-ngan-85944890"),
                new Source("Sở Văn hóa, Thể thao và Du lịch về hội nghị xúc tiến 2026", "https://svhttdl.bacninh.gov.vn/news/-/details/188850/hiep-hoi-du-lich-tinh-bac-ninh-to-chuc-hoi-nghi-ket-noi-xuc-tien-quang-ba-du-lich-mua-vai-thieu-tinh-nam-2026-126210402"),
                new Source("Cục Sở hữu trí tuệ về Chỉ dẫn địa lý Việt Nam", "https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam")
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
