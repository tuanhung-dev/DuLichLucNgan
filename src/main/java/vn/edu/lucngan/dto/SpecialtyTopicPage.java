package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import vn.edu.lucngan.dto.TopicContentSupport.FactItem;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Dedicated in-depth information page for a Luc Ngan specialty topic.
 */
public record SpecialtyTopicPage(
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
        return TopicContentSupport.coverPath(coverImage, "/images/ro-vai.webp");
    }

    public String detailPath() {
        return "/dac-san/chuyen-de/" + slug;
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
        SEASONAL_MAP("lich-dac-san-4-mua", "Lịch 4 mùa", List.of(
                new Source("Cổng du lịch Bắc Ninh về vùng cây ăn quả Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html"),
                new Source("Thông tin du lịch Bắc Ninh về mùa hoa vải thiều", "https://dulichbacninh.gov.vn/kham-pha/mua-hoa-vai-thieu-luc-ngan.html"),
                new Source("Đài Tiếng nói Việt Nam (VOV) – Nghề nuôi ong mùa hoa vải tại Tân Sơn", "https://vov.gov.vn/mat-ong-hoa-vai-o-bac-giang-duoc-mua-duoc-gia-dtnew-1079807"),
                new Source("Cục Sở hữu trí tuệ – Đặc tính và mùa thu hoạch của vải thiều Lục Ngạn (trang in 31)", "https://ipvietnam.gov.vn/documents/20195/811934/Ch%E1%BB%89%20d%E1%BA%ABn%20%C4%91%E1%BB%8Ba%20l%C3%BD%20%E2%80%93%20Di%20s%E1%BA%A3n%20thi%C3%AAn%20nhi%C3%AAn%20v%C3%A0%20v%C4%83n%20h%C3%B3a%20Vi%E1%BB%87t%20%28ti%E1%BA%BFng%20Vi%E1%BB%87t%29.pdf/a56b0cb4-d8bd-475a-be64-bba40329fb9f"),
                new Source("Cổng du lịch thông minh Bắc Giang – Vụ vải sớm tại Tân Lập cuối tháng 5 năm 2023", "https://mybacgiang.vn/vi/detailnews/?id=news_2486&t=bac-giang-vai-som-ma-dep-hut-khach")
        )),
        CITRUS_ORCHARDS("cam-buoi-thu-dong", "Cam & Bưởi", List.of(
                new Source("Báo cáo nhiệm vụ KHCN về Cam và sản phẩm đặc trưng Lục Ngạn", "https://nhiemvukhcn.bacgiang.gov.vn/sites/default/files/2025-03/025178008614.1.004460.2.18.BAOCAOKETQUANUNGDAO_signed.pdf"),
                new Source("Khảo sát điểm đến du lịch vùng cây ăn quả Lục Ngạn", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html"),
                new Source("Báo Bắc Giang – Cam lòng vàng, cam ngọt và bưởi trong vườn ở Xẻ Cũ", "https://baobacninhtv.vn/bg2/luc-ngan/bac-giang-ngam-vuon-cam-buoi-huu-co-doanh-thu-gan-7-ty-dong.bbg"),
                new Source("Cục Du lịch Quốc gia Việt Nam – Những vườn cây có múi ở vùng Lục Ngạn", "https://vietnamtourism.gov.vn/post/44118"),
                new Source("Trung tâm Khuyến nông Quốc gia – Vườn bưởi da xanh ở Xẻ Cũ qua ghi chép năm 2026", "https://khuyennongvn.gov.vn/guong-san-xuat-gioi/vuon-buoi-da-xanh-tren-vung-dat-vai-thieu-32068.html")
        )),
        MI_CHU_CRAFT("lang-nghe-mi-chu", "Mì gạo Chũ", List.of(
                new Source("Sở Công Thương Bắc Ninh về sản phẩm đặc sản Mì gạo Chũ", "https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301"),
                new Source("Gợi ý tuyến trải nghiệm gắn với làng nghề mì Chũ", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                new Source("Báo Nhân Dân – Nghề làm mì gạo ở Thủ Dương", "https://nhandan.vn/dua-huong-vi-viet-nam-den-the-gioi-post891771.html"),
                new Source("Báo Nhân Dân – Phóng sự ảnh tại Hợp tác xã Trại Lâm, Nam Dương", "https://nhandan.vn/anh-mi-chu-tinh-hoa-tu-gao-va-nang-post921974.html")
        )),
        HONEY_AND_PROCESSED("mat-ong-do-kho", "Mật ong & Đồ khô", List.of(
                new Source("Báo cáo nhiệm vụ KHCN về Mật ong và nông sản Lục Ngạn", "https://nhiemvukhcn.bacgiang.gov.vn/sites/default/files/2025-03/025178008614.1.004460.2.18.BAOCAOKETQUANUNGDAO_signed.pdf"),
                new Source("Thông tin vải thiều sấy khô của HTX Phì Điền", "https://lmhtx.bacninh.gov.vn/node/2478?page=8"),
                new Source("Đài Tiếng nói Việt Nam (VOV) – Nghề nuôi ong mùa hoa vải tại Tân Sơn", "https://vov.gov.vn/mat-ong-hoa-vai-o-bac-giang-duoc-mua-duoc-gia-dtnew-1079807"),
                new Source("Báo Nhân Dân – Hồ sơ sản phẩm vải thiều sấy khô của Hợp tác xã Hằng Hiếu", "https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html"),
                new Source("VnExpress – Nghề làm rượu men lá của người Nùng ở Kiên Thành", "https://vnexpress.net/thuong-thuc-ruou-men-la-cua-nguoi-nung-2307707.html")
        )),
        HIGHLAND_CUISINE("am-thuc-vung-cao", "Ẩm thực vùng cao", List.of(
                new Source("Cổng du lịch Bắc Ninh về du lịch cộng đồng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                new Source("Thông tin du lịch bền vững vùng hồ và bản làng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"),
                new Source("Báo Bắc Giang – Xôi ba màu và xôi ngũ sắc trong đời sống người Nùng ở Lục Ngạn", "https://www.baobacninhtv.vn/dam-da-huong-vi-dat-troi-postid365733.bbg"),
                new Source("Thông tin du lịch Bắc Ninh – Món bánh trứng kiến ở vùng Tây Yên Tử", "https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/trung-kien-thoi-tran-mien-tay-yen-tu-190.html")
        )),
        GIFT_AND_QUALITY_GUIDE("bi-quyet-chon-qua", "Chọn quà & Nhãn mác", List.of(
                new Source("Cổng truy xuất nguồn gốc sản phẩm Vải thiều Lục Ngạn", "https://txng.bacgiang.gov.vn/Portal/ChiTietSanPham?dn=2209&id=4042&loai=159"),
                new Source("Cục Sở hữu trí tuệ Việt Nam về Chỉ dẫn địa lý đã được bảo hộ", "https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam"),
                new Source("Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF)", "https://www.maff.go.jp/j/shokusan/gi_act/register/0107/index.html"),
                new Source("Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) – Hồ sơ chỉ dẫn địa lý số 107 của vải thiều Lục Ngạn", "https://www.maff.go.jp/e/policies/intel/gi_act/register/s107.html"),
                new Source("Báo Nhân Dân – Hồ sơ sản phẩm vải thiều sấy khô của Hợp tác xã Hằng Hiếu", "https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html")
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
