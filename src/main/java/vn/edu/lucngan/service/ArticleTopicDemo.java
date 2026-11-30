package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;

final class ArticleTopicDemo {
    static final List<ArticleTopicPage> PAGES = List.of(
            new ArticleTopicPage(
                    "HALF_DAY_AND_ONE_DAY",
                    "lich-trinh-tu-di-mot-ngay",
                    "Chuyên đề 01 · Lịch trình mẫu tự túc",
                    "Thiết kế chuyến đi Lục Ngạn nửa ngày và 1 ngày trọn vẹn",
                    "Cách ghép khung giờ sáng – trưa – chiều hợp lý theo từng mùa: từ hái vải bình minh, thăm làng nghề mì Chũ đến nghỉ mát bên hồ Khuôn Thần.",
                    "thu-hoach-vai.webp",
                    "Người hái vải mang giỏ tre giữa vườn cây buổi sáng tại Lục Ngạn",
                    "Nhịp buổi sáng (06:00 – 10:30): Vườn cây ăn quả, làng nghề mì Chũ hoặc chợ phiên\n"
                            + "Nhịp buổi trưa (11:00 – 13:30): Thưởng thức gà đồi, mì Chũ & nghỉ mát tránh nắng\n"
                            + "Nhịp buổi chiều (14:00 – 17:00): Rừng thông hồ Khuôn Thần, Đền Hả hoặc Chùa Am Vãi\n"
                            + "Quỹ thời gian khuyên dùng: Nửa ngày (4–5 giờ) hoặc trọn 1 ngày (06:30 – 17:00)",
                    "Chia nhịp sáng – trưa – chiều để chuyến đi nhẹ nhàng, không chạy ngược đường",
                    "Điểm hấp dẫn của Lục Ngạn là các vườn cây ăn quả, làng nghề truyền thống, di tích và hồ nước nằm đan xen chỉ cách trung tâm Chũ 3–12 km. Vì vậy, bạn không cần chạy xe quá nhiều giờ mà vẫn có một chuyến đi 1 ngày rất cân bằng nếu sắp xếp đúng khung giờ nắng mát.\n\n"
                            + "Khoảng thời gian vàng của buổi sáng từ 06:00 đến 09:30 nên dành trọn cho các hoạt động ngoài trời hoặc nhịp lao động bản địa: vào vườn vải Hồng Giang – Quý Sơn cắt chùm buổi sớm, dạo đồi cam bưởi Tân Mộc mùa thu đông hoặc xem bà con Thủ Dương tráng bánh, phơi phên mì Chũ.\n\n"
                            + "Từ 11:00 đến 13:30 là lúc nắng lên cao, rất hợp rẽ về nghỉ ngơi tại điểm sinh thái Bầu Tiên hoặc khu vực trung tâm Chũ để dùng bữa trưa với gà đồi, mì gạo Chũ và kiểm tra lại đóng gói quà tươi.\n\n"
                            + "Buổi chiều mát từ 14:00 trở đi, hãy di chuyển sang khu vực có bóng mát tự nhiên như tán rừng thông ven hồ Khuôn Thần, không gian cổ thụ Đền Hả hoặc leo bậc đá ngắm hoàng hôn trên núi Chùa Am Vãi trước khi quay về.",
                    "5 bước lập lịch trình tự đi 1 ngày không bị cập rập",
                    "Chọn 1 điểm trọng tâm buổi sáng: Vườn vải (mùa hạ), đồi cam bưởi (thu đông) hoặc làng nghề mì Chũ (quanh năm).\n"
                            + "Ghép thêm 1 điểm phụ cùng hướng: Hồng Giang đi kèm Đền Hả – Khuôn Thần; Thủ Dương đi kèm Chùa Am Vãi.\n"
                            + "Liên hệ trước 1–2 ngày với điểm đến: Xác nhận giờ mở cổng, tình trạng quả chín hoặc lịch tráng mì trong ngày.\n"
                            + "Chừa khoảng nghỉ trưa 1,5 – 2 tiếng: Giúp trẻ nhỏ và người cao tuổi giữ sức cho chặng chiều.\n"
                            + "Hẹn giờ lấy quà tươi trước khi rời vùng: Nếu mua trái cây mang về, dặn nhà vườn cắt vào cuối buổi để giữ độ tươi.",
                    "vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than,lang-nghe-mi-chu",
                    "vai-thieu,mi-chu,mat-ong",
                    "chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon",
                    10,
                    PublicationStatus.PUBLISHED
            ),
            new ArticleTopicPage(
                    "WEEKEND_AND_HIGHLAND",
                    "hanh-trinh-cuoi-tuan-cam-son",
                    "Chuyên đề 02 · Chuyến đi 2 ngày 1 đêm",
                    "Cẩm nang cuối tuần 2 ngày 1 đêm: Vùng đồi trung tâm & Hồ Cấm Sơn",
                    "Hướng dẫn phân bổ sức và thời gian cho chuyến đi dài hơi kết hợp vườn cây – hồ Khuôn Thần ngày đầu và du thuyền hồ Cấm Sơn – chợ phiên Tân Sơn sáng hôm sau.",
                    "ho-cam-son-cam-trai.webp",
                    "Hoàng hôn cắm trại và chèo thuyền kayak ven bờ hồ Cấm Sơn",
                    "Ngày 1 (Khu vực Chũ – 11 km): Vườn cây theo mùa ↔ Đền Hả ↔ Hồ Khuôn Thần\n"
                            + "Ngày 2 (Vùng cao – 35 km): Chợ phiên Tân Sơn sáng sớm ↔ Hồ Cấm Sơn\n"
                            + "Thời điểm lý tưởng: Mùa xuân hội Sloong hao (T1–3), mùa vải (T6) & thu mát (T9–11)\n"
                            + "Chuẩn bị đặc biệt: Đặt trước thuyền hồ, homestay/ẩm thực bản địa & kiểm tra thời tiết",
                    "Kết hợp trọn vẹn nhịp vườn đồi trung tâm và vùng hồ núi phía Bắc",
                    "Nếu bạn muốn vượt ra ngoài khung cảnh vườn quả quen thuộc để cảm nhận không gian sông núi vùng cao Đông Bắc, hành trình 2 ngày 1 đêm kết hợp vùng đồi Chũ với hồ Cấm Sơn và xã Tân Sơn là lựa chọn hợp lý nhất.\n\n"
                            + "Ngày đầu tiên, bạn giữ nhịp di chuyển nhẹ quanh bán kính 3–11 km từ thị trấn Chũ: sáng tham quan vườn vải Hồng Giang, điểm sinh thái Bầu Tiên hoặc làng nghề mì Chũ, trưa chiêm bái Đền Hả và chiều dạo rừng thông ven hồ Khuôn Thần.\n\n"
                            + "Ngày thứ hai dành trọn cho tuyến đường đồi hướng lên Sơn Hải – Tân Sơn – Cấm Sơn (cách Chũ khoảng 30–35 km). Xuất phát từ sáng sớm giúp bạn kịp hòa vào phiên chợ vùng cao Tân Sơn trước 09:00, thưởng thức xôi ngũ sắc, bánh trứng kiến rồi lên thuyền ngắm mặt hồ Cấm Sơn rộng hơn 2.600 ha.\n\n"
                            + "Do đường lên hồ Cấm Sơn và Tân Sơn có nhiều đoạn đèo dốc uốn lượn và dịch vụ thuyền hoặc bữa ăn bản địa thường chuẩn bị theo đặt trước, việc liên hệ chốt lịch trước với điểm đón sẽ quyết định chất lượng toàn chuyến đi.",
                    "5 việc cần chuẩn bị cho chuyến đi cuối tuần lên vùng cao",
                    "Đặt trước chỗ nghỉ, thuyền hồ & bữa ăn bản địa: Đặc biệt khi muốn thưởng thức cá lòng hồ, xôi ngũ sắc hay bánh trứng kiến.\n"
                            + "Kiểm tra dự báo thời tiết vùng núi: Tránh đi thuyền hồ Cấm Sơn khi có cảnh báo mưa lớn hoặc gió mạnh.\n"
                            + "Đổ đầy nhiên liệu tại khu vực trung tâm Chũ: Chủ động lộ trình trên tuyến đèo hướng Sơn Hải – Tân Sơn.\n"
                            + "Mang áo khoác mỏng & giày bám tốt: Sáng sớm trên lòng hồ và đường bản có sương và gió mát.\n"
                            + "Lưu bản đồ ngoại tuyến & số điện thoại chủ đón: Một số khe núi sóng điện thoại có thể yếu hơn khu trung tâm.",
                    "ho-cam-son,cho-phien-tan-son,ho-khuon-than,sinh-thai-bau-tien",
                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,vai-thieu",
                    "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,tu-vuon-vai-den-ho-khuon-than,chuan-bi-cho-chuyen-di-trong-ngay",
                    20,
                    PublicationStatus.PUBLISHED
            ),
            new ArticleTopicPage(
                    "FAMILY_AND_SCHOOL_TRIPS",
                    "kinh-nghiem-di-cung-gia-dinh-tre-nho",
                    "Chuyên đề 03 · Gia đình & Nhóm đoàn",
                    "Kinh nghiệm đi Lục Ngạn cho gia đình có trẻ nhỏ, người cao tuổi và nhóm đoàn",
                    "Tiêu chí chọn nhà vườn lối đi phẳng, điểm dừng có bóng râm, chuẩn bị đồ dùng y tế – chống nắng và cách liên hệ trước khi đi xe 16–29 chỗ.",
                    "doan-khach-vuon-vai.webp",
                    "Đoàn du khách tham quan vườn vải tại xã Nam Dương, Lục Ngạn",
                    "Điểm ưu tiên dễ đi: Điểm sinh thái Bầu Tiên, Đền Hả, bờ hồ Khuôn Thần, đầu làng Thủ Dương\n"
                            + "Khung giờ dễ chịu nhất: Trước 09:00 sáng và sau 15:30 chiều để tránh nắng gắt\n"
                            + "Lưu ý xe đoàn (16–29 chỗ): Xác nhận trước điểm đỗ & quay đầu xe với chủ vườn/cơ sở\n"
                            + "Vật dụng thiết yếu: Giày đế bám, mũ rộng vành, nước uống, khăn ướt & túi rác cá nhân",
                    "Chọn đúng điểm đến dễ tiếp cận để cả trẻ nhỏ và người lớn tuổi đều thấy thoải mái",
                    "Không gian du lịch Lục Ngạn gắn liền với vườn đồi sản xuất và núi hồ tự nhiên, nên độ dốc, bóng râm và chỗ nghỉ chân ở từng điểm sẽ khác nhau đáng kể. Với chuyến đi có trẻ em, ông bà hoặc đoàn trường học, việc chọn điểm đến lối đi bằng phẳng sẽ giúp mọi người tận hưởng trọn vẹn hơn.\n\n"
                            + "Những điểm ưu tiên hàng đầu là điểm sinh thái Bầu Tiên (có hồ nước, lối đi thoáng và chòi nghỉ), khuôn viên Đền Hả rợp bóng cổ thụ, khu vực đập và bờ rừng thông hồ Khuôn Thần hay các xưởng mì Chũ nằm ngay đầu ngõ bê tông thôn Thủ Dương.\n\n"
                            + "Nếu đưa các em nhỏ vào vườn vải hoặc vườn cam, hãy hỏi trước chủ vườn khu cây thấp gần đường lớn thay vì leo lên đỉnh đồi dốc. Nên bắt đầu từ 06:30–08:30 sáng và kết thúc hoạt động ngoài trời trước 10:00 vào mùa hè để tránh say nắng.\n\n"
                            + "Đối với đoàn đi xe 16–29 chỗ, cần thống nhất trước tọa độ cổng vào, bãi đỗ xe và số lượng người tham gia để cơ sở cử người hướng dẫn, đảm bảo an toàn khi đi qua khu vực bà con đang cân hàng hoặc bếp tráng bánh nóng.",
                    "5 nguyên tắc an toàn khi đưa gia đình và nhóm đông đi trải nghiệm",
                    "Hỏi trước độ dốc & chỗ ngồi nghỉ: Ưu tiên nhà vườn có đường bê tông/nhựa phẳng và mái che râm mát.\n"
                            + "Thống nhất rõ quy tắc an toàn cho trẻ: Tránh xa bếp hơi nóng ở xưởng mì và luôn mặc áo phao khi xuống thuyền hồ.\n"
                            + "Chốt điểm đỗ xe 16–29 chỗ trước khi vào ngõ: Tránh kẹt xe tại đường liên thôn vào cao điểm sáng mùa vải.\n"
                            + "Mang nước lọc, mũ nón & đồ sơ cứu cơ bản: Chuẩn bị băng gạc nhỏ, thuốc chống côn trùng và quạt tay.\n"
                            + "Chỉ định người phụ trách tập hợp đoàn: Quy định giờ quay lại xe và điểm tập kết rõ ràng trước khi vào vườn.",
                    "sinh-thai-bau-tien,ho-khuon-than,den-ha-hong-giang,lang-nghe-mi-chu",
                    "vai-chin-som,cam-luc-ngan,mi-chu",
                    "chuan-bi-chuyen-tham-vuon-vai,chuan-bi-cho-chuyen-di-trong-ngay,doc-lich-mua-vai-luc-ngan",
                    30,
                    PublicationStatus.PUBLISHED
            ),
            new ArticleTopicPage(
                    "FOUR_SEASONS_GUIDE",
                    "cam-nang-di-luc-ngan-bon-mua",
                    "Chuyên đề 04 · Đọc thời tiết & Bốn mùa",
                    "Đi Lục Ngạn mùa nào đẹp nhất? Cẩm nang thời tiết và trải nghiệm 12 tháng",
                    "Tổng hợp bức tranh trọn năm từ lễ hội xuân – hoa vải tháng 3, mùa vải chín rộ tháng 5–7, nắng thu phơi mì tháng 8–10 đến mùa cam bưởi vàng rực tháng 11–1.",
                    "hoa-vai-thang-3.webp",
                    "Những chùm hoa vải nở trắng trên cành tại Lục Ngạn vào tháng 3",
                    "Xuân (Tháng 1 – 4): Hội Đền Hả (8/1 ÂL), Chợ Âm Dương (1/3 ÂL), hoa vải & mật ong\n"
                            + "Hạ (Tháng 5 – 7): Vải chín sớm (U Hồng, Thanh Hà) & Chính vụ vải thiều Lục Ngạn\n"
                            + "Thu (Tháng 8 – 10): Phơi mì gạo Chũ dưới nắng hanh, cắm trại Khuôn Thần, bưởi đầu vụ\n"
                            + "Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt Tân Mộc – Quý Sơn & mua quà cuối năm",
                    "Mỗi mùa ở Lục Ngạn mang một sắc màu cảnh quan và trải nghiệm khác biệt",
                    "Nhiều người nghĩ du lịch Lục Ngạn chỉ có vài tuần tháng 6, nhưng thực tế vùng đất này có sức hút rõ rệt suốt cả bốn mùa nhờ sự chuyển tiếp nhịp nhàng giữa lễ hội văn hóa, mùa hoa và các vụ cây ăn quả.\n\n"
                            + "Mùa Xuân (Tháng 1 – Tháng 4) mở màn với không khí lễ hội Đền Hả (mùng 8 tháng Giêng), phiên chợ Âm Dương trên đỉnh Am Vãi (đêm mùng 1/3 âm lịch), hội hát Sloong hao Tân Sơn và sắc hoa vải trắng ngần tháng 3 gọi ong về làm mật.\n\n"
                            + "Mùa Hạ (Tháng 5 – Tháng 7) là cao điểm rực rỡ nhất với vải chín sớm U Hồng, Thanh Hà rồi đến chính vụ vải thiều nhuộm đỏ các sườn đồi Hồng Giang, Quý Sơn, Giáp Sơn, đi kèm những buổi chiều dạo mát bên hồ Khuôn Thần và hồ Cấm Sơn.\n\n"
                            + "Mùa Thu (Tháng 8 – Tháng 10) mang đến nắng hanh dịu mát, cực kỳ lý tưởng để thăm làng nghề mì Chũ Thủ Dương ngập tràn phên mì phơi nắng và cắm trại rừng thông. Cuối cùng, Mùa Đông (Tháng 11 – Tháng 1) là mùa thung lũng Tân Mộc – Quý Sơn rực vàng cam lòng vàng, cam ngọt và bưởi Lục Ngạn phục vụ dịp lễ Tết.",
                    "4 gợi ý chọn thời điểm đi Lục Ngạn đúng sở thích của bạn",
                    "Yêu văn hóa lễ hội & hoa rừng: Chọn tháng Giêng – tháng 3 âm lịch cho Đền Hả, Am Vãi, Tân Sơn và mùa hoa vải.\n"
                            + "Thích không khí thu hoạch sôi động: Lên lịch giữa tháng 5 đến cuối tháng 6 cho mùa vải chín sớm và chính vụ.\n"
                            + "Muốn dã ngoại mát mẻ & chụp ảnh làng nghề: Đi vào những ngày nắng hanh tháng 8–10.\n"
                            + "Săn vườn cam vàng & sắm quà cuối năm: Ghé Tân Mộc – Quý Sơn từ tháng 11 đến tháng 1 dương lịch.",
                    "vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang",
                    "mat-ong,vai-thieu,mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan",
                    "doc-lich-mua-vai-luc-ngan,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai",
                    40,
                    PublicationStatus.PUBLISHED
            ),
            new ArticleTopicPage(
                    "PACKING_AND_PHOTO_TIPS",
                    "meo-chup-anh-va-mang-qua-ve",
                    "Chuyên đề 05 · Nhiếp ảnh & Đóng gói quà",
                    "Mẹo săn ảnh đẹp giữa mùa thu hoạch và quy tắc ứng xử – mang quà đi xa",
                    "Cách chọn khung giờ ánh sáng xiên 06:30–08:30 tại vườn vải – làng nghề, xin phép khi chụp người lao động và giữ trái cây, đặc sản khô nguyên vị về tới nhà.",
                    "ro-vai.webp",
                    "Rổ vải thiều tươi vừa thu hoạch được sắp xếp gọn gàng",
                    "Giờ vàng chụp ảnh: 06:30 – 08:30 sáng (sương tan, nắng xiên) & 16:00 – 17:15 chiều\n"
                            + "Điểm ghi hình đặc trưng: Đồi vải Hồng Giang, phên mì Thủ Dương, rừng thông Khuôn Thần\n"
                            + "Quy tắc tại điểm đến: Xin phép trước khi chụp chân dung, không giẫm gốc cây/phên mì\n"
                            + "Mang quà đường dài: Tách riêng hộp trái cây tươi giữ mát (4–8°C) và túi đồ khô",
                    "Ghi lại khoảnh khắc đẹp mà vẫn tôn trọng không gian lao động của người dân",
                    "Ảnh đẹp nhất ở Lục Ngạn không đến từ những tiểu cảnh dàn dựng mà từ nhịp lao động chân thật: người làm vườn cắt chùm vải trong sương sớm, con đường phên mì trắng tinh dưới nắng thu Thủ Dương hay mặt hồ Khuôn Thần phẳng lặng soi bóng thông.\n\n"
                            + "Để bắt được ánh sáng trong và màu sắc tự nhiên nhất, hãy đến điểm chụp vào khung 06:30–08:30 sáng hoặc 16:00–17:15 chiều. Tránh chụp giữa trưa nắng gắt vì màu lá và mặt nước dễ bị lóa.\n\n"
                            + "Khi tác nghiệp giữa khu vực bà con đang cân vải, bó chùm hoặc khiêng phên mì, hãy đứng nép gọn ở lối đi chính, luôn hỏi ý kiến trước khi chụp cận mặt người lao động và tuyệt đối không kéo cành cây hay chạm tay vào thực phẩm đang phơi.\n\n"
                            + "Lúc mua đặc sản mang về, hãy tách riêng trái cây tươi (xếp thùng thoáng, lót giấy thấm ẩm, dùng đá gel bọc cách nhiệt nếu đi trên 4 tiếng) với các gói mì Chũ, vải sấy khô hay chai mật ong hoa vải để quà không bị ẩm hay va đập.",
                    "5 quy tắc vàng khi chụp ảnh và đóng gói đặc sản mang về",
                    "Xin phép trước khi chụp chân dung & vào vườn: Luôn hỏi ý kiến chủ vườn, thợ làm mì và người dân bản địa.\n"
                            + "Giữ khoảng cách tại khu vực sản xuất: Nhường đường cho xe chở giỏ quả và khu vực nồi tráng bánh nóng.\n"
                            + "Chọn quả còn cuống lá khi mua tại gốc: Hỏi nhà vườn cắt mới trong buổi sáng để giữ tươi lâu hơn.\n"
                            + "Đọc kỹ nhãn mác & hạn sử dụng: Đối chiếu tên cơ sở/hợp tác xã, tem OCOP và cách bảo quản trên bao bì.\n"
                            + "Không cất mật ong trong tủ lạnh & tách riêng đồ khô: Giữ mì Chũ, vải sấy nơi khô thoáng; bảo quản vải tươi 4–8°C.",
                    "vuon-vai-luc-ngan,lang-nghe-mi-chu,ho-khuon-than",
                    "vai-thieu,mi-chu,vai-thieu-say-kho,mat-ong",
                    "bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,mot-buoi-theo-nhip-thu-hoach-vai",
                    50,
                    PublicationStatus.PUBLISHED
            ),
            new ArticleTopicPage(
                    "ADMIN_UPDATES_AND_SOURCES",
                    "cap-nhat-thong-tin-va-nguon-chinh-thuc",
                    "Chuyên đề 06 · Tra cứu & Xác minh",
                    "Hướng dẫn tra cứu địa chỉ mới, lịch công bố và nguồn tin chính thức",
                    "Lưu ý quan trọng về địa giới hành chính xã Lục Ngạn (tỉnh Bắc Ninh từ 2025), cách kiểm tra lịch mùa vải đang hiệu lực và các kênh tư liệu chính thức của tỉnh.",
                    "den-ha.webp",
                    "Di tích lịch sử Quốc gia Đền Từ Hả tại xã Hồng Giang, Lục Ngạn",
                    "Cập nhật hành chính (từ 2025): Xã Lục Ngạn trực thuộc tỉnh Bắc Ninh\n"
                            + "Tư liệu cũ tham khảo: Một số nguồn trước 2025 ghi huyện Lục Ngạn, tỉnh Bắc Giang\n"
                            + "Kiểm tra lịch mùa vải: Đối chiếu trạng thái lịch công bố mới nhất trên trang Mùa vải chín\n"
                            + "Nguồn xác minh chính thức: Cổng Du lịch Bắc Ninh, Cục SHTT, Cổng Xã Lục Ngạn & MAFF",
                    "Cách kiểm tra thông tin chính xác trước mỗi chuyến đi mới",
                    "Khi tìm kiếm thông tin du lịch Lục Ngạn trên mạng, du khách rất dễ gặp hai vướng mắc: các bài viết cũ còn giữ tên địa danh hành chính trước năm 2025, và các dự báo mùa quả chín thay đổi theo thời tiết từng năm.\n\n"
                            + "Về địa giới hành chính, nhiều tư liệu trước đây ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Vì vậy, khi tìm đường trên ứng dụng bản đồ, bạn nên đối chiếu theo địa danh hiện hành và sử dụng trực tiếp ghim tọa độ của từng điểm đến trên trang Địa điểm.\n\n"
                            + "Về lịch thu hoạch mùa vải, mọi con số như mốc 25/5 hay 10/6 hoặc quy mô 3.320 ha – 10.000 tấn trong hồ sơ niên vụ 2026 chỉ mang tính tư liệu tham chiếu theo từng năm. Trước mỗi chuyến đi, hãy xem khung Lịch mùa vải công bố mới nhất trên trang Mùa vải chín.\n\n"
                            + "Mọi thông tin về Chỉ dẫn địa lý, chứng nhận OCOP, giá tham khảo hay lễ hội trên website đều ưu tiên dẫn kèm nguồn xác minh từ cơ quan quản lý nhà nước để du khách thuận tiện đối chiếu.",
                    "4 bước kiểm chứng thông tin trước khi chốt kế hoạch khởi hành",
                    "Kiểm tra lịch công bố hiện hành: Xem mục Khi nào nên đi? ở đầu trang Mùa vải chín hoặc trạng thái mùa của từng đặc sản.\n"
                            + "Dùng ghim tọa độ thay vì chỉ gõ tên chung: Mở trực tiếp bản đồ tương tác hoặc liên kết OpenStreetMap ở trang Địa điểm.\n"
                            + "Phân biệt dữ liệu lịch sử với lịch năm mới: Đọc rõ ghi chú niên vụ trên các bài viết tổng hợp và hồ sơ tư liệu.\n"
                            + "Xác nhận trực tiếp với điểm đón khách: Gọi hoặc nhắn hỏi nhà vườn, cơ sở làng nghề về giờ mở cửa trong ngày đi thực tế.",
                    "vuon-vai-luc-ngan,sinh-thai-bau-tien,den-ha-hong-giang",
                    "vai-thieu,mi-chu,cam-luc-ngan",
                    "nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan",
                    60,
                    PublicationStatus.PUBLISHED
            )
    );

    private ArticleTopicDemo() {}
}
