package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;

final class SpecialtyTopicDemo {
    static final List<SpecialtyTopicPage> PAGES = List.of(
            new SpecialtyTopicPage(
                    "SEASONAL_MAP",
                    "lich-dac-san-bon-mua",
                    "Chuyên đề 01 · Nhịp mùa sản vật",
                    "Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn",
                    "Một vòng qua mùa hoa, mùa vải tươi và vụ cây có múi. Mỗi chặng bắt đầu bằng một dấu hiệu có thể hỏi người trồng ngay tại vườn.",
                    "gioi-thieu-luc-ngan.webp",
                    "Thung lũng vườn cây ăn quả xanh tươi giữa các triền đồi Lục Ngạn",
                    "Mùa hoa: Tìm hiểu nghề nuôi ong trước khi vải kết quả.\n"
                            + "Vụ vải: Tài liệu chỉ dẫn địa lý ghi khoảng tháng 5 đến tháng 7 dương lịch.\n"
                            + "Cuối năm: Hỏi từng vườn cam, bưởi về giống đang đến độ hái.\n"
                            + "Sau vụ tươi: Theo quả vải vào lò sấy hoặc ghé làng làm mì.",
                    "Theo lịch của cây, của người nuôi ong và người làm nghề",
                    "Một vườn vải có hai câu chuyện nối nhau. Ở Tân Sơn, người nuôi ong đã thu mật khi nhà vườn còn chờ lứa quả. Sang đầu vụ hái, tư liệu tháng 5 năm 2023 tại Tân Lập ghi nhận gia đình ở thôn Trại Thập đang thu hoạch giống U Hồng.\n"
                            + "\n"
                            + "Khi vải tươi qua vụ, có thể tìm hiểu nghề sấy ở vùng Chũ. Cuối năm, những tên giống như cam lòng vàng, bưởi ngọt hay bưởi da xanh mở ra một chuyến đi khác. Hãy chọn thứ mình muốn xem rồi liên hệ đúng vườn.",
                    "5 gợi ý lên lịch thưởng thức đặc sản đúng mùa",
                    "Xem hoa: Hỏi trước vườn còn hoa và có cho khách quan sát không.\n"
                            + "Đi đầu vụ: Hỏi tên giống vừa chín.\n"
                            + "Đi chính vụ: Xem lịch mùa vải đã công bố.\n"
                            + "Đổi sang cây có múi: Chọn vườn theo giống cam hoặc bưởi.\n"
                            + "Chọn quà sau vụ: Đọc tên cơ sở và dạng sản phẩm trên bao bì.",
                    "vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,ho-cam-son",
                    "mat-ong,vai-chin-som,vai-thieu,mi-chu,buoi-ngot-luc-ngan,cam-luc-ngan",
                    "chon-dac-san-lam-qua,doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than",
                    10,
                    PublicationStatus.PUBLISHED
            ),
            new SpecialtyTopicPage(
                    "CITRUS_ORCHARDS",
                    "cam-buoi-va-trai-cay-co-mui",
                    "Chuyên đề 02 · Mùa quả ngọt Thu – Đông",
                    "Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn",
                    "Hai ghi chép từ Tân Trường và Xẻ Cũ giúp nhận ra các giống cây có múi trong vườn Lục Ngạn.",
                    "cam.webp",
                    "Những trái cam chín vàng rực trong giỏ mây Lục Ngạn",
                    "Xẻ Cũ: Có tư liệu về cam lòng vàng, cam ngọt và bưởi.\n"
                            + "Tân Trường: Một nhà vườn được ghi nhận trồng cả bưởi ngọt và bưởi da xanh.",
                    "Bắt đầu từ tên giống trên từng rổ quả",
                    "Trong một vườn ở Xẻ Cũ, Báo Bắc Giang ghi nhận ông Nguyễn Văn Hữu trồng cả cam và bưởi. Người ghé vườn có thể dành thời gian nhìn từng cây rồi hỏi quả vừa nếm đến từ cây nào.\n"
                            + "\n"
                            + "Một ghi chép năm 2022 ở Tân Trường nhắc tới vườn bưởi của bà Vũ Thị Phượng. Gần đây hơn, bài của Trung tâm Khuyến nông Quốc gia nói riêng về nghề trồng bưởi da xanh ở Xẻ Cũ. Hai tư liệu là những lát cắt có địa điểm cụ thể của vùng cây có múi.",
                    "4 kinh nghiệm chọn cam, bưởi ngon tại vườn đồi",
                    "Hỏi tên giống: Ghi riêng cam và bưởi trong mỗi giỏ.\n"
                            + "Xin nếm: Hỏi chủ vườn trước khi hái hoặc bổ quả.\n"
                            + "Chọn theo chuyến đi: Báo quãng đường để được tư vấn đóng gói.\n"
                            + "Lưu địa chỉ: Giữ tên vườn nếu muốn mua lại đúng giống.",
                    "doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than",
                    "cam-luc-ngan,buoi-ngot-luc-ngan",
                    "chon-dac-san-lam-qua,chuan-bi-cho-chuyen-di-trong-ngay",
                    20,
                    PublicationStatus.PUBLISHED
            ),
            new SpecialtyTopicPage(
                    "MI_CHU_CRAFT",
                    "nghe-lam-mi-gao-chu",
                    "Chuyên đề 03 · Làng nghề truyền thống",
                    "Mì Chũ Thủ Dương: Từ hạt gạo Bao Thai Hồng đến sợi mì dai",
                    "Từ gạo Bao Thai Hồng đến phên phơi, câu chuyện của Thủ Dương có thể đọc bằng chữ và nhìn qua phóng sự ảnh về người thợ ở Nam Dương.",
                    "mi-gao.webp",
                    "Những bó mì gạo Chũ khô xếp gọn trên mẹt tre",
                    "Nguyên liệu: Gạo Bao Thai Hồng trong ghi chép về nghề ở Thủ Dương.\n"
                            + "Công đoạn: Ngâm, xay, tráng bánh, phơi và thái sợi.\n"
                            + "Tư liệu ảnh: Phóng sự chụp tại Hợp tác xã Trại Lâm, Nam Dương.",
                    "Lúc nào tấm bánh trở thành sợi mì?",
                    "Từ gạo đã ngâm, người thợ xay bột để tráng thành tấm bánh. Nhìn một tấm vừa tráng rồi nhìn một phên mì đã thái, người xem có thể lần ngược từ bát mì tới nghề làm bánh gạo ở Thủ Dương.\n"
                            + "\n"
                            + "Ở Trại Lâm, phóng sự của Báo Nhân Dân ghi lại cả máy thái bánh lẫn cảnh phơi trong nhà màng. Trước một chuyến thăm, những hình ảnh đó giúp dễ hình dung mình muốn xem lúc tráng, lúc thái hay lúc đem mì ra phơi.",
                    "5 bước chọn mua và nấu mì Chũ chuẩn sợi dai",
                    "Đọc tên: Xem cơ sở làm mì trên nhãn.\n"
                            + "Xem thành phần: Đối chiếu loại gạo và nguyên liệu nếu có.\n"
                            + "Chọn món: Hỏi cách nấu mì nước hoặc làm mì xào.\n"
                            + "Thử một phần: Điều chỉnh độ mềm theo gợi ý trên chính bao bì.\n"
                            + "Giữ nhãn: Lưu cách bảo quản sau khi mở gói.",
                    "lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang",
                    "mi-chu",
                    "ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua",
                    30,
                    PublicationStatus.PUBLISHED
            ),
            new SpecialtyTopicPage(
                    "HONEY_AND_PROCESSED",
                    "mat-ong-va-san-vat-che-bien",
                    "Chuyên đề 04 · Quà bền vững quanh năm",
                    "Mật ong hoa vải, vải sấy khô và rượu men lá Kiên Thành",
                    "Một chai mật, một gói vải sấy và một chai rượu men lá kể chuyện của ba người làm nghề khác nhau.",
                    "mat-ong.webp",
                    "Hũ mật ong hoa vải vàng hổ phách bên hoa thơm",
                    "Mật hoa vải: Theo nghề nuôi ong ở Tân Sơn.\n"
                            + "Vải sấy: Tìm hiểu một mẻ vải sấy điện của Hợp tác xã Hằng Hiếu.\n"
                            + "Men lá: Tìm hiểu người Nùng làm men ở vùng Kiên Thành.",
                    "Từ khu vườn, lò sấy và người giữ men",
                    "Mật đã được thu khi cây còn hoa. Vải đưa vào lò lại là quả của vụ hái sau đó. Đặt hai món quà cạnh nhau giúp người nhận hình dung hai thời điểm của cùng một vườn cây.\n"
                            + "\n"
                            + "Ở vùng Kiên Thành, phần đáng tìm hiểu trước tiên là men. Tư liệu về nghề của người Nùng giải thích vai trò của cây lá trong việc làm men dùng với gạo. Tên cơ sở trên chai giúp câu chuyện đó gắn với một người làm cụ thể.",
                    "5 lưu ý chọn và bảo quản bộ quà quanh năm",
                    "Đọc nơi sản xuất: Ghi tên cơ sở để có thể tìm lại.\n"
                            + "Hỏi nguồn hoa: Hỏi địa điểm và đợt lấy mật.\n"
                            + "Xem quy cách vải: Chọn quả nguyên hay phần cùi theo mục đích dùng.\n"
                            + "Xem nhãn chai: Kiểm tra nắp và thông tin đơn vị đóng chai.\n"
                            + "Đọc hạn dùng: Theo hướng dẫn của từng sản phẩm sau khi mở.",
                    "vuon-vai-luc-ngan,cho-phien-tan-son,ho-cam-son",
                    "mat-ong,vai-thieu-say-kho,ruou-men-la-kien-thanh",
                    "bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,nhin-lai-quang-ba-mua-vai-2026",
                    40,
                    PublicationStatus.PUBLISHED
            ),
            new SpecialtyTopicPage(
                    "HIGHLAND_CUISINE",
                    "am-thuc-vung-cao-va-cho-phien",
                    "Chuyên đề 05 · Văn hóa ẩm thực bản địa",
                    "Ẩm thực dân tộc vùng cao: Xôi ngũ sắc, bánh trứng kiến & chợ phiên",
                    "Bắt đầu từ hai món trong tư liệu vùng Lục Ngạn, rồi tìm hiểu ai nấu chúng, cho dịp gì và dọn lên mâm như thế nào.",
                    "doi-ho.webp",
                    "Mặt hồ Cấm Sơn và vùng núi cao nơi lưu giữ ẩm thực bản địa Lục Ngạn",
                    "Xôi ngũ sắc: Món nếp trên mâm lễ của người Nùng ở Lục Ngạn.\n"
                            + "Bánh trứng kiến: Tư liệu vùng Tây Yên Tử mô tả cách trộn bột gạo với trứng kiến rồi hấp.\n"
                            + "Đi hội: Hỏi trước món nào thực sự có trong dịp mình đến.",
                    "Từ mâm xôi ngày lễ đến miếng bánh cuối xuân",
                    "Với xôi ngũ sắc, từng phần gạo mang một màu rồi được xếp trên mâm. Bài viết của Báo Bắc Giang đặt món xôi trong những dịp gia đình tụ họp như cúng giỗ hoặc cưới hỏi. Biết hoàn cảnh dọn món giúp người xem hiểu vì sao cách bày cũng được chăm chút.\n"
                            + "\n"
                            + "Tư liệu về trứng kiến ở miền Tây Yên Tử kể riêng một cách làm bánh hấp và cắt thành miếng nhỏ. Tác giả ghi nhận sự hiện diện của món ăn từ trứng kiến ở hội cuối xuân. Khi ghé chợ, hỏi người nấu về cách làm ở nhà họ là cách để thấy những khác biệt giữa từng mâm.",
                    "4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn",
                    "Chọn dịp: Hỏi nơi tổ chức về những món có trong ngày.\n"
                            + "Hỏi người nấu: Tìm hiểu nguyên liệu tạo màu cho xôi.\n"
                            + "Xem thành phần: Hỏi món bánh dùng những nguyên liệu nào.\n"
                            + "Xin phép: Hỏi trước khi chụp ảnh mâm lễ hoặc người làm món.",
                    "cho-phien-tan-son,ho-cam-son,ho-khuon-than",
                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mi-chu",
                    "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay",
                    50,
                    PublicationStatus.PUBLISHED
            ),
            new SpecialtyTopicPage(
                    "GIFT_AND_QUALITY_GUIDE",
                    "cam-nang-chon-qua-va-truy-xuat",
                    "Chuyên đề 06 · Chọn mua & Bảo quản",
                    "Bí quyết đọc nhãn, chọn đặc sản làm quà và bảo quản đi xa",
                    "Đọc nhãn qua hai ví dụ cụ thể là tên vùng trồng trên quả vải và tên hợp tác xã trên một gói vải sấy.",
                    "ro-vai.webp",
                    "Rổ vải thiều chín đỏ và các sản vật Lục Ngạn sẵn sàng mang làm quà",
                    "Nguồn gốc vùng: Hồ sơ chỉ dẫn địa lý nêu tên sản phẩm và khu vực sản xuất.\n"
                            + "Sản phẩm đóng gói: Tìm tên cơ sở và quy cách của chính gói hàng.\n"
                            + "Thông tin để giữ lại: Mã lô, ngày đóng gói, hướng dẫn dùng và bảo quản nếu có.",
                    "Từ tên vùng trồng đến tên của một sản phẩm",
                    "Hồ sơ số 107 của Nhật Bản là tư liệu về tên vải thiều Lục Ngạn. Còn trong chuyên trang OCOP của Báo Nhân Dân, trang vải thiều sấy khô Hằng Hiếu nói về sản phẩm của một hợp tác xã cụ thể. Hai loại tài liệu trả lời hai câu hỏi khác nhau khi chọn quà.\n"
                            + "\n"
                            + "Nếu được người bán giới thiệu một chứng nhận, hãy đối chiếu tên sản phẩm và cơ sở ghi trên nhãn với thông tin của chứng nhận. Giữ nhãn cùng món quà để người nhận có thể đọc lại cách dùng và hạn sử dụng.",
                    "6 bước kiểm tra trước khi thanh toán và đóng thùng mang về",
                    "Xem tên sản phẩm: Đọc cả tên cơ sở được ghi.\n"
                            + "Xác định loại: Phân biệt quả tươi, nguyên quả sấy và phần cùi.\n"
                            + "Đối chiếu chứng nhận: Tìm đúng tên và đơn vị khi có thông tin này.\n"
                            + "Đọc nhãn: Xem quy cách và ngày sử dụng.\n"
                            + "Đóng gói: Cho biết quãng đường để chọn hộp phù hợp.\n"
                            + "Giữ thông tin: Gửi kèm hướng dẫn cho người nhận.",
                    "lang-nghe-mi-chu,vuon-vai-luc-ngan,doi-cam-buoi-tan-moc",
                    "vai-thieu,mi-chu,mat-ong,cam-luc-ngan,vai-thieu-say-kho",
                    "chon-dac-san-lam-qua,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon",
                    60,
                    PublicationStatus.PUBLISHED
            )
    );

    private SpecialtyTopicDemo() {}
}
