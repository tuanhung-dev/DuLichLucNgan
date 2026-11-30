package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;

final class SeasonTopicDemo {
    static final List<SeasonTopicPage> PAGES = List.of(
            new SeasonTopicPage(
                    "TIMING",
                    "nhip-mua-vai",
                    "Chuyên đề 01 · Mùa vụ Lục Ngạn",
                    "Từ vải chín sớm đến chính vụ vải thiều",
                    "Hướng dẫn chi tiết cách đọc nhịp thu hoạch từng đợt tháng 5 đến tháng 7, phân biệt độ chín giữa các giống vải và chốt đúng tuần đẹp nhất cho chuyến đi.",
                    "vai-chin-som.webp",
                    "Nhà vườn Lục Ngạn thu hoạch những chùm vải chín sớm đầu vụ",
                    "Khung thu hoạch: Tháng 5 – Tháng 7 dương lịch\n"
                            + "Đợt vải chín sớm: Giữa tháng 5 – Đầu tháng 6 (U Hồng, Thanh Hà)\n"
                            + "Đợt chính vụ: Giữa tháng 6 – Đầu tháng 7 (Vải thiều Lục Ngạn)\n"
                            + "Độ lệch giữa các vườn: Chênh nhau 5 – 12 ngày tùy giống và thế đất đồi",
                    "Hiểu đúng nhịp chín của từng giống và từng triền đồi",
                    "Mùa vải Lục Ngạn không chín đồng loạt trong một tuần mà trải dài hơn hai tháng nhờ cơ cấu giống hợp lý. Vải chín sớm (như U Hồng, Thanh Hà) thường mở màn từ trung tuần tháng 5 với ưu thế quả to, vai quả ửng hồng và vị ngọt thanh pha chút chua nhẹ rất hợp giải nhiệt đầu hè.\n\n"
                            + "Bước sang khoảng giữa tháng 6 đến đầu tháng 7 là đỉnh điểm của vải thiều chính vụ. Lúc này toàn bộ các sườn đồi bát úp ở Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn chuyển sang sắc đỏ thẫm rực rỡ. Quả vải chính vụ tròn đều, hạt nhỏ, cùi dày trắng đục và mang hương vị ngọt dịu đặc trưng.\n\n"
                            + "Ngay trong cùng một xã, các khoảnh đồi đón nắng sớm thường chín trước vườn nằm trong thung lũng từ một đến hai tuần. Ngoài ra, nắng gắt hay mưa rào đầu hạ cũng làm ngày cắt chùm xê dịch vài ngày, vì vậy khung tháng chỉ đóng vai trò dự kiến còn ngày đi đẹp nhất luôn cần xác nhận trực tiếp với nhà vườn.\n\n"
                            + "Nếu mục tiêu chuyến đi là chụp ảnh tán cây sai quả đỏ rực và tự tay cắt chùm tại gốc, bạn nên ưu tiên 10 ngày đầu của mỗi đợt thu hoạch thay vì đợi tới sát cuối vụ khi nhà vườn đã chuyển sang thu tỉa hoặc sấy khô.",
                    "5 bước chốt ngày đi vườn vải chuẩn xác",
                    "Theo dõi lịch công bố mới nhất: Kiểm tra khung ngày ở đầu trang Mùa vải chín trước khi lên lịch 1–2 tuần.\n"
                            + "Hỏi rõ giống vải đang cắt: Phân biệt nhà vườn đang thu vải U Hồng chín sớm hay vải thiều chính vụ để chọn đúng hương vị mong muốn.\n"
                            + "Kiểm tra khu cây còn quả trên cành: Xác nhận với chủ vườn còn khoảnh đồi mở cho khách tham quan, tránh ngày vườn đã thu hoạch xong.\n"
                            + "Ưu tiên khung giờ 06:00 – 09:00 sáng: Không khí mát mẻ, ánh sáng đẹp và đúng lúc bà con cắt chùm, gom giỏ nhộn nhịp nhất.\n"
                            + "Chuẩn bị phương án dự phòng thời tiết: Nếu dự báo mưa lớn, cân nhắc dời lịch hoặc kết hợp thăm làng nghề mì Chũ, Đền Hả.",
                    "vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than",
                    "vai-chin-som,vai-thieu,mat-ong",
                    "doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai",
                    10,
                    PublicationStatus.PUBLISHED
            ),
            new SeasonTopicPage(
                    "ORIGINS",
                    "cau-chuyen-vai-thieu",
                    "Chuyên đề 02 · Vùng đất & Chỉ dẫn địa lý",
                    "Câu chuyện vải thiều Lục Ngạn và giá trị thổ nhưỡng",
                    "Hành trình hơn nửa thế kỷ bén rễ trên nền đất đồi sỏi cơm, tiêu chuẩn VietGAP – GlobalGAP và dấu mốc Chỉ dẫn địa lý tại Việt Nam cùng Nhật Bản.",
                    "vuon-vai.webp",
                    "Người nông dân thu hoạch giữa đồi vải thiều chín đỏ Lục Ngạn",
                    "Lịch sử phát triển: Bén rễ từ thập niên 1960, mở rộng từ đầu thập niên 1990\n"
                            + "Chỉ dẫn địa lý Việt Nam: Được Cục Sở hữu trí tuệ cấp bảo hộ năm 2008\n"
                            + "Chỉ dẫn địa lý Nhật Bản: Đăng ký số 107 ngày 12/3/2021 (MAFF)\n"
                            + "Tiểu khí hậu đặc trưng: Đất đồi sỏi cơm kết hợp hơi ẩm từ hồ Cấm Sơn & Khuôn Thần",
                    "Vì sao đất đồi Lục Ngạn tạo nên hương vị vải thiều khó nhầm lẫn?",
                    "Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng tại vùng đất Lục Ngạn từ thập niên 1960 và bắt đầu phát triển thành vùng chuyên canh quy mô lớn từ đầu thập niên 1990. Qua nhiều thế hệ nông dân cần mẫn tuyển chọn và cải tiến kỹ thuật tỉa tán, khoanh vỏ, vùng đồi nơi đây đã hình thành nên thương hiệu nông sản nổi tiếng trong nước và quốc tế.\n\n"
                            + "Yếu tố làm nên độ ngọt thanh và cùi dày của vải thiều Lục Ngạn nằm ở cấu trúc đất đồi sỏi cơm giàu khoáng chất và thoát nước nhanh. Kết hợp với biên độ nhiệt ngày – đêm thuận lợi cùng hơi nước điều hòa từ hai hồ lớn là hồ Cấm Sơn và hồ Khuôn Thần, cây vải dễ phân hóa mầm hoa và tích tụ lượng đường tự nhiên cao mà không bị nhạt vị.\n\n"
                            + "Giá trị này được khẳng định bằng chứng nhận Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là dấu mốc Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) cấp bảo hộ Chỉ dẫn địa lý số 107 vào ngày 12/3/2021. Nhiều hợp tác xã và hộ trồng áp dụng chặt chẽ quy trình VietGAP, GlobalGAP, ghi chép nhật ký chăm sóc và quản lý mã số vùng trồng phục vụ truy xuất nguồn gốc.\n\n"
                            + "Một lưu ý thực tế cho du khách tra bản đồ hiện nay: nhiều tư liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Hãy dùng địa chỉ hiện hành và ghim tọa độ cụ thể của điểm đến khi di chuyển.",
                    "4 điều đáng khám phá khi tìm hiểu vùng trồng vải",
                    "Quan sát địa hình đồi mâm xôi: Nhận thấy cách nhà vườn bố trí hàng cây theo đường đồng mức và hệ thống dẫn nước tưới trên đất sỏi.\n"
                            + "Tìm hiểu quy trình VietGAP & GlobalGAP: Trò chuyện cùng chủ vườn về cách tỉa cành sau thu hoạch, bón phân hữu cơ và giữ cỏ bảo vệ ẩm đất.\n"
                            + "Đọc thông tin truy xuất nguồn gốc: Đối chiếu mã số vùng trồng, tên hợp tác xã và lô đóng gói trên bao bì xuất xứ Lục Ngạn.\n"
                            + "Khám phá vòng đời 4 mùa của vườn vải: Ngoài mùa quả tháng 5–7, tháng 3 âm lịch còn là mùa hoa vải nở trắng đồi và mùa quay mật ong.",
                    "vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son",
                    "vai-thieu,vai-chin-som,mat-ong",
                    "hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan,nhin-lai-quang-ba-mua-vai-2026",
                    20,
                    PublicationStatus.PUBLISHED
            ),
            new SeasonTopicPage(
                    "VISIT",
                    "chuan-bi-ghe-vuon",
                    "Chuyên đề 03 · Kinh nghiệm thực địa",
                    "Chuẩn bị trọn vẹn cho một buổi ghé nhà vườn",
                    "Toàn bộ kinh nghiệm thực tế về nhịp thu hái buổi sớm, trang phục, lối đi cho gia đình có trẻ nhỏ và quy tắc ứng xử văn minh giữa mùa thu hoạch.",
                    "vai-tuoi-vuon.webp",
                    "Du khách hái chùm vải chín đỏ trên cành tại vườn Lục Ngạn",
                    "Khung giờ đẹp nhất: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều\n"
                            + "Thời lượng trải nghiệm: 2 – 4 giờ tại một nhà vườn\n"
                            + "Độ phù hợp: Cá nhân, gia đình có trẻ nhỏ, đoàn trường học & nhiếp ảnh\n"
                            + "Trang phục khuyên dùng: Giày đế bám chống trượt, mũ rộng vành, áo sáng màu thoáng khí",
                    "Hòa vào nhịp lao động mùa vải một cách an toàn và trọn vẹn",
                    "Khác với công viên giải trí nhân tạo, các vườn vải ở Lục Ngạn là không gian sản xuất nông nghiệp đang vào cao điểm bận rộn nhất trong năm. Từ khoảng 5 giờ sáng, bà con đã lên đồi cắt chùm, gom giỏ và chở về điểm cân hàng trước khi nắng trưa gay gắt. Đến vườn sớm trong khoảng 6:00–8:00 giúp bạn cảm nhận trọn bầu không khí mát lành và xem rõ công việc thật của nhà vườn.\n\n"
                            + "Để chuyến đi diễn ra suôn sẻ, hãy liên hệ trước với chủ vườn hoặc hợp tác xã ít nhất 1–2 ngày để thống nhất rõ số lượng khách, thời điểm đến, các hoạt động được phép tham gia (hái thử, nếm quả, chụp ảnh) và mức phí nếu có. Nếu đi cùng trẻ nhỏ hoặc người cao tuổi, cần hỏi thêm về độ dốc lối đi, khu vực có bóng râm và chỗ nghỉ chân.\n\n"
                            + "Khi trực tiếp cầm kéo cắt chùm vải, hãy làm theo đúng hướng dẫn của người làm vườn: chỉ cắt đoạn cành mang chùm quả vừa đủ, tuyệt đối không bẻ gãy cành cấp hai, không rung cành làm rụng quả xanh và không giẫm lên gốc cây non. Một cành vải khỏe được bảo vệ hôm nay chính là nguồn quả cho mùa vụ sang năm.\n\n"
                            + "Trong trường hợp muốn mua vải mang về ngay tại vườn, hãy trao đổi rõ giá theo cân, quy cách cắt bớt cành lá và thời gian nhận hàng cuối buổi để chủ vườn tiện chọn những chùm chín đều tươi mới nhất cho cả đoàn.",
                    "6 việc cần chuẩn bị trước khi vào vườn vải",
                    "Xác nhận trước với nhà vườn: Chốt giờ mở cổng, tọa độ đỗ xe (nhất là với xe 16–29 chỗ) và tình trạng thu hái trong ngày.\n"
                            + "Mang giày đế thấp chống trượt: Lối đi giữa các tán vải có thể hơi dốc hoặc ẩm sương sớm, tránh đi giày cao gót hay đế trơn.\n"
                            + "Chuẩn bị đồ chống nắng & nước uống: Mũ rộng vành, khăn thấm mồ hôi, nước lọc và quạt tay nhỏ cho ngày nắng hè.\n"
                            + "Tuân thủ khu vực tham quan: Đi theo lối đã hướng dẫn, nhường lối tại khu vực bà con đang gánh giỏ, cân hàng và đóng thùng.\n"
                            + "Xin phép trước khi chụp chân dung: Hỏi ý kiến người làm vườn khi muốn ghi hình cận cảnh công việc thu hái của họ.\n"
                            + "Mang toàn bộ rác cá nhân ra khỏi vườn: Không để lại chai nhựa, khăn giấy hay vỏ quả bừa bãi dưới gốc cây.",
                    "vuon-vai-luc-ngan,sinh-thai-bau-tien",
                    "vai-thieu,vai-chin-som",
                    "chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai,tu-vuon-vai-den-ho-khuon-than",
                    30,
                    PublicationStatus.PUBLISHED
            ),
            new SeasonTopicPage(
                    "STOPS",
                    "diem-dung-mua-vai",
                    "Chuyên đề 04 · Tuyến kết hợp vùng Lục Ngạn",
                    "Từ vườn vải đến hồ nước, di tích và làng nghề",
                    "Gợi ý các cụm điểm dừng tự túc thuận đường quanh vùng vải thiều: từ Bầu Tiên, hồ Khuôn Thần, hồ Cấm Sơn đến Đền Hả, Chùa Am Vãi và làng nghề mì Chũ.",
                    "doi-ho.webp",
                    "Mặt hồ xanh biếc nép giữa những triền đồi Lục Ngạn",
                    "Cụm Vườn vải ↔ Đền Hả: Cách 2 – 5 km ngay trên trục xã Hồng Giang\n"
                            + "Cụm Vườn vải ↔ Hồ Khuôn Thần: Cách ~11 km đường nhựa bằng phẳng\n"
                            + "Cụm Mì Chũ ↔ Chùa Am Vãi: Cùng trục xã Nam Dương phía Nam cầu Chũ\n"
                            + "Cụm Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn: Phù hợp chuyến đi trọn ngày hoặc 2 ngày 1 đêm",
                    "Thiết kế cung đường mùa vải mát lành, không chạy vòng vèo",
                    "Thế mạnh lớn của du lịch Lục Ngạn là các vườn vải chín nằm đan xen ngay cạnh hồ nước sinh thái, di tích lịch sử Quốc gia và làng nghề truyền thống. Thay vì chỉ ghé vườn trong 2 giờ rồi quay về, bạn có thể ghép thành chuyến đi nửa ngày hoặc trọn 1 ngày rất cân bằng giữa trải nghiệm nông nghiệp buổi sáng và nghỉ dưỡng mát mẻ buổi chiều.\n\n"
                            + "Lựa chọn dễ đi nhất cho gia đình là cụm Hồng Giang – Quý Sơn – Khuôn Thần: sáng 06:30 tham quan vườn vải hoặc điểm sinh thái Bầu Tiên, sau đó rẽ qua chiêm bái Đền Hả cổ kính thờ danh tướng Vũ Thành, trưa thưởng thức gà đồi – mì Chũ và chiều thư giãn dưới tán rừng thông ven hồ Khuôn Thần rộng 240 ha.\n\n"
                            + "Nếu yêu thích nghề thủ công và cảnh núi non, hãy chọn tuyến phía Nam cầu Chũ: sáng ghé vườn vải, giữa trưa rẽ vào thôn Thủ Dương (xã Nam Dương) ngắm những phên mì gạo Chũ phơi nắng dọc ngõ làng và mua mì khô tại xưởng, rồi chiều leo bậc đá ngắm toàn cảnh thung lũng sông Lục Nam từ đỉnh Chùa Am Vãi.\n\n"
                            + "Với nhóm thích thiên nhiên rộng lớn và văn hóa vùng cao Tày – Nùng, hồ Cấm Sơn (rộng hơn 2.600 ha) cùng chợ phiên Tân Sơn là hành trình riêng đáng dành ít nhất nửa ngày tới một ngày trọn vẹn vì cách trung tâm thị trấn Chũ khoảng 30–35 km đường đồi uốn lượn.",
                    "4 gợi ý ghép tuyến tự túc quanh mùa vải",
                    "Tuyến nửa ngày nhẹ nhàng: Vườn vải Hồng Giang → Chiêm bái Đền Hả → Thưởng thức đặc sản trưa rồi quay về.\n"
                            + "Tuyến 1 ngày Vườn & Hồ: Sáng hái vải tại Hồng Giang / Bầu Tiên → Trưa ăn gà đồi, mì Chũ → Chiều dạo rừng thông & đi thuyền hồ Khuôn Thần.\n"
                            + "Tuyến 1 ngày Vườn & Làng nghề: Sáng thăm vườn vải → Đầu chiều ghé Làng nghề mì Chũ Thủ Dương → Cuối chiều ngắm hoàng hôn từ núi Am Vãi.\n"
                            + "Tuyến cuối tuần 2 ngày 1 đêm: Ngày 1 vùng vườn vải & Khuôn Thần → Ngày 2 du thuyền hồ Cấm Sơn, thưởng thức cá lòng hồ và ghé chợ phiên vùng cao Tân Sơn.",
                    "sinh-thai-bau-tien,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu,den-ha-hong-giang,chua-am-vai",
                    "vai-thieu,mi-chu,mat-ong,xoi-ngu-sac-banh-trung-kien",
                    "tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha",
                    40,
                    PublicationStatus.PUBLISHED
            ),
            new SeasonTopicPage(
                    "GIFTS",
                    "mua-vai-mang-ve",
                    "Chuyên đề 05 · Chọn quà & Bảo quản",
                    "Bí quyết chọn vải tươi, đọc nhãn và bảo quản đi xa",
                    "Hướng dẫn chi tiết cách chọn từng chùm vải chuẩn vị tại gốc, kỹ thuật đóng thùng giữ tươi nhiều giờ và gợi ý kết hợp đặc sản khô Lục Ngạn mang đi xa.",
                    "vai-boc-cui.webp",
                    "Quả vải bóc vỏ cùi trắng dày bên chùm vải tươi Lục Ngạn",
                    "Độ tươi sau thu hoạch: 5 – 7 ngày nếu giữ mát đúng cách (4 – 8°C)\n"
                            + "Quy cách cắt cành: Giữ cuống cành dài 10 – 15 cm, tỉa bớt lá già\n"
                            + "Quà giữ lâu 6 – 12 tháng: Vải thiều sấy khô, Long vải, Mì gạo Chũ, Mật ong hoa vải\n"
                            + "Lưu ý vận chuyển xa: Thùng xốp/carton lót giấy thấm ẩm + túi đá gel cách nhiệt",
                    "Giữ trọn vị giòn ngọt của trái vải từ sườn đồi về tới nhà",
                    "Trái vải chín rất nhạy cảm với nắng nóng và độ ẩm kín khí: chỉ cần phơi nắng trong cốp xe nóng hoặc buộc chặt trong túi nilon kín hơi vài giờ là vỏ quả sẽ nhanh chóng chuyển màu nâu sẫm và giảm độ giòn. Vì vậy, khâu chọn quả ngay tại vườn và đóng gói đúng kỹ thuật quyết định gần như toàn bộ chất lượng món quà khi bạn mang về.\n\n"
                            + "Khi chọn mua vải tươi, hãy nhìn kỹ phần gai trên vỏ quả: quả đạt độ chín ngon có gai phẳng, thưa và mịn tay, sắc vỏ đỏ đều từ vai tới đáy quả, không nứt vỏ hay ướt ở đầu cuống. Hỏi chủ vườn cắt chùm mới trong buổi sáng, giữ đoạn cành ngắn khoảng 10–15 cm để hạn chế mất nước nhưng tỉa bỏ bớt lá già cho gọn thùng.\n\n"
                            + "Với hành trình di chuyển trên 4 tiếng bằng ô tô hoặc gửi quà liên tỉnh, hãy nhờ cơ sở xếp thành lớp vừa phải trong thùng xốp hoặc hộp carton thoáng khí có lót giấy báo/giấy thấm ẩm. Nếu dùng đá gel làm mát, luôn bọc giấy cách nhiệt ở một khoang riêng để đá không chạm trực tiếp vào vỏ quả gây bỏng lạnh.\n\n"
                            + "Bên cạnh vải tươi, Lục Ngạn còn có bộ quà bền vững dùng được quanh năm rất tiện mang đi xa: vải thiều sấy khô và long vải sấy dẻo (được nhiều cơ sở như Hợp tác xã Phì Điền sản xuất), mật ong hoa vải thu hoạch tháng 3–4 và mì gạo Chũ Thủ Dương. Đừng quên đối chiếu tên cơ sở, địa chỉ, hạn dùng và mã truy xuất nguồn gốc nếu có trên bao bì.",
                    "5 bước chọn và bảo quản đặc sản mùa vải mang về",
                    "Nếm thử trước khi mua số lượng lớn: Kiểm tra độ ráo cùi, kích thước hạt và vị ngọt dịu tự nhiên của đúng lô vải đang cắt.\n"
                            + "Kiểm tra bao bì & mã truy xuất: Đọc rõ tên hợp tác xã/cơ sở sản xuất, ngày đóng gói và hướng dẫn bảo quản trên tem hộp.\n"
                            + "Đóng thùng thoáng và tránh nắng: Đặt thùng vải ở khoang có điều hòa hoặc nơi râm mát, không xếp hành lý nặng đè lên trên.\n"
                            + "Cất giữ ngăn mát sau khi về nhà: Tỉa rời quả còn cuống ngắn khoảng 1 cm, cho vào hộp lót giấy khô đặt ngăn mát 4–8°C dùng ngon nhất trong 5–7 ngày.\n"
                            + "Kết hợp thêm đặc sản khô: Ghép thêm 1–2 bó mì Chũ, hũ mật ong hoa vải hoặc túi vải sấy khô nếu cần biếu tặng người ở xa.",
                    "vuon-vai-luc-ngan,lang-nghe-mi-chu",
                    "vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong,mi-chu",
                    "bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon",
                    50,
                    PublicationStatus.PUBLISHED
            ),
            new SeasonTopicPage(
                    "RECAP",
                    "mua-vai-2026",
                    "Chuyên đề 06 · Hồ sơ tư liệu niên vụ",
                    "Nhìn lại niên vụ vải thiều Lục Ngạn năm 2026",
                    "Tổng hợp đầy đủ các mốc thời gian, quy mô sản lượng tại xã Lục Ngạn, danh sách 143 vườn vải đẹp đợt đầu và hoạt động xúc tiến du lịch mùa vải 2026.",
                    "tour-vuon-vai.webp",
                    "Đoàn du khách tham quan vườn vải Lục Ngạn mùa xúc tiến du lịch",
                    "Khung kế hoạch 2026: Vải sớm dự kiến từ 25/5 · Chính vụ từ 10/6 đến cuối tháng 6\n"
                            + "Diện tích xã Lục Ngạn: 3.320 ha (1.000 ha chín sớm · 2.320 ha chính vụ)\n"
                            + "Sản lượng ước 2026: Khoảng 10.000 tấn (500 tấn sớm · 9.500 tấn chính vụ)\n"
                            + "Vườn vải đẹp & Sự kiện: 143 vườn đợt đầu (QĐ 1165) · Hội nghị Bầu Tiên ngày 4/6/2026",
                    "Toàn cảnh các dấu mốc đáng chú ý của niên vụ 2026",
                    "Niên vụ 2026 ghi nhận nhiều tư liệu công khai hữu ích cho cả du khách lần đầu tìm hiểu Lục Ngạn lẫn các đơn vị tổ chức hành trình trải nghiệm. Trong kế hoạch sản xuất và tiêu thụ vụ 2026, xã Lục Ngạn dự kiến mở màn thu hoạch vải chín sớm từ khoảng ngày 25/5, sau đó bước vào chính vụ vải thiều từ khoảng ngày 10/6 kéo dài tới cuối tháng 6.\n\n"
                            + "Theo số liệu xã Lục Ngạn công bố ngày 11/6/2026, tổng diện tích trồng vải trong phạm vi xã đạt 3.320 ha với sản lượng ước tính khoảng 10.000 tấn. Trong đó, nhóm vải chín sớm chiếm khoảng 1.000 ha (ước đạt 500 tấn) và vải thiều chính vụ chiếm phần lớn với 2.320 ha (ước đạt 9.500 tấn). Việc theo dõi rõ phạm vi số liệu giúp du khách hiểu chính xác quy mô vùng sản xuất trọng điểm.\n\n"
                            + "Song song với sản xuất và kiểm tra mã số vùng trồng, Quyết định 1165/QĐ-UBND (đăng trên Cổng thông tin tỉnh Bắc Ninh) đã công nhận 143 vườn vải đẹp trong đợt đầu năm 2026 trên địa bàn 15 xã, phường của tỉnh. Đây là bước định hướng quan trọng nhằm nâng chuẩn cảnh quan, lối đi và khả năng đón khách du lịch sinh thái nông nghiệp.\n\n"
                            + "Đặc biệt vào ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh đã tổ chức Hội nghị kết nối và xúc tiến quảng bá du lịch mùa vải thiều năm 2026 tại điểm sinh thái Bầu Tiên, quy tụ đại diện các nhà vườn, điểm đến và doanh nghiệp lữ hành. Sự kiện khẳng định hướng đi bền vững: kết hợp trải nghiệm hái vải với cảnh quan hồ nước, di tích và đặc sản địa phương.",
                    "Cách tham khảo dữ liệu niên vụ 2026 cho chuyến đi mới",
                    "Dùng các mốc ngày làm khung tham chiếu: Mốc 25/5 và 10/6 giúp ước lượng sớm kỳ nghỉ, nhưng vẫn cần kiểm tra lịch mới công bố hằng năm.\n"
                            + "Phân biệt số liệu lịch sử và lịch hiện tại: Mọi con số 3.320 ha hay 10.000 tấn là hồ sơ ghi nhận của niên vụ 2026 tại xã Lục Ngạn.\n"
                            + "Chọn cụm điểm đến theo mô hình Bầu Tiên: Ưu tiên các tuyến kết nối nhà vườn với hồ nước, làng nghề như định hướng hội nghị xúc tiến.\n"
                            + "Liên hệ trực tiếp trước khi khởi hành: Dù vườn thuộc danh sách vườn đẹp năm 2026, giờ đón khách của từng hộ có thể thay đổi theo từng vụ.",
                    "sinh-thai-bau-tien,vuon-vai-luc-ngan",
                    "vai-thieu,vai-chin-som,vai-thieu-say-kho",
                    "nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan",
                    60,
                    PublicationStatus.PUBLISHED
            )
    );

    private SeasonTopicDemo() {}
}
