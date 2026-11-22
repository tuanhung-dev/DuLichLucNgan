package vn.edu.lucngan.dto;

import java.util.List;

public enum SeasonBlock {
    HERO("SEASON", "Ảnh bìa và giới thiệu", new PageContent("Trải nghiệm mùa vải chín",
            "Mỗi độ tháng 5 đến tháng 7, những triền đồi sỏi cơm Lục Ngạn lại bừng sắc đỏ rực rỡ của hàng triệu chùm vải chín. Hãy tìm hiểu lịch mùa vụ, vùng trồng tiêu biểu, trải nghiệm hái quả tại vườn và các sản vật đặc trưng trước khi khởi hành.")),
    PLANT("SEASON_PLANT", "Giai đoạn trồng", new PageContent("Chăm sóc cây trên nền đất đồi sỏi cơm",
            "Vải thiều được trồng men theo các triền đồi thoải hình mâm xôi để thoát nước tốt. Sau mỗi vụ thu hoạch, nhà vườn tiến hành đốn tỉa tạo tán thông thoáng, bón phân hữu cơ và giữ thảm cỏ tự nhiên giúp rễ cây bền sức suốt mùa khô.")),
    FRUIT("SEASON_FRUIT", "Giai đoạn ra hoa", new PageContent("Mùa hoa vải tháng 3 và hành trình nuôi quả",
            "Khoảng tháng 3 dương lịch, hoa vải nở trắng vàng phủ khắp sườn đồi và thu hút hàng vạn đàn ong về lấy mật hoa vải. Nhà vườn thực hiện khoanh vỏ, tỉa chồi non đúng thời điểm và theo dõi độ ẩm để chùm quả đậu sai, cùi phát triển dày và ngọt thanh.")),
    HARVEST("SEASON_HARVEST", "Giai đoạn thu hoạch", new PageContent("Thu hái lúc bình minh và đóng gói phân loại",
            "Khi vỏ quả chuyển đỏ thẫm, gai vải phẳng mịn là lúc thu hoạch bắt đầu từ 5–6 giờ sáng khi sương vừa tan để giữ quả tươi giòn. Chùm vải được cắt chọn lọc, tỉa gọn lá thừa, bó chùm theo trọng lượng và làm mát trước khi xuất vườn.")),
    PICK("SEASON_PICK", "Trải nghiệm hái vải", new PageContent("Tự tay cắt những chùm vải đỏ trên cành",
            "Hỏi trước chủ vườn khu cây đang vào độ chín đẹp và dụng cụ cắt chùm chuyên dụng. Đi theo lối bậc đồi được hướng dẫn, dùng kéo cắt phần cành nhỏ vừa đủ để không làm gãy cành cấp hai và bảo vệ tán cây cho mùa vụ năm sau.")),
    PHOTO("SEASON_PHOTO", "Trải nghiệm chụp ảnh", new PageContent("Ghi lại sắc đỏ mùa hạ giữa vườn đồi",
            "Ánh nắng xiên lúc 6:30–8:30 sáng hoặc 16:00–17:15 chiều giúp màu đỏ của chùm vải nổi bật trên nền lá xanh mà không gắt bóng. Luôn xin phép trước khi chụp ảnh bà con đang cân, bó vải và ưu tiên đứng nép gọn ở lối đi chính.")),
    TASTE("SEASON_TASTE", "Trải nghiệm thưởng thức", new PageContent("Nếm vải tươi tại gốc và chọn quà mang về",
            "Vị vải vừa hái vào buổi sớm có độ giòn nhẹ, ráo cùi và ngọt dịu đặc trưng nhờ hơi sương đêm đồi núi. Hãy hỏi nhà vườn phân biệt vải U Hồng chín sớm với vải thiều chính vụ, đồng thời nhờ đóng thùng xốp giữ mát nếu di chuyển đường dài.")),
    PREPARE("SEASON_PREPARE", "Lịch trình trước khi đi", new PageContent("Chuẩn bị kỹ trước khi khởi hành",
            "Kiểm tra khung mùa vụ thực tế và liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để hỏi giờ đón khách, tình trạng quả chín tại khu đón, lối đỗ xe và các chi phí trải nghiệm. Chuẩn bị giày đế bám tốt, mũ rộng vành và nước uống cá nhân.")),
    VISIT("SEASON_VISIT", "Lịch trình trong vườn", new PageContent("Dành trọn buổi sáng khám phá nhịp sống nhà vườn",
            "Có mặt tại vườn trước 8 giờ sáng để tránh nắng trưa và kịp xem không khí bà con cắt quả, gánh giỏ, bó chùm. Dành thời gian nghe chủ vườn kể chuyện chăm vải VietGAP, tự tay hái thử ở khu quy định và chụp ảnh dưới tán cây.")),
    FINISH("SEASON_FINISH", "Lịch trình cuối buổi", new PageContent("Chọn đặc sản địa phương và kết nối điểm lân cận",
            "Nhờ nhà vườn đóng gói vải cắt cuống gọn vào thùng thoáng khí hoặc túi giữ nhiệt trước khi ra về. Buổi chiều có thể nghỉ ăn trưa đặc sản gà đồi, mì Chũ rồi rẽ sang hồ Khuôn Thần hoặc Đền Hả để chuyến đi trọn vẹn mà không vội vã.")),
    WINDOW_OVERVIEW("SEASON_WINDOW_OVERVIEW", "Khung mùa vụ", new PageContent("Khung thu hoạch thường từ tháng 5 đến tháng 7",
            "Cổng thông tin du lịch Bắc Ninh giới thiệu khoảng tháng 5–7 dương lịch là mùa thu hoạch vải ở vùng Lục Ngạn. Trong khoảng này, từng giống và từng vườn có thể chín lệch nhau. Khi dự định ghé vườn, xem lịch công bố ở đầu trang và hỏi nhà vườn xem khu vực nào đang có quả chín.")),
    EARLY_FRUIT("SEASON_EARLY_FRUIT", "Vải chín sớm", new PageContent("Nhận biết đợt vải chín sớm",
            "Vải chín sớm được thu hái trước đợt vải thiều chính vụ. Vải U hồng là một giống được ghi nhận đang thu hoạch tại xã Lục Ngạn đầu tháng 6/2026. Nếu bạn muốn thử nhiều loại, hỏi tên giống, thời điểm cắt và xem nhà vườn có phục vụ nếm thử trong ngày hay không.")),
    MAIN_CROP("SEASON_MAIN_CROP", "Vải thiều chính vụ", new PageContent("Ghé vườn trong đợt chính vụ",
            "Vải thiều chính vụ là đợt đến sau nhóm vải chín sớm. Để thấy chùm quả trên cây, hãy hỏi vườn còn khu đang thu hái hay đã chuyển sang phân loại và đóng hàng. Nếu muốn mua nhiều, trao đổi trước số lượng và cách đóng gói để nhà vườn chuẩn bị.")),
    PLAN_BY_ORCHARD("SEASON_PLAN_BY_ORCHARD", "Xác nhận theo nhà vườn", new PageContent("Chốt ngày theo lịch đón khách của vườn",
            "Lịch mùa vụ cho biết khoảng thời gian trái chín. Giờ đón khách, khu vực tham quan và hoạt động trải nghiệm do từng nhà vườn sắp xếp. Khi liên hệ, cho biết ngày dự định ghé và số người, rồi xin định vị cổng vào cùng số liên lạc dùng trong ngày đi.")),
    LYCHEE_HISTORY("SEASON_LYCHEE_HISTORY", "Lịch sử vùng vải", new PageContent("Cây vải bén rễ qua nhiều thế hệ",
            "Tài liệu của Cục Sở hữu trí tuệ ghi nhận cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và phát triển mạnh từ đầu thập niên 1990. Ghé vườn là dịp hỏi gia đình đã trồng vải bao lâu, chăm cây thế nào sau vụ và vì sao các hàng cây được bố trí theo sườn đồi.")),
    LYCHEE_TERRAIN("SEASON_LYCHEE_TERRAIN", "Đất đồi và nước tưới", new PageContent("Điều kiện ở những vườn đồi",
            "Hồ sơ chỉ dẫn địa lý tại Nhật Bản mô tả vải Lục Ngạn được trồng trên địa hình đồi với đất có nhiều sỏi. Điều kiện này giúp nhà vườn điều tiết lượng nước đưa vào cây. Khi đi theo các lối giữa hàng vải, bạn có thể quan sát cách nhà vườn bố trí đường nước và chăm từng khoảnh đồi.")),
    LYCHEE_PROFILE("SEASON_LYCHEE_PROFILE", "Đặc trưng trái vải", new PageContent("Hương vị của trái vải chín",
            "Hồ sơ do Bộ Nông Lâm Ngư nghiệp Nhật Bản công bố nhấn mạnh độ ngọt và kích thước quả trong mô tả vải thiều Lục Ngạn. Nếu có trải nghiệm nếm tại vườn, hãy thử quả vừa cắt và hỏi người trồng về giống, độ chín và cách họ chọn chùm để thu hái.")),
    GI_RECOGNITION("SEASON_GI_RECOGNITION", "Chỉ dẫn địa lý", new PageContent("Tên gọi Vải thiều Lục Ngạn",
            "Vải thiều Lục Ngạn được cấp chứng nhận chỉ dẫn địa lý tại Việt Nam năm 2008. Bộ Nông Lâm Ngư nghiệp Nhật Bản ghi nhận sản phẩm với số đăng ký 107 ngày 12/3/2021. Khi tìm hiểu xuất xứ, có thể xem thông tin nhà sản xuất, vùng trồng và lô hàng ghi trên bao bì nếu có.")),
    ORCHARD_STANDARDS("SEASON_ORCHARD_STANDARDS", "Quy trình và mã vùng", new PageContent("Nhà vườn chuẩn bị cho thị trường",
            "Một số nhà vườn và hợp tác xã ở vùng vải áp dụng VietGAP hoặc GlobalGAP. Trong kế hoạch niên vụ 2026, xã Lục Ngạn cũng đề cập việc kiểm tra mã số vùng trồng, cơ sở đóng gói và truy xuất nguồn gốc. Nếu quan tâm đến chứng nhận, hỏi trực tiếp cơ sở về phạm vi áp dụng của lô vải đang bán.")),
    ADDRESS_NOTE("SEASON_ADDRESS_NOTE", "Địa chỉ vùng vải", new PageContent("Tra địa chỉ theo tên hiện hành",
            "Nhiều hồ sơ và bài du lịch trước đây dùng tên huyện Lục Ngạn, tỉnh Bắc Giang. Xã Lục Ngạn hiện thuộc tỉnh Bắc Ninh, được thành lập năm 2025 từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền. Khi lưu bản đồ, dùng địa chỉ hiện hành và ghim chính xác của nhà vườn hoặc điểm đến.")),
    HARVEST_MORNING("SEASON_HARVEST_MORNING", "Buổi sáng thu hoạch", new PageContent("Theo nhịp thu hái của nhà vườn",
            "Ghi nhận đầu vụ 2026 của cơ quan khuyến nông Bắc Ninh cho thấy việc hái, chở và cân vải nhộn nhịp từ sáng sớm. Nếu vườn có lịch hướng dẫn, có thể dành thời gian quan sát cách cắt chùm, lựa quả và xếp vào giỏ. Hỏi giờ đón khách trước khi lên lịch đi sớm.")),
    MARKET_ORCHARD("SEASON_MARKET_ORCHARD", "Mua ngay tại vườn", new PageContent("Từ tham quan đến chọn vải tại vườn",
            "Cổng du lịch Bắc Ninh ghi nhận mô hình nhà vườn, hợp tác xã và đơn vị lữ hành cùng tổ chức thăm vườn mùa quả chín. Khi muốn mua tại chỗ, hỏi giá theo cân, cách tính phần cành, hình thức đóng gói và giờ nhận hàng. Các hoạt động, mức phí và cách mua được xác nhận trực tiếp với nơi đón khách.")),
    VISIT_CHECKLIST("SEASON_VISIT_CHECKLIST", "Nội dung cần hỏi trước", new PageContent("Thông tin nên hỏi trước khi đi",
            "Xác nhận giờ đón, cổng vào, nơi đỗ xe, khoảng đi bộ và các khoản phí nếu có. Hỏi riêng việc hái thử, nếm quả, chụp ảnh và mua vải. Mang giày dễ đi, nước uống và đồ che nắng. Nếu trời mưa, liên hệ lại với vườn để chọn lối vào hoặc đổi buổi khi cần.")),
    GROUP_ACCESS("SEASON_GROUP_ACCESS", "Đi cùng gia đình", new PageContent("Chọn vườn phù hợp với cả nhóm",
            "Nếu đi cùng trẻ nhỏ hoặc người lớn tuổi, hỏi trước vườn có đường bằng, đoạn dốc, chỗ ngồi nghỉ và nhà vệ sinh hay không. Với đoàn lớn, xác nhận nơi đỗ xe và thời lượng tham quan. Dành thời gian di chuyển giữa các điểm và chọn một khu vực chính để cả nhóm dễ di chuyển cùng nhau.")),
    ORCHARD_ETIQUETTE("SEASON_ORCHARD_ETIQUETTE", "Ứng xử trong vườn", new PageContent("Tham quan cùng nhịp làm việc của vườn",
            "Đi theo lối nhà vườn hướng dẫn và dùng dụng cụ do người phụ trách cung cấp nếu có hoạt động hái vải. Xin phép trước khi chụp người làm vườn. Ưu tiên các lối đi bên cạnh khu cân và đóng hàng để người thu hoạch có chỗ làm việc, rồi mang rác cá nhân ra khỏi vườn.")),
    STOP_BAU_TIEN("SEASON_STOP_BAU_TIEN", "Điểm sinh thái Bầu Tiên", new PageContent("Bầu Tiên và không gian vườn quả",
            "Điểm sinh thái Bầu Tiên từng được giới thiệu trong tuyến du lịch vùng cây ăn quả, với cảnh quan vườn và hồ. Bạn có thể tìm hiểu nơi này khi muốn ghép một buổi ghé vườn với thời gian dạo chơi. Hỏi điểm đón khách về loại quả đang vào mùa, khu tham quan và giờ mở cửa ngày dự định đến.")),
    STOP_KHUON_THAN("SEASON_STOP_KHUON_THAN", "Hồ Khuôn Thần", new PageContent("Từ vườn vải đến hồ Khuôn Thần",
            "Cổng du lịch giới thiệu tuyến kết hợp vườn vải với hồ Khuôn Thần và chùa Am Vãi. Sau buổi ghé vườn, có thể dành một điểm dừng để ngắm mặt nước và sườn đồi. Kiểm tra điểm vào, nơi đỗ xe và thời gian di chuyển để sắp xếp thứ tự ghé hợp lý.")),
    STOP_CAM_SON("SEASON_STOP_CAM_SON", "Hồ Cấm Sơn", new PageContent("Dành thêm thời gian cho hồ Cấm Sơn",
            "Hồ Cấm Sơn xuất hiện trong các tuyến được giới thiệu cùng trải nghiệm vườn cây. Nếu muốn ghé hồ, dành một phần riêng trong lịch trình và xem trước lối tiếp cận từ vườn đã chọn. Khi quan tâm đến dịch vụ trên mặt nước, hỏi đơn vị đón khách về hoạt động đang mở và điều kiện trong ngày.")),
    STOP_MI_CHU("SEASON_STOP_MI_CHU", "Làng nghề mì Chũ", new PageContent("Kết hợp vùng vải với làng nghề mì Chũ",
            "Làng nghề mì Chũ nằm trong tuyến khảo sát du lịch vùng cây ăn quả của tỉnh. Sau khi ghé vườn vải, khách có thể tìm hiểu cách làm mì gạo và chọn một món khô mang về. Nếu muốn xem làm mì tại chỗ, hẹn trước với cơ sở để chọn thời điểm phù hợp.")),
    STOP_HERITAGE("SEASON_STOP_HERITAGE", "Điểm dừng văn hóa", new PageContent("Xen một điểm dừng văn hóa",
            "Các tuyến được cổng du lịch giới thiệu từng kết hợp hái vải với Đền Hả và làng nghề mì Chũ, hoặc với Chùa Am Vãi trên tuyến ghé hồ Khuôn Thần. Chọn một điểm phù hợp với thời gian của đoàn và kiểm tra đường đi, giờ tiếp khách trước khi xuất phát.")),
    FRESH_SELECTION("SEASON_FRESH_SELECTION", "Chọn vải tươi", new PageContent("Nhìn vỏ quả và hỏi thời điểm cắt",
            "Chọn quả còn nguyên vỏ, tránh quả nứt hoặc dập và hỏi thời điểm cắt chùm. Màu sắc có thể khác giữa các giống. Khi nhà vườn cho thử, nếm một quả sẽ giúp bạn chọn vị hợp khẩu vị. Rửa quả với nước sạch trước khi bóc vỏ và bỏ hạt khi ăn.")),
    READ_LABEL("SEASON_READ_LABEL", "Đọc nhãn và tem", new PageContent("Đối chiếu thông tin trên bao bì",
            "Với vải đóng hộp hoặc dán tem, xem tên cơ sở, địa chỉ sản xuất, ngày đóng gói và hướng dẫn bảo quản nếu có. Nếu bao bì có mã truy xuất, mở mã và đối chiếu thông tin lô hàng với nhãn đang cầm. Giữ nhãn hoặc thông tin liên hệ khi mua để biếu hoặc gửi đi xa.")),
    CARRY_HOME("SEASON_CARRY_HOME", "Đóng gói mang về", new PageContent("Giữ vải tươi trên đường về",
            "Hỏi nhà vườn cách đóng gói theo thời gian di chuyển. Đặt hộp ở vị trí mát, tránh nắng trực tiếp và tránh để hành lý nặng đè lên quả. Khi về, giữ phần vải chưa dùng ở nơi mát hoặc trong ngăn mát và ưu tiên thưởng thức sớm để quả giữ được độ tươi.")),
    LOCAL_GIFTS("SEASON_LOCAL_GIFTS", "Quà theo mùa", new PageContent("Quà từ mùa quả và mùa hoa",
            "Bên cạnh vải tươi, vùng Lục Ngạn có sản phẩm vải thiều sấy khô được giới thiệu từ Hợp tác xã Phì Điền. Cổng du lịch cũng ghi nhận nghề lấy mật trong mùa hoa vải. Khi chọn vải sấy, mật ong hoặc mì Chũ làm quà, xem tên cơ sở, thành phần và hạn dùng trên nhãn.")),
    RECAP_WINDOW("SEASON_2026_WINDOW", "Kế hoạch vụ 2026", new PageContent("Lịch thu hoạch dự kiến ở xã Lục Ngạn năm 2026",
            "Trong kế hoạch vụ 2026, xã Lục Ngạn dự kiến bắt đầu thu vải sớm khoảng 25/5. Vải chính vụ dự kiến bắt đầu khoảng 10/6 và kéo dài đến cuối tháng 6. Đây là mốc của niên vụ 2026. Lịch cho chuyến đi sắp tới được xem ở phần Khi nào nên đi? trên trang này.")),
    RECAP_SCALE("SEASON_2026_SCALE", "Số liệu vụ 2026", new PageContent("Quy mô niên vụ 2026 tại xã Lục Ngạn",
            "Theo thông tin xã Lục Ngạn công bố ngày 11/6/2026, diện tích vải của xã là 3.320 ha, sản lượng ước khoảng 10.000 tấn. Vải chín sớm chiếm khoảng 1.000 ha với 500 tấn dự kiến. Vải chính vụ chiếm khoảng 2.320 ha với 9.500 tấn dự kiến. Phạm vi số liệu là xã Lục Ngạn.")),
    RECAP_GARDENS("SEASON_2026_GARDENS", "Danh sách vườn đẹp 2026", new PageContent("143 vườn vải đẹp được công nhận trong đợt đầu",
            "Theo Quyết định 1165/QĐ-UBND được Cổng thông tin tỉnh Bắc Ninh đăng, đợt đầu năm 2026 có 143 vườn vải đẹp được công nhận tại 15 xã, phường của tỉnh. Danh sách năm 2026 giúp tìm hiểu các vùng trồng. Hãy liên hệ trực tiếp nơi muốn ghé để kiểm tra việc đón khách.")),
    RECAP_TOURISM("SEASON_2026_TOURISM", "Sự kiện du lịch 2026", new PageContent("Hoạt động quảng bá mùa vải tại Bầu Tiên",
            "Ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh tổ chức hội nghị kết nối và quảng bá du lịch mùa vải thiều tại điểm sinh thái Bầu Tiên. Đây là một dấu mốc của mùa 2026 để tìm hiểu cách nhà vườn, điểm đến và đơn vị du lịch phối hợp giới thiệu trải nghiệm trong vùng."));

    private final String key;
    private final String label;
    private final PageContent sample;

    SeasonBlock(String key, String label, PageContent sample) {
        this.key = key;
        this.label = label;
        this.sample = sample;
    }

    public static List<SeasonBlock> mainBlocks() {
        return List.of(HERO, PLANT, FRUIT, HARVEST, PICK, PHOTO, TASTE, PREPARE, VISIT, FINISH);
    }

    public String key() { return key; }
    public String label() { return label; }
    public PageContent sample() { return sample; }
}
