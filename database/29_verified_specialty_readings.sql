USE [DuLichLucNgan];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'DuLichLucNgan' OR COL_LENGTH(N'dbo.Specialties', N'story') IS NULL
   OR OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
    THROW 51029, N'Chọn DuLichLucNgan và chạy lần lượt các script đến 28 trước khi nâng cấp bài đọc.', 1;

/* Mỗi dấu SHA-256 đối chiếu nguyên cụm văn bản của bản mẫu 17/28 hoặc 24.
   Mỗi giá trị được nối từ độ dài UTF-16 theo byte, dấu hai chấm và nội dung.
   NULL có tiền tố riêng. Cách này giữ nguyên cả bản sửa dấu tiếng Việt hoặc khoảng trắng.
   Chỉ cập nhật câu chữ. Slug, ảnh, giá, liên kết, thứ tự và trạng thái công bố do quản trị giữ. */
DECLARE @changed TABLE (module VARCHAR(10), slug VARCHAR(100) COLLATE Latin1_General_100_BIN2, PRIMARY KEY (module, slug));
BEGIN TRANSACTION;

DECLARE @products TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY,
    release_a BINARY(32), release_b BINARY(32), reviewed BINARY(32),
    origin NVARCHAR(MAX) NULL,
    summary NVARCHAR(MAX) NULL,
    description NVARCHAR(MAX) NULL,
    certification NVARCHAR(MAX) NULL,
    season_window NVARCHAR(MAX) NULL,
    harvest_months NVARCHAR(MAX) NULL,
    story NVARCHAR(MAX) NULL,
    characteristics NVARCHAR(MAX) NULL,
    process_steps NVARCHAR(MAX) NULL,
    culinary_uses NVARCHAR(MAX) NULL,
    storage_guide NVARCHAR(MAX) NULL
);

