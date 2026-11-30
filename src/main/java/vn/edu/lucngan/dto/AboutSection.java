package vn.edu.lucngan.dto;

import java.util.List;

public enum AboutSection {
    HERO("ABOUT", "Giới thiệu mở đầu", null,
            new PageContent("Du lịch Lục Ngạn", "Tìm hiểu vùng đất Lục Ngạn qua mùa vải chín, trải nghiệm miệt vườn và đặc sản địa phương."),
            null, null, null, null),
    LANDSCAPE("ABOUT_LANDSCAPE", "Vùng đất và cảnh quan", "canh-quan",
            new PageContent("Giữa đồi vườn và mặt hồ", "Cảnh quan Lục Ngạn trải rộng từ những triền đồi cây ăn quả hình mâm xôi ở Hồng Giang, Quý Sơn, Tân Mộc đến hai mặt hồ sinh thái lớn là hồ Khuôn Thần (khoảng 240 ha) và hồ Cấm Sơn (hơn 2.600 ha). Sự giao hòa giữa đồi sỏi cơm và làn gió mát mặt nước tạo nên tiểu khí hậu đặc trưng, giúp du khách dễ dàng kết hợp ghé vườn quả buổi sáng với nghỉ mát ven hồ buổi chiều."),
            "/images/doi-ho.webp", "Toàn cảnh mặt nước xanh hồ Khuôn Thần nhìn từ đồi thông", "Hồ Khuôn Thần · Cổng Du lịch Bắc Ninh", "https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html"),
    CULTURE("ABOUT_CULTURE", "Văn hóa và làng nghề", "van-hoa",
            new PageContent("Từ câu hát đến nghề làm mì", "Đời sống văn hóa Lục Ngạn lưu giữ nét giao thoa mộc mạc của các dân tộc Kinh, Tày, Nùng, Sán Chí, Cao Lan qua làn điệu dân ca Sloong hao, lễ hội Đền Hả tưởng nhớ danh tướng Vũ Thành và phiên chợ vùng cao Tân Sơn. Dọc sông Lục Nam, làng nghề mì gạo Chũ Thủ Dương gìn giữ bí quyết tráng bánh, phơi nắng sợi mì từ gạo Bao Thai Hồng, tạo nên thức quà nức tiếng gần xa."),
            "/images/mi-gao.webp", "Phơi những phên mì gạo Chũ trắng tinh tại làng nghề Thủ Dương", "Làng nghề mì Chũ Thủ Dương · Báo Bắc Ninh", "https://baobacninhtv.vn/bg2/luc-ngan/lang-my-thu-duong-vao-mua-tet-postid390950.bbg"),
    LYCHEE("ABOUT_LYCHEE", "Vai trò của cây vải", "vai-thieu",
            new PageContent("Cây vải và nhịp sống nhà vườn", "Bén rễ từ thập niên 1960 trên đất đồi sỏi cơm, cây vải thiều đã gắn bó trọn bốn mùa cùng người nông dân Lục Ngạn — từ mùa hoa trắng tháng 3 gọi ong về làm mật đến mùa thu hái đỏ rực tháng 5–7. Được bảo hộ Chỉ dẫn địa lý tại Việt Nam (2008) và Nhật Bản số 107 (2021), mỗi chùm vải chín là kết tinh của quy trình chăm tỉa VietGAP, GlobalGAP và bàn tay cần mẫn của nhà vườn."),
            "/images/vuon-vai.webp", "Người trồng thu hái giữa đồi vải thiều chín đỏ Lục Ngạn", "Nguyễn Hữu Thông · Cổng Du lịch Bắc Ninh", "https://dulichbacninh.gov.vn/thu-vien-anh/dac-san-bac-ninh/&page=2");

    private final String key;
    private final String label;
    private final String anchor;
    private final PageContent sample;
    private final String imagePath;
    private final String imageAlt;
    private final String caption;
    private final String sourceUrl;

    AboutSection(String key, String label, String anchor, PageContent sample, String imagePath,
                 String imageAlt, String caption, String sourceUrl) {
        this.key = key;
        this.label = label;
        this.anchor = anchor;
        this.sample = sample;
        this.imagePath = imagePath;
        this.imageAlt = imageAlt;
        this.caption = caption;
        this.sourceUrl = sourceUrl;
    }

    public String key() { return key; }
    public String label() { return label; }
    public String anchor() { return anchor; }
    public PageContent sample() { return sample; }
    public String imagePath() { return imagePath; }
    public String imageAlt() { return imageAlt; }
    public String caption() { return caption; }
    public String sourceUrl() { return sourceUrl; }

    public static List<AboutSection> stories() {
        return List.of(LANDSCAPE, CULTURE, LYCHEE);
    }
}
