package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import vn.edu.lucngan.dto.TopicContentSupport.FactItem;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Dedicated in-depth information page for a Luc Ngan home portal topic.
 */
public record HomeTopicPage(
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
        return "/trang-chu/chuyen-de/" + slug;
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
        OVERVIEW_LAND_HERITAGE("tong-quan-vung-dat-luc-ngan", "Tổng quan vùng đất", List.of(
                new Source("Thông tin hành chính xã Lục Ngạn (tỉnh Bắc Ninh)", "https://lucngan.bacninh.gov.vn/news/-/details/108525/tom-tat-qua-trinh-hinh-thanh-va-phat-trien-cua-xa-luc-ngan-85944890"),
                new Source("Cổng du lịch Bắc Ninh về tiềm năng du lịch Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html")
        )),
        FOUR_SEASONS_CALENDAR("hanh-trinh-bon-mua-luc-ngan", "Hành trình 4 mùa", List.of(
                new Source("Cổng du lịch Bắc Ninh về mùa hoa vải thiều", "https://dulichbacninh.gov.vn/kham-pha/mua-hoa-vai-thieu-luc-ngan.html"),
                new Source("Cổng du lịch Bắc Ninh về lễ hội truyền thống Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/luc-ngan-khai-thac-le-hoi-truyen-thong-de-phat-trien-du-lich-725.html")
        )),
        LYCHEE_SEASON_HIGHLIGHT("tam-diem-mua-vai-thieu", "Tâm điểm Mùa vải", List.of(
                new Source("Cục Sở hữu trí tuệ về Chỉ dẫn địa lý Việt Nam", "https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam"),
                new Source("Cổng du lịch Bắc Ninh về trải nghiệm hái vải", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html")
        )),
        SPECIALTIES_GIFT_HUB("he-sinh-thai-dac-san-va-qua-tang", "Đặc sản & Làng nghề", List.of(
                new Source("Sở Công Thương Bắc Ninh về sản phẩm Mì gạo Chũ", "https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301"),
                new Source("Khảo sát điểm đến vùng cây ăn quả Lục Ngạn", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html")
        )),
        ECOTOURISM_AND_HERITAGE("du-lich-sinh-thai-va-di-san", "Sinh thái & Di sản", List.of(
                new Source("Du lịch cộng đồng – hướng đi bền vững của Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"),
                new Source("Giới thiệu điểm sinh thái Bầu Tiên", "https://dulichbacninh.gov.vn/kham-pha/danh-thang/bau-tien-diem-den-moi-o-bac-giang-809.html")
        )),
        TRIP_PLANNER_AND_ROUTES("len-ke-hoach-va-cung-duong-tu-di", "Cung đường & Tự túc", List.of(
                new Source("Đặc sắc du lịch cộng đồng trải nghiệm Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                new Source("Nhà vườn Lục Ngạn thu hút khách tham quan", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html")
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