INSERT INTO @products (slug, release_a, release_b, reviewed, origin, summary, description, certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide)
VALUES
    ('vai-thieu',
        0x1F38AA5EBB242BFCB32908FA97FB194AACA904EC85738528B6E1D55C18AA3A3E, 0x762F3884DDC1295B56B5653A3DCA06FB580F0632BCB8AA7B57A793200CD03607, 0xCC1327F0EE85101F5587C2A554B1FD3D6A1616B8289B38BE26189EFE7C73BE50,
        N'Vùng sản xuất vải thiều mang chỉ dẫn địa lý Lục Ngạn',
        N'Vỏ, cùi và hạt kể ba chi tiết về quả vải vùng đồi. Hồ sơ chỉ dẫn địa lý còn cho biết tên Lục Ngạn gắn với vùng sản xuất như thế nào.',
        N'Xin phép người trồng trước khi hái hoặc chụp ảnh trong vườn.',
        N'Chỉ dẫn địa lý Lục Ngạn',
        N'Tháng 5 đến tháng 7 dương lịch theo hồ sơ chỉ dẫn địa lý',
        N'5,6,7',
        N'Cầm quả chín trong tay, hãy nhìn dáng tròn và lớp vỏ đỏ trước khi bóc. Tài liệu của Cục Sở hữu trí tuệ mô tả vải thiều Lục Ngạn có vỏ mỏng, cùi dày, hạt nhỏ và vị ngọt đậm. Tách đôi một quả là cách dễ nhất để hình dung phần cùi chiếm bao nhiêu chỗ quanh hạt.' + NCHAR(10) + N'' + NCHAR(10) + N'Tên vùng trồng đi cùng quả vải ra nước ngoài. Trong sổ đăng ký của Nhật Bản, vải thiều Lục Ngạn có hồ sơ số 107. Mở hồ sơ, người đọc có thể xem tên sản phẩm và vùng sản xuất được ghi nhận. Khi chọn một hộp quả ở cửa hàng, nơi trồng của lô hàng vẫn là thông tin cần xem riêng trên nhãn.' + NCHAR(10) + N'' + NCHAR(10) + N'Tài liệu chỉ dẫn địa lý ghi mùa thu hoạch từ tháng 5 đến tháng 7 dương lịch. Đó là khoảng thời gian của vùng. Nếu muốn đứng dưới một cây đang chín quả, hãy xem lịch mùa vải đã công bố trên website rồi hỏi vườn mình định ghé về lứa quả đang hái.',
        N'Quan sát dáng quả và lớp cùi khi được mời nếm. Muốn biết nguồn gốc của chùm đang mua, hỏi tên nhà vườn hoặc xem thông tin lô hàng.',
        NULL,
        N'Bóc vỏ, tách hạt rồi nếm cùi tươi. Nếu có cả vải đầu vụ và chính vụ, thử riêng từng loại để nhớ hương vị mình thích.',
        N'Nếu mua mang đi, cho người bán biết thời gian di chuyển để chọn quy cách đóng gói phù hợp. Không đặt đồ nặng lên chùm quả.'),
    ('mi-chu',
        0x08DFB1E0DF5688ECF0B87E47741EC7A600B668F0228496BE4EDF0ED2D04F0FBF, 0x938A7AA8B748F46278043164CCE7ADD3B8E1ACEB5C8523E4A4A3743FD2A8CAF3, 0xD1D1D23973F6AA3AEF53573C40D40EEC65803F430C6EBD2D1D52A4CED8C034DE,
        N'Làng nghề Thủ Dương, vùng Chũ',
        N'Trước khi thành sợi, mì Chũ là một tấm bánh gạo mỏng. Theo dấu tấm bánh từ lúc tráng đến lúc phơi để hiểu nghề làm mì ở Thủ Dương.',
        N'Nếu ghé làng nghề để xem phơi hoặc tráng bánh, nên hỏi trước công đoạn nào diễn ra vào buổi bạn đến.',
        NULL,
        N'Có thể tìm hiểu nghề làm mì quanh năm',
        NULL,
        N'Ở Thủ Dương, người thợ bắt đầu một mẻ mì từ gạo. Bài viết của Báo Nhân Dân ghi lại cách họ ngâm gạo Bao Thai Hồng, xay bột rồi tráng thành những tấm bánh mỏng. Khi nhìn một bó mì khô, thử hình dung các sợi từng nằm cạnh nhau trong cùng một tấm bánh.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong phóng sự ảnh tại Hợp tác xã Trại Lâm ở Nam Dương, có thể thấy cả máy tráng, máy thái lẫn người thợ đưa mì ra phơi trong nhà màng. Lật qua các bức ảnh, bạn sẽ thấy hình dáng của mì thay đổi qua từng công đoạn. Đây là tư liệu về một xưởng cụ thể trong vùng làm mì Chũ.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu muốn mang chút hương gạo về nhà, hãy chọn món trước khi chọn gói mì. Với mì nước, hỏi người làm lúc nào nên thả sợi vào nồi. Với mì xào, hỏi sợi cần làm mềm đến mức nào. Hướng dẫn trên đúng gói mì là điểm bắt đầu để thử mẻ đầu tiên.',
        N'Gạo là điểm bắt đầu của mì Chũ. Để biết một gói mì sử dụng loại gạo nào, đọc mục thành phần và tên cơ sở trên nhãn.',
        N'Ngâm và xay gạo: Gạo đã ngâm được xay thành bột để tráng.' + NCHAR(10) + N'Tráng bánh: Bột được dàn thành tấm mỏng.' + NCHAR(10) + N'Phơi và thái sợi: Tấm bánh qua công đoạn phơi rồi thái. Phóng sự tại Trại Lâm còn ghi lại lúc mì đã thái được đem phơi.',
        N'Có thể dùng mì để nấu nước hoặc xào. Hãy thử một phần nhỏ trước để điều chỉnh độ mềm theo món.',
        N'Khi làm quà, giữ lại nhãn có tên cơ sở, hướng dẫn nấu, cách bảo quản và hạn sử dụng của gói mì.'),
    ('cam-luc-ngan',
        0xB81C86CF1CC9A6F720A4BCFE2394B3FB37D5055837AACE781D9BB2B4FA1265A3, 0xBD8D04B28D29E10CC352DCE53577FA23A07466ECA57399324D4B569E1C4DDF6F, 0x27D40E861393A1C9444E711915C062DEF2F9323387FBE0933D115646FC977099,
        N'Xẻ Cũ và vùng cây có múi Lục Ngạn',
        N'Ở Xẻ Cũ, cam lòng vàng và cam ngọt cùng xuất hiện trong vườn cây có múi. Tên giống là điểm bắt đầu để tìm hiểu giỏ cam mình mang về.',
        N'Nếu muốn thăm vườn có nhiều giống, hỏi chủ vườn loại nào đang đến kỳ hái.',
        NULL,
        N'Vụ cam cuối năm, tùy giống và nhà vườn',
        NULL,
        N'Trong phóng sự về vườn ông Nguyễn Văn Hữu tại Xẻ Cũ, bên cạnh những cây bưởi còn có cam lòng vàng và cam ngọt. Gọi chung là cam Lục Ngạn có thể khiến người mua bỏ qua điều đáng hỏi nhất ở quầy quả hôm ấy, đó là cam trong từng rổ thuộc giống nào.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu được chủ vườn mời thử, hãy giữ tên giống bên cạnh từng quả đã bổ. Nếm từng múi, để ý mùi lúc bóc vỏ và lượng nước trong múi. Đó là cách chọn một giỏ cam theo khẩu vị của người nhận quà.',
        N'Hỏi tên giống, nơi trồng và ngày hái. Màu vỏ chỉ là một chi tiết để quan sát khi chọn quả.',
        NULL,
        N'Có thể bổ múi để nếm tại chỗ hoặc giữ một phần ép nước sau chuyến đi.',
        N'Xếp quả nguyên vẹn vào hộp, tránh chèn vật nặng và hỏi nhà vườn cách giữ lô quả đang mua.'),
    ('mat-ong',
        0x7BDC846DB606F2CDFD520287D737BE01F5AEF64F3954DFDA63D452FA34BF23C1, 0xB28D7E707435ADBD49597E57CC7D65147EEA7CB82F4EE4671B9FCB31E4A549E4, 0xA0592B15EA33AC108BC9892AE45D5EDD4B2D3C9C9BB83DE1E6B5C88F802DF41C,
        N'Tân Sơn và Biên Sơn trong các ghi chép về vùng Lục Ngạn',
        N'Khi vải ra hoa, trong vườn có một vụ thu hoạch khác. Theo người nuôi ong ở Tân Sơn và Biên Sơn để hiểu một chai mật hoa vải đến từ đâu.',
        N'Nếu muốn xem ong làm việc, hỏi người nuôi vị trí có thể đứng quan sát và làm theo chỉ dẫn tại vườn.',
        NULL,
        N'Dịp vải ra hoa, trước vụ thu hoạch quả',
        NULL,
        N'Ở Tân Sơn, khi trên cây còn là những chùm hoa, người nuôi đã theo dõi đàn ong để thu mật. VOV ghi nhận công việc của gia đình anh Hứa Văn Thao ở thôn Thác Lười trong một vụ hoa vải. Cũng khu vườn ấy, người nuôi ong và người hái quả chờ hai thời điểm khác nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Phóng sự ảnh của VOV ở Biên Sơn cho người đọc nhìn gần hơn công việc chăm đàn và lấy mật. Nếu muốn tìm dấu vết của mùa hoa trong một chai mật làm quà, hãy bắt đầu từ nơi đặt đàn và đợt thu mà người nuôi ghi lại.',
        N'Tên người nuôi hoặc cơ sở đóng chai, địa điểm đặt đàn và nguồn hoa là những thông tin hữu ích khi chọn.',
        NULL,
        N'Thử một lượng nhỏ để cảm nhận hương trước khi pha vào đồ uống.',
        N'Đóng kín chai và làm theo hướng dẫn của cơ sở đóng gói.'),
    ('vai-chin-som',
        0x135FD7E8A315D0B879C9DA6F821BB67FCAB12C935A49D99C8A062ABF31A10AAF, 0x11E849D46EF66B7C6602AF70984B5D1C8F9514E179061E68D1E31DDC2A75CC0D, 0x8FCE601F96B6907DEF273D368B039D9F3EA45A4AEA250C2B0CD69DC03CC82A93,
        N'Tân Lập, vùng trồng vải Lục Ngạn',
        N'Cuối tháng 5 năm 2023, những chùm U Hồng ở Tân Lập đã được hái. Theo một vườn cụ thể để hiểu chữ “sớm” trên biển bán vải.',
        N'Ngày thu hoạch năm 2023 trong tư liệu là một mốc tham khảo. Hãy dùng lịch đã công bố của vụ hiện tại để lên kế hoạch.',
        NULL,
        N'Đầu vụ, tùy giống và năm thu hoạch',
        NULL,
        N'Ghi chép cuối tháng 5 năm 2023 đưa người đọc đến thôn Trại Thập, xã Tân Lập. Trong vườn của gia đình anh Hoàng Tuấn Huynh, người nhà đã thu hoạch vải U Hồng khi nhiều người còn đang chờ chính vụ. Tên giống và thời điểm trong ghi chép giúp hình dung một lứa vải sớm cụ thể.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi hỏi thăm vườn, thử hỏi “Tuần này gia đình đang hái giống nào?” rồi mới chốt ngày đi. Nếu được nếm tại chỗ, ghi lại tên giống bên cạnh cảm nhận về vị và độ mọng. Lần sau trở lại, bạn sẽ có một hương vị cụ thể để tìm.',
        N'U Hồng là giống được nêu trong ghi chép tại Tân Lập. Hỏi tên giống của chùm đang bán để so sánh giữa các lứa.',
        NULL,
        N'Ăn thử một quả khi được nhà vườn mời, rồi chọn theo vị mình thích.',
        N'Báo trước quãng đường cần đi và nhờ người bán xếp chùm quả tránh bị đè.'),
    ('buoi-ngot-luc-ngan',
        0xE54B49D9554E154A41AE979C8A8B92072B46A2245799AA7DE7DB99F1F1C3170D, 0x26E8EE6E8FECDF190E147112E4A76A554FF6DD7F5A90EDF23FF88FF58D6E4CD6, 0x5881331D50DBFBB6F6BF142A5490CE06B2BC3E01268BA7ED755068EAD34B7E96,
        N'Tân Trường và Xẻ Cũ, vùng Thanh Hải trước đây',
        N'Từ Tân Trường đến Xẻ Cũ, những vườn bưởi cho thấy một mặt khác của vùng đất thường được nhớ đến qua quả vải.',
        N'Địa danh trong từng bài được ghi theo thời điểm tác giả đến vườn.',
        NULL,
        N'Vụ cây có múi, tùy giống và vườn',
        NULL,
        N'Năm 2022, trang thông tin của ngành du lịch ghi nhận tại vườn bà Vũ Thị Phượng ở Tân Trường có cả bưởi ngọt và bưởi da xanh. Đọc đến đây, một giỏ bưởi Lục Ngạn đã có thêm một câu hỏi để trò chuyện với người trồng: gia đình giữ những giống nào trong cùng vườn?' + NCHAR(10) + N'' + NCHAR(10) + N'Một ghi chép năm 2026 của Trung tâm Khuyến nông Quốc gia trở lại vùng Xẻ Cũ với vườn bưởi da xanh của ông Nguyễn Văn Hữu. Bài viết cho biết nơi này trước thuộc xã Thanh Hải, huyện Lục Ngạn. Chi tiết ấy giúp nối tên địa danh trong tư liệu cũ với câu chuyện làm vườn hôm nay.',
        N'Hỏi tên giống và xem một quả bổ mẫu nếu có. Quan sát tép, nếm từng múi và ghi lại tên vườn nếu muốn tìm mua lần sau.',
        NULL,
        N'Tách múi ăn tươi để cảm nhận khác biệt giữa hai giống mà người bán giới thiệu.',
        N'Giữ quả nguyên vẹn khi di chuyển. Hỏi vườn nên bổ ngay hay để thêm đối với chính lứa quả bạn mang về.'),
    ('vai-thieu-say-kho',
        0xDDE1723346B184155B4FDE0B8E75513E1BBC93DFCB362DD739C24B5FDF5AF14E, 0x93F728670D5382DEB2224F173AA0BE13EE0BF4F24CFA7FFDA675E2E354B51C87, 0x1518936E0A5F38A433D293E49CD6900FDBBFEE8F1527A93F6542B84692999371,
        N'Vùng Chũ và Tân Quang, Lục Ngạn',
        N'Rời mùa quả tươi, vải Lục Ngạn còn có một đời sống khác trong những mẻ sấy. Hai câu chuyện ở Chũ và Tân Quang cho thấy bàn tay của người chế biến.',
        N'Khi đọc thông tin OCOP trên bao bì, đối chiếu đúng tên sản phẩm và đơn vị được ghi nhận.',
        NULL,
        N'Chế biến từ vải thu hoạch trong vụ',
        NULL,
        N'Ở Hợp tác xã Dịch vụ nông nghiệp Hằng Hiếu, vải tươi được chọn rồi đưa vào hệ thống sấy nhiệt dùng điện. Hồ sơ sản phẩm trên Báo Nhân Dân mô tả phần long vải có độ dẻo. Nếu quen với cùi vải tươi mọng nước, đây là chi tiết đáng để ý khi nếm quả đã sấy.' + NCHAR(10) + N'' + NCHAR(10) + N'Báo Bắc Giang ghi lại một mắt xích khác của nghề chế biến. Tại thôn Sàng Bến, cơ sở của ông Nguyễn Văn Điệp sấy vải cho Hợp tác xã Phì Điền. Một túi quà vì thế có thể kể cả chuyện nhà vườn lẫn chuyện những người vận hành lò trong mùa thu hoạch.' + NCHAR(10) + N'' + NCHAR(10) + N'Đứng trước hai gói quà, hãy đọc phần mô tả quy cách. Với loại nguyên quả, người ăn còn một lần bóc vỏ và tách hạt. Nếu muốn dùng ngay phần cùi, hãy tìm gói ghi rõ đã bóc vỏ, bỏ hạt. Bạn cũng có thể hỏi người bán cho xem một quả đã mở để chọn đúng thứ mình muốn mang về.',
        N'Đọc tên và dạng sản phẩm trên bao bì. Chữ “vải sấy” cho biết cách chế biến, còn việc giữ vỏ hay đã tách hạt cần xem ở chính gói đang chọn.',
        N'Chọn nguyên liệu: Hồ sơ Hằng Hiếu ghi nhận cơ sở tuyển chọn quả vải địa phương.' + NCHAR(10) + N'Sấy nhiệt: Cơ sở này dùng thiết bị chạy điện.' + NCHAR(10) + N'Đóng gói: Kiểm tra tên đơn vị chịu trách nhiệm và hướng dẫn của gói thành phẩm.',
        N'Có thể nhâm nhi phần cùi cùng một chén trà. Nếu dùng trong món tráng miệng, kiểm tra kỹ phần hạt trước khi thêm vải.',
        N'Giữ thông tin lô, hạn sử dụng và hướng dẫn sau khi mở gói. Chọn hộp đỡ bên ngoài nếu cần mang vải nguyên vỏ đi xa.'),
    ('ruou-men-la-kien-thanh',
        0xBBF419B764393914EA6FE6433ACDFD196F449F8E978306DB4D598FFB8CCF5DB1, 0x05116EB1A06F639947F47885CDBB07E65F6927304FFB6031815F356C1BB8310A, 0x1DCBAA060197F8E60B899A82E81FF9462733D7ED583D6360275494BB9130E903,
        N'Kiên Thành, vùng Lục Ngạn trong tư liệu về nghề',
        N'Trong nghề làm rượu ở Kiên Thành, câu chuyện bắt đầu từ cách làm men. Tư liệu địa phương gắn nghề này với người Nùng và nguyên liệu làm men từ cây lá.',
        N'Khi chọn quà, tìm thông tin về người sản xuất và địa điểm làm nghề trên chai.',
        NULL,
        N'Nghề chế biến gắn với đời sống địa phương',
        NULL,
        N'Bài viết của VnExpress ghi lại nghề làm rượu của người Nùng ở Kiên Thành. Lá cây địa phương là nguyên liệu để làm men, còn gạo là nguyên liệu cho mẻ rượu. Khi nghe tên món quà này, có thể bắt đầu câu chuyện từ chính sự phân biệt ấy.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu có dịp gặp người làm nghề, hãy hỏi ai trong nhà dạy họ làm men và công đoạn nào cần người có kinh nghiệm chăm nom. Câu trả lời của từng gia đình là một cách tìm hiểu nghề qua người đang thực hành nó.',
        N'Đọc tên cơ sở, tên sản phẩm và nồng độ ghi trên chai. Tên gọi men lá gợi về nghề làm men của người Nùng.',
        NULL,
        N'Có thể tìm hiểu văn hóa tiếp khách và câu chuyện người làm men qua tư liệu hoặc khi đến thăm cơ sở.',
        N'Giữ nguyên nhãn, đóng kín chai và làm theo hướng dẫn bảo quản trên bao bì.'),
    ('xoi-ngu-sac-banh-trung-kien',
        0xB31344A98594F5ECCC2947F5FFD94798713C895A487FA5B3685E600915A07035, 0xCA5280D6282872C1A4CBB29B192B0CD2562CCED63B6E4B46D842211019D07951, 0x5A41EF4940A833574CE13C37170910E8BB1691674C11D7EF2B42ED46D6D21943,
        N'Cộng đồng người Nùng ở Lục Ngạn và vùng lễ hội Tây Yên Tử',
        N'Một món gắn với mâm lễ của người Nùng, một món gặp trong ghi chép hội cuối xuân. Hai tư liệu cho thấy gạo nếp đi vào đời sống Lục Ngạn theo những cách khác nhau.',
        N'Thực đơn tùy dịp lễ và người nấu. Nên hỏi trước nếu chuyến đi của bạn dành riêng cho một món.',
        NULL,
        N'Xôi theo dịp lễ, bánh trứng kiến gắn với cuối xuân trong tư liệu',
        NULL,
        N'Trong bài viết về người Nùng ở Lục Ngạn, Báo Bắc Giang ghi nhận xôi ngũ sắc có mặt ở dịp lễ Tết, cưới hỏi và cúng giỗ. Phần trắng giữ màu của nếp, còn những phần gạo khác được tạo màu bằng nguyên liệu thực vật. Cách xếp các phần xôi trên mâm cũng là một phần của việc chuẩn bị lễ.' + NCHAR(10) + N'' + NCHAR(10) + N'Tư liệu du lịch về miền Tây Yên Tử ghi một cách làm bánh khác với hình dung về chiếc bánh có nhân ở giữa. Trứng kiến được trộn với bột gạo rồi hấp. Khi dọn, người làm cắt bánh thành miếng vuông nhỏ. Tác giả còn nhắc đến món ăn từ trứng kiến trong dịp hội cuối xuân ở vùng Lục Ngạn.',
        N'Xôi gồm các phần gạo nếp có màu khác nhau. Với bánh, hỏi người làm về cách phối bột và trứng kiến của gia đình.',
        NULL,
        N'Nếu được mời dùng xôi, thử từng phần trên cùng một đĩa. Với bánh trứng kiến, hỏi thành phần trước khi nếm.',
        N'Nếu định mang về, hỏi người chế biến món nào phù hợp với quãng đường và thời điểm bạn sẽ dùng.');

