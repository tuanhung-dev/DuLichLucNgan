package vn.edu.lucngan.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.entity.PublicationStatus;

public final class TourDemo {
    private static final Map<Integer, Tour.Detail> STORE = new ConcurrentHashMap<>();
    private static final Map<Integer, PublicationStatus> STATUSES = new ConcurrentHashMap<>();

    static {
        reset();
    }

    public static void reset() {
        STORE.clear();
        STATUSES.clear();
        for (var t : initialTours()) {
            STORE.put(t.tour().id(), t);
            STATUSES.put(t.tour().id(), PublicationStatus.PUBLISHED);
        }
    }

    static final List<Tour.Detail> TOURS = initialTours();

    static List<Tour.Detail> allDetails() {
        return new ArrayList<>(STORE.values());
    }

    static PublicationStatus status(int id) {
        return STATUSES.getOrDefault(id, PublicationStatus.PUBLISHED);
    }

    static void updateStatus(int id, PublicationStatus status) {
        STATUSES.put(id, status);
    }

    static void saveTour(Tour.Detail detail, PublicationStatus status) {
        STORE.put(detail.tour().id(), detail);
        STATUSES.put(detail.tour().id(), status);
    }

    static Optional<Tour.Detail> detail(String slug) {
        return STORE.values().stream()
                .filter(d -> d.tour().slug().equals(slug) && status(d.tour().id()) == PublicationStatus.PUBLISHED)
                .findFirst();
    }

    static List<Tour> published(String destinationSlug) {
        return STORE.values().stream()
                .filter(d -> status(d.tour().id()) == PublicationStatus.PUBLISHED)
                .filter(d -> destinationSlug.isEmpty() || d.stops().stream()
                        .anyMatch(stop -> destinationSlug.equals(stop.destinationSlug())))
                .map(Tour.Detail::tour)
                .toList();
    }

