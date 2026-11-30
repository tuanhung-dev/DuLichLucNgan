package vn.edu.lucngan.service;

import java.util.List;
import vn.edu.lucngan.dto.DestinationTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;

final class DestinationTopicDemo {
    static final List<DestinationTopicPage> PAGES = List.of(
            new DestinationTopicPage(
                    "LAKES_AND_NATURE",
                    "ho-nuoc-va-sinh-thai",
                    "Chuyên đề 01 · Hồ nước & Rừng thông",
                    "Hồ Khuôn Thần & Hồ Cấm Sơn: Hai mặt nước xanh giữa vùng đồi",
                    "So sánh trọn vẹn hai hồ sinh thái tiêu biểu của Lục Ngạn — từ không gian rừng thông, 5 đảo nổi dễ đi ở Khuôn Thần đến mặt hồ 2.600 ha kỳ vĩ vùng núi Kẹm Cấm Sơn.",
                    "ho-cam-son.webp",
                    "Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn",
                    "Hồ Khuôn Thần: Rộng ~240 ha · 5 đảo thông · Cách Chũ ~11 km (xã Kiên Lao)\n"
                            + "Hồ Cấm Sơn: Rộng >2.600 ha · Hàng chục đảo & núi Kẹm · Cách Chũ ~30 km\n"
                            + "Khung giờ đẹp: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều\n"
                            + "Hoạt động nổi bật: Đi thuyền lòng hồ, dạo rừng thông, cắm trại & ghé bản ven hồ",
                    "Chọn hồ Khuôn Thần dịu êm hay hồ Cấm Sơn hùng vĩ cho hành trình của bạn?",
                    "Bên cạnh những đồi vải và vườn cam trĩu quả, hệ thống hồ nước lớn chính là lá phổi xanh điều hòa tiểu khí hậu cho toàn vùng Lục Ngạn. Hai hồ lớn nhất là hồ Khuôn Thần và hồ Cấm Sơn, mỗi nơi mang một vẻ đẹp và nhịp trải nghiệm rất khác nhau.\n\n"
                            + "Hồ Khuôn Thần (xã Kiên Lao) chỉ cách thị trấn Chũ khoảng 11 km đường nhựa bằng phẳng, rộng chừng 240 ha với năm đảo thông nổi giữa mặt nước. Nhờ lối tiếp cận thuận tiện và bãi cỏ ven bờ rợp bóng thông, Khuôn Thần cực kỳ phù hợp cho gia đình có trẻ nhỏ, dã ngoại cuối tuần hoặc ghé nghỉ mát buổi chiều sau buổi sáng hái vải tại Hồng Giang.\n\n"
                            + "Trong khi đó, hồ Cấm Sơn nằm ở vùng núi phía bắc giáp ranh Lạng Sơn (cách thị trấn Chũ khoảng 30 km) sở hữu diện tích mặt nước rộng hơn 2.600 ha (mùa mưa lên tới 3.000 ha) uốn lượn quanh dãy núi Kẹm. Hàng chục đảo nhỏ cùng những bến thuyền mộc và nếp nhà sàn của đồng bào Tày, Nùng ven hồ mang đến không gian khoáng đạt cho hành trình nửa ngày đến 2 ngày 1 đêm.\n\n"
                            + "Ngoài hai hồ lớn, thung lũng Quý Sơn còn có điểm sinh thái Bầu Tiên — nơi kết hợp mặt hồ yên ả ngay giữa các triền vườn vải, cam, bưởi, rất tiện cho những chuyến đi ngắn tìm không gian xanh.",
                    "5 lưu ý an toàn và giữ cảnh quan khi tham quan vùng hồ",
                    "Kiểm tra thời tiết trước khi đi thuyền: Tránh ra giữa lòng hồ rộng vào thời điểm có gió mạnh hoặc mưa giông mùa hạ.\n"
                            + "Mặc áo phao đầy đủ: Luôn tuân thủ quy định an toàn khi lên thuyền tham quan tại Khuôn Thần và Cấm Sơn.\n"
                            + "Không đốt lửa dưới tán rừng thông: Giữ gìn phòng cháy rừng, đặc biệt trong mùa thu – đông hanh khô.\n"
                            + "Chuẩn bị áo khoác nhẹ khi đi sớm: Sáng sớm trên mặt hồ Cấm Sơn thường có sương mù và gió mát lạnh.\n"
                            + "Mang toàn bộ rác cá nhân về điểm tập kết: Giữ mặt nước và bãi cỏ ven hồ luôn sạch đẹp.",
                    "ho-khuon-than,ho-cam-son,sinh-thai-bau-tien",
                    "vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien",
                    "tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay",
                    10,
                    PublicationStatus.PUBLISHED
            ),
            new DestinationTopicPage(
                    "FRUIT_ORCHARDS",
                    "vuon-cay-an-qua-bon-mua",
                    "Chuyên đề 02 · Vườn cây & Sinh thái nông nghiệp",
                    "Từ vườn vải Hồng Giang – Bầu Tiên đến thung lũng cam bưởi Tân Mộc",
                    "Bản đồ các vùng vườn cây ăn quả mở đón khách theo mùa: sắc đỏ vải thiều tháng 5–7, không gian hồ – vườn bốn mùa ở Bầu Tiên và sắc vàng cam bưởi thu đông.",
                    "bau-tien-glamping.webp",
                    "Không gian hồ sinh thái Bầu Tiên giữa vùng cây ăn quả xã Quý Sơn",
                    "Mùa vải chín: Tháng 5 – Tháng 7 tại Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn\n"
                            + "Mùa cam bưởi: Tháng 9 – Tháng 1 tại Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải\n"
                            + "Mô hình kết hợp: Điểm sinh thái Bầu Tiên (thôn Đồng Giao, xã Quý Sơn)\n"
                            + "Khoảng cách từ Chũ: 3 – 12 km theo Quốc lộ 31 và đường liên xã",
                    "Nhịp bốn mùa thay sắc áo trên các triền đồi cây ăn quả Lục Ngạn",
                    "Địa hình đồi bát úp thoát nước tốt giúp Lục Ngạn trở thành vùng cây ăn quả trọng điểm suốt bốn mùa. Nếu ghé thăm đúng nhịp thu hoạch, bạn sẽ thấy những sườn đồi liên tục thay màu từ sắc hoa trắng tháng 3 sang sắc đỏ mùa vải tháng 5–7 rồi chuyển sang vàng cam rực rỡ cuối năm.\n\n"
                            + "Vào mùa hè, vùng trọng điểm vườn vải trải dài dọc Hồng Giang, Giáp Sơn, Quý Sơn và Phượng Sơn. Nhiều nhà vườn và hợp tác xã đã chỉnh trang lối đi bê tông, giữ tán cây vừa tầm và chuẩn bị khu vực đón khách trải nghiệm hái thử, chụp ảnh và thưởng thức vải tươi tại gốc.\n\n"
                            + "Từ tháng 9 đến tháng 1 dương lịch, tâm điểm lại chuyển về vùng Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải với những đồi bưởi ngọt, cam lòng vàng và cam đường Canh trĩu quả sà sát lối đi. Tiết trời thu đông hanh nắng rất dễ chịu để dạo vườn cả buổi sáng hoặc đầu giờ chiều.\n\n"
                            + "Nếu đi cùng gia đình có trẻ nhỏ và muốn một điểm dừng tích hợp nhiều loại cây ăn quả kèm mặt hồ xanh, điểm sinh thái Bầu Tiên (thôn Đồng Giao, Quý Sơn) là lựa chọn thuận tiện quanh năm.",
                    "5 việc cần làm trước khi ghé vườn cây ăn quả",
                    "Hỏi tình trạng quả chín trước 1–2 ngày: Mỗi khoảnh đồi chín lệch nhau vài ngày nên cần xác nhận vườn đang mở đón khách.\n"
                            + "Hỏi rõ chỗ đỗ xe & độ dốc lối đi: Đặc biệt quan trọng nếu đoàn có người cao tuổi hoặc đi xe 16–29 chỗ.\n"
                            + "Đi giày đế bám chống trượt: Đất đồi có thể hơi dốc hoặc ẩm sương vào sáng sớm.\n"
                            + "Cắt quả theo hướng dẫn chủ vườn: Không tự ý bẻ cành cấp hai, không rung cành làm rụng quả xanh.\n"
                            + "Đóng thùng giữ tươi nếu mua mang về: Nhờ nhà vườn tỉa gọn lá và xếp thùng thoáng khí.",
                    "vuon-vai-luc-ngan,sinh-thai-bau-tien,doi-cam-buoi-tan-moc",
                    "vai-thieu,vai-chin-som,cam-luc-ngan,buoi-ngot-luc-ngan",
                    "doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,nhin-lai-quang-ba-mua-vai-2026",
                    20,
                    PublicationStatus.PUBLISHED
            ),
            new DestinationTopicPage(
                    "CRAFT_VILLAGES",
                    "lang-nghe-thu-duong",
                    "Chuyên đề 03 · Làng nghề bên sông Lục Nam",
                    "Khám phá Làng nghề mì Chũ Thủ Dương và cung đường phía Nam cầu Chũ",
                    "Trải nghiệm nhịp lao động thủ công trăm năm tại thôn Thủ Dương, ngắm con đường phên mì phơi nắng và kết hợp leo đỉnh Am Vãi trong cùng một buổi.",
                    "mi-gao.webp",
                    "Những bó mì gạo khô trên mẹt tre tại làng nghề Thủ Dương",
                    "Vị trí làng nghề: Thôn Thủ Dương, xã Nam Dương (cách trung tâm Chũ ~3 km)\n"
                            + "Thời điểm đẹp nhất: Ngày nắng hanh ráo (đẹp nhất Thu – Đông, mở quanh năm)\n"
                            + "Khung giờ xem làm mì: 07:30 – 10:30 sáng & 13:30 – 16:30 chiều\n"
                            + "Điểm kết hợp sát cạnh: Chùa Am Vãi trên dãy Huyền Đinh (cùng trục xã Nam Dương)",
                    "Dạo bước giữa sắc trắng phên mì phơi nắng dọc thôn Thủ Dương",
                    "Chỉ cần qua cầu Chũ rẽ về hướng xã Nam Dương khoảng 3 km là du khách đã chạm tới thôn Thủ Dương — cái nôi trăm năm của thương hiệu mì gạo Chũ bên dòng sông Lục Nam. Khác với những điểm tham quan đóng khung, làng nghề là không gian sinh hoạt sống động của hàng trăm hộ gia đình giữ nghề qua nhiều thế hệ.\n\n"
                            + "Vào những ngày trời nắng ráo, đặc biệt từ mùa thu sang đông, khắp các khoảng sân, ngõ xóm và bãi đất thoáng dọc làng đều rực sáng những giàn phên nứa trải đầy lá bánh tráng trắng muốt. Hương thơm dịu của bột gạo Bao Thai Hồng mới tráng lan nhẹ trong nắng gió tạo nên ấn tượng rất riêng.\n\n"
                            + "Ghé thăm đúng nhịp sản xuất buổi sáng từ 07:30 đến 10:30, bạn có thể quan sát trọn vẹn công đoạn vo gạo, xay bột nước, tráng bánh trên nồi hơi, phơi phên rồi cuộn bánh thái thành từng sợi đều tăm tắp. Nhiều cơ sở cũng chia sẻ cách phân biệt mì trắng truyền thống với mì rau củ từ gấc, lá dứa, gạo lứt.\n\n"
                            + "Sau khi tìm hiểu nghề và chọn mua mì mới tại xưởng, bạn có thể chạy thẳng tiếp trục xã Nam Dương lên chân núi Huyền Đinh để chinh phục bậc đá Chùa Am Vãi và ngắm toàn cảnh thung lũng sông Lục Nam từ trên cao.",
                    "4 lưu ý thực tế khi tham quan cơ sở làm mì Chũ",
                    "Chọn ngày nắng ráo để đi: Những ngày mưa ẩm hầu hết các hộ sẽ tạm nghỉ tráng bánh và không phơi phên ngoài ngõ.\n"
                            + "Liên hệ trước nếu đi theo đoàn: Giúp cơ sở sắp xếp khu vực quan sát gọn gàng, không cản trở lối vận chuyển phên bánh.\n"
                            + "Giữ an toàn quanh khu vực nồi hơi: Khu tráng bánh có hơi nước nóng, cần đặc biệt chú ý khi đi cùng trẻ nhỏ.\n"
                            + "Không chạm tay vào phên bánh đang phơi: Giữ vệ sinh an toàn thực phẩm và tránh làm rách lá bánh đang se nắng.",
                    "lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang",
                    "mi-chu,vai-thieu-say-kho",
                    "ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua",
                    30,
                    PublicationStatus.PUBLISHED
            ),
            new DestinationTopicPage(
                    "HERITAGE_AND_SPIRITUAL",
                    "di-tich-den-ha-chua-am-vai",
                    "Chuyên đề 04 · Di tích lịch sử & Tâm linh",
                    "Hành trình di tích Lục Ngạn: Đền Hả linh thiêng & Chùa Am Vãi trên mây",
                    "Tìm hiểu dấu ấn phòng tuyến chống Tống thế kỷ XI tại Đền Hả Hồng Giang và nét cổ kính thời Lý – Trần cùng phiên chợ Âm Dương kỳ bí trên đỉnh núi Am Vãi.",
                    "den-ha.webp",
                    "Kiến trúc mái ngói cổ kính và sân Đền Từ Hả tại xã Hồng Giang, Lục Ngạn",
                    "Đền Hả (Hồng Giang): Di tích Quốc gia · Thờ danh tướng Vũ Thành & Thân Cảnh Phúc\n"
                            + "Lễ hội Đền Hả: Tổ chức vào mùng 8 tháng Giêng âm lịch hằng năm\n"
                            + "Chùa Am Vãi (Nam Dương): Xây từ thời Lý – Trần trên đỉnh núi thuộc dãy Huyền Đinh\n"
                            + "Hội Chợ Âm Dương: Đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch",
                    "Những dấu tích lịch sử trầm mặc giữa vùng cây trái trù phú",
                    "Không chỉ nổi tiếng với nông sản, Lục Ngạn còn lưu giữ chiều sâu lịch sử lâu đời gắn với công cuộc giữ nước và đời sống tâm linh vùng Đông Bắc. Hai điểm đến tiêu biểu nhất là Đền Hả ở xã Hồng Giang và Chùa Am Vãi trên đỉnh núi thuộc dãy Huyền Đinh.\n\n"
                            + "Nằm cách thị trấn Chũ chỉ khoảng 5 km về phía Tây ngay giữa vùng vải thiều Hồng Giang, Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia thờ Thân Cảnh Phúc và danh tướng Vũ Thành — những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt. Ngôi đền nép dưới tán cổ thụ xanh mát, rất phù hợp ghé chiêm bái kết hợp cùng buổi thăm vườn vải.\n\n"
                            + "Ở phía Nam cầu Chũ, Chùa Am Vãi tọa lạc trên đỉnh núi cao khoảng 10 km tính từ trung tâm thị trấn. Ngôi chùa được xây dựng từ thời Lý – Trần và gắn với nhiều tích cổ như dấu chân Phật trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên, mở ra tầm nhìn bao quát cả thung lũng sông Lục Nam.\n\n"
                            + "Đặc biệt vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch, chùa Am Vãi diễn ra phiên chợ Âm Dương độc đáo, nối tiếp nhịp hội xuân sau lễ hội rước kiệu Đền Hả mùng 8 tháng Giêng.",
                    "5 kinh nghiệm khi tham quan Đền Hả và leo núi Chùa Am Vãi",
                    "Trang phục trang nghiêm, gọn gàng: Lựa chọn quần áo lịch sự khi bước vào không gian thờ tự tại đền và chùa.\n"
                            + "Chuẩn bị giày thể thao khi lên Am Vãi: Đường lên chùa có đoạn bậc đá dốc cần giày bám tốt và mang theo nước lọc.\n"
                            + "Đi vào sáng sớm để săn mây trên đỉnh Am Vãi: Khoảng 06:30–08:30 không khí mát và tầm nhìn xuống thung lũng rất thoáng.\n"
                            + "Mang đèn pin & áo ấm nếu đi hội đêm: Dịp chợ Âm Dương đêm mùng 1/3 âm lịch trên đỉnh núi khá se lạnh.\n"
                            + "Ghép tuyến thuận đường theo hai bờ sông: Đền Hả hợp ghép cùng Hồng Giang – Khuôn Thần; Am Vãi hợp ghép cùng làng nghề mì Chũ.",
                    "den-ha-hong-giang,chua-am-vai,lang-nghe-mi-chu",
                    "mi-chu,vai-thieu,mat-ong",
                    "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chuan-bi-cho-chuyen-di-trong-ngay",
                    40,
                    PublicationStatus.PUBLISHED
            ),
            new DestinationTopicPage(
                    "HIGHLAND_CULTURE",
                    "cho-phien-va-van-hoa-vung-cao",
                    "Chuyên đề 05 · Văn hóa dân tộc & Chợ phiên",
                    "Chợ phiên Tân Sơn, hát Sloong hao & bản làng đồng bào vùng cao",
                    "Hành trình ngược lên vùng núi phía Bắc Lục Ngạn để hòa mình vào phiên chợ sáng Tày – Nùng, nghe dân ca giao duyên mùa xuân và nếp sống ven lòng hồ Cấm Sơn.",
                    "cho-phien-tan-son.webp",
                    "Hội hát đối đáp dân ca Sloong hao tại chợ xuân vùng cao Tân Sơn",
                    "Không gian văn hóa: Xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp, Kiên Thành\n"
                            + "Mùa hội đặc sắc: Tháng Giêng – Tháng 3 (Hội hát Sloong hao, hát Sli, Soọng Cô)\n"
                            + "Giờ họp chợ phiên: Rất sớm từ 06:00 – 10:30 sáng tại Tân Sơn\n"
                            + "Khoảng cách di chuyển: Cách trung tâm thị trấn Chũ ~30 – 35 km",
                    "Tìm về nhịp sống mộc mạc của đồng bào vùng cao phía Bắc Lục Ngạn",
                    "Vượt qua vùng đồi vườn trung tâm để đi chừng 30–35 km về phía Bắc là không gian núi rừng và bản làng của đồng bào Tày, Nùng, Sán Chí, Cao Lan ở các xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp. Đây là nơi lưu giữ đậm nét nhất bản sắc văn hóa phi vật thể và tập quán giao thương miền núi.\n\n"
                            + "Vào các buổi chợ phiên sáng sớm ở Tân Sơn, người dân từ các thôn bản gùi măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông cụ xuống chợ từ lúc sương núi còn giăng lối. Không khí mua bán mộc mạc xen lẫn tiếng trò chuyện râm ran bên những sạp hàng ẩm thực nóng hổi tạo nên bức tranh vùng cao đầy sức sống.\n\n"
                            + "Mùa xuân từ tháng Giêng đến tháng 3 là thời điểm rộn ràng nhất với Hội hát Sloong hao, hát Sli và Soọng Cô — nơi những làn điệu dân ca đối đáp giao duyên vang vọng qua các sườn đồi và thu hút đông đảo du khách phương xa.\n\n"
                            + "Vì quãng đường di chuyển qua đèo dốc quanh co và chợ họp rất sớm, du khách thường kết hợp chuyến đi Tân Sơn cùng trải nghiệm du thuyền hồ Cấm Sơn, nghỉ đêm tại bản hoặc thưởng thức rượu men lá Kiên Thành trong hành trình 1–2 ngày.",
                    "4 lưu ý văn hóa và thời gian khi ghé chợ phiên vùng cao",
                    "Xuất phát sớm trước 07:00 nếu đi từ Chũ: Chợ phiên Tân Sơn đông vui nhất từ 06:00–09:00 và thường tan nhanh sau 10:30.\n"
                            + "Kiểm tra lịch ngày phiên & hội xuân: Hỏi trước người dân hoặc đơn vị đón tiếp để đi đúng ngày họp chợ.\n"
                            + "Xin phép trước khi chụp ảnh chân dung: Tôn trọng đời sống riêng tư và trang phục truyền thống của bà con bản địa.\n"
                            + "Chủ động đổ xăng và đi tốc độ vừa phải: Tuyến đường đồi núi hướng Sơn Hải – Tân Sơn có nhiều khúc cua đẹp nhưng dốc.",
                    "cho-phien-tan-son,ho-cam-son",
                    "xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong",
                    "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay",
                    50,
                    PublicationStatus.PUBLISHED
            ),
            new DestinationTopicPage(
                    "ROUTES_AND_LOGISTICS",
                    "cung-duong-va-di-chuyen",
                    "Chuyên đề 06 · Cung đường, bản đồ & Lưu ý di chuyển",
                    "Cách ghép cụm điểm đến Lục Ngạn, xem tọa độ & kinh nghiệm di chuyển",
                    "Hướng dẫn chi tiết ba cụm tuyến không chạy vòng vèo từ thị trấn Chũ, cách tra địa chỉ hành chính hiện hành, đỗ xe và chuẩn bị trang phục cho từng địa hình.",
                    "ho-khuon-than-ben-thuyen.webp",
                    "Bến thuyền gỗ ven hồ Khuôn Thần giữa vùng đồi xanh Lục Ngạn",
                    "Cụm Tây & Trung tâm (3–11 km): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần\n"
                            + "Cụm Nam cầu Chũ (3–10 km): Làng nghề mì Chũ Thủ Dương ↔ Núi Chùa Am Vãi\n"
                            + "Cụm Đông Bắc vùng cao (30–35 km): Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn\n"
                            + "Lưu ý tra bản đồ: Dùng tọa độ cụ thể & địa chỉ xã Lục Ngạn (tỉnh Bắc Ninh từ 2025)",
                    "Thiết kế hành trình tự túc thông minh từ thị trấn Chũ theo 3 cụm không gian",
                    "Các điểm đến của Lục Ngạn phân bố rất rõ theo ba hướng xuất phát từ trung tâm Chũ và trục Quốc lộ 31. Nếu nắm được cấu trúc ba cụm này, bạn sẽ tiết kiệm hàng chục kilomet chạy xe vòng vèo và tận hưởng trọn vẹn từng khung giờ đẹp trong ngày.\n\n"
                            + "Cụm thứ nhất nằm ở phía Tây – Tây Bắc (chỉ cách Chũ 3–11 km đường nhựa bằng phẳng): buổi sáng ghé vườn vải Hồng Giang hoặc điểm sinh thái Bầu Tiên (Quý Sơn), rẽ vào chiêm bái Đền Hả ngay trên trục Hồng Giang, rồi chiều lên dạo rừng thông ven hồ Khuôn Thần ở Kiên Lao.\n\n"
                            + "Cụm thứ hai nằm ngay phía Nam cầu Chũ (cách 3–10 km): buổi sáng thăm làng nghề mì Chũ tại thôn Thủ Dương (xã Nam Dương) rồi tiếp tục đi lên chân núi Huyền Đinh để vãn cảnh Chùa Am Vãi vào buổi chiều mát.\n\n"
                            + "Cụm thứ ba là hành trình vùng cao phía Đông Bắc (30–35 km): hồ Cấm Sơn và chợ phiên Tân Sơn nên được tách thành chuyến đi riêng trọn ngày hoặc 2 ngày 1 đêm. Ngoài ra, khi tra cứu bản đồ điện tử hiện nay, lưu ý nhiều tài liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang) trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh — hãy dùng ghim tọa độ trên bản đồ khám phá của từng địa điểm để đi chính xác nhất.",
                    "6 bước chuẩn bị đường đi và phương tiện trước khi khởi hành",
                    "Mở bản đồ khám phá trên trang Địa điểm: Xem trước vị trí tương đối giữa các điểm và bấm mở tọa độ trên OpenStreetMap.\n"
                            + "Ưu tiên một cụm tuyến cho chuyến đi 1 ngày: Tránh gộp cả phía Nam (Am Vãi) với vùng cao phía Bắc (Cấm Sơn) trong cùng một buổi.\n"
                            + "Hỏi bãi đỗ xe với đoàn đi ô tô lớn: Xe 16–29 chỗ nên xác nhận trước điểm quay đầu với chủ vườn hoặc cơ sở làng nghề.\n"
                            + "Chuẩn bị 2 kiểu trang phục nếu ghép điểm: Giày bám tốt cho vườn đồi/Am Vãi và trang phục kín đáo khi vào Đền Hả, Chùa Am Vãi.\n"
                            + "Mang nước uống & phương án dự phòng thời tiết: Nếu gặp mưa mùa hạ, chuyển từ leo đồi sang thăm làng nghề mì Chũ hoặc nghỉ ven hồ.\n"
                            + "Lưu số điện thoại điểm đón trước khi vào vùng núi: Một số đoạn đường ven hồ Cấm Sơn sóng di động có thể chập chờn.",
                    "ho-khuon-than,vuon-vai-luc-ngan,lang-nghe-mi-chu,den-ha-hong-giang,ho-cam-son,cho-phien-tan-son",
                    "vai-thieu,mi-chu,cam-luc-ngan",
                    "chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha",
                    60,
                    PublicationStatus.PUBLISHED
            )
    );

    private DestinationTopicDemo() {}
}
