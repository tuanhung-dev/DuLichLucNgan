package vn.edu.lucngan.service;

import java.util.List;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.FieldHub;
import vn.edu.lucngan.dto.Specialty;

@Service
public class FieldHubCatalog {

    public record TimeSlotGuide(String window, String title, String weatherNote, String activityAdvice) {}

    private static final List<FieldHub> HUBS = List.of(
            new FieldHub(
                    "htx-mi-chu-trai-lam-thu-duong",
                    "Hợp tác xã Mì gạo Chũ Trại Lâm & Xóm nghề Thủ Dương",
                    "HTX Làng nghề & OCOP",
                    "Thôn Trại Lâm & thôn Thủ Dương, xã Nam Dương",
                    "Tráng bánh từ gạo Bao Thai Hồng, phơi phên nứa dọc ngõ làng những ngày nắng ráo và thái sợi, bó con thủ công.",
                    "Nên ghé vào buổi sáng ngày nắng (07:30 – 10:30) để xem phơi bánh; khi mua tại xưởng hãy đối chiếu tên cơ sở, ngày đóng gói và hướng dẫn chần mì trên bao bì.",
                    List.of("lang-nghe-mi-chu", "chua-am-vai"),
                    List.of("mi-chu"),
                    "VnExpress · Phóng sự ảnh tại HTX Trại Lâm, Nam Dương",
                    "https://vnexpress.net/nghe-lam-mi-chu-o-bac-giang-4691042.html"
            ),
            new FieldHub(
                    "vung-vai-chinh-vu-hong-giang-quy-son",
                    "Vùng vải thiều chính vụ Hồng Giang – Quý Sơn – Giáp Sơn",
                    "Vùng Chỉ dẫn địa lý & GlobalGAP",
                    "Các xã Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn",
                    "Tâm điểm vùng vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam) và đăng ký số 107 tại Nhật Bản với địa hình đồi sỏi cơm thoát nước tốt.",
                    "Liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để xác nhận khoảnh đồi đang vào độ chín đỏ và khung giờ cắt quả sáng sớm (05:30 – 09:00).",
                    List.of("vuon-vai-luc-ngan", "den-ha-hong-giang", "ho-khuon-than"),
                    List.of("vai-thieu", "vai-thieu-say-kho"),
                    "Cục Sở hữu trí tuệ · Hồ sơ Chỉ dẫn địa lý Lục Ngạn",
                    "https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan"
            ),
            new FieldHub(
                    "vuon-vai-chin-som-trai-thap-tan-lap",
                    "Vùng vải chín sớm U Hồng & Thanh Hà thôn Trại Thập",
                    "Vùng vải đầu vụ tháng 5",
                    "Thôn Trại Thập, xã Tân Lập & vùng đồi Phượng Sơn",
                    "Nơi mở màn mùa thu hoạch vải Lục Ngạn từ trung tuần tháng 5 với giống vải U Hồng quả lớn, vai ửng hồng và vải Thanh Hà cùi giòn ráo.",
                    "Khi thăm vườn đầu vụ, hãy hỏi chủ vườn phân biệt cây đang hái giống U Hồng hay Thanh Hà để chọn đúng khẩu vị ngọt thanh hoặc chua dịu nhẹ.",
                    List.of("vuon-vai-luc-ngan"),
                    List.of("vai-chin-som", "vai-thieu"),
                    "Thông tấn xã Việt Nam · Thu hoạch vải sớm tại Tân Lập",
                    "https://vnanet.vn/vi/anh/anh-thoi-su-trong-nuoc-1014/bac-giang-nong-dan-luc-ngan-thu-hoach-vai-chin-som-6726251.html"
            ),
            new FieldHub(
                    "nha-vuon-cam-buoi-xe-cu-tan-truong",
                    "Nhà vườn cây có múi thôn Xẻ Cũ & thôn Tân Trường",
                    "Nhà vườn Cam – Bưởi Thu Đông",
                    "Thôn Xẻ Cũ, thôn Tân Trường & vùng đồi Tân Mộc – Quý Sơn",
                    "Trồng xen canh cam lòng vàng, cam ngọt (cam đường Canh), bưởi ngọt và bưởi da xanh trên các triền đồi thoải đón nắng hanh cuối năm.",
                    "Mùa thu hoạch kéo dài từ tháng 10 đến giáp Tết Nguyên đán. Hãy xin nếm thử từng giống tại cây trước khi nhờ nhà vườn cắt cuống tươi đóng thùng.",
                    List.of("doi-cam-buoi-tan-moc", "sinh-thai-bau-tien", "ho-khuon-than"),
                    List.of("cam-luc-ngan", "buoi-ngot-luc-ngan"),
                    "Trung tâm Khuyến nông Quốc gia · Vùng cây có múi Xẻ Cũ",
                    "https://khuyennongvn.gov.vn/ky-thuat-trong-trot/bac-giang-hieu-qua-kinh-te-cao-tu-trong-buoi-da-xanh-o-luc-ngan-20653.html"
            ),
            new FieldHub(
                    "khu-sinh-thai-bau-tien-dong-giao",
                    "Điểm du lịch sinh thái & Hợp tác xã Bầu Tiên – Đồng Giao",
                    "Điểm du lịch sinh thái cộng đồng",
                    "Thôn Đồng Giao, xã Quý Sơn",
                    "Không gian mặt hồ sinh thái nằm lọt giữa các triền đồi vải thiều, cam lòng vàng và bưởi ngọt, thuận tiện cho đoàn gia đình kết hợp nghỉ trưa và dạo vườn.",
                    "Đường nhựa vào thôn Đồng Giao cách thị trấn Chũ khoảng 6 km; nên liên hệ trước nếu đi đoàn đông hoặc muốn đặt bữa trưa gà đồi – mì Chũ bên hồ.",
                    List.of("sinh-thai-bau-tien", "doi-cam-buoi-tan-moc", "vuon-vai-luc-ngan"),
                    List.of("vai-thieu", "cam-luc-ngan", "buoi-ngot-luc-ngan"),
                    "Cổng thông tin Du lịch Bắc Ninh · Điểm đến vùng cây ăn quả",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html"
            ),
            new FieldHub(
                    "trai-ong-mua-hoa-vai-tan-son",
                    "Đàn ong mùa hoa vải xã Tân Sơn & Vùng đồi Lục Ngạn",
                    "Nghề nuôi ong lấy mật mùa xuân",
                    "Xã Tân Sơn, Quý Sơn & các triền đồi vải tháng 3",
                    "Mỗi độ tháng 3 dương lịch khi hoa vải nở trắng đồi, hàng nghìn đàn ong được đặt dưới tán cây để khai thác mật hoa vải vàng sáng, thơm dịu.",
                    "Khi chọn mua mật ong hoa vải, hãy hỏi rõ cơ sở về địa điểm đặt đàn ong, đợt quay mật tháng 3–4 và giữ nguyên nhãn cơ sở trên chai.",
                    List.of("vuon-vai-luc-ngan", "ho-khuon-than", "cho-phien-tan-son"),
                    List.of("mat-ong"),
                    "Báo Nhân Dân · Mùa ong lấy mật hoa vải Lục Ngạn",
                    "https://nhandan.vn/anh-mua-ong-lay-mat-hoa-vai-o-luc-ngan-post745203.html"
            ),
            new FieldHub(
                    "lo-say-vai-va-long-vai-vung-chu",
                    "Cơ sở sấy vải & Chế biến long vải vùng Chũ",
                    "Chế biến sau thu hoạch",
                    "Vùng Chũ, Hồng Giang & Nam Dương",
                    "Chế biến vải thiều tươi thành vải sấy nguyên vỏ truyền thống và long vải tách hạt sấy dẻo giúp bảo quản hương vị mùa vải quanh năm.",
                    "Phân biệt rõ vải sấy nguyên quả (vỏ nâu giòn, còn hạt) và long vải (đã tách vỏ, bỏ hạt); kiểm tra kỹ độ khô ráo, ngày sấy và túi hút chân không.",
                    List.of("vuon-vai-luc-ngan", "chua-am-vai"),
                    List.of("vai-thieu-say-kho", "vai-thieu"),
                    "Báo Bắc Giang · Chế biến vải thiều sấy khô Lục Ngạn",
                    "https://baobacgiang.vn/kinh-te/luc-ngan-day-manh-che-bien-vai-thieu-say-kho-109128.bbg"
            ),
            new FieldHub(
                    "ho-nau-ruou-men-la-kien-thanh",
                    "Làng nghề Rượu men lá người Nùng xã Kiên Thành",
                    "Nghề truyền thống đồng bào Nùng",
                    "Xã Kiên Thành – vùng đồi phía Đông Bắc Lục Ngạn",
                    "Ủ rượu từ gạo kết hợp viên men làm từ thảo mộc rừng theo bí quyết gia truyền của người Nùng, chưng cất bằng nguồn nước địa phương.",
                    "Khi tìm hiểu hoặc mua làm quà, hãy chọn chai có nhãn ghi rõ tên cơ sở/hợp tác xã tại Kiên Thành, nồng độ cồn và ngày đóng chai.",
                    List.of("cho-phien-tan-son", "ho-cam-son"),
                    List.of("ruou-men-la-kien-thanh"),
                    "VOV · Nghề làm rượu men lá của người Nùng ở Kiên Thành",
                    "https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov"
            ),
            new FieldHub(
                    "ben-thuyen-dao-thong-khuon-than",
                    "Đập chính, 5 Đảo thông & Bến thuyền Hồ Khuôn Thần",
                    "Cụm cảnh quan hồ & rừng thông",
                    "Xã Kiên Lao – cách thị trấn Chũ ~11 km",
                    "Mặt hồ 240 ha với 5 đảo thông nổi xanh mát, bãi cỏ ven bờ đập bằng phẳng thích hợp dã ngoại gia đình và đi thuyền ngắm lòng hồ.",
                    "Mặc áo phao đầy đủ khi đi thuyền lòng hồ; tuyệt đối không đốt lửa dưới tán thông khô và thu gom toàn bộ rác sau buổi dã ngoại.",
                    List.of("ho-khuon-than"),
                    List.of("vai-thieu", "mat-ong", "cam-luc-ngan"),
                    "Cổng thông tin Du lịch Bắc Ninh · Khu du lịch Khuôn Thần",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"
            ),
            new FieldHub(
                    "ben-dap-cam-son-va-cho-phien-tan-son",
                    "Bến thuyền đập Cấm Sơn, Bản làng Sơn Hải & Chợ phiên Tân Sơn",
                    "Không gian vùng cao & Lòng hồ",
                    "Các xã Sơn Hải, Cấm Sơn & Tân Sơn (cách Chũ 30 – 35 km)",
                    "Kết nối hành trình đi thuyền giữa lòng hồ Cấm Sơn rộng hơn 2.600 ha quanh dãy núi Kẹm với chợ phiên sáng sớm và hội hát Sloong hao Tân Sơn.",
                    "Chợ phiên Tân Sơn họp từ 06:00 – 10:30 sáng; món bánh trứng kiến (pẻng rày) thường có vào dịp cuối xuân (tháng 3 âm lịch), còn xôi ngũ sắc có tại các phiên chợ.",
                    List.of("ho-cam-son", "cho-phien-tan-son"),
                    List.of("xoi-ngu-sac-banh-trung-kien", "ruou-men-la-kien-thanh"),
                    "Cổng thông tin Du lịch Bắc Ninh · Du lịch cộng đồng Lục Ngạn",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"
            ),
            new FieldHub(
                    "cum-di-tich-den-ha-chua-am-vai",
                    "Quần thể Di tích Quốc gia Đền Hả & Đỉnh núi Chùa Am Vãi",
                    "Di tích lịch sử & Tâm linh",
                    "Thôn Kép 1 (xã Hồng Giang) & Đỉnh núi Am Vãi (xã Nam Dương)",
                    "Đền Hả thờ danh tướng Vũ Thành thời Lý bên phòng tuyến sông Như Nguyệt; Chùa Am Vãi trên dãy Huyền Đinh gắn với lễ hội chợ Âm Dương đầu tháng 3 âm lịch.",
                    "Trang phục lịch sự khi vào nội tự; khi leo bậc đá lên đỉnh núi Am Vãi nên mang giày thể thao bám tốt và khởi hành buổi sáng sớm.",
                    List.of("den-ha-hong-giang", "chua-am-vai"),
                    List.of("vai-thieu", "mi-chu", "vai-thieu-say-kho"),
                    "Cổng thông tin Du lịch Bắc Ninh · Di tích & Điểm đến Lục Ngạn",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html"
            )
    );

