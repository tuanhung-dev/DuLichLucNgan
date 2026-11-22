package vn.edu.lucngan.dto;

import java.util.List;

public record SeasonGuideSection(Topic topic, List<PageContent> entries) {
    public enum Topic {
        TIMING("nhip-mua-vai", "Mùa vụ", "Từ vải chín sớm đến chính vụ",
                List.of(SeasonBlock.WINDOW_OVERVIEW, SeasonBlock.EARLY_FRUIT, SeasonBlock.MAIN_CROP, SeasonBlock.PLAN_BY_ORCHARD),
                List.of(
                        new Source("Cổng du lịch Bắc Ninh về mùa thu hoạch", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html"),
                        new Source("Khuyến nông Bắc Ninh ghi nhận đầu vụ 2026", "https://ttkn.bacninh.gov.vn/en/news/-/details/24676201/bac-ninh-gia-vai-thieu-tang-cao-nguoi-trong-phan-khoi-buoc-vao-vu-thu-hoach-119663401")
                )),
        ORIGINS("cau-chuyen-vai-thieu", "Vùng vải", "Câu chuyện vải thiều Lục Ngạn",
                List.of(SeasonBlock.LYCHEE_HISTORY, SeasonBlock.LYCHEE_TERRAIN, SeasonBlock.LYCHEE_PROFILE,
                        SeasonBlock.GI_RECOGNITION, SeasonBlock.ORCHARD_STANDARDS, SeasonBlock.ADDRESS_NOTE),
                List.of(
                        new Source("Cục Sở hữu trí tuệ về vải thiều Lục Ngạn", "https://ipvietnam.gov.vn/documents/20195/811934/Ch%E1%BB%89%20d%E1%BA%ABn%20%C4%91%E1%BB%8Ba%20l%C3%BD%20%E2%80%93%20Di%20s%E1%BA%A3n%20thi%C3%AAn%20nhi%C3%AAn%20v%C3%A0%20v%C4%83n%20h%C3%B3a%20Vi%E1%BB%87t%20%28ti%E1%BA%BFng%20Vi%E1%BB%87t%29.pdf/a56b0cb4-d8bd-475a-be64-bba40329fb9f"),
                        new Source("Thông tin chỉ dẫn địa lý tại Việt Nam", "https://lmhtx.bacninh.gov.vn/node/2274?page=1"),
                        new Source("Hồ sơ đăng ký số 107 tại Nhật Bản", "https://www.maff.go.jp/j/shokusan/gi_act/register/0107/index.html"),
                        new Source("Hội Nông dân Bắc Ninh về quy trình chăm sóc vải", "https://hoinongdan.bacninh.gov.vn/18903-nha-vuon-luc-ngan-cham-soc-vai-thieu-theo-quy-trinh-an-toan-sinh-hoc.html"),
                        new Source("Thông tin hành chính xã Lục Ngạn", "https://lucngan.bacninh.gov.vn/news/-/details/108525/tom-tat-qua-trinh-hinh-thanh-va-phat-trien-cua-xa-luc-ngan-85944890"),
                        new Source("Kế hoạch sản xuất và tiêu thụ vải năm 2026", "https://lucngan.bacninh.gov.vn/en/news/-/details/108525/luc-ngan-chu-ong-cac-giai-phap-bao-am-tieu-thu-vai-thieu-nam-2026-113741239")
                )),
        VISIT("chuan-bi-ghe-vuon", "Ghé nhà vườn", "Chuẩn bị cho một buổi ghé vườn",
                List.of(SeasonBlock.HARVEST_MORNING, SeasonBlock.MARKET_ORCHARD, SeasonBlock.VISIT_CHECKLIST,
                        SeasonBlock.GROUP_ACCESS, SeasonBlock.ORCHARD_ETIQUETTE),
                List.of(
                        new Source("Khuyến nông Bắc Ninh ghi nhận đầu vụ 2026", "https://ttkn.bacninh.gov.vn/en/news/-/details/24676201/bac-ninh-gia-vai-thieu-tang-cao-nguoi-trong-phan-khoi-buoc-vao-vu-thu-hoach-119663401"),
                        new Source("Cổng du lịch Bắc Ninh về nhà vườn đón khách", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html")
                )),
        STOPS("diem-dung-mua-vai", "Điểm dừng kết hợp", "Từ vườn vải đến những điểm dừng trong vùng",
                List.of(SeasonBlock.STOP_BAU_TIEN, SeasonBlock.STOP_KHUON_THAN, SeasonBlock.STOP_CAM_SON,
                        SeasonBlock.STOP_MI_CHU, SeasonBlock.STOP_HERITAGE),
                List.of(
                        new Source("Cổng du lịch Bắc Ninh giới thiệu Bầu Tiên", "https://dulichbacninh.gov.vn/kham-pha/danh-thang/bau-tien-diem-den-moi-o-bac-giang-809.html"),
                        new Source("Gợi ý tuyến du lịch cộng đồng Lục Ngạn", "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html"),
                        new Source("Khảo sát điểm đến vùng cây ăn quả", "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html")
                )),
        GIFTS("mua-vai-mang-ve", "Mua vải làm quà", "Chọn vải và đặc sản mang về",
                List.of(SeasonBlock.FRESH_SELECTION, SeasonBlock.READ_LABEL, SeasonBlock.CARRY_HOME, SeasonBlock.LOCAL_GIFTS),
                List.of(
                        new Source("University of Hawai‘i về chọn và giữ vải tươi", "https://manoa.hawaii.edu/ctahr/pacificfoodguide/index.php/grown-from-the-ground/lychee/"),
                        new Source("Khuyến nông Đại học Florida về thu hái và giữ vải tươi", "https://ask.ifas.ufl.edu/publication/MG051"),
                        new Source("Thông tin vải thiều sấy khô của HTX Phì Điền", "https://lmhtx.bacninh.gov.vn/node/2478?page=8"),
                        new Source("Cổng du lịch Bắc Ninh về mùa hoa vải", "https://dulichbacninh.gov.vn/kham-pha/mua-hoa-vai-thieu-luc-ngan.html")
                )),
        RECAP("mua-vai-2026", "Niên vụ 2026", "Nhìn lại mùa vải 2026",
                List.of(SeasonBlock.RECAP_WINDOW, SeasonBlock.RECAP_SCALE, SeasonBlock.RECAP_GARDENS, SeasonBlock.RECAP_TOURISM),
                List.of(
                        new Source("Kế hoạch niên vụ 2026 của xã Lục Ngạn", "https://lucngan.bacninh.gov.vn/en/news/-/details/108525/luc-ngan-chu-ong-cac-giai-phap-bao-am-tieu-thu-vai-thieu-nam-2026-113741239"),
                        new Source("Xã Lục Ngạn công bố số liệu ước tính ngày 11/6/2026", "https://lucngan.bacninh.gov.vn/news/-/details/108525/xa-luc-ngan-chu-ong-xuc-tien-tieu-thu-vai-thieu-qua-cua-khau-lang-son-125600804"),
                        new Source("Cổng thông tin Bắc Ninh về các vườn vải đẹp năm 2026", "https://bacninh.gov.vn/news/-/details/37632/bac-ninh-cong-nhan-143-vuon-vai-ep-nam-2026-113048315"),
                        new Source("Sở Văn hóa, Thể thao và Du lịch về hội nghị tại Bầu Tiên", "https://svhttdl.bacninh.gov.vn/news/-/details/188850/hiep-hoi-du-lich-tinh-bac-ninh-to-chuc-hoi-nghi-ket-noi-xuc-tien-quang-ba-du-lich-mua-vai-thieu-tinh-nam-2026-126210402")
                ));

        private final String anchor;
        private final String label;
        private final String title;
        private final List<SeasonBlock> blocks;
        private final List<Source> sources;

        Topic(String anchor, String label, String title, List<SeasonBlock> blocks, List<Source> sources) {
            this.anchor = anchor;
            this.label = label;
            this.title = title;
            this.blocks = blocks;
            this.sources = sources;
        }

        public String anchor() { return anchor; }
        public String label() { return label; }
        public String title() { return title; }
        public List<SeasonBlock> blocks() { return blocks; }
        public List<Source> sources() { return sources; }
    }

    public record Source(String label, String url) {}
}
