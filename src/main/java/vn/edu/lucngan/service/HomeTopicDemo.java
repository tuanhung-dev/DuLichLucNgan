package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;

final class HomeTopicDemo {
    static final List<HomeTopicPage> PAGES = List.of(
            new HomeTopicPage(
                    "OVERVIEW_LAND_HERITAGE",
                    "tong-quan-vung-dat-luc-ngan",
                    "Chuyên đề 01 · Tổng quan vùng đất",
                    "Bức tranh toàn cảnh Lục Ngạn: Địa hình đồi – hồ – thung lũng và cập nhật địa giới",
                    "Nắm nhanh vị trí cửa ngõ Đông Bắc, cấu trúc 3 tầng địa hình đồi cây ăn quả – hồ lớn – núi rừng, và thông tin hành chính xã Lục Ngạn thuộc tỉnh Bắc Ninh từ năm 2025.",
                    "gioi-thieu-luc-ngan.webp",
                    "Thung lũng vườn cây ăn quả rộng mở giữa các triền đồi Lục Ngạn",
                    "Vị trí cửa ngõ: Cách Hà Nội ~90 km về phía Đông Bắc theo trục Quốc lộ 31\n"
                            + "Cấu trúc địa hình: Đồi bát úp sỏi cơm · Hồ Khuôn Thần & Cấm Sơn · Núi Huyền Đinh\n"
                            + "Địa giới từ 2025: Xã Lục Ngạn (tỉnh Bắc Ninh), trước đây ghi huyện Lục Ngạn (Bắc Giang)\n"
                            + "Nền văn hóa giao thoa: Cộng đồng Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí, Hoa",
                    "Vì sao vùng đồi và hai hồ nước lớn làm nên bản sắc riêng của Lục Ngạn?",
                    "Nằm bên dòng sông Lục Nam trên sườn chuyển tiếp giữa vùng đồng bằng và núi rừng Đông Bắc, Lục Ngạn sở hữu địa hình đồi bát úp xen kẽ thung lũng màu mỡ. Nhờ hai mặt nước điều hòa khí hậu rộng lớn là hồ Khuôn Thần (~240 ha) và hồ Cấm Sơn (hơn 2.600 ha), khu vực này có tiểu khí hậu mát ẩm vào đêm và nắng ráo ban ngày — điều kiện vàng để hình thành vùng cây ăn quả chuyên canh lớn bậc nhất miền Bắc.\n\n"
                            + "Đời sống văn hóa Lục Ngạn là sự gặp gỡ tự nhiên của nhiều cộng đồng dân tộc Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí... Từ tiếng hát Sloong hao giao duyên trong chợ phiên vùng cao Tân Sơn, nếp nhà sàn ven hồ Cấm Sơn đến nghề tráng mì gạo trăm năm bên sông Lục Nam ở Thủ Dương hay lễ hội Đền Hả đầu năm, mỗi nẻo đường đều lưu giữ một câu chuyện lao động và tín ngưỡng bản địa.\n\n"
                            + "Khi tra cứu bản đồ hoặc hồ sơ cũ trước năm 2025, du khách thường gặp tên hành chính cũ là huyện Lục Ngạn, tỉnh Bắc Giang. Hiện nay, theo sắp xếp hành chính từ năm 2025, xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành trên cơ sở Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền); do đó cách chuẩn nhất khi tự lái xe là lưu thẳng ghim tọa độ và tên điểm đến cụ thể.",
                    "4 điều cần biết ngay trong lần đầu tìm hiểu Lục Ngạn",
                    "Lục Ngạn đẹp suốt cả bốn mùa: Không chỉ có mùa vải thiều tháng 5–7 mà còn rộn ràng hoa vải tháng 3, mì Chũ nắng thu và thung lũng cam bưởi thu đông.\n"
                            + "Khoảng cách giữa các điểm quanh Chũ rất gần: Vườn vải Hồng Giang, Đền Hả, Bầu Tiên, làng nghề Thủ Dương và Khuôn Thần chỉ cách trung tâm 3–12 km.\n"
                            + "Khu vực vùng cao phía Bắc giàu bản sắc: Hồ Cấm Sơn và chợ phiên Tân Sơn cách trung tâm 30–35 km, thích hợp cho lịch 1 ngày dài hoặc cuối tuần 2N1Đ.\n"
                            + "Đối chiếu địa danh trên bản đồ trước khi đi: Kết hợp tên xã/thôn và tọa độ GPS trên mục Địa điểm để dẫn đường chính xác.",
                    "vuon-vai-luc-ngan,ho-khuon-than,den-ha-hong-giang,sinh-thai-bau-tien",
                    "vai-thieu,mi-chu,cam-luc-ngan",
                    "doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan",
                    10,
                    PublicationStatus.PUBLISHED
            ),
            new HomeTopicPage(
                    "FOUR_SEASONS_CALENDAR",
                    "hanh-trinh-bon-mua-luc-ngan",
                    "Chuyên đề 02 · Nhịp điệu 4 mùa",
                    "Đi Lục Ngạn cả bốn mùa: Từ hoa vải tháng 3 đến cam bưởi thu đông",
                    "Không chỉ có vài tuần vải chín tháng 6, Lục Ngạn đón khách quanh năm với lễ hội xuân, cao điểm mùa hạ, phên mì Chũ nắng thu và thung lũng cam vàng mùa đông.",
                    "vuon-hoa-vai-du-khach.webp",
                    "Toàn cảnh thung lũng hoa vải tháng 3 nở rộ dọc dòng suối Lục Ngạn",
                    "Mùa Xuân (Tháng 1 – 4): Lễ hội Đền Hả, Chợ Âm Dương, mùa hoa vải & mật ong tháng 3\n"
                            + "Mùa Hạ (Tháng 5 – 7): Vải chín sớm U Hồng – Thanh Hà (T5) & Vải thiều chính vụ (T6)\n"
                            + "Mùa Thu (Tháng 8 – 10): Mùa nắng đẹp phơi mì Chũ Thủ Dương, cắm trại hồ Khuôn Thần\n"
                            + "Mùa Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt, bưởi Tân Mộc & đặc sản Tết",
                    "Khám phá vòng tuần hoàn lễ hội, mùa hoa và mùa quả suốt 12 tháng",
                    "Nhiều du khách từng nghĩ Lục Ngạn chỉ nhộn nhịp trong khoảng ba tuần vải thiều chín rộ giữa tháng 6. Thực tế, vùng đất này vận hành như một bảo tàng nông nghiệp và lễ hội sống động suốt 12 tháng, mỗi quý mang một gam màu cảnh quan và hương vị đặc trưng.\n\n"
                            + "Tháng Giêng đến tháng Ba âm lịch là mùa du xuân tâm linh và giao duyên vùng cao: trẩy hội Đền Hả mùng 8 tháng Giêng, phiên chợ Âm Dương Chùa Am Vãi đêm mùng 1/3 âm lịch, nghe hát Sloong hao Tân Sơn và ngắm các sườn đồi phủ sắc hoa vải trắng gọi đàn ong về làm mật tinh khiết.\n\n"
                            + "Mùa Hạ (tháng 5–7) bước vào mùa quả ngọt biểu tượng với đợt vải chín sớm (U Hồng, Thanh Hà) từ giữa tháng 5 và cao điểm vải thiều chính vụ tháng 6, kết hợp giải nhiệt dưới rừng thông hồ Khuôn Thần hay lòng hồ Cấm Sơn. Sang Thu (tháng 8–10), tiết trời hanh khô mang đến con đường phên mì gạo Chũ trắng muốt ở Thủ Dương, rồi nhường chỗ cho Mùa Đông (tháng 11–1) rực sắc vàng cam bưởi vùng Tân Mộc – Quý Sơn.",
                    "4 cách chọn mùa ghé thăm Lục Ngạn hợp gu trải nghiệm",
                    "Yêu lễ hội văn hóa & mật ong mới quay: Chọn tháng 1–4 dương lịch (ghé Đền Hả, Chùa Am Vãi, Chợ phiên Tân Sơn).\n"
                            + "Mê chụp ảnh quả đỏ & tự tay cắt chùm tại gốc: Chọn giữa tháng 5 (vải chín sớm) hoặc giữa tháng 6 (chính vụ vải thiều).\n"
                            + "Thích thời tiết mát, nhiếp ảnh làng nghề & cắm trại: Chọn tháng 8–10 nắng hanh ghé Thủ Dương và hồ Khuôn Thần.\n"
                            + "Tìm cam bưởi ngọt & sắm quà cuối năm: Chọn tháng 11–1 tại các đồi cam Tân Mộc, Quý Sơn kết hợp mua mì Chũ, vải sấy.",
                    "vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang",
                    "mat-ong,vai-thieu,mi-chu,cam-luc-ngan",
                    "doc-lich-mua-vai-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai,chuan-bi-cho-chuyen-di-trong-ngay",
                    20,
                    PublicationStatus.PUBLISHED
            ),
            new HomeTopicPage(
                    "LYCHEE_SEASON_HIGHLIGHT",
                    "tam-diem-mua-vai-thieu",
                    "Chuyên đề 03 · Mùa quả biểu tượng",
                    "Vải thiều Lục Ngạn: Từ đất đồi sỏi cơm đến Chỉ dẫn địa lý Nhật Bản",
                    "Giải mã sức hút của thức quả mùa hạ: khung thu hoạch tháng 5–7, hai nhóm vải sớm và chính vụ, tiêu chuẩn VietGAP – GlobalGAP và cách ghé vườn đúng nhịp.",
                    "du-khach-vuon-vai.webp",
                    "Du khách Nhật Bản tham quan và nếm vải thiều tại vùng Chũ – Lục Ngạn",
                    "Khung mùa vụ: Tháng 5 – Đầu tháng 7 (Chính vụ thường rộ nhất trong tháng 6)\n"
                            + "Bảo hộ chất lượng: Chỉ dẫn địa lý Việt Nam (2008) & Nhật Bản số 107 (12/3/2021)\n"
                            + "Hai nhóm giống chính: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ\n"
                            + "Vùng vườn tiêu biểu: Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn & điểm Bầu Tiên",
                    "Hành trình đưa trái vải thiều vùng đồi trở thành thương hiệu quốc tế",
                    "Theo tư liệu của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều bén rễ tại vùng đất đồi sỏi cơm Lục Ngạn từ thập niên 1960 và phát triển mạnh từ đầu thập niên 1990. Chính nền đất sỏi thoát nước nhanh kết hợp hơi ẩm từ hồ Khuôn Thần và hồ Cấm Sơn đã giúp trái vải nơi đây tích tụ vị ngọt thanh dịu, cùi trắng ráo nước và hạt nhỏ.\n\n"
                            + "Quá trình canh tác chuẩn hóa theo VietGAP và GlobalGAP đã mang về cho vải thiều Lục Ngạn bằng bảo hộ Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là giấy chứng nhận bảo hộ Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF) ngày 12/3/2021 — đánh dấu cột mốc nông sản đặc sản Việt Nam chinh phục các thị trường khó tính.\n\n"
                            + "Khi đến vườn vào mùa hạ, bạn có thể quan sát trọn vẹn không khí lao động từ 05:30 sáng: bà con lên đồi cắt chùm, bó sọt, cân hàng và chọn lọc quả theo tiêu chuẩn. Để chuyến đi trọn vẹn, hãy xem trạng thái lịch công bố mới nhất trên trang Mùa vải chín và liên hệ trước nhà vườn về khu vực đang cho quả chín trong ngày.",
                    "5 nguyên tắc để một buổi tham quan mùa vải diễn ra suôn sẻ",
                    "Hỏi nhà vườn trước 1–2 ngày: Xác nhận khu cây đang chín (U Hồng hay chính vụ), giờ mở cổng và điểm đỗ xe.\n"
                            + "Đi vào khung giờ vàng 06:00 – 09:00 sáng: Thời tiết còn mát mẻ, ánh sáng đẹp và thấy trọn nhịp thu hái đầu ngày.\n"
                            + "Chuẩn bị giày bám tốt & mũ rộng vành: Đường đồi có độ dốc tự nhiên, nắng hè lên nhanh sau 9 giờ.\n"
                            + "Tuân thủ hướng dẫn khi hái thử: Cắt đúng phần cuống nhỏ mang chùm, không rung hay bẻ cành lớn của cây.\n"
                            + "Bảo quản vải tươi đúng cách: Giữ cuống cành 10–15 cm, lót giấy hút ẩm và giữ mát ở 4–8°C nếu đi xa.",
                    "vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than",
                    "vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong",
                    "chuan-bi-chuyen-tham-vuon-vai,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa",
                    30,
                    PublicationStatus.PUBLISHED
            ),
            new HomeTopicPage(
                    "SPECIALTIES_GIFT_HUB",
                    "he-sinh-thai-dac-san-va-qua-tang",
                    "Chuyên đề 04 · Sản vật & Làng nghề",
                    "Từ mì gạo Chũ Thủ Dương đến cam bưởi Tân Mộc, mật ong và vải sấy khô",
                    "Tổng hợp 8 đặc sản chủ lực theo từng mùa và cách nhận biết hàng chuẩn làng nghề, đọc nhãn xuất xứ và đóng gói mang đi xa.",
                    "mi-chu-trung-bay.webp",
                    "Trưng bày Mì gạo Chũ cùng cam, bưởi đặc sản vùng Lục Ngạn",
                    "Sản vật mùa hạ: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ\n"
                            + "Sản vật thu đông: Cam lòng vàng, cam ngọt & bưởi ngọt vùng Tân Mộc – Quý Sơn\n"
                            + "Đặc sản quanh năm: Mì gạo Chũ Thủ Dương, mật ong hoa vải, vải sấy khô & men lá Kiên Thành\n"
                            + "Ẩm thực vùng cao: Xôi ngũ sắc & bánh trứng kiến theo mùa tại chợ phiên Tân Sơn",
                    "Hệ sinh thái nông sản – làng nghề tạo nên món quà đậm chất Lục Ngạn",
                    "Sức hấp dẫn của đặc sản Lục Ngạn nằm ở sự tiếp nối quanh năm giữa cây ăn quả tươi và sản vật thủ công chế biến. Mỗi thức quà đều gắn với một vùng nguyên liệu hoặc một cộng đồng làm nghề cụ thể: vải thiều ở Hồng Giang – Quý Sơn, mì gạo Chũ từ gạo Bao Thai Hồng ở làng nghề Thủ Dương (Nam Dương), cam bưởi ngọt tại Tân Mộc và rượu men lá hay ẩm thực nếp cẩm từ vùng núi Kiên Thành – Tân Sơn.\n\n"
                            + "Với du khách ghé thăm ngoài mùa quả tươi, mì gạo Chũ dẻo dai không hàn the, mật ong hoa vải quay vào tháng 3 và vải thiều sấy khô nguyên cành hoặc tách long vẫn là bộ quà dễ mang đi xa với thời hạn bảo quản ổn định từ 6 đến 12 tháng.\n\n"
                            + "Khi chọn mua đặc sản tại cơ sở sản xuất hoặc hợp tác xã, hãy dành ít phút kiểm tra tên đơn vị sản xuất, ngày đóng gói, chứng nhận chất lượng (OCOP, VietGAP nếu có trên nhãn) và hỏi rõ hướng dẫn sơ chế hoặc bảo quản nhiệt độ để giữ trọn hương vị khi về nhà.",
                    "5 kinh nghiệm chọn mua và tách đóng gói quà mang về an toàn",
                    "Phân nhóm hành lý tươi và khô: Tách riêng hộp trái cây tươi giữ mát với túi mì gạo khô, lọ mật ong thủy tinh hoặc chai men lá.\n"
                            + "Kiểm tra bao bì & thông tin nguồn gốc: Xem rõ tên cơ sở/hợp tác xã, ngày sản xuất, hạn dùng trên nhãn sản phẩm.\n"
                            + "Ưu tiên mua vào cuối buổi tham quan: Đặc biệt với vải tươi, cam bưởi mới cắt tại vườn để tránh phơi nắng lâu trong xe.\n"
                            + "Chống va đập cho đồ dễ vỡ & dễ nát: Bọc chống sốc cho hũ mật ong và không xếp đồ nặng đè lên giỏ mì gạo hay thùng trái cây.\n"
                            + "Tra cứu trước thông tin bảo quản: Xem hồ sơ từng đặc sản trong mục Đặc sản để chọn đúng khẩu vị và cách chế biến.",
                    "lang-nghe-mi-chu,doi-cam-buoi-tan-moc,cho-phien-tan-son",
                    "mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan,mat-ong,vai-thieu-say-kho",
                    "chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa",
                    40,
                    PublicationStatus.PUBLISHED
            ),
            new HomeTopicPage(
                    "ECOTOURISM_AND_HERITAGE",
                    "du-lich-sinh-thai-va-di-san",
                    "Chuyên đề 05 · Thiên nhiên & Di sản",
                    "Hồ Khuôn Thần, hồ Cấm Sơn, Đền Hả, Chùa Am Vãi và chợ phiên vùng cao",
                    "Khám phá mặt hồ xanh rộng hàng nghìn hecta, rừng thông mát lành, các ngôi đền chùa gắn với hào khí Đông Bắc và phiên chợ vùng cao Tân Sơn.",
                    "ho-cam-son.webp",
                    "Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn",
                    "Hồ gần trung tâm: Hồ Khuôn Thần (~240 ha, 5 đảo thông, cách Chũ ~11 km)\n"
                            + "Hồ vùng núi phía Bắc: Hồ Cấm Sơn (>2.600 ha, quanh dãy núi Kẹm, cách Chũ ~30 km)\n"
                            + "Di tích lịch sử: Đền Hả (Quốc gia, thờ Vũ Thành) & Chùa Am Vãi (núi Huyền Đinh)\n"
                            + "Không gian văn hóa: Chợ phiên vùng cao Tân Sơn & điểm sinh thái Bầu Tiên",
                    "Kết nối mặt hồ xanh biếc với chiều sâu di tích và văn hóa vùng cao",
                    "Không chỉ là thủ phủ cây ăn quả, Lục Ngạn còn sở hữu những điểm dừng cảnh quan và di sản văn hóa đặc sắc. Ở cự ly gần, hồ Khuôn Thần nổi bật với mặt nước tĩnh lặng được bao bọc bởi đồi thông xanh, rất lý tưởng cho buổi dạo chơi buổi chiều sau khi thăm vườn vải hoặc làng nghề.\n\n"
                            + "Về phía Nam cầu Chũ là quần thể Chùa Am Vãi tọa lạc trên sườn núi Huyền Đinh nhìn ra thung lũng sông Lục Nam, còn ngay trung tâm Hồng Giang có Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc thời Trần. Cả hai di tích đều giữ được vẻ trang nghiêm cổ kính dưới bóng cây lâu năm.\n\n"
                            + "Hướng lên phía Bắc qua Sơn Hải là hồ Cấm Sơn rộng hơn 2.600 ha uốn quanh hàng chục hòn đảo lớn nhỏ và chợ phiên vùng cao Tân Sơn. Đây là nơi du khách có thể đi thuyền ngắm cảnh núi non trùng điệp, gặp gỡ đồng bào Tày, Nùng và thưởng thức nét sinh hoạt văn hóa truyền thống khó tìm ở vùng đồng bằng.",
                    "5 lưu ý khi tham quan vùng hồ, di tích và chợ phiên bản địa",
                    "Mặc áo phao đầy đủ khi đi thuyền hồ: Luôn kiểm tra áo phao và theo dõi dự báo thời tiết trước khi xuống bến tại Khuôn Thần, Cấm Sơn.\n"
                            + "Ăn mặc lịch sự tại nơi thờ tự: Giữ trang phục kín đáo, bước nhẹ nói khẽ khi chiêm bái Đền Hả và Chùa Am Vãi.\n"
                            + "Đến chợ phiên Tân Sơn vào sáng sớm: Phiên chợ thường họp nhộn nhịp nhất từ 06:00 đến 09:00 sáng.\n"
                            + "Không đốt lửa dưới rừng thông: Bảo vệ cảnh quan tự nhiên và an toàn phòng cháy rừng quanh hồ Khuôn Thần.\n"
                            + "Xin phép trước khi chụp ảnh chân dung: Tôn trọng không gian sinh hoạt và giao tiếp văn minh với bà con vùng cao.",
                    "ho-khuon-than,ho-cam-son,den-ha-hong-giang,chua-am-vai,cho-phien-tan-son",
                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong",
                    "tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,nhin-lai-quang-ba-mua-vai-2026",
                    50,
                    PublicationStatus.PUBLISHED
            ),
            new HomeTopicPage(
                    "TRIP_PLANNER_AND_ROUTES",
                    "len-ke-hoach-va-cung-duong-tu-di",
                    "Chuyên đề 06 · Lập kế hoạch tự túc",
                    "Từ Hà Nội đi Lục Ngạn: Khoảng cách, cung đường QL31 và 3 tuyến ghép thuận đường",
                    "Hướng dẫn chọn phương tiện qua cao tốc Hà Nội – Bắc Giang sang QL31, cách ghép cụm điểm đến nửa ngày – 1 ngày – 2N1Đ và danh sách kiểm tra trước giờ xuất phát.",
                    "doan-khach-vuon-vai.webp",
                    "Đoàn du khách trải nghiệm vườn vải chín đỏ tại xã Nam Dương, Lục Ngạn",
                    "Xuất phát từ Hà Nội: ~90 km (khoảng 1,5 – 2 giờ qua cao tốc + Quốc lộ 31)\n"
                            + "Tuyến 1 (Cụm Tây · Nửa/1 ngày): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần\n"
                            + "Tuyến 2 (Cụm Nam · Nửa/1 ngày): Làng nghề mì Chũ Thủ Dương ↔ Chùa Am Vãi ↔ Đồi cam Tân Mộc\n"
                            + "Tuyến 3 (Vùng cao · 2 ngày 1 đêm): Cụm trung tâm Chũ ↔ Chợ phiên Tân Sơn ↔ Hồ Cấm Sơn",
                    "Sắp xếp cung đường hợp lý để đi nhẹ nhàng và có nhiều thời gian trải nghiệm",
                    "Từ Hà Nội hoặc các tỉnh lân cận, trục di chuyển thuận tiện nhất tới Lục Ngạn là theo tuyến cao tốc Hà Nội – Bắc Giang (qua khu vực thành phố Bắc Giang cũ), sau đó rẽ sang Quốc lộ 31 hướng về khu vực trung tâm Chũ. Mặt đường QL31 rộng và thuận tiện cho xe máy, ô tô gia đình lẫn xe khách hợp đồng.\n\n"
                            + "Khi tới vùng Chũ, bí quyết để không mất sức chạy xe ngược chiều là ghép điểm đến theo cụm không gian. Nếu chọn hướng Tây Bắc cho một buổi hoặc trọn 1 ngày, bạn đi liền mạch qua vườn vải Hồng Giang – Bầu Tiên (3–6 km), rẽ vào Đền Hả rồi chạy thẳng lên rừng thông hồ Khuôn Thần (11 km). Nếu đi hướng Nam qua cầu Chũ, làng nghề mì Chũ Thủ Dương (3 km), Chùa Am Vãi và thung lũng cam bưởi Tân Mộc nằm gọn trên một trục rất thuận đường.\n\n"
                            + "Riêng tuyến lên hồ Cấm Sơn và chợ phiên Tân Sơn dài khoảng 30–35 km về phía Bắc với nhiều đoạn đèo dốc quanh co, phù hợp nhất khi đi sớm trong ngày hoặc dành trọn 2 ngày 1 đêm để có thêm thời gian nghỉ ngơi ven hồ.",
                    "5 bước hoàn thiện kế hoạch tự túc trước ngày lên đường",
                    "Chốt mùa & chọn 1 trong 3 cụm tuyến: Không cố ghép cả vùng cao Cấm Sơn lẫn vườn đồi phía Nam trong nửa ngày.\n"
                            + "Mở bản đồ trên trang Địa điểm: Xem ghim tọa độ cụ thể của từng điểm và lưu bản đồ ngoại tuyến nếu lên hồ Cấm Sơn.\n"
                            + "Gọi điện hoặc hỏi trước nơi đón tiếp: Xác nhận giờ mở cửa, tình trạng quả chín, lịch tráng mì hoặc thuyền hồ trước 1–2 ngày.\n"
                            + "Chủ động đổ xăng & chuẩn bị đồ dùng tại trung tâm Chũ: Đặc biệt trước khi rẽ vào các tuyến đèo dốc phía Bắc.\n"
                            + "Tham khảo thêm khung giờ trong Tour & Cẩm nang: Dùng trang Tour và Cẩm nang như bộ gợi ý thời lượng linh hoạt cho nhóm bạn hoặc gia đình.",
                    "vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu",
                    "vai-thieu,mi-chu,cam-luc-ngan",
                    "chuan-bi-cho-chuyen-di-trong-ngay,chuan-bi-chuyen-tham-vuon-vai,tu-vuon-vai-den-ho-khuon-than",
                    60,
                    PublicationStatus.PUBLISHED
            )
    );

    private HomeTopicDemo() {}
}