    private static List<Tour.Detail> initialTours() {
        return List.of(
                tour(1, "mot-buoi-ghe-vuon-vai",
                        new Tour.Content("Một buổi ghé vườn vải",
                                "Trải nghiệm hái vải tươi tại vườn sinh thái, thưởng thức trái chín ngọt lành và tìm hiểu văn hóa miệt vườn Lục Ngạn. Nhận từ 1 khách ghép đoàn 5–10 người.",
                                "Chuyến tham quan nửa ngày (sáng 07:30–11:30 hoặc chiều 13:30–17:30) đưa bạn hòa mình vào không gian rợp bóng mát của thủ phủ vải thiều Lục Ngạn. Du khách tự tay hái vải trên cành, nếm thử quả chín mọng ngọt, nghe nghệ nhân chia sẻ kỹ thuật canh tác VietGAP/GlobalGAP và đóng gói thùng quà biếu chuẩn xuất khẩu. Nhóm từ 5 khách được tự động duyệt ngay; nhóm lẻ 1–4 khách có thể chọn ghép đoàn tối ưu chi phí hoặc đi riêng (phụ thu +30%).",
                                240, 1, 10, true, BigDecimal.valueOf(180_000), "người", null),
                        List.of(stop(10, "vuon-vai-luc-ngan", "Check-in & hái vải tươi tại Vườn vải sinh thái Lục Ngạn",
                                        "08:00 – 09:30: Dạo bước dưới tán vải rợp bóng trĩu quả chín mọng, tự tay bẻ từng chùm vải tươi và thưởng thức ngay tại vườn theo hướng dẫn của nghệ nhân nhà vườn."),
                                stop(20, null, "Tìm hiểu quy trình thu hoạch & đóng thùng lạnh xuất khẩu",
                                        "09:30 – 10:30: Quan sát khâu tuyển lựa quả đạt chuẩn GlobalGAP, quy trình đóng thùng xốp ướp đá lạnh giữ trọn độ tươi ngon để xuất khẩu sang thị trường Nhật Bản, EU."),
                                stop(30, null, "Thưởng thức trà vải hoa sen & đặc sản chế biến",
                                        "10:30 – 11:30: Giao lưu trà nước cùng chủ vườn, nếm thử cùi vải sấy khô Lục Ngạn, nước ép vải thanh mát và tự tay chọn những thùng vải tươi ngon làm quà cho người thân.")),
                        photo(1, "tour-vuon-vai.webp", "Đoàn khách tham quan tại vườn vải Lục Ngạn", "Tour trải nghiệm vườn vải · Du lịch Bắc Ninh", 10),
                        photo(2, "vai-tuoi-vuon.webp", "Du khách hái chùm vải chín đỏ trên cành", "Hái vải tươi tại nhà vườn · Báo Bắc Giang", 20)),
                tour(2, "mot-ngay-qua-ho-va-lang-nghe",
                        new Tour.Content("Một ngày qua hồ và làng nghề",
                                "Du thuyền ngoạn cảnh hồ Khuôn Thần thơ mộng, trải nghiệm tự tráng bánh mì Chũ truyền thống và thưởng thức ẩm thực miền quê. Nhận từ 1 khách ghép đoàn 5–10 người.",
                                "Hành trình trọn ngày kết hợp sinh thái non nước hữu tình và làng nghề truyền thống trăm năm. Buổi sáng lướt thuyền giữa lòng hồ Khuôn Thần ngút ngàn rừng thông; trưa thưởng thức cá hồ nướng than hoa, gà đồi hấp lá chanh; chiều tận tay tráng phên mì Chũ dẻo dai tại cái nôi làng nghề Thủ Dương. Khách đi ghép 5–10 người được tối ưu chi phí; nhóm từ 5 khách được hệ thống tự động duyệt ngay.",
                                480, 1, 10, false, BigDecimal.valueOf(380_000), "người", null),
                        List.of(stop(10, "ho-khuon-than", "Du thuyền ngắm cảnh lòng hồ Khuôn Thần",
                                        "08:30 – 11:00: Thuyền lướt êm trên mặt nước xanh biếc, ngắm các đảo nổi trập trùng và rừng thông ngút ngàn; dạo bước trên đập tràn và chụp ảnh kỷ niệm giữa thiên nhiên trong lành."),
                                stop(20, null, "Bữa trưa ẩm thực đồng quê ven hồ",
                                        "11:30 – 13:00: Dùng cơm trưa tại nhà sàn sinh thái với các món đặc sản miền quê: cá hồ nướng than hoa, gà đồi Lục Ngạn hấp lá chanh, xôi nếp nương và rau rừng xào tỏi."),
                                stop(30, "lang-nghe-mi-chu", "Trải nghiệm làng nghề mì Chũ Thủ Dương",
                                        "13:30 – 15:30: Ghé thăm các cơ sở sản xuất mì gạo truyền thống hơn 100 năm tuổi; tự tay thử tráng bánh trên nồi hơi, phơi bánh trên phên tre dưới nắng vàng và đóng gói bó mì ngũ sắc."),
                                stop(40, null, "Dừng chân mua sắm sản phẩm OCOP Lục Ngạn",
                                        "15:30 – 16:30: Mua sắm đặc sản địa phương: mì gạo Chũ chính hiệu, giấm vải Kim Ngân, mật ong hoa vải Lục Ngạn đạt chuẩn OCOP 4 sao về làm quà.")),
                        photo(3, "doi-ho.webp", "Toàn cảnh mặt hồ Khuôn Thần và rừng thông xanh", "Hồ Khuôn Thần · Du lịch Bắc Ninh", 10),
                        photo(4, "mi-gao.webp", "Phơi phên mì gạo Chũ dưới nắng tại làng nghề Thủ Dương", "Làng nghề mì Chũ Thủ Dương · Báo Bắc Ninh", 20)),
                tour(3, "hanh-trinh-cam-buoi-va-chua-co",
                        new Tour.Content("Hành trình cam bưởi & Chùa cổ Am Vãi",
                                "Khám phá thủ phủ cam bưởi Chỉ dẫn địa lý Nam Dương – Tân Mộc và chiêm bái ngôi cổ tự thời Trần trên đỉnh núi Am Ni. Nhận từ 1 khách ghép đoàn 5–10 người.",
                                "Hành trình 6 giờ kết hợp du lịch sinh thái nông nghiệp và du lịch tâm linh đặc sắc quanh vùng Chũ – Nam Dương. Bạn sẽ được chiêm ngưỡng những đồi cam vàng trĩu quả vào vụ thu hoạch, tận tay nếm múi bưởi ngọt thơm lừng và lên đỉnh Am Ni viếng chùa cổ Am Vãi ngắm toàn cảnh thung lũng sông Lục Nam kỳ vĩ. Nhận đặt từ 1 khách ghép đoàn 5–10 người, hoặc đi riêng với phụ thu +30% cho nhóm dưới 5 người.",
                                360, 1, 10, false, BigDecimal.valueOf(280_000), "người", null),
                        List.of(stop(10, "doi-cam-buoi-tan-moc", "Trải nghiệm đồi cam bưởi Nam Dương – Tân Mộc",
                                        "08:00 – 10:15: Tham quan các nhà vườn cam lòng vàng, bưởi ngọt đạt Chỉ dẫn địa lý CDĐL 00144; tìm hiểu kỹ thuật canh tác hữu cơ, hái quả và thưởng thức cam ngọt mát lành tại vườn."),
                                stop(20, "chua-am-vai", "Chiêm bái cổ tự Chùa Am Vãi trên đỉnh Am Ni",
                                        "10:45 – 12:30: Chinh phục đỉnh núi Am Ni, viếng thăm hai tháp đá cổ thời Trần thế kỷ XIV, giếng Tiên nước ngọt quanh năm và ngắm trọn thung lũng sông Lục Nam uốn lượn hiền hòa."),
                                stop(30, null, "Bữa trưa ẩm thực miệt vườn Lục Ngạn",
                                        "12:30 – 14:00: Thưởng thức bữa trưa thực dưỡng thanh đạm hoặc mâm cỗ miệt vườn đặc sản địa phương dưới bóng râm yên bình của rặng thông cổ tự.")),
                        photo(5, "vuon-cam-tan-moc.webp", "Vườn cam vàng chín rộ trên sườn đồi Lục Ngạn", "Vùng cây có múi Chũ – Nam Dương · Báo Bắc Ninh", 10),
                        photo(6, "chua-am-vai.webp", "Chùa Am Vãi mái đỏ cổ kính trên núi Am Ni", "Chùa Am Vãi · Du lịch Bắc Ninh", 20)),
                tour(4, "kham-pha-bau-tien-ban-bac-hoa",
                        new Tour.Content("Khám phá Sinh thái Bầu Tiên & Bản Bắc Hoa",
                                "Khám phá thung lũng sinh thái Bầu Tiên, hòa mình vào không gian văn hóa chợ phiên Tân Sơn và cụm nhà trình tường Bản Bắc Hoa. Nhận từ 1 khách ghép đoàn 5–10 người.",
                                "Chuyến du ngoạn trọn ngày 9 giờ đưa bạn từ không gian thơ mộng của hồ Bầu Tiên ngược dòng thời gian lên miền sơn cước Tân Sơn. Tìm hiểu nếp sống mộc mạc của đồng bào Nùng, chiêm ngưỡng kiến trúc nhà trình tường đất nện hàng trăm năm tuổi và thưởng thức tinh hoa ẩm thực xôi ngũ sắc vùng cao. Từ 5 người tự động duyệt ngay; nhóm lẻ 1–4 người được tự động ghép đoàn 5–10 người tối ưu chi phí.",
                                540, 1, 10, false, BigDecimal.valueOf(420_000), "người", null),
                        List.of(stop(10, "sinh-thai-bau-tien", "Khám phá Điểm sinh thái Hồ Bầu Tiên",
                                        "08:00 – 10:30: Dạo bước giữa thung lũng bốn mùa hoa trái bên mặt hồ xanh ngọc bích; check-in không gian glamping, cầu gỗ vươn lòng hồ và trải nghiệm chèo thuyền SUP ngắm cảnh."),
                                stop(20, "cho-phien-tan-son", "Giao lưu văn hóa tại không gian chợ phiên Tân Sơn",
                                        "11:00 – 12:30: Hòa mình vào không gian văn hóa rực rỡ của đồng bào Nùng, Tày, Sán Dìu; tìm hiểu trang phục thêu tay truyền thống và thưởng thức điệu hát Sloong hao mộc mạc."),
                                stop(30, null, "Bữa trưa đặc sản vùng cao & xôi ngũ sắc",
                                        "12:30 – 14:00: Dùng cơm trưa với món xôi ngũ sắc nhuộm lá cẩm thiên nhiên thơm dẻo, lợn bản quay lá mác mật giòn bì, măng đắng xào và thưởng thức chút rượu men lá Tân Sơn."),
                                stop(40, "ban-bac-hoa", "Chiêm ngưỡng cụm nhà trình tường cổ Bản Bắc Hoa",
                                        "14:15 – 16:30: Khám phá cụm kiến trúc nhà trình tường đất nện độc đáo hàng trăm năm tuổi với mái ngói âm dương rêu phong, tìm hiểu nếp sinh hoạt truyền thống của người Nùng vùng cao.")),
                        photo(7, "bau-tien-glamping.webp", "Không gian sinh thái và glamping bên hồ Bầu Tiên", "Sinh thái Bầu Tiên · Hồ Bầu Tiên", 10),
                        photo(8, "ban-bac-hoa-tan-son.webp", "Cụm nhà trình tường cổ tại Bản Bắc Hoa xã Tân Sơn", "Bản Bắc Hoa Tân Sơn · Báo Bắc Giang", 20))
        );
    }

    private TourDemo() {}

    private static Tour.Detail tour(int id, String slug, Tour.Content content, List<Tour.StopView> stops,
                                    Tour.Photo... photos) {
        return new Tour.Detail(new Tour(id, slug, content, photos[0], false), stops, List.of(photos));
    }

    private static Tour.StopView stop(int order, String slug, String title, String note) {
        if (slug == null) {
            return new Tour.StopView(new Tour.Stop(1, order, null, title, note), null, null);
        }
        var place = DestinationDemo.PLACES.stream().map(item -> item.place())
                .filter(item -> item.slug().equals(slug)).findFirst().orElseThrow();
        return new Tour.StopView(new Tour.Stop(1, order, place.id(), title, note), place.slug(), place.content().title());
    }

    private static Tour.Photo photo(long id, String file, String alt, String caption, int order) {
        return new Tour.Photo(id, file, false, alt, caption, false, order);
    }
}
