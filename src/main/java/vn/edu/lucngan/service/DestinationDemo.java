package vn.edu.lucngan.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.Destination.Profile;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.entity.PublicationStatus;

final class DestinationDemo {
    private static final Map<Integer, Destination.Detail> STORE = new ConcurrentHashMap<>();
    private static final Map<Integer, PublicationStatus> STATUSES = new ConcurrentHashMap<>();

    static void reset() {
        STORE.clear();
        STATUSES.clear();
        for (var p : PLACES) {
            STORE.put(p.place().id(), p);
            STATUSES.put(p.place().id(), PublicationStatus.PUBLISHED);
        }
    }

    static List<Destination.Detail> allDetails() {
        return new ArrayList<>(STORE.values());
    }

    static PublicationStatus status(int id) {
        return STATUSES.getOrDefault(id, PublicationStatus.PUBLISHED);
    }

    static void updateStatus(int id, PublicationStatus status) {
        STATUSES.put(id, status);
    }

    static void savePlace(Destination.Detail detail, PublicationStatus status) {
        STORE.put(detail.place().id(), detail);
        STATUSES.put(detail.place().id(), status);
    }

    static Optional<Destination.Detail> detail(String slug) {
        return STORE.values().stream()
                .filter(d -> d.place().slug().equals(slug) && status(d.place().id()) == PublicationStatus.PUBLISHED)
                .findFirst();
    }

    static List<Destination> published() {
        return STORE.values().stream()
                .filter(d -> status(d.place().id()) == PublicationStatus.PUBLISHED)
                .map(Destination.Detail::place)
                .sorted(Comparator.comparingInt(p -> p.content().sortOrder()))
                .toList();
    }
    private static final String KHUON_THAN_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html";
    private static final String CAM_SON_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/danh-thang/cam-son-ha-long-tren-can-dia-diem-du-lich-sinh-thai-thu-vi-o-tinh-bac-giang-802.html";
    private static final String LYCHEE_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/luc-ngan-du-khach-trai-nghiem-ben-vuon-vai-triu-canh-922.html";
    private static final String MI_CHU_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/bac-ninh-khai-thac-gia-tri-lang-nghe-truyen-thong-de-phat-trien-du-lich-1226.html";
    private static final String BAU_TIEN_SOURCE =
            "https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html";
    private static final String CITRUS_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/bac-ninh-nhon-nhip-mua-cam-buoi-1103.html";
    private static final String DEN_HA_SOURCE =
            "https://dulichbacninh.gov.vn/rMjQwMHY.html";
    private static final String AM_VAI_SOURCE =
            "https://dulichbacninh.gov.vn/rMjM4OXY.html";
    private static final String TAN_SON_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html";

