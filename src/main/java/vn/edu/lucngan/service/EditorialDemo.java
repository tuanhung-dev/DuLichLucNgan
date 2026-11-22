package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.List;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Content;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.entity.PublicationStatus;

final class EditorialDemo {
    private static final String CREDIT = "Ảnh minh họa của dự án";
    private static final LocalDateTime SAMPLE_DATE = LocalDateTime.of(2026, 11, 17, 0, 0);
    private static final String COMMUNITY_TITLE = "Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm";
    private static final String COMMUNITY_URL =
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html";

    private static final List<EditorialEntry> ARTICLES = List.of(
            article(1, "chuan-bi-chuyen-tham-vuon-vai", Topic.SEASON,
                    "Chuẩn bị cho chuyến thăm vườn vải",
                    "Những câu hỏi nên gửi nhà vườn trước khi chọn ngày đi và chuẩn bị cho cả nhóm.",
                    "Trước khi đi, hỏi nhà vườn về ngày có thể đón khách, tình trạng thu hoạch và hoạt động nào đang mở. Nếu đi cùng trẻ nhỏ hoặc người lớn tuổi, hỏi thêm về lối đi trong vườn và chỗ nghỉ.\n\n"
                            + "Chuẩn bị giày dễ đi, mũ và nước uống. Khi tới vườn, nghe hướng dẫn trước khi hái quả hoặc chụp ảnh. Thống nhất với người phụ trách về nơi tập trung và thời gian ra về.\n\n"
                            + "Xem trang Mùa vải chín để kiểm tra thông tin đang được công bố. Bạn có thể gửi thời gian dự kiến và số khách qua biểu mẫu đăng ký tham quan.",
                    "thu-hoach-vai.webp", "Người hái vải mang giỏ tre trong vườn", 10, true,
                    "vuon-vai-luc-ngan", "vai-thieu,vai-chin-som", null, null),
            article(2, "chuan-bi-cho-chuyen-di-trong-ngay", Topic.GUIDE,
                    "Gợi ý chuẩn bị cho chuyến đi trong ngày",
                    "Chọn điểm dừng, sắp xếp thời gian di chuyển và dành một khoảng nghỉ cho cả nhóm.",
                    "Chọn trước địa điểm chính rồi tính thời gian tới đó và quay về. Nếu kế hoạch có nhiều điểm dừng, dành một khoảng dự phòng để đổi thứ tự khi cần.\n\n"
                            + "Hỏi nơi tiếp đón về chỗ đỗ xe và khoảng cách phải đi bộ. Mang theo nước, đồ chống nắng và túi đựng rác cá nhân. Nếu trời mưa, kiểm tra lại điều kiện đường vào trước khi khởi hành.\n\n"
                            + "Danh sách Địa điểm và Tour trên website giúp bạn chọn phương án phù hợp với quỹ thời gian và số người.",
                    "doi-ho.webp", "Mặt hồ giữa các triền đồi xanh", 20, true,
                    "ho-khuon-than,den-ha-hong-giang", null, null, null),
            article(3, "chon-dac-san-lam-qua", Topic.GUIDE,
                    "Chọn đặc sản mang về làm quà",
                    "Cách chọn vải tươi và đọc thông tin bao bì khi mua mì gạo hoặc mật ong.",
                    "Với trái cây tươi, hỏi người bán về thời điểm thu hoạch và cách đóng gói phù hợp cho quãng đường về. Đặt giỏ ở vị trí thoáng và tránh để hành lý nặng đè lên quả.\n\n"
                            + "Với mì gạo hoặc mật ong đóng gói, xem nơi sản xuất, hạn dùng và cách bảo quản ghi trên nhãn. Nếu mua để tặng, ghi lại cách dùng hoặc thông tin liên hệ của người bán để người nhận tiện tra cứu.\n\n"
                            + "Xem danh mục Đặc sản để chọn những món bạn muốn tìm hiểu trong chuyến đi.",
                    "mi-gao.webp", "Mì gạo khô trên mẹt tre", 30, true,
                    "lang-nghe-mi-chu", "vai-thieu,mi-chu,mat-ong,cam-luc-ngan", null, null),
            article(4, "doc-lich-mua-vai-luc-ngan", Topic.SEASON,
                    "Đọc lịch mùa vải trước khi chọn ngày đi",
                    "Cách dùng khung mùa vụ, lịch công bố và thông tin riêng của nhà vườn để chọn buổi ghé phù hợp.",
                    "Cổng du lịch Bắc Ninh giới thiệu mùa thu hoạch ở vùng Lục Ngạn trong khoảng tháng 5 đến tháng 7. Vải chín sớm đến trước đợt chính vụ. Ngày chùm quả đạt độ chín có thể khác giữa các giống và các vườn, vì vậy hãy dùng khoảng tháng này để chọn thời gian dự kiến.\n\n"
                            + "Khi đã có vài ngày phù hợp, mở phần lịch công bố trên trang Mùa vải chín. Liên hệ với vườn bạn muốn ghé và hỏi vườn nào đang có quả chín, giờ đón khách và hoạt động nào mở trong ngày. Hãy nói trước nếu cả nhóm muốn hái thử, chụp ảnh hoặc mua nhiều vải mang về.\n\n"
                            + "Trước khi khởi hành, lưu ghim cổng vào và số liên lạc của nơi đón khách. Với nhóm có trẻ nhỏ hoặc người lớn tuổi, hỏi thêm về đoạn dốc, lối đi và chỗ nghỉ để chọn vườn phù hợp.",
                    "vuon-vai.webp", "Chùm vải chín nổi bật giữa những tán lá xanh", 15, true,
                    "vuon-vai-luc-ngan", "vai-chin-som,vai-thieu",
                    "Thông tin du lịch Bắc Ninh về mùa thu hoạch",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html"),
            article(5, "tu-vuon-vai-den-ho-khuon-than", Topic.GUIDE,
                    "Từ vườn vải đến hồ Khuôn Thần trong một ngày",
                    "Một gợi ý dành buổi đầu cho nhà vườn và phần còn lại cho cảnh quan ven hồ.",
                    "Các tuyến du lịch cộng đồng được giới thiệu ở vùng Lục Ngạn từng kết hợp trải nghiệm vườn vải với hồ Khuôn Thần. Khi tự lên lịch trong ngày, hãy chọn vườn làm điểm chính rồi dành thời gian cho một điểm dừng ven hồ.\n\n"
                            + "Ở vườn, dành thời gian nghe giới thiệu, quan sát thu hoạch và hỏi cách chọn vải mang về. Sau buổi ghé, nghỉ ăn trưa trước khi tiếp tục. Nếu muốn mua vải ở cuối hành trình, hỏi nhà vườn về giờ nhận hàng trước khi rời vườn.\n\n"
                            + "Chọn trước lối tiếp cận hồ và nơi đỗ xe phù hợp. Giữ thời gian dự phòng cho đường đi giữa hai điểm. Nếu thời tiết hoặc lối vào thay đổi, có thể rút chuyến đi về một buổi ở vườn và dời phần ngắm hồ sang dịp khác.",
                    "doi-ho.webp", "Ảnh minh họa mặt hồ giữa những triền đồi xanh", 40, false,
                    "vuon-vai-luc-ngan,ho-khuon-than", "vai-thieu,mat-ong",
                    COMMUNITY_TITLE, COMMUNITY_URL),
            article(6, "ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon", Topic.GUIDE,
                    "Ghé làng nghề mì Chũ sau buổi thăm vườn",
                    "Cách kết hợp một điểm dừng làng nghề với chuyến đi mùa vải và chọn mì gạo làm quà.",
                    "Trong các tuyến trải nghiệm được giới thiệu ở Lục Ngạn, có hành trình kết hợp hái vải với làng nghề mì Chũ. Đây là cách dành thêm thời gian tìm hiểu một sản vật địa phương sau khi thăm vườn.\n\n"
                            + "Nếu muốn gặp người làm mì, liên hệ cơ sở trước để hỏi công đoạn có thể quan sát trong buổi ghé. Chuẩn bị vài câu hỏi về gạo làm mì, cách tạo sợi và cách dùng. Khi cơ sở đang làm việc, hãy đi theo khu vực được hướng dẫn và xin phép trước khi chụp ảnh.\n\n"
                            + "Nếu mua mì khô mang về, xem tên cơ sở, trọng lượng, ngày sản xuất và hướng dẫn chế biến trên bao bì. Có thể chọn gói nhỏ nếu người nhận muốn thử nấu một bữa trước.",
                    "mi-gao.webp", "Những bó mì gạo khô đặt trên mẹt tre", 50, false,
                    "lang-nghe-mi-chu,chua-am-vai", "mi-chu",
                    COMMUNITY_TITLE, COMMUNITY_URL),
            article(7, "mot-buoi-theo-nhip-thu-hoach-vai", Topic.SEASON,
                    "Một buổi theo nhịp thu hoạch vải",
                    "Gợi ý quan sát những công việc từ cắt chùm, gom giỏ đến cân quả trong chuyến ghé nhà vườn.",
                    "Trong các ghi chép về trải nghiệm mùa vải ở Lục Ngạn, hái quả tại vườn là một phần của hành trình. Khi đặt lịch, hỏi nhà vườn hôm đó có thu hái và sắp xếp cho khách quan sát ở khu nào.\n\n"
                            + "Trong vườn, có thể bắt đầu bằng việc nghe giải thích cách nhận biết chùm đã chín. Sau đó xem người thu hoạch cắt chùm, gom quả và đem cân. Khi gặp khu đóng hàng, quan sát từ chỗ được hướng dẫn để người làm vườn có đủ lối di chuyển.\n\n"
                            + "Nếu được tham gia hái thử, dùng dụng cụ và thao tác theo hướng dẫn của nhà vườn. Khi chụp ảnh, xin phép người có mặt trong khung hình. Dành vài phút cuối buổi để hỏi cách đóng gói theo quãng đường về.",
                    "thu-hoach-vai.webp", "Người làm vườn thu hái vải trên cành", 60, false,
                    "vuon-vai-luc-ngan", "vai-thieu",
                    "Thông tin du lịch Bắc Ninh về trải nghiệm hái vải",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html"),
            article(8, "nhin-lai-quang-ba-mua-vai-2026", Topic.NEWS,
                    "Nhìn lại hoạt động quảng bá mùa vải năm 2026",
                    "Một ghi chép về hoạt động kết nối nhà vườn, điểm đến và đơn vị lữ hành tại Bầu Tiên.",
                    "Ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh tổ chức hội nghị xúc tiến du lịch mùa vải tại điểm sinh thái Bầu Tiên. Đại diện các điểm du lịch, doanh nghiệp lữ hành và các đơn vị liên quan tham gia chương trình.\n\n"
                            + "Sự kiện cho thấy một hướng xây dựng chuyến đi quanh mùa quả chín. Một buổi ở vườn có thể kết hợp với hoạt động tìm hiểu thu hoạch, xem cảnh quan hoặc ghé nơi làm đặc sản khi các điểm đón khách có lịch phù hợp.\n\n"
                            + "Để đọc thêm các dữ liệu thuộc năm 2026, mở mục Niên vụ 2026 trong Cẩm nang mùa vải. Khi chọn ngày cho chuyến đi mới, xem lịch công bố và giờ đón của từng điểm.",
                    "gioi-thieu-luc-ngan.webp", "Ảnh minh họa thung lũng vườn cây nhìn từ trên cao", 70, false,
                    "sinh-thai-bau-tien,vuon-vai-luc-ngan", "vai-thieu,vai-thieu-say-kho",
                    "Sở Văn hóa, Thể thao và Du lịch Bắc Ninh về hội nghị tại Bầu Tiên",
                    "https://svhttdl.bacninh.gov.vn/news/-/details/188850/hiep-hoi-du-lich-tinh-bac-ninh-to-chuc-hoi-nghi-ket-noi-xuc-tien-quang-ba-du-lich-mua-vai-thieu-tinh-nam-2026-126210402"),
            article(9, "hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan", Topic.SEASON,
                    "Hành trình Chỉ dẫn địa lý của vải thiều Lục Ngạn",
                    "Từ những gốc vải đầu tiên thập niên 1960 trên đất đồi sỏi cơm đến chứng nhận Chỉ dẫn địa lý tại Việt Nam và Nhật Bản.",
                    "Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và mở rộng mạnh mẽ từ đầu thập niên 1990. Qua nhiều thế hệ nông dân bền bỉ chọn lọc kỹ thuật tỉa tán, khoanh vỏ và giữ ẩm đất đồi, trái vải nơi đây đã trở thành nông sản biểu tượng mỗi mùa hè.\n\n"
                            + "Điểm làm nên chất lượng khác biệt của vải thiều Lục Ngạn là nền đất đồi sỏi cơm thoát nước nhanh kết hợp cùng tiểu khí hậu điều hòa từ hồ Cấm Sơn và hồ Khuôn Thần. Nhờ đó, chùm vải chín có vỏ mỏng đỏ tươi, gai vỏ phẳng mịn, cùi trắng ráo nước, hạt nhỏ và vị ngọt thanh dịu không gắt.\n\n"
                            + "Năm 2008, vải thiều Lục Ngạn được bảo hộ Chỉ dẫn địa lý tại Việt Nam. Đến ngày 12/3/2021, Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) tiếp tục cấp bằng bảo hộ Chỉ dẫn địa lý theo hồ sơ đăng ký số 107. Khi ghé vườn hoặc chọn mua sản vật, du khách có thể tìm hiểu thêm quy trình VietGAP, GlobalGAP và mã số vùng trồng trên bao bì để yên tâm về xuất xứ.",
                    "vuon-vai.webp", "Chùm vải thiều chín đỏ trên sườn đồi Lục Ngạn", 80, false,
                    "vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son", "vai-thieu,vai-chin-som,mat-ong",
                    "Cục Sở hữu trí tuệ Việt Nam về Chỉ dẫn địa lý vải thiều Lục Ngạn",
                    "https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam"),
            article(10, "bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa", Topic.GUIDE,
                    "Bí quyết chọn và bảo quản vải thiều tươi mang đi xa",
                    "Cách nhìn gai vỏ, chọn cành cắt buổi sáng và kỹ thuật đóng thùng xốp giữ vải tươi giòn từ 5 đến 7 ngày.",
                    "Để chọn được chùm vải ngon ngay tại vườn, hãy quan sát phần gai trên vỏ quả: quả chín đều đạt chuẩn có gai phẳng, thưa và mịn tay, sắc vỏ đỏ tươi hoặc đỏ thẫm tự nhiên, không bị nứt vỏ hay thâm ướt ở đầu cuống. Nên ưu tiên những bó vải vừa cắt trong buổi sáng sớm khi lá còn xanh và cuống cành còn dẻo.\n\n"
                            + "Khi cần vận chuyển đường dài trên 4 tiếng bằng ô tô hoặc gửi quà đi tỉnh xa, hãy nhờ nhà vườn cắt chừa đoạn cuống cành dài khoảng 10–15 cm và tỉa bớt lá già. Xếp vải gọn vào thùng xốp hoặc hộp carton thoáng có lót giấy thấm ẩm ở đáy và thành thùng. Nếu dùng túi đá gel giữ lạnh, luôn bọc giấy cách nhiệt ở ngăn riêng để tránh đá chạm trực tiếp làm thâm vỏ quả.\n\n"
                            + "Về tới nhà, bỏ vải ra khỏi túi kín hơi, cắt rời từng quả còn lại một đoạn cuống ngắn khoảng 1 cm rồi xếp vào hộp lót giấy ăn khô đặt trong ngăn mát tủ lạnh ở nhiệt độ 4–8°C. Cách này giúp giữ được độ giòn, ráo cùi và hương ngọt dịu từ 5 đến 7 ngày; nếu muốn gửi quà xa hơn, bạn có thể chọn thêm vải thiều sấy khô, mật ong hoa vải hoặc mì gạo Chũ.",
                    "ro-vai.webp", "Rổ vải thiều tươi chín đỏ mới hái tại vườn", 90, false,
                    "vuon-vai-luc-ngan,lang-nghe-mi-chu", "vai-thieu,vai-chin-som,vai-thieu-say-kho",
                    "Thông tin du lịch Bắc Ninh về trải nghiệm hái vải",
                    "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html"),
            article(11, "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha", Topic.GUIDE,
                    "Kết hợp hái vải tại vườn với Đền Hả và hồ Cấm Sơn",
                    "Gợi ý phân bổ thời gian hợp lý giữa vườn vải Hồng Giang, di tích Đền Hả và hành trình ngắm mặt hồ rộng lớn phía Bắc.",
                    "Nếu muốn chuyến đi mùa vải có đủ trải nghiệm nông nghiệp, di tích lịch sử và cảnh quan sông nước, bạn nên chia lịch trình theo cụm không gian thay vì di chuyển dàn trải. Buổi sáng từ 06:00 đến 09:30 là khung giờ lý tưởng nhất để vào các nhà vườn ở Hồng Giang, Quý Sơn hoặc điểm sinh thái Bầu Tiên khi tiết trời mát và bà con đang thu hoạch.\n\n"
                            + "Ngay sau buổi thăm vườn, chỉ mất khoảng 10 phút di chuyển trong khu vực Hồng Giang để ghé chiêm bái Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc. Không gian cổ kính dưới tán cây xanh là điểm dừng nghỉ rất dễ chịu trước bữa trưa với gà đồi và mì gạo Chũ.\n\n"
                            + "Với hồ Cấm Sơn nằm cách trung tâm Chũ khoảng 30–35 km về phía Bắc, mặt nước rộng hơn 2.600 ha cùng những đảo nhỏ và bản làng ven hồ phù hợp nhất cho buổi chiều thư thả hoặc chuyến đi 2 ngày 1 đêm kết hợp chợ phiên Tân Sơn. Trước khi khởi hành, hãy kiểm tra thời tiết và xác nhận trước dịch vụ thuyền hồ để chủ động thời gian quay về.",
                    "doi-ho.webp", "Mặt hồ xanh trong giữa các triền đồi cây ăn quả", 100, false,
                    "vuon-vai-luc-ngan,den-ha-hong-giang,ho-cam-son,ho-khuon-than", "vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien",
                    COMMUNITY_TITLE, COMMUNITY_URL)
    );

    private static final List<EditorialEntry> GALLERY = List.of(
            sample(1, Module.GALLERY, "vuon-vai-vao-mua", Topic.SEASON,
                    "Vườn vải vào mùa",
                    "Những chùm vải chín đỏ giữa tán lá xanh.",
                    "",
                    "vuon-vai.webp", "Chùm vải đỏ trên tán cây trong vườn", 10, true),
            sample(2, Module.GALLERY, "mat-ho-giua-doi", Topic.LANDSCAPE,
                    "Mặt hồ giữa đồi",
                    "Mặt hồ phẳng lặng, bao quanh là các triền đồi.",
                    "",
                    "doi-ho.webp", "Mặt hồ giữa các triền đồi xanh", 20, true),
            sample(3, Module.GALLERY, "mi-gao-tren-met-tre", Topic.SPECIALTY,
                    "Mì gạo trên mẹt tre",
                    "Mì gạo khô được xếp thành từng bó.",
                    "",
                    "mi-gao.webp", "Sợi mì gạo khô xếp thành bó trên mẹt tre", 30, true),
            sample(4, Module.GALLERY, "ro-vai-tuoi", Topic.SPECIALTY,
                    "Rổ vải tươi",
                    "Vải tươi được đặt trong một rổ tre.",
                    "",
                    "ro-vai.webp", "Quả vải đỏ tươi đựng trong rổ tre", 40, false),
            sample(5, Module.GALLERY, "thu-hoach-vai-tai-vuon", Topic.SEASON,
                    "Thu hoạch vải tại vườn",
                    "Một khoảnh khắc thu hái dưới tán cây, khi người làm vườn đưa tay tới chùm quả đã chín.",
                    "",
                    "thu-hoach-vai.webp", "Người làm vườn thu hái vải đỏ trên cành", 15, false),
            sample(6, Module.GALLERY, "thung-lung-vuon-qua", Topic.LANDSCAPE,
                    "Thung lũng vườn quả",
                    "Góc nhìn rộng trên các hàng cây ăn quả và triền đồi xanh.",
                    "",
                    "gioi-thieu-luc-ngan.webp", "Những hàng cây ăn quả trải qua thung lũng và sườn đồi", 25, false),
            sample(7, Module.GALLERY, "cam-trong-gio", Topic.SPECIALTY,
                    "Cam trong giỏ mây",
                    "Những quả cam chín đặt trong giỏ, gợi một món quà khác từ vùng cây ăn quả.",
                    "",
                    "cam.webp", "Cam chín xếp trong giỏ mây", 50, false),
            sample(8, Module.GALLERY, "mat-ong-ben-hoa", Topic.SPECIALTY,
                    "Mật ong bên cành hoa",
                    "Hũ mật màu hổ phách được đặt cạnh hoa trong khung ảnh giới thiệu đặc sản.",
                    "",
                    "mat-ong.webp", "Hũ mật ong màu vàng bên những bông hoa nhỏ", 60, false)
    );

    private EditorialDemo() {}

    static List<EditorialEntry> entries(Module module) {
        return module == Module.ARTICLE ? ARTICLES : GALLERY;
    }

    private static EditorialEntry article(long id, String slug, Topic topic,
                                          String title, String summary, String body,
                                          String image, String alt, int position, boolean featured,
                                          String linkedDestinations, String linkedSpecialties,
                                          String sourceTitle, String sourceUrl) {
        var content = new Content(title, topic, summary, body, null, image, alt, CREDIT, featured, position,
                linkedDestinations, linkedSpecialties, sourceTitle, sourceUrl);
        return new EditorialEntry(id, Module.ARTICLE, slug, content, PublicationStatus.PUBLISHED, null, 0,
                SAMPLE_DATE, SAMPLE_DATE);
    }

    private static EditorialEntry sample(long id, Module module, String slug, Topic topic,
                                         String title, String summary, String body,
                                         String image, String alt, int position, boolean featured) {
        var content = new Content(title, topic, summary, body, null, image, alt, CREDIT, featured, position);
        return new EditorialEntry(id, module, slug, content, PublicationStatus.PUBLISHED, null, 0,
                SAMPLE_DATE, SAMPLE_DATE);
    }
}
