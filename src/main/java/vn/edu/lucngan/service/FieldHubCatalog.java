package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.FieldHub;
import vn.edu.lucngan.dto.FieldHubForm;
import vn.edu.lucngan.dto.ManagedFieldHub;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.FieldHubRepository;

@Service
public class FieldHubCatalog {

    public record TimeSlotGuide(String window, String title, String weatherNote, String activityAdvice) {}

    private final FieldHubRepository repository;

    public FieldHubCatalog() {
        this(null);
    }

    @Autowired
    public FieldHubCatalog(FieldHubRepository repository) {
        this.repository = repository;
    }

    private static final List<FieldHub> HUBS = List.of(
            new FieldHub(
                    "htx-mi-chu-trai-lam-thu-duong",
                    "Hợp tác xã Mì gạo Chũ Trại Lâm & Xóm nghề Thủ Dương",
                    "HTX Làng nghề & OCOP",
                    "Thôn Trại Lâm & thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh",
                    "Tráng bánh từ gạo Bao Thai Hồng xay cối đá, phơi phên nứa dọc ngõ làng những ngày nắng ráo và thái sợi, bó con thủ công.",
                    "Nên ghé vào buổi sáng ngày nắng (07:30 – 10:30) để xem phơi bánh; khi mua tại xưởng hãy đối chiếu tên cơ sở, ngày đóng gói và hướng dẫn chần mì trên bao bì.",
                    List.of("lang-nghe-mi-chu", "chua-am-vai"),
                    List.of("mi-chu"),
                    "VnExpress · Phóng sự ảnh tại HTX Trại Lâm, Nam Dương",
                    "https://vnexpress.net/nghe-lam-mi-chu-o-bac-giang-4691042.html"
            ),
            new FieldHub(
                    "htx-mi-chu-hien-phuoc-thu-duong",
                    "HTX Sản xuất Kinh doanh & Tiêu thụ Mỳ gạo Chũ Hiền Phước",
                    "OCOP 3–4 sao · Làng nghề Thủ Dương",
                    "Thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh",
                    "Đơn vị tiêu biểu phát triển các dòng mì Chũ truyền thống, mì gạo lứt và mì ngũ sắc rau củ đạt chuẩn OCOP 3–4 sao từ gạo Bao Thai Hồng.",
                    "Liên hệ trước khi tham quan theo đoàn để xem quy trình ủ bột qua đêm, phơi phên sạch và chọn mua hộp quà mì Chũ OCOP dán tem truy xuất nguồn gốc.",
                    List.of("lang-nghe-mi-chu"),
                    List.of("mi-chu"),
                    "Báo Nhân Dân · Đưa hương vị mì Chũ Thủ Dương ra thế giới",
                    "https://nhandan.vn/dua-huong-vi-viet-nam-den-the-gioi-post891771.html"
            ),
            new FieldHub(
                    "htx-nong-nghiep-hong-xuan-ocop-5-sao",
                    "HTX Nông nghiệp & DV tổng hợp Hồng Xuân (Vải thiều OCOP 5 sao)",
                    "OCOP 5 sao cấp Quốc gia · GlobalGAP",
                    "Khu vực Hồng Giang cũ, phường Chũ – tỉnh Bắc Ninh",
                    "Chủ thể sản phẩm “Vải thiều Lục Ngạn Hồng Xuân” được công nhận OCOP 5 sao cấp Quốc gia theo QĐ 2171/QĐ-BNN-VPĐP (04/07/2024), xuất khẩu Nhật Bản, EU, Mỹ.",
                    "Đặt lịch trước với hợp tác xã để tham quan vùng nguyên liệu VietGAP/GlobalGAP trong mùa thu hoạch tháng 6 và tìm hiểu quy chuẩn đóng gói xuất khẩu.",
                    List.of("vuon-vai-luc-ngan", "den-ha-hong-giang"),
                    List.of("vai-thieu", "vai-thieu-say-kho"),
                    "Báo Nhân Dân · Chuẩn hóa vùng trồng vải thiều xuất khẩu",
                    "https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html"
            ),
            new FieldHub(
                    "vung-vai-chinh-vu-hong-giang-quy-son",
                    "Vùng vải thiều chính vụ phường Chũ – Phượng Sơn – xã Lục Ngạn",
                    "Vùng Chỉ dẫn địa lý 00015 & MAFF 107",
                    "Phường Chũ, P. Phượng Sơn & xã Lục Ngạn (Giáp Sơn cũ) – Bắc Ninh",
                    "Tâm điểm vùng vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam) và hồ sơ số 107 tại Nhật Bản với địa hình đồi sỏi cơm thoát nước tốt.",
                    "Liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để xác nhận khoảnh đồi đang vào độ chín đỏ và khung giờ cắt quả sáng sớm (05:30 – 09:00).",
                    List.of("vuon-vai-luc-ngan", "den-ha-hong-giang", "ho-khuon-than"),
                    List.of("vai-thieu", "vai-thieu-say-kho"),
                    "Cục Sở hữu trí tuệ · Hồ sơ Chỉ dẫn địa lý Lục Ngạn",
                    "https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan"
            ),
            new FieldHub(
                    "vuon-vai-chin-som-trai-thap-tan-lap",
                    "Vùng vải chín sớm U Hồng & Thanh Hà thôn Trại Thập (xã Đèo Gia)",
                    "Vùng vải đầu vụ tháng 5",
                    "Thôn Trại Thập, xã Đèo Gia (Tân Lập cũ) & P. Phượng Sơn – Bắc Ninh",
                    "Nơi mở màn mùa thu hoạch vải từ trung tuần tháng 5 với giống vải U Hồng quả lớn, vai ửng hồng và vải Thanh Hà cùi giòn ráo.",
                    "Khi thăm vườn đầu vụ, hãy hỏi chủ vườn phân biệt cây đang hái giống U Hồng hay Thanh Hà để chọn đúng khẩu vị ngọt thanh hoặc chua dịu nhẹ.",
                    List.of("vuon-vai-luc-ngan"),
                    List.of("vai-chin-som", "vai-thieu"),
                    "Thông tấn xã Việt Nam · Thu hoạch vải sớm tại Tân Lập",
                    "https://vnanet.vn/vi/anh/anh-thoi-su-trong-nuoc-1014/bac-giang-nong-dan-luc-ngan-thu-hoach-vai-chin-som-6726251.html"
            ),
            new FieldHub(
                    "nha-vuon-cam-buoi-xe-cu-tan-truong",
                    "Nhà vườn cây có múi thôn Xẻ Cũ, Tân Trường & Tân Mộc",
                    "Chỉ dẫn địa lý 00144 · Cam – Bưởi Thu Đông",
                    "P. Chũ (Xẻ Cũ, Tân Trường), xã Nam Dương (Tân Mộc) & P. Phượng Sơn",
                    "Vùng bảo hộ Chỉ dẫn địa lý số 00144 cho cam Lục Ngạn (CS1 lòng vàng, cam đường Canh, cam V2) kết hợp bưởi da xanh, bưởi ngọt theo quy trình VietGAP/hữu cơ.",
                    "Mùa thu hoạch kéo dài từ tháng 10 đến giáp Tết Nguyên đán. Hãy xin nếm thử từng giống tại cây trước khi nhờ nhà vườn cắt cuống tươi đóng thùng.",
                    List.of("doi-cam-buoi-tan-moc", "sinh-thai-bau-tien", "ho-khuon-than"),
                    List.of("cam-luc-ngan", "buoi-ngot-luc-ngan"),
                    "Trung tâm Khuyến nông Quốc gia · Vùng cây có múi Xẻ Cũ",
                    "https://khuyennongvn.gov.vn/ky-thuat-trong-trot/bac-giang-hieu-qua-kinh-te-cao-tu-trong-buoi-da-xanh-o-luc-ngan-20653.html"
            ),
            new FieldHub(
                    "diem-du-lich-sinh-thai-hoa-qua-son",
                    "Điểm du lịch sinh thái Hoa Quả Sơn (HTX SXNN & TMDV Thanh Hải)",
                    "Điểm du lịch sinh thái công nhận 2023",
                    "Thôn Xẻ Cũ (Thanh Hải cũ), phường Chũ – tỉnh Bắc Ninh",
                    "Khuôn viên sinh thái rộng ~10 ha công nhận từ năm 2023, trồng tập trung bưởi da xanh, bưởi ngọt, cam lòng vàng, cam ngọt và đào đường kết hợp đón khách trải nghiệm.",
                    "Thuận tiện ghé cùng chùa Sẻ cổ và các vườn cây phường Chũ trong nửa ngày; hỏi trước HTX các giống quả đang vào kỳ cắt hái trong tuần.",
                    List.of("doi-cam-buoi-tan-moc"),
                    List.of("cam-luc-ngan", "buoi-ngot-luc-ngan"),
                    "Cục Du lịch Quốc gia Việt Nam · Những vườn cây có múi ở Lục Ngạn",
                    "https://vietnamtourism.gov.vn/post/44118"
            ),
            new FieldHub(
                    "khu-sinh-thai-bau-tien-dong-giao",
                    "Điểm du lịch sinh thái Bầu Tiên & HTX Du lịch Đồng Dao",
                    "Điểm du lịch cấp tỉnh (2022) · Cộng đồng 2023–2030",
                    "Tổ dân phố Đồng Dao, phường Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)",
                    "Diện tích hơn 140 ha (120 ha mặt nước hồ Bầu Tiên – Bầu Lầy) giữa đồi vải, cam, bưởi; được công nhận Điểm du lịch từ 6/2022 và thu hút ~20.000 lượt khách/năm.",
                    "Đường nhựa vào khu Đồng Dao cách trung tâm phường Chũ ~6 km; nên đặt trước lều glamping hoặc bữa trưa gà đồi – mì Chũ khi đi theo đoàn.",
                    List.of("sinh-thai-bau-tien", "doi-cam-buoi-tan-moc", "vuon-vai-luc-ngan"),
                    List.of("vai-thieu", "cam-luc-ngan", "buoi-ngot-luc-ngan"),
                    "Cổng thông tin Du lịch Bắc Ninh · Điểm du lịch sinh thái Hồ Bầu Tiên",
                    "https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html"
            ),
            new FieldHub(
                    "trai-ong-mua-hoa-vai-tan-son",
                    "Đàn ong mùa hoa vải xã Tân Sơn, Biên Sơn & Kiên Lao",
                    "Nhãn hiệu chứng nhận · OCOP 3–4 sao",
                    "Các xã Tân Sơn, Biên Sơn, Kiên Lao & P. Phượng Sơn – Bắc Ninh",
                    "Mỗi độ tháng 3–4 dương lịch khi hoa vải nở trắng đồi, hàng nghìn đàn ong được đặt dưới tán cây để khai thác mật hoa vải vàng sáng, kết hợp công nghệ hạ thủy phần.",
                    "Khi chọn mua mật ong hoa vải, hãy hỏi rõ trại ong địa điểm đặt đàn, đợt quay mật tháng 3–4 và kiểm tra tem OCOP trên nhãn chai thủy tinh.",
                    List.of("vuon-vai-luc-ngan", "ho-khuon-than", "cho-phien-tan-son", "ban-bac-hoa"),
                    List.of("mat-ong"),
                    "Báo Nhân Dân · Mùa ong lấy mật hoa vải Lục Ngạn",
                    "https://nhandan.vn/anh-mua-ong-lay-mat-hoa-vai-o-luc-ngan-post745203.html"
            ),
            new FieldHub(
                    "lo-say-vai-va-long-vai-vung-chu",
                    "HTX DV nông nghiệp Hằng Hiếu & Lò sấy điện Sàng Bến",
                    "OCOP 4 sao Vải sấy · Chế biến sau thu hoạch",
                    "Phường Chũ & xã Lục Ngạn (thôn Sàng Bến, Tân Quang cũ) – Bắc Ninh",
                    "Chế biến vải thiều tươi đạt chuẩn VietGAP bằng hệ thống sấy nhiệt điện khép kín tạo sản phẩm Vải sấy khô Hằng Hiếu OCOP 4 sao và long vải tách hạt đóng túi chân không.",
                    "Phân biệt rõ vải sấy nguyên quả (vỏ nâu giòn, còn hạt) và long vải (đã tách vỏ, bỏ hạt); kiểm tra kỹ tem OCOP 4 sao, độ khô ráo và hạn sử dụng.",
                    List.of("vuon-vai-luc-ngan", "chua-am-vai"),
                    List.of("vai-thieu-say-kho", "vai-thieu"),
                    "Báo Nhân Dân · Hồ sơ OCOP 4 sao Vải thiều sấy khô Hằng Hiếu",
                    "https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html"
            ),
            new FieldHub(
                    "ho-nau-ruou-men-la-kien-thanh",
                    "Làng nghề Rượu men lá Kiên Thành (xã Kiên Lao)",
                    "OCOP 3 sao · Nghề cổ truyền người Nùng",
                    "Vùng Kiên Thành cũ (nay thuộc xã Kiên Lao) – tỉnh Bắc Ninh",
                    "Ủ rượu hai giai đoạn từ gạo ngon kết hợp nước suối và viên men làm từ nhiều loại lá, rễ cây thuốc rừng bí truyền của đồng bào Nùng.",
                    "Khi mua làm quà, hãy chọn chai có nhãn ghi rõ tên hợp tác xã tại Kiên Lao/Kiên Thành, nồng độ cồn, tem OCOP và ngày đóng chai.",
                    List.of("cho-phien-tan-son", "ho-cam-son", "ho-khuon-than", "ban-bac-hoa"),
                    List.of("ruou-men-la-kien-thanh"),
                    "VOV · Nghề làm rượu men lá của người Nùng ở Kiên Thành",
                    "https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov"
            ),
            new FieldHub(
                    "ben-thuyen-dao-thong-khuon-than",
                    "Quy hoạch Khu sinh thái Khuôn Thần, 5 Đảo thông & Bến thuyền",
                    "Quy hoạch 873 ha (QĐ 1496/QĐ-UBND)",
                    "Xã Kiên Lao – tỉnh Bắc Ninh (cách trung tâm Chũ ~11 km)",
                    "Mặt hồ 240 ha với 5 đảo thông nổi xanh mát thuộc quy hoạch Khu đô thị – du lịch sinh thái thể thao Khuôn Thần, thích hợp dã ngoại và đi thuyền lòng hồ.",
                    "Mặc áo phao đầy đủ khi đi thuyền lòng hồ; tuyệt đối không đốt lửa dưới tán thông khô và thu gom toàn bộ rác sau buổi dã ngoại.",
                    List.of("ho-khuon-than"),
                    List.of("vai-thieu", "mat-ong", "cam-luc-ngan"),
                    "Cổng thông tin Du lịch Bắc Ninh · Một thoáng yên bình hồ Khuôn Thần",
                    "https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html"
            ),
            new FieldHub(
                    "ben-dap-cam-son-va-cho-phien-tan-son",
                    "Bến thuyền Hồ Cấm Sơn & Phiên chợ Xuân Sloong hao Tân Sơn",
                    "Vùng hồ 2.600–3.000 ha & Chợ tình Thác Lười",
                    "Các xã Sơn Hải & Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~30 km)",
                    "Kết nối du thuyền mặt hồ Cấm Sơn dài gần 30 km quanh dãy núi Kẹm với chợ phiên sáng sớm, Phiên chợ Xuân (11–14 tháng Giêng) và hát Sloong hao Tân Sơn.",
                    "Chợ phiên họp từ 06:00 – 10:30 sáng; bánh trứng kiến (pẻng rày) có vào cuối xuân tháng 3 âm lịch, còn xôi ngũ sắc bán vào dịp lễ và sáng chợ phiên.",
                    List.of("ho-cam-son", "cho-phien-tan-son", "ban-bac-hoa"),
                    List.of("xoi-ngu-sac-banh-trung-kien", "ruou-men-la-kien-thanh"),
                    "Cổng thông tin Du lịch Bắc Ninh · Sloong hao và chợ xuân vùng cao",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html"
            ),
            new FieldHub(
                    "diem-du-lich-cong-dong-ban-bac-hoa",
                    "Điểm du lịch cộng đồng Bản Bắc Hoa – Nhà trình tường người Nùng",
                    "Cụm cộng đồng tỉnh hỗ trợ 2023–2030",
                    "Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~24–25 km)",
                    "Lưu giữ cụm nhà trình tường đất nện dày 40–50 cm, mái ngói âm dương không rào chắn của người Nùng cùng văn hóa dân ca Sloong hao và thung lũng hoa xuân.",
                    "Tôn trọng không gian riêng tư tại lõi bản cổ; nên đi buổi sáng hoặc chiều nắng dịu kết hợp thăm chợ phiên và hồ Cấm Sơn.",
                    List.of("ban-bac-hoa", "cho-phien-tan-son", "ho-cam-son"),
                    List.of("xoi-ngu-sac-banh-trung-kien", "mat-ong"),
                    "Cổng thông tin Du lịch Bắc Ninh · Văn hóa bản địa vùng cao Tân Sơn",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html"
            ),
            new FieldHub(
                    "cum-di-tich-den-ha-chua-am-vai",
                    "Quần thể Di tích Quốc gia Đền Hả (1991) & Chùa Am Vãi (2017)",
                    "Hai Di tích lịch sử cấp Quốc gia",
                    "Thôn Kép 1 (phường Chũ) & Núi Am Vãi (xã Nam Dương) – Bắc Ninh",
                    "Đền Hả (xếp hạng 1991, QĐ 154/QĐ) thờ danh tướng Vũ Thành – Thân Cảnh Phúc thời Lý; Chùa Am Vãi (xếp hạng Quốc gia 2017) mang dấu ấn Trúc Lâm thời Trần và Chợ Âm Dương 1/3 âm lịch.",
                    "Trang phục trang nghiêm khi vào nội tự; khi leo bậc đá lên Chùa Am Vãi nên đi giày bám tốt và khởi hành buổi sáng sớm.",
                    List.of("den-ha-hong-giang", "chua-am-vai"),
                    List.of("vai-thieu", "mi-chu", "vai-thieu-say-kho"),
                    "Cổng thông tin Du lịch Bắc Ninh · Di tích Chùa Am Vãi",
                    "https://dulichbacninh.gov.vn/rMjM4OXY.html"
            )
    );

