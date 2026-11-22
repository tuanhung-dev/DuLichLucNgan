package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.Destination.Profile;
import vn.edu.lucngan.dto.DestinationCategory;

final class DestinationDemo {
    private static final String LANDSCAPE_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html";
    private static final String ORCHARD_SOURCE =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html";
    private static final String CRAFT_SOURCE =
            "https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html";

    static final List<Destination.Detail> PLACES = List.of(
            place(1, "ho-khuon-than", new Destination.Content(
                            "Hồ Khuôn Thần", DestinationCategory.LANDSCAPE,
                            "Xã Kiên Lao – Lục Ngạn",
                            "Mặt hồ rộng 240 ha với năm đảo thông xanh soi bóng, là điểm dã ngoại và ngắm cảnh yên bình giữa vùng đồi cây ăn quả.",
                            "Hồ Khuôn Thần là một trong những điểm cảnh quan được giới thiệu trong hành trình khám phá Lục Ngạn. Bạn có thể dành thời gian ngắm cảnh ven hồ, đi dạo dưới tán rừng thông và ghé thêm vườn cây trong cùng chuyến đi.",
                            LANDSCAPE_SOURCE, null, 10, true,
                            new Profile(
                                    "Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)",
                                    "06:00 – 09:00 & 15:30 – 17:30",
                                    "Nửa ngày – 1 ngày",
                                    "Cách trung tâm thị trấn Chũ ~11 km về phía Bắc",
                                    "Nằm gọn giữa vùng đồi xã Kiên Lao, hồ Khuôn Thần rộng khoảng 240 ha với năm hòn đảo nhỏ nổi lên giữa làn nước xanh biếc như những đồi thông thu nhỏ. Phía bờ hồ là cánh rừng thông nhựa và keo xanh mướt rì rào quanh năm, tạo nên bầu không khí mát lành giúp điều hòa tiểu khí hậu cho cả vùng vườn vải xung quanh.\n\nVào sáng sớm, làn sương mỏng bảng lảng trên mặt hồ cùng bóng thông nghiêng soi mặt nước tạo nên khung cảnh tĩnh lặng rất hợp cho người muốn rời xa phố thị ồn ào.",
                                    "Đạp vịt hoặc đi thuyền ngắm 5 đảo thông: Thuê thuyền nhỏ dạo quanh các đảo và ngắm rừng thông xanh từ giữa lòng hồ.\nĐi bộ & chụp ảnh rừng thông ven bờ: Dạo dưới tán thông mát rượi, đặc biệt rực rỡ vào nắng sớm hoặc hoàng hôn.\nCắm trại & dã ngoại cuối tuần: Bãi cỏ thoai thoải ven hồ thích hợp cho các nhóm gia đình chuẩn bị đồ ăn nhẹ.\nKết hợp ghé vườn vải lân cận: Chỉ mất vài phút di chuyển sang các sườn đồi Kiên Lao, Hồng Giang.",
                                    "Từ thị trấn Chũ theo đường đi xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy đều di chuyển thuận tiện. Có bãi gửi xe rộng tại khu vực đập hồ.",
                                    "Giữ vệ sinh chung, thu gom toàn bộ rác sau khi dã ngoại hoặc cắm trại. Không tự ý đốt lửa trong khu vực rừng thông và mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ.",
                                    "vai-thieu,mat-ong,cam-luc-ngan",
                                    21.4092, 106.5618
                            )),
                    image(1, "doi-ho.webp", "Mặt hồ và các sườn đồi xanh", "Cảnh quan hồ Khuôn Thần và rừng thông", 10)),
            place(2, "ho-cam-son", new Destination.Content(
                            "Hồ Cấm Sơn", DestinationCategory.LANDSCAPE,
                            "Sơn Hải, Hộ Đáp, Cấm Sơn, Tân Sơn – Lục Ngạn",
                            "Hồ nước ngọt rộng hơn 2.600 ha được ví như Hạ Long trên núi, bao bọc bởi hàng chục hòn đảo và bản làng dân tộc vùng cao.",
                            "Hồ Cấm Sơn là điểm dừng dành cho người muốn khám phá cảnh quan mặt nước hùng vĩ và đời sống bản làng ven hồ. Có thể kết hợp tham quan hồ với tìm hiểu ẩm thực và văn hóa vùng cao.",
                            LANDSCAPE_SOURCE, null, 20, true,
                            new Profile(
                                    "Quanh năm (Rực rỡ nhất tháng 3–5 & 9–11)",
                                    "05:30 – 08:30 & 15:00 – 17:30",
                                    "Nửa ngày – 1 ngày",
                                    "Cách thị trấn Chũ ~30 km về phía Đông Bắc",
                                    "Nằm ở vùng núi phía bắc Lục Ngạn giáp ranh Lạng Sơn, hồ Cấm Sơn có diện tích mặt nước trung bình 2.600 ha (mùa mưa lên tới 3.000 ha), len lỏi giữa dãy núi Kẹm trập trùng. Mặt hồ mênh mông với hàng chục đảo lớn nhỏ tạo nên khung cảnh sơn thủy hữu tình, từng đi vào bài hát nổi tiếng \"Hồ trên núi\".\n\nVen lòng hồ là nơi sinh sống lâu đời của đồng bào Tày, Nùng với những nếp nhà sàn, bến thuyền mộc và nhịp sống chậm rãi gắn liền với nghề chài lưới, trồng rừng.",
                                    "Du thuyền ngắm núi Kẹm và các đảo nổi: Lên thuyền từ bến đập Cấm Sơn khám phá những eo hồ tĩnh lặng.\nĐón bình minh & sương sớm trên mặt hồ: Khoảnh khắc mây sà xuống mặt nước giữa bốn bề núi xanh.\nThưởng thức cá lòng hồ & ẩm thực bản địa: Cá chép, cá lăng lòng hồ cùng xôi ngũ sắc của đồng bào vùng cao.\nGhé thăm bản làng ven hồ: Tìm hiểu đời sống của người Tày, Nùng xã Sơn Hải, Cấm Sơn.",
                                    "Từ ngã ba Kép hoặc thị trấn Chũ đi theo Quốc lộ 279 hoặc tuyến đường Sơn Hải qua vùng đồi cao. Đoạn cuối đường đèo uốn lượn cảnh đẹp nhưng nhiều khúc cua, nên đi tốc độ vừa phải.",
                                    "Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc chiều muộn. Luôn mặc áo phao khi đi thuyền trên hồ rộng và xin phép trước khi chụp ảnh tại các hộ gia đình bản địa.",
                                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh",
                                    21.5198, 106.5264
                            )),
                    image(2, "doi-ho.webp", "Mặt nước rộng giữa các triền đồi", "Cảnh quan vùng hồ Cấm Sơn", 10)),
            place(3, "vuon-vai-luc-ngan", new Destination.Content(
                            "Vườn vải Lục Ngạn", DestinationCategory.ORCHARD,
                            "Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn – Lục Ngạn",
                            "Những triền đồi bát úp phủ kín tán vải xanh mướt, chuyển sang sắc đỏ rực rỡ mỗi độ tháng 5 đến tháng 7.",
                            "Các nhà vườn trong vùng có thể tổ chức trải nghiệm khi có điều kiện đón khách. Hãy xem mục Mùa vải chín và xác nhận với nhà vườn về ngày, lối vào và hoạt động có thể tham gia trước khi đi.",
                            ORCHARD_SOURCE, null, 30, true,
                            new Profile(
                                    "Tháng 5 – Tháng 7 (Đỉnh điểm tháng 6)",
                                    "06:00 – 09:30 & 15:30 – 17:30",
                                    "2 – 4 giờ",
                                    "Cách thị trấn Chũ 3 – 10 km tùy nhà vườn",
                                    "Vùng trồng vải Lục Ngạn trải dài qua các xã Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn, Thanh Hải. Địa hình đồi thoải hình mâm xôi tạo nên cảnh tượng ngoạn mục vào mùa hè khi hàng vạn cây vải đồng loạt sai trĩu quả đỏ au từ chân đồi lên tới đỉnh.\n\nNgoài mùa quả chín, vào tháng 3 âm lịch nơi đây còn có mùa hoa vải nở trắng xóa phủ khắp các triền đồi và tiếng ong đi lấy mật rộn ràng.",
                                    "Ngắm toàn cảnh đồi vải chín đỏ: Từ các điểm cao trên đồi có thể thu trọn khung cảnh thung lũng vải đỏ rực.\nTrải nghiệm tự tay cắt chùm vải: Nghe nhà vườn chia sẻ cách chọn chùm vải chín ngon và cắt cuống đúng kỹ thuật.\nThưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát vừa hái khỏi cành.\nTìm hiểu công việc đóng gói, cân vải: Theo dõi nhịp thu hoạch sôi động buổi sáng tại vườn.",
                                    "Từ Quốc lộ 31 qua thị trấn Chũ rẽ vào đường liên xã Hồng Giang hoặc Quý Sơn. Các tuyến đường vào hợp tác xã và vườn mẫu đã được trải nhựa/bê tông thuận tiện.",
                                    "Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ nón và nước uống. Khi chụp ảnh và hái thử, tuyệt đối không bẻ cành lớn hay giẫm lên rễ cây theo hướng dẫn của chủ vườn.",
                                    "vai-thieu,vai-chin-som,mat-ong",
                                    21.3718, 106.5442
                            )),
                    image(3, "vuon-vai.webp", "Chùm vải chín trên cành", "Vải chín trong vườn", 10),
                    image(4, "thu-hoach-vai.webp", "Người làm vườn thu hoạch vải", "Thu hoạch vải ở nhà vườn", 20)),
            place(4, "lang-nghe-mi-chu", new Destination.Content(
                            "Làng nghề mì Chũ Thủ Dương", DestinationCategory.CRAFT,
                            "Thôn Thủ Dương, xã Nam Dương – Lục Ngạn",
                            "Làng nghề truyền thống hàng trăm năm với hình ảnh hàng nghìn phên mì gạo trắng muốt phơi dọc đường làng trong nắng.",
                            "Làng nghề mì Chũ là một trong các điểm được giới thiệu trong chương trình khảo sát du lịch vùng cây ăn quả. Khách có thể tìm hiểu thêm sản phẩm mì gạo trong mục Đặc sản và hỏi trước cơ sở về khả năng đón khách.",
                            CRAFT_SOURCE, null, 40, false,
                            new Profile(
                                    "Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)",
                                    "07:30 – 10:30 & 13:30 – 16:30",
                                    "1 – 2 giờ",
                                    "Cách thị trấn Chũ ~3 km về phía Nam",
                                    "Nằm ven dòng sông Lục Nam, thôn Thủ Dương (xã Nam Dương) là cái nôi của thương hiệu mì gạo Chũ nổi tiếng. Vào những ngày trời nắng đẹp, khắp sân nhà, dọc con đường làng và những bãi đất rộng đều rực sáng sắc trắng ngà của hàng nghìn phên bánh tráng phơi trên giàn nứa.\n\nGhé thăm làng nghề, du khách dễ dàng cảm nhận mùi thơm dịu của bột gạo Bao Thai Hồng mới tráng hòa quyện cùng không khí lao động cần mẫn của các gia đình giữ nghề qua nhiều thế hệ.",
                                    "Tham quan khu tráng bánh thủ công: Quan sát đôi tay thoăn thoắt tráng từng lá bánh mỏng trên bếp hơi nóng.\nChụp ảnh con đường phên mì phơi nắng: Khung cảnh đặc trưng chỉ có ở làng nghề Thủ Dương những ngày nắng ráo.\nXem công đoạn cắt sợi & bó con: Tìm hiểu cách bó con mì đều tăm tắp không bị vụn gãy.\nMua mì Chũ mới làm tại xưởng: Chọn trực tiếp các loại mì gạo truyền thống hoặc mì rau củ.",
                                    "Từ trung tâm thị trấn Chũ đi qua cầu Chũ rẽ hướng xã Nam Dương chỉ khoảng 3 km. Đường làng rộng, xe máy và ô tô con vào tận đầu xóm nghề.",
                                    "Liên hệ trước cơ sở sản xuất nếu đi theo đoàn. Giữ khoảng cách an toàn quanh khu vực nồi hơi, bếp tráng nóng và không chạm tay vào các phên bánh đang phơi.",
                                    "mi-chu",
                                    21.3516, 106.5655
                            )),
                    image(5, "mi-gao.webp", "Những bó mì gạo khô trên mẹt tre", "Mì gạo Chũ", 10)),
            place(5, "sinh-thai-bau-tien", new Destination.Content(
                            "Điểm sinh thái Bầu Tiên", DestinationCategory.ORCHARD,
                            "Thôn Đồng Giao, xã Quý Sơn – Lục Ngạn",
                            "Không gian hồ nước sinh thái kết hợp vườn vải, cam, bưởi xanh mát, thường được chọn tổ chức các hoạt động quảng bá du lịch cộng đồng.",
                            "Điểm sinh thái Bầu Tiên kết hợp hài hòa giữa mặt hồ yên ả và những triền đồi cây ăn quả đặc sản. Du khách có thể dạo vườn cây theo mùa, nghỉ ngơi bên hồ và tìm hiểu mô hình du lịch nông nghiệp của địa phương.",
                            ORCHARD_SOURCE, null, 50, false,
                            new Profile(
                                    "Tháng 5 – Tháng 7 (Mùa vải) & Tháng 10 – 12 (Mùa cam, bưởi)",
                                    "07:00 – 11:00 & 14:30 – 17:30",
                                    "Nửa ngày",
                                    "Cách thị trấn Chũ ~6 km theo hướng xã Quý Sơn",
                                    "Ẩn mình giữa thung lũng cây ăn quả xã Quý Sơn, Bầu Tiên sở hữu không gian xanh mát quanh năm với hồ nước trong lành nằm lọt giữa các đồi vải thiều, cam lòng vàng và bưởi ngọt. Đây cũng là địa điểm từng đăng cai các hội nghị xúc tiến du lịch mùa vải của tỉnh và địa phương.\n\nNhờ kết hợp nhiều loại cây ăn quả theo mùa, Bầu Tiên đón khách gần như quanh năm với mỗi thời điểm mang một sắc màu quả chín khác nhau.",
                                    "Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ mùa hạ tới đồi cam bưởi trĩu quả mùa đông.\nNghỉ ngơi & chụp ảnh bên hồ Bầu Tiên: Không gian thoáng đãng, có chòi nghỉ và lối đi dạo quanh bờ hồ.\nThưởng thức ẩm thực địa phương: Kết hợp bữa trưa nhẹ với gà đồi, mì Chũ và trái cây tươi tại vườn.",
                                    "Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về xã Quý Sơn khoảng 6 km, đường vào khu Đồng Giao rộng rãi và có biển chỉ dẫn.",
                                    "Hỏi trước lịch mở cửa đón khách trong ngày đối với các đoàn lớn hoặc nếu muốn đặt trước bữa ăn đặc sản tại điểm sinh thái.",
                                    "vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan",
                                    21.3845, 106.5122
                            )),
                    image(6, "gioi-thieu-luc-ngan.webp", "Thung lũng vườn cây xanh giữa triền đồi", "Không gian sinh thái vùng Quý Sơn", 10)),
            place(6, "doi-cam-buoi-tan-moc", new Destination.Content(
                            "Thung lũng cam bưởi Tân Mộc – Quý Sơn", DestinationCategory.ORCHARD,
                            "Tân Mộc, Quý Sơn, Trù Hựu – Lục Ngạn",
                            "Mỗi độ thu đông, những triền đồi cam lòng vàng, cam ngọt và bưởi da xanh tại đây lại khoác lên sắc vàng rực rỡ dưới nắng hanh.",
                            "Nếu mùa hè Lục Ngạn nổi tiếng với sắc đỏ của vải thiều thì từ tháng 10 đến giáp Tết Nguyên đán, vùng Tân Mộc – Quý Sơn lại trở thành điểm hẹn của những vườn cam, vườn bưởi sai trĩu quả.",
                            ORCHARD_SOURCE, null, 60, false,
                            new Profile(
                                    "Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)",
                                    "07:30 – 10:30 & 14:00 – 16:30",
                                    "2 – 3 giờ",
                                    "Cách thị trấn Chũ 5 – 12 km",
                                    "Khi mùa vải khép lại, vùng đồi Tân Mộc, Quý Sơn và Trù Hựu lại bước vào vụ thu hoạch cây ăn quả có múi rực rỡ nhất trong năm. Những hàng cam lòng vàng, cam đường Canh và bưởi ngọt xếp tầng theo sườn đồi tạo nên bức tranh sắc vàng óng ánh dưới nắng thu đông.\n\nTiết trời hanh khô, mát mẻ cuối năm cực kỳ dễ chịu cho các chuyến dạo vườn cuối tuần và chọn trái cây tươi làm quà biếu.",
                                    "Tham quan & chụp ảnh vườn cam chín vàng: Những hàng cây trĩu quả sà xuống tận lối đi giữa sườn đồi.\nThưởng thức vị cam bưởi ngọt thanh tại gốc: Tìm hiểu sự khác biệt giữa cam lòng vàng, cam ngọt và bưởi Lục Ngạn.\nChọn mua quà Tết trực tiếp tại nhà vườn: Cắt tại cây với cuống lá xanh tươi.",
                                    "Đi từ Quốc lộ 31 rẽ vào trục đường đi Quý Sơn hoặc hướng xã Tân Mộc. Có thể di chuyển bằng xe máy hoặc ô tô gia đình.",
                                    "Xin phép chủ vườn trước khi vào hàng cây chụp ảnh và không chạm mạnh làm rụng quả chín trên cành.",
                                    "cam-luc-ngan,buoi-ngot-luc-ngan",
                                    21.3965, 106.4868
                            )),
                    image(7, "cam.webp", "Những trái cam chín vàng trong giỏ", "Mùa cam chín tại Lục Ngạn", 10)),
            place(7, "den-ha-hong-giang", new Destination.Content(
                            "Đền Hả (Di tích lịch sử Quốc gia)", DestinationCategory.HERITAGE,
                            "Thôn Kép 1, xã Hồng Giang – Lục Ngạn",
                            "Ngôi đền cổ linh thiêng thờ danh tướng Vũ Thành thời Lý, lưu giữ dấu ấn lịch sử chống giặc Tống và lễ hội truyền thống mùng 8 tháng Giêng.",
                            "Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia tiêu biểu của Lục Ngạn, nằm giữa vùng vườn cây xanh mát xã Hồng Giang. Du khách tới đây vừa chiêm bái cảnh quan cổ kính vừa tìm hiểu truyền thống yêu nước của vùng đất.",
                            LANDSCAPE_SOURCE, null, 70, false,
                            new Profile(
                                    "Tháng Giêng (Lễ hội mùng 8/1 âm lịch) & Quanh năm",
                                    "07:30 – 11:00 & 14:00 – 16:30",
                                    "1 – 2 giờ",
                                    "Cách trung tâm thị trấn Chũ ~5 km về phía Tây",
                                    "Tọa lạc trên gò đất cao rợp bóng cổ thụ tại xã Hồng Giang, Đền Hả thờ Thân Cảnh Phúc và danh tướng Vũ Thành – những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt.\n\nNgôi đền vẫn lưu giữ nhiều hiện vật cổ quý giá cùng không gian trầm mặc bên sông Lục Nam. Hàng năm vào mùng 8 tháng Giêng, lễ hội Đền Hả thu hút đông đảo người dân và du khách thập phương về dâng hương, xem rước kiệu và các trò chơi dân gian.",
                                    "Chiêm bái kiến trúc đền cổ & cổ thụ trăm năm: Không gian thanh tịnh tách biệt khỏi nhịp sống ồn ào.\nTìm hiểu lịch sử phòng tuyến chống Tống thế kỷ XI: Câu chuyện về tướng quân Vũ Thành vùng đất Lục Ngạn.\nTrải nghiệm lễ hội Đền Hả đầu xuân: Nghi lễ rước kiệu truyền thống và sinh hoạt văn hóa cộng đồng.\nKết hợp ghé vườn vải Hồng Giang ngay lân cận: Đền nằm ngay trung tâm vùng vải thiều nổi tiếng.",
                                    "Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về TP. Bắc Giang khoảng 4 km rồi rẽ vào xã Hồng Giang hơn 1 km. Đường lớn, xe du lịch vào tận cổng đền.",
                                    "Ăn mặc trang nghiêm, lịch sự khi vào khu vực thờ tự; giữ gìn trật tự và không xả rác trong khuôn viên di tích.",
                                    "vai-thieu,mi-chu",
                                    21.3764, 106.5338
                            )),
                    image(8, "gioi-thieu-luc-ngan.webp", "Cảnh quan vùng đồi cây xanh xã Hồng Giang", "Vùng di tích và đồi vườn Hồng Giang", 10)),
            place(8, "chua-am-vai", new Destination.Content(
                            "Chùa Am Vãi (Núi Am Vãi)", DestinationCategory.HERITAGE,
                            "Đỉnh núi Am Vãi, xã Nam Dương – Lục Ngạn",
                            "Ngôi chùa cổ ẩn mình trên đỉnh núi Am Vãi gắn với truyền thuyết bàn cờ Tiên, dấu chân Phật và phiên chợ Âm Dương độc đáo đêm mùng 1 tháng 3 âm lịch.",
                            "Chùa Am Vãi là điểm đến tâm linh và trekking nhẹ hấp dẫn của Lục Ngạn, nổi bật với cảnh mây núi bao la nhìn xuống thung lũng sông Lục Nam và những nét sinh hoạt văn hóa cổ truyền.",
                            LANDSCAPE_SOURCE, null, 80, false,
                            new Profile(
                                    "Tháng 1 – Tháng 3 âm lịch (Đặc biệt đêm mùng 1/3 âm lịch)",
                                    "06:30 – 10:30 & 14:30 – 17:00",
                                    "Nửa ngày",
                                    "Cách thị trấn Chũ ~10 km về phía Nam",
                                    "Nằm trên đỉnh núi Am Vãi thuộc dãy Huyền Đinh (xã Nam Dương), chùa Am Vãi được xây dựng từ thời Lý – Trần và gắn với nhiều truyền thuyết dân gian như dấu chân Phật in trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên.\n\nTừ sân chùa nhìn xuống là thung lũng Chũ xanh thẳm với dòng sông Lục Nam uốn lượn. Đặc biệt, vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch hàng năm, nơi đây diễn ra phiên chợ Âm Dương mang đậm màu sắc tín ngưỡng cầu may và giao lưu văn hóa bản địa.",
                                    "Leo núi & săn mây buổi sớm trên đỉnh Am Vãi: Ngắm toàn cảnh vùng đồi Lục Ngạn từ trên cao.\nKhám phá các điểm tích cổ trên núi: Giếng Tiên, bàn cờ Tiên và phiến đá in dấu chân.\nTìm hiểu phiên chợ Âm Dương truyền thống: Nét văn hóa tâm linh đặc sắc vào tháng 3 âm lịch hàng năm.\nKết hợp ghé làng nghề mì Chũ Thủ Dương: Cùng nằm trên trục xã Nam Dương.",
                                    "Từ thị trấn Chũ đi qua cầu Chũ hướng xã Nam Dương, đi qua thôn Thủ Dương để lên chân núi Am Vãi. Du khách gửi xe dưới chân núi và đi bộ theo đường bậc lên chùa.",
                                    "Đi giày thể thao bám tốt và mang đủ nước uống khi leo bậc đá. Nếu đi vào dịp hội đêm tháng 3 âm lịch, mang theo đèn pin nhỏ và áo ấm mỏng.",
                                    "mi-chu,vai-thieu-say-kho",
                                    21.3268, 106.5685
                            )),
                    image(9, "doi-ho.webp", "Khung cảnh núi đồi và mây trời Lục Ngạn", "Vùng núi đồi phía Nam Lục Ngạn", 10)),
            place(9, "cho-phien-tan-son", new Destination.Content(
                            "Chợ phiên & Không gian văn hóa Tân Sơn", DestinationCategory.CULTURE,
                            "Xã Tân Sơn – vùng cao Lục Ngạn",
                            "Điểm hẹn giao thương nông sản rừng và lưu giữ làn điệu dân ca hát Sli, hát Sloong hao truyền thống của đồng bào vùng cao Lục Ngạn.",
                            "Ghé thăm xã vùng cao Tân Sơn để cảm nhận nhịp sống mộc mạc của đồng bào Tày, Nùng, thưởng thức ẩm thực chợ phiên và lắng nghe những làn điệu dân ca vang vọng qua các sườn đồi.",
                            LANDSCAPE_SOURCE, null, 90, false,
                            new Profile(
                                    "Các ngày phiên chợ & Tháng Giêng – Tháng 3 (Mùa hội hát Sloong hao)",
                                    "06:00 – 10:30 sáng",
                                    "2 – 3 giờ",
                                    "Cách thị trấn Chũ ~35 km về phía Bắc",
                                    "Tân Sơn là xã vùng cao giàu bản sắc văn hóa dân tộc nhất của Lục Ngạn, nổi tiếng với Hội hát Sloong hao (hát Sli) mùa xuân của đồng bào Nùng, Tày thu hút hàng nghìn người từ khắp vùng Đông Bắc về giao duyên, kết bạn.\n\nVào mỗi buổi chợ phiên sáng sớm, người dân các bản mang xuống chợ đủ loại sản vật núi rừng như măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông sản địa phương, tạo nên bức tranh sinh hoạt vùng cao đầy sức sống.",
                                    "Hòa mình vào phiên chợ vùng cao sáng sớm: Khám phá sản vật địa phương, nông cụ và trang phục truyền thống.\nNghe làn điệu hát Sli, Sloong hao & Soọng Cô: Trải nghiệm di sản văn hóa phi vật thể độc đáo vào dịp lễ hội xuân.\nThưởng thức ẩm thực chợ phiên: Xôi ngũ sắc, bánh dày, phở chua và rượu men lá vùng cao.",
                                    "Từ thị trấn Chũ theo đường đi Sơn Hải – Tân Sơn hoặc từ Quốc lộ 279 hướng Lạng Sơn rẽ vào. Đường đồi núi uốn lượn, nên đi vào buổi sáng sớm khi chợ đông vui nhất.",
                                    "Chợ phiên vùng cao họp rất sớm và tan nhanh từ khoảng 10h30 trưa. Tôn trọng phong tục tập quán địa phương và hỏi ý kiến trước khi chụp ảnh chân dung người dân.",
                                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh",
                                    21.5462, 106.6085
                            )),
                    image(10, "gioi-thieu-luc-ngan.webp", "Triền đồi xanh vùng cao Lục Ngạn", "Không gian vùng cao Tân Sơn", 10))
    );

    private DestinationDemo() {}

    private static Destination.Detail place(int id, String slug, Destination.Content content, Destination.Photo... images) {
        return new Destination.Detail(new Destination(id, slug, content, images[0]), List.of(images));
    }

    private static Destination.Photo image(long id, String asset, String alt, String caption, int sortOrder) {
        return new Destination.Photo(id, asset, false, alt, caption, true, sortOrder);
    }
}