DECLARE @state_products TABLE (slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY, signature BINARY(32));
INSERT INTO @state_products (slug, signature)
SELECT live.slug, HASHBYTES('SHA2_256', CONCAT(CAST(N'' AS NVARCHAR(MAX)),
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.title))), N'-'), N':', live.title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.category))), N'-'), N':', live.category,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.origin))), N'-'), N':', live.origin,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.summary))), N'-'), N':', live.summary,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.description))), N'-'), N':', live.description,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.certification))), N'-'), N':', live.certification,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.season_window))), N'-'), N':', live.season_window,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.harvest_months))), N'-'), N':', live.harvest_months,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.story))), N'-'), N':', live.story,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.characteristics))), N'-'), N':', live.characteristics,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.process_steps))), N'-'), N':', live.process_steps,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.culinary_uses))), N'-'), N':', live.culinary_uses,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.storage_guide))), N'-'), N':', live.storage_guide))
FROM dbo.Specialties AS live WITH (UPDLOCK, HOLDLOCK)
JOIN @products AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2;

UPDATE live
SET origin = seed.origin,
    summary = seed.summary,
    description = seed.description,
    certification = seed.certification,
    season_window = seed.season_window,
    harvest_months = seed.harvest_months,
    story = seed.story,
    characteristics = seed.characteristics,
    process_steps = seed.process_steps,
    culinary_uses = seed.culinary_uses,
    storage_guide = seed.storage_guide,
    revision = live.revision + 1,
    updated_at = SYSUTCDATETIME()