    private static final ConcurrentHashMap<Integer, ManagedFieldHub> IN_MEMORY_HUBS = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_HUB_ID = new AtomicInteger(100);

    static {
        reset();
    }

    public static synchronized void reset() {
        IN_MEMORY_HUBS.clear();
        int id = 1;
        for (FieldHub hub : HUBS) {
            IN_MEMORY_HUBS.put(id, new ManagedFieldHub(
                    id,
                    hub,
                    id * 10,
                    PublicationStatus.PUBLISHED,
                    LocalDateTime.now()
            ));
            id++;
        }
    }

    public boolean databaseReady() {
        return repository != null && repository.databaseConfigured() && repository.available();
    }

    public List<FieldHub> allHubs() {
        return activeHubs();
    }

    public List<FieldHub> forDestination(String destinationSlug) {
        if (destinationSlug == null || destinationSlug.isBlank()) {
            return List.of();
        }
        return activeHubs().stream()
                .filter(hub -> hub.destinationSlugs().contains(destinationSlug))
                .toList();
    }

    public List<FieldHub> forSpecialty(String specialtySlug) {
        if (specialtySlug == null || specialtySlug.isBlank()) {
            return List.of();
        }
        return activeHubs().stream()
                .filter(hub -> hub.specialtySlugs().contains(specialtySlug))
                .toList();
    }

