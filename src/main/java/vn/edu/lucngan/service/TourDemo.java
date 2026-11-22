package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.Tour;

final class TourDemo {
    static final List<Tour.Detail> TOURS = List.of(
            tour(1, "mot-buoi-ghe-vuon-vai",
                    new Tour.Content("Một buổi ghé vườn vải",
                            "Dành một buổi để tìm hiểu nhịp làm việc ở vườn khi đến mùa vải.",
                            "Lịch trình tham khảo cho nhóm nhỏ. Hãy xác nhận với nhà vườn về giờ đón khách và hoạt động có thể tham gia trong ngày.",
                            240, 2, 10, true, null, null, null),
                    List.of(stop(10, "vuon-vai-luc-ngan", "Ghé vườn vải",
                                    "Tìm hiểu cách chăm cây và khu vực tham quan theo hướng dẫn của nhà vườn."),
                            stop(20, null, "Tìm hiểu cách thu hoạch",
                                    "Hỏi trước hoạt động có mở trong ngày và cách chọn quả khi mua mang về.")),
                    photo(1, "vuon-vai.webp", "Vải chín trên cành", "Vườn vải", 10),
                    photo(2, "thu-hoach-vai.webp", "Người làm vườn thu hoạch vải", "Thu hoạch tại vườn", 20)),
            tour(2, "mot-ngay-qua-ho-va-lang-nghe",
                    new Tour.Content("Một ngày qua hồ và làng nghề",
                            "Kết hợp ngắm cảnh hồ với tìm hiểu một sản vật địa phương.",
                            "Lịch trình tham khảo cho một ngày ở Lục Ngạn. Điều chỉnh thời gian giữa các điểm theo điều kiện di chuyển và giờ đón khách đã xác nhận.",
                            480, 2, 16, false, null, null, null),
                    List.of(stop(10, "ho-khuon-than", "Ngắm cảnh ven hồ", "Dành buổi sáng cho cảnh quan hồ và các sườn đồi."),
                            stop(20, null, "Nghỉ giữa chặng", "Dùng bữa trưa trước khi ghé làng nghề."),
                            stop(30, "lang-nghe-mi-chu", "Tìm hiểu nghề làm mì",
                                    "Hỏi cơ sở về thời gian có thể ghé và xem sản phẩm mì gạo.")),
                    photo(3, "doi-ho.webp", "Mặt hồ bên đồi xanh", "Cảnh quan vùng hồ", 10),
                    photo(4, "mi-gao.webp", "Những bó mì gạo", "Mì gạo Chũ", 20))
    );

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
        return new Tour.Photo(id, file, false, alt, caption, true, order);
    }
}