OUTPUT 'products', inserted.slug INTO @changed (module, slug)
FROM dbo.Specialties AS live
JOIN @products AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2
JOIN @state_products AS state ON state.slug = live.slug COLLATE Latin1_General_100_BIN2
WHERE state.signature IN (seed.release_a, seed.release_b) AND state.signature <> seed.reviewed;

DECLARE @topics TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY,
    release_a BINARY(32), release_b BINARY(32), reviewed BINARY(32),
    subtitle NVARCHAR(MAX) NULL,
    key_facts NVARCHAR(MAX) NULL,
    deep_dive_title NVARCHAR(MAX) NULL,
    deep_dive_body NVARCHAR(MAX) NULL,
    checklist_items NVARCHAR(MAX) NULL
);

INSERT INTO @topics (slug, release_a, release_b, reviewed, subtitle, key_facts, deep_dive_title, deep_dive_body, checklist_items)
VALUES
    ('lich-dac-san-bon-mua',
        0xB06331C0577526B31C09B3CADE7AEF48D5C87C93DA9B03719DE7D6B14B921C6C, 0xB06331C0577526B31C09B3CADE7AEF48D5C87C93DA9B03719DE7D6B14B921C6C, 0x9DD8D69172CC2358C5F3F01E3E2C8608EFE46485D3C185E48E54D0E70A48B2D9,
        N'Một vòng qua mùa hoa, mùa vải tươi và vụ cây có múi. Mỗi chặng bắt đầu bằng một dấu hiệu có thể hỏi người trồng ngay tại vườn.',
        N'Mùa hoa: Tìm hiểu nghề nuôi ong trước khi vải kết quả.' + NCHAR(10) + N'Vụ vải: Tài liệu chỉ dẫn địa lý ghi khoảng tháng 5 đến tháng 7 dương lịch.' + NCHAR(10) + N'Cuối năm: Hỏi từng vườn cam, bưởi về giống đang đến độ hái.' + NCHAR(10) + N'Sau vụ tươi: Theo quả vải vào lò sấy hoặc ghé làng làm mì.',
        N'Theo lịch của cây, của người nuôi ong và người làm nghề',
        N'Một vườn vải có hai câu chuyện nối nhau. Ở Tân Sơn, người nuôi ong đã thu mật khi nhà vườn còn chờ lứa quả. Sang đầu vụ hái, tư liệu tháng 5 năm 2023 tại Tân Lập ghi nhận gia đình ở thôn Trại Thập đang thu hoạch giống U Hồng.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi vải tươi qua vụ, có thể tìm hiểu nghề sấy ở vùng Chũ. Cuối năm, những tên giống như cam lòng vàng, bưởi ngọt hay bưởi da xanh mở ra một chuyến đi khác. Hãy chọn thứ mình muốn xem rồi liên hệ đúng vườn.',
        N'Xem hoa: Hỏi trước vườn còn hoa và có cho khách quan sát không.' + NCHAR(10) + N'Đi đầu vụ: Hỏi tên giống vừa chín.' + NCHAR(10) + N'Đi chính vụ: Xem lịch mùa vải đã công bố.' + NCHAR(10) + N'Đổi sang cây có múi: Chọn vườn theo giống cam hoặc bưởi.' + NCHAR(10) + N'Chọn quà sau vụ: Đọc tên cơ sở và dạng sản phẩm trên bao bì.'),
    ('cam-buoi-va-trai-cay-co-mui',
        0x4647EBA42E4EA2E8290A7CC2E16B7507AC03BB9D5A4C034E851346083CEC38CA, 0x4647EBA42E4EA2E8290A7CC2E16B7507AC03BB9D5A4C034E851346083CEC38CA, 0x77F680C1C703C6D464BBFE22390A02EF8CA083ACA8BB1B565D89783CFD0ADED6,
        N'Hai ghi chép từ Tân Trường và Xẻ Cũ giúp nhận ra các giống cây có múi trong vườn Lục Ngạn.',
        N'Xẻ Cũ: Có tư liệu về cam lòng vàng, cam ngọt và bưởi.' + NCHAR(10) + N'Tân Trường: Một nhà vườn được ghi nhận trồng cả bưởi ngọt và bưởi da xanh.',
        N'Bắt đầu từ tên giống trên từng rổ quả',
        N'Trong một vườn ở Xẻ Cũ, Báo Bắc Giang ghi nhận ông Nguyễn Văn Hữu trồng cả cam và bưởi. Người ghé vườn có thể dành thời gian nhìn từng cây rồi hỏi quả vừa nếm đến từ cây nào.' + NCHAR(10) + N'' + NCHAR(10) + N'Một ghi chép năm 2022 ở Tân Trường nhắc tới vườn bưởi của bà Vũ Thị Phượng. Gần đây hơn, bài của Trung tâm Khuyến nông Quốc gia nói riêng về nghề trồng bưởi da xanh ở Xẻ Cũ. Hai tư liệu là những lát cắt có địa điểm cụ thể của vùng cây có múi.',
        N'Hỏi tên giống: Ghi riêng cam và bưởi trong mỗi giỏ.' + NCHAR(10) + N'Xin nếm: Hỏi chủ vườn trước khi hái hoặc bổ quả.' + NCHAR(10) + N'Chọn theo chuyến đi: Báo quãng đường để được tư vấn đóng gói.' + NCHAR(10) + N'Lưu địa chỉ: Giữ tên vườn nếu muốn mua lại đúng giống.'),
    ('nghe-lam-mi-gao-chu',
        0xFE16568427A99672B8658270286C4BCE01CEC192E148AD22A3A42FB219C5D3CF, 0xFE16568427A99672B8658270286C4BCE01CEC192E148AD22A3A42FB219C5D3CF, 0x4EA4794B19FF534D398E9C6FFBC2868150F95750316F74FF3B8638B70631E7FE,
        N'Từ gạo Bao Thai Hồng đến phên phơi, câu chuyện của Thủ Dương có thể đọc bằng chữ và nhìn qua phóng sự ảnh về người thợ ở Nam Dương.',
        N'Nguyên liệu: Gạo Bao Thai Hồng trong ghi chép về nghề ở Thủ Dương.' + NCHAR(10) + N'Công đoạn: Ngâm, xay, tráng bánh, phơi và thái sợi.' + NCHAR(10) + N'Tư liệu ảnh: Phóng sự chụp tại Hợp tác xã Trại Lâm, Nam Dương.',
        N'Lúc nào tấm bánh trở thành sợi mì?',
        N'Từ gạo đã ngâm, người thợ xay bột để tráng thành tấm bánh. Nhìn một tấm vừa tráng rồi nhìn một phên mì đã thái, người xem có thể lần ngược từ bát mì tới nghề làm bánh gạo ở Thủ Dương.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở Trại Lâm, phóng sự của Báo Nhân Dân ghi lại cả máy thái bánh lẫn cảnh phơi trong nhà màng. Trước một chuyến thăm, những hình ảnh đó giúp dễ hình dung mình muốn xem lúc tráng, lúc thái hay lúc đem mì ra phơi.',
        N'Đọc tên: Xem cơ sở làm mì trên nhãn.' + NCHAR(10) + N'Xem thành phần: Đối chiếu loại gạo và nguyên liệu nếu có.' + NCHAR(10) + N'Chọn món: Hỏi cách nấu mì nước hoặc làm mì xào.' + NCHAR(10) + N'Thử một phần: Điều chỉnh độ mềm theo gợi ý trên chính bao bì.' + NCHAR(10) + N'Giữ nhãn: Lưu cách bảo quản sau khi mở gói.'),
    ('mat-ong-va-san-vat-che-bien',
        0x9AEDEB06158E4DA150025B6AEF5DD8672A697AE59E272E8BA3F8F330AA003C75, 0x9AEDEB06158E4DA150025B6AEF5DD8672A697AE59E272E8BA3F8F330AA003C75, 0x615573D3E88C59106835667E1B8A37A73940900D5D718468DEBEC52B0C008BBD,
        N'Một chai mật, một gói vải sấy và một chai rượu men lá kể chuyện của ba người làm nghề khác nhau.',
        N'Mật hoa vải: Theo nghề nuôi ong ở Tân Sơn.' + NCHAR(10) + N'Vải sấy: Tìm hiểu một mẻ vải sấy điện của Hợp tác xã Hằng Hiếu.' + NCHAR(10) + N'Men lá: Tìm hiểu người Nùng làm men ở vùng Kiên Thành.',
        N'Từ khu vườn, lò sấy và người giữ men',
        N'Mật đã được thu khi cây còn hoa. Vải đưa vào lò lại là quả của vụ hái sau đó. Đặt hai món quà cạnh nhau giúp người nhận hình dung hai thời điểm của cùng một vườn cây.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở vùng Kiên Thành, phần đáng tìm hiểu trước tiên là men. Tư liệu về nghề của người Nùng giải thích vai trò của cây lá trong việc làm men dùng với gạo. Tên cơ sở trên chai giúp câu chuyện đó gắn với một người làm cụ thể.',
        N'Đọc nơi sản xuất: Ghi tên cơ sở để có thể tìm lại.' + NCHAR(10) + N'Hỏi nguồn hoa: Hỏi địa điểm và đợt lấy mật.' + NCHAR(10) + N'Xem quy cách vải: Chọn quả nguyên hay phần cùi theo mục đích dùng.' + NCHAR(10) + N'Xem nhãn chai: Kiểm tra nắp và thông tin đơn vị đóng chai.' + NCHAR(10) + N'Đọc hạn dùng: Theo hướng dẫn của từng sản phẩm sau khi mở.'),
    ('am-thuc-vung-cao-va-cho-phien',
        0xA89DCE27F4C4385FA220AF1673C3F3D828FF7894F6F66C6653CBB1086E91F4A4, 0xA89DCE27F4C4385FA220AF1673C3F3D828FF7894F6F66C6653CBB1086E91F4A4, 0x2FB426BBE0C26DA3004CBDB386B64564B31510E27BD8E5F2C6D8C14BD6AA72A9,
        N'Bắt đầu từ hai món trong tư liệu vùng Lục Ngạn, rồi tìm hiểu ai nấu chúng, cho dịp gì và dọn lên mâm như thế nào.',
        N'Xôi ngũ sắc: Món nếp trên mâm lễ của người Nùng ở Lục Ngạn.' + NCHAR(10) + N'Bánh trứng kiến: Tư liệu vùng Tây Yên Tử mô tả cách trộn bột gạo với trứng kiến rồi hấp.' + NCHAR(10) + N'Đi hội: Hỏi trước món nào thực sự có trong dịp mình đến.',
        N'Từ mâm xôi ngày lễ đến miếng bánh cuối xuân',
        N'Với xôi ngũ sắc, từng phần gạo mang một màu rồi được xếp trên mâm. Bài viết của Báo Bắc Giang đặt món xôi trong những dịp gia đình tụ họp như cúng giỗ hoặc cưới hỏi. Biết hoàn cảnh dọn món giúp người xem hiểu vì sao cách bày cũng được chăm chút.' + NCHAR(10) + N'' + NCHAR(10) + N'Tư liệu về trứng kiến ở miền Tây Yên Tử kể riêng một cách làm bánh hấp và cắt thành miếng nhỏ. Tác giả ghi nhận sự hiện diện của món ăn từ trứng kiến ở hội cuối xuân. Khi ghé chợ, hỏi người nấu về cách làm ở nhà họ là cách để thấy những khác biệt giữa từng mâm.',
        N'Chọn dịp: Hỏi nơi tổ chức về những món có trong ngày.' + NCHAR(10) + N'Hỏi người nấu: Tìm hiểu nguyên liệu tạo màu cho xôi.' + NCHAR(10) + N'Xem thành phần: Hỏi món bánh dùng những nguyên liệu nào.' + NCHAR(10) + N'Xin phép: Hỏi trước khi chụp ảnh mâm lễ hoặc người làm món.'),
    ('cam-nang-chon-qua-va-truy-xuat',
        0x020A138C2A3D8BAF4F2A69BC39C1D334D0FCC61D8BAE9A41F2DB32BE803B6291, 0x020A138C2A3D8BAF4F2A69BC39C1D334D0FCC61D8BAE9A41F2DB32BE803B6291, 0x07302B43943DAEC85FE1AC392F34E7FC00B228E260CD46AADC75BFB7F92111E4,
        N'Đọc nhãn qua hai ví dụ cụ thể là tên vùng trồng trên quả vải và tên hợp tác xã trên một gói vải sấy.',
        N'Nguồn gốc vùng: Hồ sơ chỉ dẫn địa lý nêu tên sản phẩm và khu vực sản xuất.' + NCHAR(10) + N'Sản phẩm đóng gói: Tìm tên cơ sở và quy cách của chính gói hàng.' + NCHAR(10) + N'Thông tin để giữ lại: Mã lô, ngày đóng gói, hướng dẫn dùng và bảo quản nếu có.',
        N'Từ tên vùng trồng đến tên của một sản phẩm',
        N'Hồ sơ số 107 của Nhật Bản là tư liệu về tên vải thiều Lục Ngạn. Còn trong chuyên trang OCOP của Báo Nhân Dân, trang vải thiều sấy khô Hằng Hiếu nói về sản phẩm của một hợp tác xã cụ thể. Hai loại tài liệu trả lời hai câu hỏi khác nhau khi chọn quà.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu được người bán giới thiệu một chứng nhận, hãy đối chiếu tên sản phẩm và cơ sở ghi trên nhãn với thông tin của chứng nhận. Giữ nhãn cùng món quà để người nhận có thể đọc lại cách dùng và hạn sử dụng.',
        N'Xem tên sản phẩm: Đọc cả tên cơ sở được ghi.' + NCHAR(10) + N'Xác định loại: Phân biệt quả tươi, nguyên quả sấy và phần cùi.' + NCHAR(10) + N'Đối chiếu chứng nhận: Tìm đúng tên và đơn vị khi có thông tin này.' + NCHAR(10) + N'Đọc nhãn: Xem quy cách và ngày sử dụng.' + NCHAR(10) + N'Đóng gói: Cho biết quãng đường để chọn hộp phù hợp.' + NCHAR(10) + N'Giữ thông tin: Gửi kèm hướng dẫn cho người nhận.');