    public List<ManagedFieldHub> allForAdmin(String query, Optional<PublicationStatus> status) {
        if (repository != null && repository.databaseConfigured() && !repository.available()) {
            return List.of();
        }
        String key = SpecialtyCatalog.normalize(query == null ? "" : query);
        List<ManagedFieldHub> source = databaseReady() ? repository.findAll()
                : IN_MEMORY_HUBS.values().stream()
                    .sorted(Comparator.comparingInt(ManagedFieldHub::sortOrder).thenComparingInt(ManagedFieldHub::id))
                    .toList();
        return source.stream()
                .filter(record -> status.isEmpty() || record.status() == status.get())
                .filter(record -> key.isEmpty() || SpecialtyCatalog.normalize(
                        record.hub().name() + " " + record.hub().roleBadge() + " " + record.hub().location()
                                + " " + record.hub().slug().replace('-', ' ')
                                + " " + record.destinationSlugText() + " " + record.specialtySlugText()).contains(key))
                .toList();
    }

    public Optional<ManagedFieldHub> findForAdmin(int id) {
        return databaseReady() ? repository.findById(id) : Optional.ofNullable(IN_MEMORY_HUBS.get(id));
    }

    public int create(FieldHubForm form) {
        var draft = normalizeDraft(form, null);
        if (databaseReady()) {
            return repository.insert(draft);
        }
        int id = NEXT_HUB_ID.incrementAndGet();
        FieldHub hub = new FieldHub(
                draft.slug(),
                draft.name(),
                draft.roleBadge(),
                draft.location(),
                draft.highlight(),
                draft.visitorGuide(),
                parseSlugs(draft.destinationSlugs()),
                parseSlugs(draft.specialtySlugs()),
                draft.sourceLabel(),
                draft.sourceUrl()
        );
        IN_MEMORY_HUBS.put(id, new ManagedFieldHub(id, hub, draft.sortOrder(), draft.status(), LocalDateTime.now()));
        return id;
    }