    static final List<Destination.Detail> PLACES = List.of(
            place(1, "ho-khuon-than", new Destination.Content(
                            "Hồ Khuôn Thần", DestinationCategory.LANDSCAPE,
                            "Xã Kiên Lao – tỉnh Bắc Ninh (hợp nhất Kiên Lao & Kiên Thành)",
                            "Mặt hồ rộng ~240 ha với năm đảo thông xanh soi bóng, thuộc quy hoạch Khu du lịch sinh thái – thể thao Khuôn Thần (~873 ha) gần vùng rừng Kiên Thành.",
                            "Hồ Khuôn Thần là điểm du lịch sinh thái trọng điểm ở phía Bắc vùng Chũ – Lục Ngạn. Mặt nước phẳng lặng bao bọc bởi rừng thông nhựa tạo tiểu khí hậu mát mẻ quanh năm, thuận tiện kết hợp dạo rừng thông, đi thuyền thăm năm đảo và ghé các vườn vải, vườn cam lân cận.",
                            KHUON_THAN_SOURCE, null, 10, true,
                            new Profile(
                                    "Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)",
                                    "06:00 – 09:00 & 15:30 – 17:30",
                                    "Nửa ngày – 1 ngày",
                                    "Cách trung tâm phường Chũ ~11 km về phía Bắc",
                                    "Nằm gọn giữa vùng đồi xã Kiên Lao (từ 01/07/2025 hợp nhất từ Kiên Lao và Kiên Thành, tỉnh Bắc Ninh), hồ Khuôn Thần sở hữu ~240 ha mặt nước trong xanh cùng năm hòn đảo nhỏ phủ thông đứng soi bóng. Xung quanh lòng hồ là các cánh rừng thông nhựa và keo xanh mướt giúp điều hòa tiểu khí hậu cho cả vùng cây ăn quả xung quanh.\n\nTheo Quyết định 1496/QĐ-UBND ngày 22/12/2021, khu vực này được quy hoạch thành Khu đô thị, du lịch sinh thái thể thao Khuôn Thần quy mô gần 873 ha. Sáng sớm, làn sương mỏng trên mặt hồ cùng tiếng thông reo mang lại không gian yên tĩnh tách biệt hẳn nhịp sống đô thị.",
                                    "Đi thuyền khám phá 5 đảo thông: Lên thuyền tại khu vực bến đập ngắm thảm thông xanh phủ kín năm hòn đảo giữa lòng hồ.\nĐi bộ & chụp ảnh rừng thông ven bờ: Men theo các triền đồi thông rợp bóng, đặc biệt đẹp lúc nắng sớm xuyên tán lá.\nDã ngoại gia đình cuối tuần: Bãi cỏ bằng phẳng gần đập chính rất phù hợp nghỉ trưa cùng giỏ trái cây địa phương.\nKết hợp tuyến Kiên Lao – Kiên Thành: Tham quan vùng vải thiều và tìm hiểu nghề nấu rượu men lá cổ truyền của người Nùng.",
                                    "Từ trung tâm phường Chũ di chuyển theo hướng Bắc vào xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy vào tận khu vực đập chính hồ Khuôn Thần.",
                                    "Mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ; tuyệt đối không đốt lửa dưới tán rừng thông khô và mang toàn bộ rác cá nhân về điểm tập kết.",
                                    "vai-thieu,mat-ong,cam-luc-ngan",
                                    21.4092, 106.5618
                            )),
                    image(1, "doi-ho.webp", "Toàn cảnh mặt nước hồ Khuôn Thần nhìn từ đồi thông xã Kiên Lao", "Toàn cảnh hồ Khuôn Thần · Cổng Du lịch Bắc Ninh", 10),
                    image(2, "ho-khuon-than-ben-thuyen.webp", "Những chiếc thuyền gỗ neo dọc bờ hồ Khuôn Thần xanh mát", "Bến thuyền ven hồ Khuôn Thần · Cổng Du lịch Bắc Ninh", 20)),
            place(2, "ho-cam-son", new Destination.Content(
                            "Hồ Cấm Sơn", DestinationCategory.LANDSCAPE,
                            "Xã Sơn Hải & xã Tân Sơn – tỉnh Bắc Ninh (vùng Cấm Sơn, Hộ Đáp cũ)",
                            "Công trình đại thủy nông dài gần 30 km, rộng 2.600 – 3.000 ha mặt nước với hàng chục đảo xanh quanh dãy núi Kẹm — nguồn cảm hứng của ca khúc “Hồ trên núi”.",
                            "Được ví như “Hạ Long trên núi”, hồ Cấm Sơn mang vẻ đẹp non nước hùng vĩ gắn liền với bản làng Tày, Nùng ven hồ. Du khách có thể thuê thuyền dạo lòng hồ, đón sương sớm giữa dãy núi Kẹm và thưởng thức ẩm thực bản địa.",
                            CAM_SON_SOURCE, null, 20, true,
                            new Profile(
                                    "Quanh năm (Đẹp nhất tháng 3–5 & 9–11)",
                                    "05:30 – 08:30 & 15:00 – 17:30",
                                    "Nửa ngày – 2 ngày 1 đêm",
                                    "Cách phường Chũ ~30 km về phía Đông Bắc (QL 279 / Sơn Hải)",
                                    "Trải dài gần 30 km qua địa bàn xã Sơn Hải (hợp nhất Sơn Hải & Hộ Đáp) và xã Tân Sơn (hợp nhất Tân Sơn & Cấm Sơn) thuộc tỉnh Bắc Ninh, hồ Cấm Sơn có mặt nước bình quân 2.600 ha và mở rộng tới khoảng 3.000 ha vào mùa mưa lũ. Bao quanh lòng hồ là dãy núi Kẹm trùng điệp và hàng chục đảo nổi phủ xanh rợp bóng.\n\nVẻ đẹp sơn thủy hữu tình và cuộc sống chài lưới thanh bình của đồng bào Tày, Nùng bên những nếp nhà sàn ven hồ chính là nguồn cảm hứng để nhạc sĩ Phó Đức Phương sáng tác nhạc phẩm nổi tiếng “Hồ trên núi”.",
                                    "Du thuyền giữa dãy núi Kẹm & các đảo nổi: Xuất phát từ bến đập Cấm Sơn len lỏi qua những eo nước xanh thẳm yên bình.\nĐón bình minh và sương mù lòng hồ: Khung cảnh mây sà sát mặt nước vào sáng sớm tạo nên bức tranh thủy mặc giữa núi rừng.\nThưởng thức cá lòng hồ & ẩm thực vùng cao: Cá lăng, cá chép lòng hồ ăn cùng xôi ngũ sắc hoặc bánh trứng kiến dịp cuối xuân.\nKết nối bản làng Tày – Nùng Sơn Hải & Tân Sơn: Thăm bến thuyền mộc và trải nghiệm nhịp sống chậm ven hồ.",
                                    "Từ phường Chũ đi theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 và Quốc lộ 279 lên khu vực Sơn Hải – đập Cấm Sơn khoảng 30 km. Đường vùng núi có nhiều khúc cua dốc, nên đi ban ngày và kiểm tra phanh xe trước khi đi.",
                                    "Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc nghỉ qua đêm; luôn mặc áo phao đúng quy định khi xuống thuyền và hỏi phép trước khi chụp ảnh đời sống gia đình người dân ven hồ.",
                                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong",
                                    21.5198, 106.5264
                            )),
                    image(3, "ho-cam-son.webp", "Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn", "Hồ Cấm Sơn · Ảnh: Nguyễn Thành Sơn (Du lịch Bắc Ninh)", 10),
                    image(4, "ho-cam-son-dao-noi.webp", "Các đảo nổi giữa sương sớm mặt hồ Cấm Sơn", "Đảo nổi lòng hồ Cấm Sơn · Cổng Du lịch Bắc Ninh", 20),
                    image(5, "ho-cam-son-cam-trai.webp", "Hoàng hôn cắm trại và chèo kayak ven hồ Cấm Sơn", "Hoạt động ven hồ Cấm Sơn · Cổng Du lịch Bắc Ninh", 30)),
            place(3, "vuon-vai-luc-ngan", new Destination.Content(
                            "Vườn vải Lục Ngạn", DestinationCategory.ORCHARD,
                            "Phường Chũ, P. Phượng Sơn, xã Lục Ngạn & xã Đèo Gia – Bắc Ninh",
                            "Thủ phủ vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam), hồ sơ số 107 tại Nhật Bản và sản phẩm đạt OCOP 5 sao cấp Quốc gia (Hồng Xuân), mở đón khách mùa vải chín.",
                            "Các triền đồi bát úp phủ kín tán vải xanh chuyển sắc đỏ rực từ cuối tháng 5 đến tháng 7. Trong vùng có hơn 140 vườn vải đẹp được địa phương giới thiệu đón khách trải nghiệm hái quả, từ vùng vải sớm Đèo Gia (Tân Lập cũ) đến vùng chính vụ phường Chũ và xã Lục Ngạn.",
                            LYCHEE_SOURCE, null, 30, true,
                            new Profile(
                                    "Tháng 5 – Tháng 7 (Sớm Đèo Gia, chính vụ rộ tháng 6)",
                                    "05:30 – 09:00 & 15:30 – 17:30",
                                    "2 – 4 giờ",
                                    "Cách trung tâm phường Chũ 3 – 12 km tùy khoảnh vườn",
                                    "Theo Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), vùng lõi trồng vải thiều Lục Ngạn nằm trên địa bàn phường Chũ (gồm Hồng Giang, Thanh Hải, Trù Hựu cũ), phường Phượng Sơn (gồm Quý Sơn cũ), xã Lục Ngạn (gồm Giáp Sơn, Tân Quang, Phì Điền cũ) và xã Đèo Gia (gồm thôn Trại Thập – Tân Lập cũ chuyên vải chín sớm U Hồng, Thanh Hà).\n\nVải thiều vùng này được Cục Sở hữu trí tuệ cấp Chỉ dẫn địa lý số 00015 từ năm 2008, bảo hộ tại Nhật Bản theo hồ sơ số 107 (năm 2021) và đạt OCOP 5 sao cấp Quốc gia với sản phẩm của HTX Hồng Xuân (Quyết định 2171/QĐ-BNN-VPĐP). Mỗi độ tháng 3 âm lịch, các triền đồi còn phủ hoa trắng thu hút hàng nghìn đàn ong về làm mật.",
                                    "Chiêm ngưỡng đồi vải chín đỏ mâm xôi: Thu trọn khung cảnh bạt ngàn chùm quả đỏ au từ những điểm cao ven trục đường vườn.\nTrải nghiệm hái vải sớm U Hồng & chính vụ: Tham quan vườn chín sớm tại Trại Thập (Đèo Gia) tháng 5–6 hoặc vườn chính vụ chuẩn VietGAP/GlobalGAP tại Chũ – Phượng Sơn.\nThưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát của quả vải vừa cắt cuống lúc sớm mai.\nTìm hiểu khâu tuyển chọn – xuất khẩu: Quan sát quy trình đóng gói, dán tem truy xuất nguồn gốc tại các HTX đón khách.",
                                    "Từ trung tâm phường Chũ theo Quốc lộ 31 rẽ vào các tuyến đường liên thôn khu vực Hồng Giang, Trù Hựu (P. Chũ), Quý Sơn (P. Phượng Sơn) hoặc hướng Giáp Sơn (xã Lục Ngạn) và Tân Lập cũ (xã Đèo Gia).",
                                    "Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ rộng vành và nước uống. Khi chụp ảnh và cắt quả thử, tuyệt đối không bẻ cành cấp hai hay giẫm lên gốc theo đúng hướng dẫn chủ vườn.",
                                    "vai-thieu,vai-chin-som,mat-ong",
                                    21.3718, 106.5442
                            )),
                    image(6, "vuon-vai.webp", "Người trồng thu hái giữa đồi vải thiều chín đỏ Lục Ngạn", "Mùa vải thiều Lục Ngạn · Ảnh: Nguyễn Hữu Thông (Du lịch Bắc Ninh)", 10),
                    image(7, "thu-hoach-vai.webp", "Du khách trải nghiệm hái vải tại nhà vườn Lục Ngạn", "Trải nghiệm hái vải tại vườn · Báo Bắc Giang", 20),
                    image(8, "vai-tuoi-vuon.webp", "Du khách chụp ảnh cùng chùm vải chín đỏ trĩu cành", "Du khách tại vườn vải Lục Ngạn · Báo Bắc Giang", 30),
                    image(9, "du-khach-vuon-vai.webp", "Đoàn du khách tham quan vườn vải tại vùng Chũ – Lục Ngạn", "Khách quốc tế thăm vườn vải · Cổng Du lịch Bắc Ninh", 40)),
            place(4, "lang-nghe-mi-chu", new Destination.Content(
                            "Làng nghề mì Chũ Thủ Dương", DestinationCategory.CRAFT,
                            "Thôn Thủ Dương & Trại Lâm, xã Nam Dương – tỉnh Bắc Ninh",
                            "Làng nghề truyền thống trăm năm với hàng trăm hộ sản xuất từ gạo Bao Thai Hồng, nổi tiếng cùng những con đường phên mì trắng muốt phơi nắng và sản phẩm OCOP 3–4 sao.",
                            "Nằm bên dòng sông Lục Nam, thôn Thủ Dương và xóm nghề Trại Lâm là cái nôi của thương hiệu mì gạo Chũ bảo hộ Nhãn hiệu tập thể. Du khách có thể xem trọn quy trình xay bột cối đá, tráng bánh, phơi phên và chọn mua mì mới tại hợp tác xã.",
                            MI_CHU_SOURCE, null, 40, false,
                            new Profile(
                                    "Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)",
                                    "07:30 – 10:30 & 13:30 – 16:30",
                                    "1 – 2 giờ",
                                    "Cách trung tâm phường Chũ ~3 km về phía Nam",
                                    "Ven sông Lục Nam, thôn Thủ Dương và HTX Trại Lâm thuộc xã Nam Dương (tỉnh Bắc Ninh) lưu giữ nghề làm mì gạo truyền thống từ gạo Bao Thai Hồng trồng trên đất đồi kết hợp nước giếng làng trong lành. Hàng trăm hộ dân vẫn giữ nhịp sống nghề cần mẫn suốt bốn mùa.\n\nVào những ngày nắng hanh, khắp khoảng sân, bờ rào và bãi thoáng dọc đường làng rực sáng hàng nghìn phên nứa trải bánh tráng trắng ngà. Nhiều hợp tác xã như Hiền Phước, Hằng Hiếu hay Trại Lâm còn phát triển mì gạo lứt, mì ngũ sắc đạt chuẩn OCOP 3–4 sao phục vụ cả siêu thị lẫn xuất khẩu.",
                                    "Tham quan khu xay cối đá & tráng bánh: Quan sát công đoạn nghiền bột nước mịn, ủ qua đêm và tráng lá bánh trên nồi hơi nóng.\nChụp ảnh con đường phên mì phơi nắng: Khung cảnh làng nghề đặc trưng nhất vào sáng nắng hanh ráo từ tháng 9 đến tháng 4.\nXem cắt sợi, bó con đều tăm tắp: Tìm hiểu kỹ thuật gấp cuộn lá bánh để sợi mì dai dẻo, không vụn gãy.\nMua mì OCOP tại cơ sở gốc: Lựa chọn mì gạo truyền thống, mì gạo lứt hoặc mì ngũ sắc rau củ từ Hiền Phước, Trại Lâm.",
                                    "Từ trung tâm phường Chũ qua cầu Chũ rẽ vào trục đường xã Nam Dương khoảng 3 km. Đường làng đã trải nhựa/bê tông thoáng rộng, xe máy và ô tô con vào thuận tiện.",
                                    "Nên chọn ngày trời nắng ráo (ngày mưa ẩm nhiều hộ nghỉ tráng bánh); liên hệ trước nếu đi theo đoàn và không chạm tay vào phên bánh đang phơi.",
                                    "mi-chu",
                                    21.3516, 106.5655
                            )),
                    image(10, "mi-gao.webp", "Người dân phơi những phên mì gạo Chũ trắng tinh dưới nắng tại thôn Thủ Dương", "Phơi mì tại làng nghề Thủ Dương · Báo Bắc Ninh", 10),
                    image(11, "mi-chu-bo.webp", "Những bó mì gạo Chũ trắng ngà đóng gói chuẩn đặc sản", "Mì gạo Chũ đóng bó truyền thống · Cổng Du lịch Bắc Ninh", 20),
                    image(12, "mi-chu-ngu-sac.webp", "Những cuộn mì Chũ ngũ sắc tạo màu từ rau củ tự nhiên", "Mì Chũ ngũ sắc làng nghề · Cổng Du lịch Bắc Ninh", 30)),
            place(5, "sinh-thai-bau-tien", new Destination.Content(
                            "Điểm du lịch sinh thái Bầu Tiên", DestinationCategory.ORCHARD,
                            "Tổ dân phố Đồng Dao, P. Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)",
                            "Được Sở VHTTDL công nhận Điểm du lịch cấp tỉnh từ tháng 6/2022, quy mô hơn 140 ha (120 ha mặt nước) do HTX Du lịch Đồng Dao đầu tư giữa thung lũng vải, cam, bưởi.",
                            "Điểm du lịch sinh thái cộng đồng Bầu Tiên kết hợp hài hòa giữa mặt hồ Bầu Tiên – Bầu Lầy rộng lớn và những triền đồi cây ăn quả bốn mùa. Đây là một trong 7 điểm du lịch cộng đồng trọng điểm được tỉnh phê duyệt hỗ trợ giai đoạn 2023–2030.",
                            BAU_TIEN_SOURCE, null, 50, false,
                            new Profile(
                                    "Tháng 5 – 7 (Mùa vải) & Tháng 10 – 1 (Mùa cam, bưởi)",
                                    "07:00 – 11:00 & 14:30 – 17:30",
                                    "Nửa ngày – 1 ngày",
                                    "Cách trung tâm phường Chũ ~6 km theo hướng P. Phượng Sơn",
                                    "Tọa lạc tại tổ dân phố Đồng Dao, phường Phượng Sơn (xã Quý Sơn cũ, tỉnh Bắc Ninh), Điểm du lịch sinh thái Bầu Tiên được Sở VHTTDL công nhận là Điểm du lịch cấp tỉnh vào tháng 6/2022 và thu hút khoảng 20.000 lượt khách mỗi năm. Khuôn viên do HTX Du lịch Đồng Dao vận hành trải rộng hơn 140 ha, trong đó có khoảng 120 ha mặt nước hồ Bầu Tiên – Bầu Lầy.\n\nNhờ kết hợp mô hình sinh thái hồ nước – cắm trại glamping – nhà vườn đa giống cây ăn quả (vải thiều, cam lòng vàng, bưởi da xanh, ổi), Bầu Tiên có cảnh quan đón khách gần như quanh năm và nằm trong 7 điểm du lịch cộng đồng được tỉnh ưu tiên đầu tư đến năm 2030.",
                                    "Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ tháng 6 đến đồi cam lòng vàng, bưởi ngọt trĩu quả mùa thu đông.\nTrải nghiệm hồ nước & glamping: Nghỉ ngơi tại lều nghỉ ven hồ, chèo SUP, câu cá thư giãn giữa thung lũng xanh.\nTổ chức teambuilding & gia đình: Mặt bằng sân bãi rộng và đường nội bộ thuận tiện cho nhóm đông lẫn trẻ nhỏ.\nThưởng thức ẩm thực đồng quê bên hồ: Kết hợp gà đồi, mì Chũ và trái cây tươi hái tại vườn.",
                                    "Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phường Phượng Sơn (khu vực Quý Sơn cũ) khoảng 6 km là tới biển chỉ dẫn vào tổ dân phố Đồng Dao, đường nhựa rộng dễ đi.",
                                    "Liên hệ trước HTX Du lịch Đồng Dao nếu đi đoàn đông, đặt lều glamping nghỉ trưa hoặc đặt trước thực đơn ẩm thực địa phương.",
                                    "vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan",
                                    21.3845, 106.5122
                            )),
                    image(13, "bau-tien-glamping.webp", "Dãy lều nghỉ dưỡng ven hồ sinh thái Bầu Tiên tại phường Phượng Sơn", "Khu glamping ven hồ Bầu Tiên · Hồ Bầu Tiên", 10),
                    image(14, "bau-tien.webp", "Bungalow trên đồi xanh nhìn ra mặt hồ Bầu Tiên", "Không gian nghỉ dưỡng Hồ Bầu Tiên · Hồ Bầu Tiên", 20)),
            place(6, "doi-cam-buoi-tan-moc", new Destination.Content(
                            "Thung lũng cam bưởi & Điểm sinh thái Hoa Quả Sơn", DestinationCategory.ORCHARD,
                            "Xẻ Cũ (P. Chũ), Tân Mộc (xã Nam Dương) & P. Phượng Sơn – Bắc Ninh",
                            "Vùng trồng cây có múi trọng điểm mang Chỉ dẫn địa lý Cam Lục Ngạn số 00144 (02/04/2025), nổi bật với Điểm du lịch sinh thái Hoa Quả Sơn tại thôn Xẻ Cũ (công nhận 2023).",
                            "Từ tháng 10 đến giáp Tết Nguyên đán, các triền đồi Xẻ Cũ, Tân Trường (phường Chũ), Tân Mộc (xã Nam Dương) và phường Phượng Sơn bước vào mùa cam lòng vàng CS1, cam đường Canh, cam V2 và bưởi da xanh trĩu cành.",
                            CITRUS_SOURCE, null, 60, false,
                            new Profile(
                                    "Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)",
                                    "07:30 – 10:30 & 14:00 – 16:30",
                                    "2 – 3 giờ",
                                    "Cách trung tâm phường Chũ 5 – 12 km",
                                    "Vùng cây có múi tập trung dọc phường Chũ (thôn Xẻ Cũ, Tân Trường – Thanh Hải cũ), xã Nam Dương (vùng Tân Mộc cũ) và phường Phượng Sơn. Ngày 02/04/2025, Cục Sở hữu trí tuệ ban hành Quyết định số 252/QĐ-SHTT cấp Chỉ dẫn địa lý số 00144 cho cam “Lục Ngạn” với 3 giống chủ lực: cam CS1 (lòng vàng), cam đường Canh (cam ngọt) và cam V2.\n\nNổi bật trong cụm trải nghiệm là Điểm du lịch sinh thái Hoa Quả Sơn (tại thôn Xẻ Cũ, P. Chũ, rộng khoảng 10 ha do HTX Thanh Hải vận hành, công nhận năm 2023) — nơi du khách dễ dàng kết hợp tham quan vườn cam bưởi VietGAP/hữu cơ, chụp ảnh mùa quả chín vàng và ghé chùa Sẻ cổ lân cận.",
                                    "Tham quan Điểm sinh thái Hoa Quả Sơn (Xẻ Cũ): Vườn mẫu ~10 ha trồng đủ cam lòng vàng, cam ngọt, bưởi da xanh, đào đường.\nNếm đối chiếu 3 giống cam Chỉ dẫn địa lý 00144: Thử vị thanh của cam CS1, ngọt sắc của cam Canh và mọng nước của cam V2.\nTìm hiểu vườn bưởi da xanh & bưởi ngọt Tân Mộc – Tân Trường: Quan sát kỹ thuật bao trái chống ruồi vàng chuẩn hữu cơ.\nChọn quà Tết cắt tại cây: Tự tay chọn những cặp cam bưởi còn cuống lá xanh tươi mang về.",
                                    "Đi từ Quốc lộ 31 rẽ vào đường liên phường hướng Xẻ Cũ – Thanh Hải cũ (cách trung tâm Chũ ~6 km) hoặc rẽ cầu Chũ sang trục Nam Dương – Tân Mộc.",
                                    "Hỏi nhà vườn trước loại giống đang đúng độ chín hái trong tuần; xin phép trước khi đi sâu vào hàng cây và không bẻ gãy cành mang quả.",
                                    "cam-luc-ngan,buoi-ngot-luc-ngan",
                                    21.3965, 106.4868
                            )),
                    image(15, "vuon-cam-tan-moc.webp", "Nhà vườn cắt cam chín vàng trên sườn đồi vùng Chũ – Nam Dương", "Thu hoạch cam tại vườn · Báo Bắc Ninh", 10),
                    image(16, "cam.webp", "Những sọt cam Lục Ngạn chín vàng thu hái trong ngày", "Phân loại cam chín vàng · Báo Bắc Ninh", 20),
                    image(17, "buoi-ngot-vuon.webp", "Vườn bưởi ngọt sai trĩu quả tại vùng cây ăn quả Lục Ngạn", "Vườn bưởi Lục Ngạn mùa thu đông · Báo Bắc Ninh", 30)),
            place(7, "den-ha-hong-giang", new Destination.Content(
                            "Đền Hả (Di tích lịch sử Quốc gia)", DestinationCategory.HERITAGE,
                            "Thôn Kép 1, phường Chũ – tỉnh Bắc Ninh (xã Hồng Giang cũ)",
                            "Tọa lạc trên gò Kỳ Lân (Rừng Từ), được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo QĐ 154/QĐ ngày 25/01/1991, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần).",
                            "Ngôi đền cổ kiến trúc chữ Tam nằm dưới tán cổ thụ xanh mát ngay giữa vùng vải thiều phường Chũ (Hồng Giang cũ). Hàng năm vào mùng 8 tháng Giêng âm lịch, lễ hội Đền Hả diễn ra trang trọng thu hút đông đảo người dân và du khách thập phương.",
                            DEN_HA_SOURCE, null, 70, false,
                            new Profile(
                                    "Lễ hội mùng 8 tháng Giêng âm lịch & Quanh năm",
                                    "07:30 – 11:00 & 14:00 – 16:30",
                                    "1 – 2 giờ",
                                    "Cách trung tâm phường Chũ ~5 km về phía Tây",
                                    "Tọa lạc trên núi/gò Kỳ Lân (Rừng Từ) thuộc thôn Kép 1, phường Chũ (trước đây là xã Hồng Giang, huyện Lục Ngạn), Đền Hả được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo Quyết định số 154/QĐ ngày 25/01/1991 của Bộ Văn hóa – Thông tin.\n\nNgôi đền có kiến trúc kiểu chữ Tam truyền thống, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần) – vị phò mã nhà Lý và thủ lĩnh người Tày vùng Động Giáp có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI (1075–1077) bên phòng tuyến sông Như Nguyệt. Vào mùng 8 tháng Giêng hàng năm, lễ hội Đền Hả tái hiện nghi lễ rước kiệu cổ truyền cùng nhiều sinh hoạt văn hóa cộng đồng đặc sắc.",
                                    "Chiêm bái kiến trúc chữ Tam dưới tán cổ thụ: Không gian linh thiêng, rợp bóng cây cổ thụ ngay cạnh triền đồi vải thiều.\nTìm hiểu lịch sử phòng tuyến chống Tống 1075–1077: Dấu ấn hào khí của tướng quân Thân Cảnh Phúc (Vũ Thành tôn thần).\nHòa mình vào Lễ hội Đền Hả (mùng 8 tháng Giêng): Nghi thức rước kiệu truyền thống và các trò chơi dân gian vùng Chũ.\nGhép tuyến thuận đường cùng vườn vải Hồng Giang & Hồ Khuôn Thần: Cách vườn vải chỉ vài phút chạy xe.",
                                    "Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phía Tây khoảng 4 km tới khu vực ngã ba Kép – Hồng Giang, rẽ vào hơn 1 km là tới cổng Đền Hả (đường lớn cho ô tô du lịch).",
                                    "Ăn mặc trang nghiêm, lịch sự khi bước vào nội tự; giữ gìn vệ sinh và không tự ý chạm vào đồ thờ, sắc phong cổ trong khuôn viên di tích.",
                                    "vai-thieu,mi-chu",
                                    21.3764, 106.5338
                            )),
                    image(18, "den-ha.webp", "Kiến trúc mái ngói cổ kính và sân Đền Từ Hả dưới bóng cây xanh", "Đền Từ Hả · Khanhngujen / Wikimedia Commons (Public Domain)", 10),
                    image(19, "den-ha-le-hoi.webp", "Lễ hội rước kiệu truyền thống đầu xuân tại Đền Hả", "Lễ hội Đền Hả · Cổng Du lịch Bắc Ninh", 20)),
            place(8, "chua-am-vai", new Destination.Content(
                            "Chùa Am Vãi (Am Ni Tự)", DestinationCategory.HERITAGE,
                            "Đỉnh núi Am Vãi, xã Nam Dương – tỉnh Bắc Ninh",
                            "Ngôi cổ tự hơn 700 năm gắn với Thiền phái Trúc Lâm Yên Tử thời Lý – Trần, xếp hạng Di tích cấp Quốc gia năm 2017; nổi tiếng với hai tháp đá cổ, dấu chân Phật và Chợ Âm Dương tháng 3 âm lịch.",
                            "Nằm trên sườn Tây dãy Yên Tử (dãy Huyền Đinh), Chùa Am Vãi thu hút du khách hành hương và leo núi săn mây ngắm trọn thung lũng sông Lục Nam, kết hợp trải nghiệm phiên chợ Âm Dương đặc sắc đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch.",
                            AM_VAI_SOURCE, null, 80, false,
                            new Profile(
                                    "Tháng 1 – 3 âm lịch (Chợ Âm Dương 1/3 âm lịch; Hội 23/3 âm lịch)",
                                    "06:30 – 10:30 & 14:30 – 17:00",
                                    "Nửa ngày",
                                    "Cách trung tâm phường Chũ ~10 km về phía Nam",
                                    "Chùa Am Vãi (tên chữ là Am Ni Tự) tọa lạc trên núi Am Ni thuộc dãy Huyền Đinh — sườn Tây dãy Yên Tử, địa bàn xã Nam Dương, tỉnh Bắc Ninh. Được xếp hạng Di tích cấp tỉnh năm 2002 và chính thức công nhận Di tích lịch sử – văn hóa cấp Quốc gia năm 2017, ngôi cổ tự hình thành từ thời Lý – Trần với hơn 700 năm lịch sử gắn cùng Thiền phái Trúc Lâm Yên Tử.\n\nHiện chùa còn lưu giữ hai ngôi tháp đá cổ, dấu tích Hang Tiền, Hang Gạo, Giếng Tiên quanh năm không cạn, Bàn cờ Tiên và phiến đá dấu chân Phật. Đặc biệt, đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch diễn ra phiên chợ Âm Dương độc đáo, nối tiếp bởi ngày hội chùa vào 23 tháng 3 âm lịch.",
                                    "Chiêm bái Am Ni Tự & hai ngôi tháp đá cổ: Cảm nhận dấu ấn Thiền phái Trúc Lâm Yên Tử trên đỉnh núi thiêng.\nKhám phá hệ thống tích cổ trên núi: Giếng Tiên, Bàn cờ Tiên, Hang Tiền, Hang Gạo và tảng đá in dấu chân Phật.\nSăn mây & ngắm sông Lục Nam uốn lượn: Mở rộng tầm mắt bao quát vùng đồi vải và cánh đồng Nam Dương bên dưới.\nTìm hiểu Chợ Âm Dương (đêm mùng 1/3 âm lịch) & hội 23/3 âm lịch: Kết hợp ghé làng nghề mì Chũ Thủ Dương ngay dưới chân tuyến đường.",
                                    "Từ trung tâm phường Chũ qua cầu Chũ vào xã Nam Dương, đi qua thôn Thủ Dương hướng về chân núi Am Vãi (~10 km). Du khách gửi xe dưới chân núi rồi đi bộ theo đường bậc đá lên chùa.",
                                    "Đi giày thể thao bám tốt, mang nước uống và trang phục gọn lịch sự khi hành hương leo bậc núi; nếu dự hội Chợ Âm Dương ban đêm cần chuẩn bị đèn pin và áo khoác ấm.",
                                    "mi-chu,vai-thieu-say-kho",
                                    21.3268, 106.5685
                            )),
                    image(20, "chua-am-vai.webp", "Chánh điện mái đỏ và tượng Quan Âm Chùa Am Vãi trên sườn núi Am Ni", "Chùa Am Vãi · Cổng Du lịch Bắc Ninh", 10),
                    image(21, "chua-am-vai-thap-co.webp", "Tháp cổ thời Trần nằm giữa rừng núi Am Vãi xã Nam Dương", "Tháp đá cổ Chùa Am Vãi · Cổng Du lịch Bắc Ninh", 20)),
            place(9, "cho-phien-tan-son", new Destination.Content(
                            "Chợ phiên & Hội hát Sloong hao Tân Sơn", DestinationCategory.CULTURE,
                            "Xã Tân Sơn – tỉnh Bắc Ninh (hợp nhất Tân Sơn & Cấm Sơn)",
                            "Không gian giao thương vùng cao nổi tiếng với Chợ tình Thác Lười – Phiên chợ Xuân Tân Sơn (11–14 tháng Giêng) và những làn điệu hát đối đáp Sloong hao, hát Sli của đồng bào Nùng, Tày.",
                            "Ghé xã vùng cao Tân Sơn để hòa mình vào phiên chợ sáng sớm còn vương sương núi, thưởng thức xôi ngũ sắc, bánh trứng kiến mùa xuân và lắng nghe làn điệu dân ca giao duyên vang vọng giữa đồi núi Đông Bắc.",
                            TAN_SON_SOURCE, null, 90, false,
                            new Profile(
                                    "Phiên chợ sáng quanh năm · Hội Xuân 11–14 tháng Giêng",
                                    "06:00 – 10:30 sáng",
                                    "2 – 3 giờ",
                                    "Cách phường Chũ ~30 – 35 km về phía Bắc (qua ĐT 290 – QL 279)",
                                    "Sau Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), xã Tân Sơn mới được hợp nhất từ xã Tân Sơn và xã Cấm Sơn (tỉnh Bắc Ninh). Đây là vùng cư trú lâu đời và đậm đặc bản sắc của đồng bào Nùng, Tày gắn liền với Phiên chợ Xuân vùng cao Tân Sơn (còn gọi là Chợ tình Thác Lười), diễn ra tưng bừng từ ngày 11 đến 14 tháng Giêng âm lịch.\n\nTại phiên chợ sáng thường nhật cũng như ngày hội xuân, bà con diện áo chàm truyền thống mang nông sản rừng, mật ong hoa vải, xôi ngũ sắc, măng đắng ra trao đổi và cất tiếng hát Sloong hao đối đáp giao duyên đầy trữ tình.",
                                    "Hòa nhịp Phiên chợ Xuân & Hội hát Sloong hao (11–14 tháng Giêng): Lắng nghe những làn điệu dân ca giao duyên lâu đời của người Nùng.\nKhám phá sạp hàng chợ phiên sáng sớm: Tìm mua mật ong vùng hoa vải, nông sản rừng, dụng cụ mây tre và thổ cẩm thủ công.\nThưởng thức ẩm thực vùng cao nóng hổi: Xôi ngũ sắc, bánh dày, phở chua, bánh trứng kiến cuối xuân và rượu men lá.\nGhép tuyến thăm Bản Bắc Hoa & Hồ Cấm Sơn: Chỉ mất vài phút di chuyển sang các điểm du lịch sinh thái – cộng đồng cùng địa bàn xã.",
                                    "Từ phường Chũ đi Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 qua Phong Vân vào Quốc lộ 279 hướng Lạng Sơn tới trung tâm xã Tân Sơn.",
                                    "Chợ phiên họp rất sớm từ 06:00 và vãn khách sau 10:30 trưa; tôn trọng phong tục văn hóa và xin phép trước khi chụp ảnh chân dung bà con dân tộc.",
                                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong",
                                    21.5462, 106.6085
                            )),
                    image(22, "cho-phien-tan-son.webp", "Giao lưu hát đối đáp dân ca Sloong hao tại chợ xuân Tân Sơn", "Hội hát Sloong hao Tân Sơn · Báo Bắc Giang", 10),
                    image(23, "van-hoa-tan-son.webp", "Phụ nữ dân tộc Nùng trong trang phục áo chàm truyền thống ngày hội xuân", "Trang phục truyền thống Tân Sơn · Báo Bắc Giang", 20)),
            place(10, "ban-bac-hoa", new Destination.Content(
                            "Bản Bắc Hoa (Làng cổ nhà trình tường)", DestinationCategory.CULTURE,
                            "Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh",
                            "Điểm du lịch cộng đồng tiêu biểu trong 7 điểm cộng đồng được tỉnh đầu tư giai đoạn 2023–2030, lưu giữ nguyên vẹn cụm nhà trình tường đất nện dày 40–50 cm lợp ngói âm dương của người Nùng.",
                            "Nằm yên bình giữa thung lũng núi rừng Tân Sơn gần hồ Cấm Sơn, Bản Bắc Hoa gây ấn tượng bởi kiến trúc nhà trình tường cổ “mùa đông ấm, mùa hè mát”, không hàng rào chia cắt, rực rỡ hoa mận, hoa cải mùa xuân và sinh hoạt văn hóa Sloong hao đặc sắc.",
                            TAN_SON_SOURCE, null, 100, false,
                            new Profile(
                                    "Đẹp nhất Mùa Xuân (hoa cải – hoa mận) & Quanh năm",
                                    "07:00 – 11:00 & 14:30 – 17:00",
                                    "2 – 4 giờ",
                                    "Cách phường Chũ ~24 – 25 km (cách trung tâm xã Tân Sơn ~2 km)",
                                    "Thôn Bắc Hoa (xã Tân Sơn, tỉnh Bắc Ninh) là ngôi làng cổ của đồng bào dân tộc Nùng còn bảo tồn được cụm kiến trúc nhà trình tường truyền thống hiếm có ở vùng Đông Bắc. Những bức tường đất sét nện thủ công trong khuôn gỗ dày 40–50 cm kết hợp mái ngói âm dương rêu phong mang lại đặc tính “mùa đông ấm, mùa hè mát”, quần tụ thành khu lõi không rào chắn kiên cố mà kết nối bằng lối đi chung và bờ đá mộc mạc.\n\nNhờ giá trị nguyên sơ đó, Bản Bắc Hoa là một trong 7 điểm du lịch cộng đồng tiêu biểu được UBND tỉnh phê duyệt danh sách hỗ trợ quy hoạch 1/500 và đầu tư hạ tầng giai đoạn 2023–2030.",
                                    "Chiêm ngưỡng cụm nhà trình tường mái ngói âm dương: Khám phá kỹ thuật dựng tường đất nện không cột kèo độc đáo tồn tại qua nhiều thế hệ.\nNgắm thung lũng hoa mùa xuân: Tháng 1–3 âm lịch bản làng rực sắc hoa đào, hoa mận và thảm hoa cải vàng quanh nhà.\nGiao lưu văn hóa Nùng & dệt thổ cẩm: Nghe câu hát Sloong hao của câu lạc bộ văn nghệ bản và thưởng thức xôi ngũ sắc nóng.\nKết hợp tham quan Hồ Cấm Sơn & Chợ phiên Tân Sơn: Ba điểm nằm cùng trục không gian du lịch vùng cao Tân Sơn – Sơn Hải.",
                                    "Từ trung tâm phường Chũ theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 khoảng 15 km rồi rẽ Quốc lộ 279 chừng 7 km hướng Lạng Sơn tới trung tâm xã Tân Sơn, đi tiếp đường nhựa ~2 km vào thôn Bắc Hoa.",
                                    "Giữ yên tĩnh cho không gian sinh hoạt của hộ dân vùng lõi; không tự ý bước vào hiên nhà riêng khi chưa được gia chủ đồng ý và mang giày đế bằng dễ di chuyển trên lối đất đá.",
                                    "xoi-ngu-sac-banh-trung-kien,mat-ong,ruou-men-la-kien-thanh",
                                    21.5711, 106.6389
                            )),
                    image(24, "ban-bac-hoa-tan-son.webp", "Du khách tham quan cụm nhà trình tường lợp ngói âm dương tại Bản Bắc Hoa, xã Tân Sơn", "Bản Bắc Hoa Tân Sơn · Báo Bắc Giang", 10),
                    image(25, "van-hoa-tan-son.webp", "Người dân bản địa trong trang phục chàm truyền thống tại vùng cao Tân Sơn", "Văn hóa người Nùng Tân Sơn · Báo Bắc Giang", 20))
    );

    static {
        reset();
    }

    private DestinationDemo() {}

    private static Destination.Detail place(int id, String slug, Destination.Content content, Destination.Photo... images) {
        return new Destination.Detail(new Destination(id, slug, content, images[0]), List.of(images));
    }

    private static Destination.Photo image(long id, String asset, String alt, String caption, int sortOrder) {
        return new Destination.Photo(id, asset, false, alt, caption, false, sortOrder);
    }
}