DECLARE @state_topics TABLE (slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY, signature BINARY(32));
INSERT INTO @state_topics (slug, signature)
SELECT live.slug, HASHBYTES('SHA2_256', CONCAT(CAST(N'' AS NVARCHAR(MAX)),
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.topic_key))), N'-'), N':', live.topic_key,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.title))), N'-'), N':', live.title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.subtitle))), N'-'), N':', live.subtitle,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.key_facts))), N'-'), N':', live.key_facts,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.deep_dive_title))), N'-'), N':', live.deep_dive_title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.deep_dive_body))), N'-'), N':', live.deep_dive_body,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.checklist_items))), N'-'), N':', live.checklist_items))
FROM dbo.SpecialtyTopicPages AS live WITH (UPDLOCK, HOLDLOCK)
JOIN @topics AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2;

UPDATE live
SET subtitle = seed.subtitle,
    key_facts = seed.key_facts,
    deep_dive_title = seed.deep_dive_title,
    deep_dive_body = seed.deep_dive_body,
    checklist_items = seed.checklist_items,
    updated_at = SYSUTCDATETIME()
OUTPUT 'topics', inserted.slug INTO @changed (module, slug)
FROM dbo.SpecialtyTopicPages AS live
JOIN @topics AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2
JOIN @state_topics AS state ON state.slug = live.slug COLLATE Latin1_General_100_BIN2
WHERE state.signature IN (seed.release_a, seed.release_b) AND state.signature <> seed.reviewed;

COMMIT TRANSACTION;

SELECT N'Sản vật' AS nhom, seed.slug,
    CASE WHEN changed.slug IS NOT NULL THEN N'Đã cập nhật'
         WHEN state.slug IS NULL THEN N'Không có bản ghi'
         WHEN state.signature = seed.reviewed THEN N'Đã có bản nội dung này'
         ELSE N'Giữ bài đã biên tập' END AS ket_qua
FROM @products AS seed
LEFT JOIN @state_products AS state ON state.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
LEFT JOIN @changed AS changed ON changed.module = 'products' AND changed.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
UNION ALL
SELECT N'Chuyên đề' AS nhom, seed.slug,
    CASE WHEN changed.slug IS NOT NULL THEN N'Đã cập nhật'
         WHEN state.slug IS NULL THEN N'Không có bản ghi'
         WHEN state.signature = seed.reviewed THEN N'Đã có bản nội dung này'
         ELSE N'Giữ bài đã biên tập' END AS ket_qua
FROM @topics AS seed
LEFT JOIN @state_topics AS state ON state.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
LEFT JOIN @changed AS changed ON changed.module = 'topics' AND changed.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
ORDER BY nhom, slug;
GO