    public void update(int id, FieldHubForm form) {
        if (databaseReady()) {
            var existing = repository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ hợp tác xã."));
            var draft = normalizeDraft(form, existing.hub().slug());
            if (repository.update(id, draft) == 0) {
                throw new IllegalArgumentException("Không thể cập nhật hồ sơ hợp tác xã.");
            }
        } else {
            var existing = IN_MEMORY_HUBS.get(id);
            if (existing == null) {
                throw new IllegalArgumentException("Không tìm thấy hồ sơ hợp tác xã.");
            }
            var draft = normalizeDraft(form, existing.hub().slug());
            FieldHub hub = new FieldHub(
                    draft.slug(),
                    draft.name(),
                    draft.roleBadge(),
                    draft.location(),
                    draft.highlight(),
                    draft.visitorGuide(),
                    parseSlugs(draft.destinationSlugs()),
                    parseSlugs(draft.specialtySlugs()),
                    draft.sourceLabel(),
                    draft.sourceUrl()
            );
            IN_MEMORY_HUBS.put(id, new ManagedFieldHub(id, hub, draft.sortOrder(), draft.status(), LocalDateTime.now()));
        }
    }

    public void changeStatus(int id, PublicationStatus target) {
        if (target != PublicationStatus.DRAFT && target != PublicationStatus.PUBLISHED) {
            throw new IllegalArgumentException("Trạng thái HTX chỉ hỗ trợ Bản nháp hoặc Đang công bố.");
        }
        if (databaseReady()) {
            if (repository.updateStatus(id, target) == 0) {
                throw new IllegalArgumentException("Không tìm thấy hồ sơ hợp tác xã để đổi trạng thái.");
            }
        } else {
            var existing = IN_MEMORY_HUBS.get(id);
            if (existing == null) {
                throw new IllegalArgumentException("Không tìm thấy hồ sơ hợp tác xã để đổi trạng thái.");
            }
            IN_MEMORY_HUBS.put(id, new ManagedFieldHub(id, existing.hub(), existing.sortOrder(), target, LocalDateTime.now()));
        }
    }