    public List<FieldHub> allHubs() {
        return HUBS;
    }

    public List<FieldHub> forDestination(String destinationSlug) {
        if (destinationSlug == null || destinationSlug.isBlank()) {
            return List.of();
        }
        return HUBS.stream()
                .filter(hub -> hub.destinationSlugs().contains(destinationSlug))
                .toList();
    }

    public List<FieldHub> forSpecialty(String specialtySlug) {
        if (specialtySlug == null || specialtySlug.isBlank()) {
            return List.of();
        }
        return HUBS.stream()
                .filter(hub -> hub.specialtySlugs().contains(specialtySlug))
                .toList();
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
            case FRUIT -> "Giá trái cây tươi tại Lục Ngạn biến động theo thời điểm thu hoạch (đầu vụ, chính vụ hay cuối vụ), tiêu chuẩn canh tác (VietGAP, GlobalGAP) và quy cách cắt cuống đóng thùng tại vườn.";
            case NOODLES -> "Giá mì gạo Chũ phụ thuộc vào tỷ lệ gạo Bao Thai Hồng, quy cách bó con truyền thống hay đóng hộp quà OCOP. Hãy kiểm tra rõ tên hợp tác xã và ngày đóng gói trên bao bì.";
            case HONEY -> "Mật ong hoa vải chuẩn được quay vào mùa hoa tháng 3 – tháng 4 dương lịch. Khi mua nên đối chiếu thông tin trại ong, năm thu hoạch và độ sánh tự nhiên trên nhãn chai.";
            case PROCESSED -> "Sản vật chế biến (vải sấy nguyên vỏ, long vải tách hạt, rượu men lá) có mức giá khác nhau tùy theo công nghệ sấy, tỷ lệ hao hụt nguyên liệu tươi và quy cách đóng gói hút chân không.";
            case CUISINE -> "Các món ẩm thực bản địa như xôi ngũ sắc, bánh trứng kiến thường được bán theo phần hoặc theo mâm tại chợ phiên sáng sớm và các hộ làm nghề vùng cao theo mùa.";
        };
    }
}