    private List<FieldHub> activeHubs() {
        if (databaseReady()) {
            return repository.findPublished();
        }
        return IN_MEMORY_HUBS.values().stream()
                .filter(ManagedFieldHub::published)
                .sorted(Comparator.comparingInt(ManagedFieldHub::sortOrder).thenComparingInt(ManagedFieldHub::id))
                .map(ManagedFieldHub::hub)
                .toList();
    }

    private static List<String> parseSlugs(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : raw.split("[,\\s]+")) {
            var trimmed = token.strip();
            if (trimmed.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                slugs.add(trimmed);
            }
        }
        return List.copyOf(slugs);
    }

    private void requireDatabase() {
        if (!databaseReady()) {
            throw new IllegalStateException("Cần chạy database/30_field_hubs_and_cooperatives.sql trên SQL Server.");
        }
    }

    private static ManagedFieldHub.Draft normalizeDraft(FieldHubForm form, String fixedSlug) {
        String name = form.getName().strip();
        String slug = fixedSlug != null ? fixedSlug : resolveSlug(form.getSlug(), name);
        String sourceUrl = clean(form.getSourceUrl());
        if (sourceUrl != null && Specialty.httpsUrl(sourceUrl) == null) {
            throw new IllegalArgumentException("URL nguồn tư liệu phải bắt đầu bằng https:// hợp lệ.");
        }
        String sourceLabel = clean(form.getSourceLabel());
        if (sourceLabel != null && sourceUrl == null) {
            throw new IllegalArgumentException("Cần nhập URL nguồn tư liệu HTTPS khi có tên nguồn.");
        }
        var status = form.getStatus() == PublicationStatus.PUBLISHED
                ? PublicationStatus.PUBLISHED
                : PublicationStatus.DRAFT;
        return new ManagedFieldHub.Draft(
                slug,
                name,
                form.getRoleBadge().strip(),
                form.getLocation().strip(),
                form.getHighlight().strip(),
                form.getVisitorGuide().strip(),
                normalizeSlugs(form.getDestinationSlugs(), "Slug địa điểm chỉ dùng chữ thường không dấu, số và dấu gạch ngang."),
                normalizeSlugs(form.getSpecialtySlugs(), "Slug đặc sản chỉ dùng chữ thường không dấu, số và dấu gạch ngang."),
                sourceLabel,
                sourceUrl,
                form.getSortOrder(),
                status
        );
    }

    private static String resolveSlug(String rawSlug, String fallbackName) {
        String candidate = rawSlug == null ? "" : rawSlug.strip();
        if (!candidate.isEmpty()) {
            if (!candidate.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new IllegalArgumentException("Đường dẫn (slug) chỉ dùng chữ thường không dấu, số và dấu gạch ngang.");
            }
            return candidate;
        }
        String generated = SpecialtyCatalog.normalize(fallbackName)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (generated.isEmpty() || generated.length() > 100) {
            throw new IllegalArgumentException("Nhập đường dẫn (slug) bằng chữ thường không dấu, tối đa 100 ký tự.");
        }
        return generated;
    }

    private static String normalizeSlugs(String raw, String message) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : cleaned.split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.length() > 100 || !token.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new IllegalArgumentException(message);
            }
            slugs.add(token);
        }
        if (slugs.isEmpty()) {
            return null;
        }
        String joined = slugs.stream().collect(Collectors.joining(","));
        if (joined.length() > 300) {
            throw new IllegalArgumentException("Danh sách slug liên kết tối đa 300 ký tự.");
        }
        return joined;
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    public List<TimeSlotGuide> timeSlotsFor(DestinationCategory category) {
        if (category == null) {
            return List.of();
        }
        return switch (category) {
            case ORCHARD -> List.of(
                    new TimeSlotGuide("06:00 – 09:00", "Bình minh & Nhịp thu hái tại vườn",
                            "Sương đồi vừa tan, nhiệt độ dịu mát 22–26°C, nắng sớm xiên nhẹ.",
                            "Thời điểm đẹp nhất để xem bà con cắt chùm quả, nếm trái cây tươi giòn tại gốc và chụp ảnh dưới tán vườn."),
                    new TimeSlotGuide("10:00 – 14:30", "Nghỉ trưa dưới tán cây & Tìm hiểu đóng gói",
                            "Nắng lên cao trên sườn đồi, nhiệt độ tăng nhanh vào mùa hè.",
                            "Thích hợp nghỉ chân tại chòi vườn hoặc bờ hồ sinh thái, xem phân loại – đóng thùng xốp và dùng bữa trưa gà đồi, mì Chũ."),
                    new TimeSlotGuide("15:30 – 17:30", "Nắng chiều vàng trên triền đồi",
                            "Gió đồi thổi mát, ánh nắng chiều dịu không gây chói ống kính.",
                            "Dạo bộ ngắm toàn cảnh thung lũng cây ăn quả và nhận thùng quà đã đóng gói mát trước khi khởi hành về.")
            );
            case LANDSCAPE -> List.of(
                    new TimeSlotGuide("05:30 – 08:30", "Sương sớm & Mặt hồ phẳng lặng",
                            "Không khí trong lành, mặt nước tĩnh lặng soi bóng đảo thông và dãy núi Kẹm.",
                            "Khung giờ lý tưởng nhất để đi thuyền ngắm cảnh lòng hồ, đón bình minh và săn mây sớm ở Cấm Sơn hoặc Khuôn Thần."),
                    new TimeSlotGuide("10:00 – 14:30", "Dã ngoại dưới bóng rừng thông ven hồ",
                            "Nhiệt độ ven hồ thấp hơn trung tâm 2–3°C nhờ mặt nước rộng và tán thông dày.",
                            "Cắm trại nhẹ dưới rừng thông ven bờ đập, thưởng thức cá lòng hồ hoặc nghỉ trưa tại các nhà sàn bản địa."),
                    new TimeSlotGuide("15:30 – 17:45", "Hoàng hôn buông trên mặt nước",
                            "Nắng chiều nhuộm vàng mặt hồ, gió nhẹ và mát mẻ.",
                            "Chụp ảnh hoàng hôn trên đập hồ, dạo bộ ven bờ và thu dọn sạch sẽ khu vực cắm trại trước khi trời tối.")
            );
            case CRAFT -> List.of(
                    new TimeSlotGuide("07:30 – 10:30", "Đỏ lửa tráng bánh & Đưa phên mì ra nắng",
                            "Nắng sớm bắt đầu lên, độ ẩm giảm dần giúp mặt bánh se đều.",
                            "Khung giờ sôi động nhất ở làng nghề Thủ Dương: xem tráng bánh bột gạo Bao Thai Hồng và chụp ảnh hàng nghìn phên mì phơi dọc ngõ."),
                    new TimeSlotGuide("11:00 – 14:00", "Phên bánh đón nắng đứng bóng",
                            "Nắng hanh và gió sông Lục Nam làm khô đều các dải bánh tráng trên giàn nứa.",
                            "Tìm hiểu quy trình chọn gạo, ngâm ủ bột và thưởng thức bát mì Chũ nấu gà đồi hoặc sườn non ngay tại địa phương."),
                    new TimeSlotGuide("14:30 – 16:30", "Thái sợi, hong khô & Bó con mì",
                            "Nắng chiều dịu, bánh đã đạt độ dẻo dai vừa phải để đưa vào máy cắt sợi.",
                            "Quan sát kỹ thuật cuộn bánh, thái sợi, bó từng con mì đều tăm tắp và chọn mua mì đóng gói chính gốc tại xưởng.")
            );
            case HERITAGE -> List.of(
                    new TimeSlotGuide("06:30 – 09:30", "Chiêm bái thanh tịnh & Leo núi buổi sớm",
                            "Không gian tĩnh mịch, mát lành; đỉnh núi Am Vãi thường có mây mù nhẹ đầu ngày.",
                            "Dâng hương tại Đền Hả hoặc leo bậc đá lên Chùa Am Vãi để phóng tầm mắt ngắm toàn cảnh thung lũng sông Lục Nam."),
                    new TimeSlotGuide("10:00 – 14:00", "Tìm hiểu lịch sử & Tích cổ dưới bóng cổ thụ",
                            "Khuôn viên đền chùa rợp bóng cây cổ thụ lâu năm nên giữ được sự mát mẻ.",
                            "Tìm hiểu câu chuyện danh tướng Vũ Thành thời Lý chống Tống và các dấu tích Bàn cờ Tiên, Giếng Tiên trên núi."),
                    new TimeSlotGuide("15:00 – 17:00", "Kết nối vườn cây & Làng nghề lân cận",
                            "Nắng chiều dịu, đường liên xã Hồng Giang và Nam Dương thông thoáng.",
                            "Từ Đền Hả dễ dàng rẽ vào vườn vải Hồng Giang; từ chân núi Am Vãi thuận đường ghé làng nghề mì Chũ Thủ Dương.")
            );
            case CULTURE -> List.of(
                    new TimeSlotGuide("06:00 – 09:00", "Cao điểm chợ phiên vùng cao sáng sớm",
                            "Tiết trời vùng cao Tân Sơn se mát buổi sớm, sương núi còn vương trên đồi.",
                            "Hòa vào nhịp chợ phiên đông vui nhất, thưởng thức xôi ngũ sắc nóng hổi, bánh trứng kiến (mùa xuân) và nông sản bản địa."),
                    new TimeSlotGuide("09:00 – 11:00", "Không gian dân ca & Giao lưu bản sắc",
                            "Nắng ấm lên khắp thung lũng vùng cao, bà con các bản tụ hội đông đủ.",
                            "Lắng nghe làn điệu hát Sloong hao, hát Sli của đồng bào Tày, Nùng (đặc biệt dịp hội xuân tháng Giêng – tháng 3 âm lịch)."),
                    new TimeSlotGuide("13:30 – 17:00", "Khám phá bản làng & Ghép tuyến Hồ Cấm Sơn",
                            "Chợ phiên thường tan từ sau 10:30 trưa, buổi chiều không gian bản làng yên bình.",
                            "Kết hợp di chuyển sang bến thuyền hồ Cấm Sơn ngay lân cận để du thuyền lòng hồ và thăm các nếp nhà sàn ven núi.")
            );
        };
    }

    public String priceAndQualityNoteFor(Specialty item) {
        if (item == null) {
            return "";
        }
        return switch (item.category()) {
            case FRUIT -> "Giá trái cây vùng Chũ – Lục Ngạn biến động theo từng đợt chín (vải sớm Đèo Gia, vải chính vụ Chỉ dẫn địa lý 00015 / OCOP 5 sao Hồng Xuân hay cam Chỉ dẫn địa lý 00144) và tiêu chuẩn VietGAP, GlobalGAP. Năm 2026 thời tiết làm sản lượng giảm khiến giá vải tươi chất lượng cao tại vườn dao động ở mức cao.";
            case NOODLES -> "Giá mì gạo Chũ phụ thuộc tỷ lệ gạo Bao Thai Hồng, quy cách bó con truyền thống hay hộp quà OCOP 3–4 sao (Hiền Phước, Hằng Hiếu, Trại Lâm). Hãy kiểm tra tên hợp tác xã, ngày sản xuất và hướng dẫn chần mì trên bao bì.";
            case HONEY -> "Mật ong hoa vải chuẩn được khai thác đúng kỳ hoa nở trắng đồi tháng 3–4 dương lịch; nhiều cơ sở đạt Nhãn hiệu chứng nhận và OCOP 3–4 sao áp dụng máy hạ thủy phần giúp mật sánh lâu lên men.";
            case PROCESSED -> "Sản vật chế biến (vải thiều sấy khô Hằng Hiếu OCOP 4 sao, long vải tách hạt hay rượu men lá Kiên Thành OCOP 3 sao) chênh giá tùy công nghệ sấy nhiệt điện, thời gian ủ men lá rừng và quy cách hút chân không.";
            case CUISINE -> "Xôi ngũ sắc 5 màu lá rừng và bánh trứng kiến (pẻng rày) thường được chế biến theo phiên chợ vùng cao hoặc dịp lễ hội cuối xuân tháng 3 âm lịch; nên hỏi trước bản làng và cơ sở đón khách.";
        };
    }
}
