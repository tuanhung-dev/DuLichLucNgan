USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationImages', N'U') IS NULL
    OR OBJECT_ID(N'dbo.FieldHubs', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationTopicPages', N'U') IS NULL
    OR OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script 01 đến 31 trước khi nâng cấp dữ liệu sản vật và địa điểm.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Nâng cấp hồ sơ chính thống cho 9 Đặc sản (đồng bộ hoàn toàn với specialty-readings.json) */
UPDATE dbo.Specialties
SET title = N'Vải thiều Lục Ngạn',
    origin = N'Vùng Chỉ dẫn địa lý 00015 (P. Chũ, P. Phượng Sơn, xã Lục Ngạn, Kiên Lao, Nam Dương)',
    summary = N'Bảo hộ Chỉ dẫn địa lý số 00015 (2008), hồ sơ số 107 tại Nhật Bản (2021) và đạt OCOP 5 sao cấp Quốc gia (Hồng Xuân, 2024). Vỏ đỏ mỏng, cùi dày, hạt nhỏ, ngọt đậm.',
    description = N'Xin phép nhà vườn hoặc hợp tác xã trước khi hái thử, tuân thủ quy trình VietGAP/GlobalGAP và bảo vệ cành khi tham quan vườn.',
    source_url = N'https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan',
    certification = N'Chỉ dẫn địa lý Lục Ngạn số 00015 · MAFF Nhật Bản 107 · OCOP 5 sao Quốc gia (Hồng Xuân)',
    season_window = N'Tháng 5 – tháng 7 dương lịch (cao điểm chính vụ tháng 6)',
    harvest_months = '5,6,7',
    story = N'Cầm quả chín trong tay, hãy nhìn dáng tròn và lớp vỏ đỏ trước khi bóc. Theo Cục Sở hữu trí tuệ, vải thiều Lục Ngạn được cấp Chỉ dẫn địa lý số 00015 từ ngày 25/06/2008 với đặc trưng vỏ mỏng, cùi dày, hạt nhỏ và vị ngọt đậm. Nhờ vùng đồi sỏi cơm thoát nước và kỹ thuật khoanh cành truyền thống, tỷ lệ phần cùi ăn được rất cao.' + NCHAR(10) + N'' + NCHAR(10) + N'Tên Lục Ngạn gắn liền với hành trình đưa nông sản Việt ra thế giới. Năm 2021, vải thiều Lục Ngạn trở thành nông sản đầu tiên của Việt Nam được bảo hộ Chỉ dẫn địa lý tại Nhật Bản theo hồ sơ số 107 của Bộ Nông Lâm Ngư nghiệp (MAFF), đồng thời được bảo hộ tại EU theo EVFTA. Đến tháng 07/2024, sản phẩm vải thiều của HTX Hồng Xuân (phường Chũ mới) tiếp tục được công nhận đạt chuẩn OCOP 5 sao cấp Quốc gia theo Quyết định 2171/QĐ-BNN-VPĐP.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo hồ sơ vùng trồng, niên vụ thu hoạch kéo dài từ tháng 5 đến tháng 7 dương lịch và thường rộ nhất vào tháng 6. Du khách muốn trực tiếp xuống vườn trải nghiệm nên xem lịch mùa vải cập nhật theo từng năm trên cổng thông tin địa phương (với hơn 140 vườn đạt tiêu chuẩn đón khách năm 2026) để chọn đúng khoảnh đồi đang chín đỏ.',
    characteristics = N'Quả tròn cân đối, gai nhẵn thưa khi chín đỏ, vỏ mỏng dễ bóc, cùi trắng trong dày giòn và ráo nước, hạt nhỏ màu nâu sẫm. Khi mua hộp quà hoặc đi siêu thị, đối chiếu tem truy xuất nguồn gốc, mã vùng trồng xuất khẩu và tên HTX trên nhãn.',
    process_steps = N'Canh tác chuẩn hóa: Khoanh vỏ cành, tỉa tán đón sáng và quản lý dịch hại theo quy trình VietGAP, GlobalGAP và vùng mã số xuất khẩu.' + NCHAR(10) + N'Thu hái sáng sớm: Cắt chùm quả từ 05:30 – 09:00 khi trời còn mát để giữ độ giòn ngọt và hạn chế mất nước.' + NCHAR(10) + N'Sơ chế – đóng gói: Cắt tỉa gọn lá cành, phân loại theo đường kính quả và xếp thùng thoáng khí hoặc làm mát giữ tươi.' + NCHAR(10) + N'Truy xuất nguồn gốc: Dán tem chỉ dẫn địa lý 00015, mã QR lô vườn hoặc nhãn chuẩn OCOP 5 sao trước khi xuất vườn.',
    culinary_uses = N'Bóc vỏ thưởng thức tươi tại gốc để cảm nhận trọn vị giòn ngọt thanh; có thể làm trà vải, chè khúc bạch, ngâm đường phèn hoặc đối chiếu hương vị giữa vải chín sớm và vải thiều chính vụ.',
    storage_guide = N'Giữ nguyên chùm có cuống lá ngắn để hạn chế thâm vỏ; tránh đặt vật nặng đè lên giỏ quả. Nếu vận chuyển đường xa, bảo quản mát ở 4–8°C trong thùng xốp lót giấy ẩm hoặc đá gel cách nhiệt.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-thieu';

UPDATE dbo.Specialties
SET title = N'Mì Chũ',
    origin = N'Làng nghề Thủ Dương & Trại Lâm, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Đặc sản làng nghề trăm năm làm từ gạo Bao Thai Hồng, nước giếng làng và phên phơi nắng tự nhiên. Bảo hộ Nhãn hiệu tập thể Mì Chũ với nhiều dòng sản phẩm OCOP 3–4 sao.',
    description = N'Các hộ sản xuất và HTX tại Thủ Dương thường tráng, phơi bánh vào sáng ngày nắng ráo; nên liên hệ trước nếu đi theo đoàn đông.',
    source_url = N'https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301',
    certification = N'Nhãn hiệu tập thể Mì Chũ · OCOP 3–4 sao (Hiền Phước, Hằng Hiếu)',
    season_window = N'Sản xuất quanh năm (phơi nắng ráo đẹp nhất Thu – Đông)',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Ở Thủ Dương, người thợ bắt đầu một mẻ mì từ gạo. Theo tư liệu Báo Nhân Dân và Sở Công Thương, hạt gạo Bao Thai Hồng trồng trên đất đồi được vo sạch, ngâm kỹ rồi xay bằng cối đá xanh truyền thống thành bột nước mịn, lọc ủ qua đêm trước khi tráng thành những lá bánh mỏng không dùng hàn the hay phụ gia.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong phóng sự ảnh tại Hợp tác xã Trại Lâm ở Nam Dương, có thể thấy nhịp phối hợp giữa truyền thống và cơ giới hóa: máy tráng, máy thái sợi đều tăm tắp kết hợp cùng phên nứa phơi nắng tự nhiên hoặc nhà màng phơi sạch. Bên cạnh sợi mì gạo trắng truyền thống, các HTX tiêu biểu như Hiền Phước hay Hằng Hiếu còn phát triển các dòng mì gạo lứt, mì ngũ sắc (tạo màu từ gấc, lá dứa, củ dền, nghệ) đạt chứng nhận OCOP 3–4 sao vươn ra siêu thị toàn quốc và xuất khẩu.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu muốn mang hương gạo quê về làm quà, hãy chọn đúng dòng mì phù hợp món ăn gia đình: mì chần nấu nước dùng xương, gà đồi hoặc mì ngâm nước nguội để xào săn. Luôn kiểm tra tên hợp tác xã, ngày sản xuất và hướng dẫn chần mì trên từng gói.',
    characteristics = N'Sợi mì dẻo dai tự nhiên, màu trắng ngà đặc trưng của gạo Bao Thai Hồng (hoặc màu rau củ đối với dòng ngũ sắc), có vị bùi thơm gạo mới và khi nấu không bị nát vụn hay đục nước.',
    process_steps = N'Chọn & ngâm gạo: Dùng gạo Bao Thai Hồng đãi sạch, ngâm nước giếng làng từ 6–8 giờ cho hạt gạo ngậm nước đều.' + NCHAR(10) + N'Xay cối đá & ủ bột: Nghiền gạo thành bột nước sánh mịn, lọc lắng và ủ qua đêm để tăng độ dẻo dai tự nhiên.' + NCHAR(10) + N'Tráng bánh & phơi se: Tráng từng lá bánh mỏng trên nồi hơi, trải lên phên nứa phơi nắng hanh đến độ dẻo vừa phải.' + NCHAR(10) + N'Thái sợi & bó con: Cuộn lá bánh đưa qua máy thái thành sợi mảnh đều, hong khô hoàn toàn và bó con, đóng gói dán tem OCOP.',
    culinary_uses = N'Mì nấu nước dùng gà đồi hoặc sườn non (đun sôi nước dùng rồi thả mì chần khoảng 1–2 phút tùy khẩu vị); làm mì xào thập cẩm (ngâm nước nguội 3–5 phút cho sợi mềm rồi vớt ráo trước khi xào nhanh lửa lớn).',
    storage_guide = N'Bảo quản nơi khô ráo, thoáng mát, tránh ẩm mốc và ánh nắng gắt trực tiếp; buộc kín túi sau khi mở và dùng trong thời hạn ghi trên nhãn bao bì HTX.',
    related_destination_slug = 'lang-nghe-mi-chu',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mi-chu';

UPDATE dbo.Specialties
SET title = N'Cam Lục Ngạn',
    origin = N'Xẻ Cũ (P. Chũ), Đèo Gia, P. Phượng Sơn & xã Nam Dương (Tân Mộc cũ)',
    summary = N'Được Cục Sở hữu trí tuệ cấp Chỉ dẫn địa lý số 00144 ngày 02/04/2025 (QĐ 252/QĐ-SHTT) cho ba giống chủ lực: cam lòng vàng (CS1), cam đường Canh và cam V2.',
    description = N'Mỗi giống cam chín lệch nhịp từ tháng 10 đến giáp Tết; du khách nên hỏi nhà vườn giống đang rộ trước khi tới cắt quả.',
    source_url = N'https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam',
    certification = N'Chỉ dẫn địa lý Cam Lục Ngạn số 00144 (QĐ 252/QĐ-SHTT, 02/04/2025) · VietGAP',
    season_window = N'Tháng 10 – tháng 1 dương lịch (đậm ngọt từ tháng 11 – giáp Tết)',
    harvest_months = '10,11,12,1',
    story = N'Ngày 02/04/2025, Cục Sở hữu trí tuệ ban hành Quyết định số 252/QĐ-SHTT cấp Giấy chứng nhận đăng ký Chỉ dẫn địa lý số 00144 cho sản phẩm cam “Lục Ngạn”. Ba giống cam được bảo hộ chính thức gồm cam CS1 (cam lòng vàng), cam đường Canh (cam ngọt) và cam V2 — những giống cây trồng từ thập niên 1990 đã thích nghi sâu sắc với khí hậu chênh lệch ngày đêm vùng đồi.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại những vùng trồng trọng điểm như thôn Xẻ Cũ (nay thuộc phường Chũ), Tân Mộc (nay thuộc xã Nam Dương) hay vùng đồi phường Phượng Sơn, nhiều nhà vườn áp dụng quy trình hữu cơ, VietGAP và đón khách tham quan mùa quả chín. Cùng một vườn thường xen canh cam lòng vàng vỏ dày mọng nước với cam ngọt tép giòn tan, giúp du khách nếm đối chiếu ngay dưới gốc cây.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ thời tiết hanh khô mùa thu đông, lượng đường tích tụ cao dần về cuối vụ: cam lòng vàng thường rộ từ tháng 10–11, tiếp nối bằng cam đường Canh và cam V2 chín muộn kéo dài qua tháng 12 đến cận Tết Nguyên đán.',
    characteristics = N'Cam lòng vàng quả tròn lớn, ruột vàng đậm nhiều nước, vị ngọt thanh hơi dịu chua nhẹ; cam đường Canh quả nhỏ hơn, vỏ mỏng chín đỏ cam, mùi tinh dầu thơm đậm và vị ngọt sắc; cam V2 chín muộn, mọng nước và ít hạt.',
    process_steps = N'Chọn giống & đất đồi: Trồng cam CS1, cam đường Canh và cam V2 trên đất đồi thoải thoát nước tốt, giàu khoáng.' + NCHAR(10) + N'Canh tác VietGAP & hữu cơ: Bón phân hữu cơ ủ hoai, dùng bẫy sinh học hạn chế thuốc hóa học để giữ an toàn thực phẩm.' + NCHAR(10) + N'Kiểm tra độ đường trước hái: Chờ nắng hanh thu đông giúp trái đạt độ ngọt chuẩn mới mở vườn cho cắt hái.' + NCHAR(10) + N'Cắt cuống – đóng hộp: Cắt còn cuống lá xanh để quả tươi lâu, phân loại kích cỡ và xếp thùng thoáng khí.',
    culinary_uses = N'Cam đường Canh thích hợp bóc múi thưởng thức tươi nhờ vỏ mỏng và tép giòn; cam lòng vàng và cam V2 rất hợp vắt nước nguyên chất hoặc làm món tráng miệng sau bữa ăn.',
    storage_guide = N'Giữ nguyên cuống lá, đặt nơi thoáng mát khô ráo và tránh xếp chồng nặng gây dập vỏ; nếu muốn để lâu trên 1 tuần nên tách riêng các quả hơi trầy vỏ dùng trước.',
    related_destination_slug = 'doi-cam-buoi-tan-moc',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'cam-luc-ngan';

UPDATE dbo.Specialties
SET title = N'Mật ong hoa vải Lục Ngạn',
    origin = N'Vùng hoa vải Tân Sơn, Biên Sơn, Kiên Lao & P. Phượng Sơn – Bắc Ninh',
    summary = N'Khai thác hoàn toàn vào mùa hoa vải nở trắng đồi tháng 3–4 dương lịch. Nhiều sản phẩm đạt Nhãn hiệu chứng nhận và phân hạng OCOP 3–4 sao.',
    description = N'Nên giữ khoảng cách an toàn khi đứng quan sát thùng ong theo đúng hướng dẫn của chủ trại ong.',
    source_url = N'https://khuyennongvn.gov.vn/chuong-trinh-nganh-nong-nghiep/tai-co-cau-nganh-nong-nghiep/bac-giang-hoa-vai-trang-doi-mua-con-ong-lam-mat-31087.html',
    certification = N'Nhãn hiệu chứng nhận Mật ong Lục Ngạn · OCOP 3–4 sao',
    season_window = N'Tháng 3 – tháng 5 dương lịch (rộ nhất lúc hoa vải nở tháng 3–4)',
    harvest_months = '3,4,5',
    story = N'Ở Tân Sơn và Biên Sơn, khi những sườn đồi vải còn phủ kín hoa trắng, người nuôi ong đã bắt đầu vụ thu hoạch đầu tiên trong năm. VOV và Trung tâm Khuyến nông Quốc gia ghi nhận hàng nghìn đàn ong được đặt trực tiếp dưới tán hoa vải (như tại thôn Thác Lười, xã Tân Sơn), biến chính những vườn vải thành vùng nguyên liệu tự nhiên cho mật hoa đơn nguồn.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ hoa vải nở đồng loạt trong thời gian ngắn vào tháng 3–4 dương lịch và vùng trồng hạn chế thuốc bảo vệ thực vật giai đoạn thụ phấn, mật ong thu được có màu vàng sáng hổ phách, sánh mịn và hương hoa vải thoang thoảng dễ chịu. Nhiều hợp tác xã hiện nay còn áp dụng máy hạ thủy phần hiện đại giúp tách bớt độ ẩm tự nhiên, giữ mật lâu mà không lên men.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên thị trường, nhiều dòng mật ong hoa vải địa phương đã được gắn tem Nhãn hiệu chứng nhận và đạt chuẩn OCOP 3–4 sao. Khi chọn mua làm quà, hãy xem kỹ tên trại ong hoặc hợp tác xã, tháng quay mật trong năm và mã truy xuất trên nhãn chai.',
    characteristics = N'Màu vàng nhạt đến vàng hổ phách trong sáng, vị ngọt thanh dịu không gắt cổ, mùi thơm thoang thoảng của phấn hoa vải; mật đã xử lý hạ thủy phần có độ đặc sánh cao.',
    process_steps = N'Đặt đàn dưới tán hoa: Di chuyển thùng ong vào giữa đồi vải đúng kỳ hoa cái, hoa đực nở rộ tháng 3.' + NCHAR(10) + N'Chờ ong vít nắp cầu mật: Chỉ thu các cầu mật đã chín được ong vít nắp sáp để đảm bảo chất lượng mật tự nhiên.' + NCHAR(10) + N'Quay ly tâm & lọc sạch: Quay tách mật trong ngày bằng thùng inox sạch và lọc qua màng lưới mịn loại bỏ sáp.' + NCHAR(10) + N'Hạ thủy phần & đóng chai: Tách ẩm chân không đạt chuẩn OCOP rồi đóng chai thủy tinh dán tem truy xuất nguồn gốc.',
    culinary_uses = N'Pha 1–2 thìa mật với nước ấm uống buổi sáng, ngâm chanh đào – quất, pha trà hoa quả hoặc dùng ướp nướng thay đường tinh luyện.',
    storage_guide = N'Đựng trong chai thủy tinh đậy nắp kín, đặt nơi thoáng mát tránh ánh nắng trực tiếp và tránh để gần bếp nóng; không cần bảo quản trong ngăn mát tủ lạnh.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mat-ong';

UPDATE dbo.Specialties
SET title = N'Vải chín sớm (U Hồng, Thanh Hà)',
    origin = N'Thôn Trại Thập (xã Đèo Gia mới / Tân Lập cũ) & P. Phượng Sơn',
    summary = N'Lứa vải mở màn từ trung tuần tháng 5 đến đầu tháng 6, sớm hơn chính vụ 2–3 tuần, nổi bật với giống U Hồng quả to và vải Thanh Hà cùi giòn ráo.',
    description = N'Thời gian chín sớm chênh lệch từng năm theo thời tiết; cần đối chiếu lịch mùa vải công bố hàng năm trước khi đặt lịch ghé vườn.',
    source_url = N'https://mybacgiang.vn/vi/detailnews/?id=news_2486&t=bac-giang-vai-som-ma-dep-hut-khach',
    certification = N'VietGAP · GlobalGAP · Vùng vải sớm đầu vụ Bắc Ninh',
    season_window = N'Trung tuần tháng 5 – giữa tháng 6 dương lịch',
    harvest_months = '5,6',
    story = N'Tại thôn Trại Thập (trước thuộc xã Tân Lập, từ 01/07/2025 hợp nhất thành xã Đèo Gia) cùng một số vùng đồi phường Phượng Sơn, người trồng đã có thể cắt những chùm vải chín đầu tiên từ cuối tháng 5 khi nhiều khu vực khác vẫn đang chờ chính vụ. Cổng du lịch Bắc Giang và Thông tấn xã Việt Nam ghi nhận những vườn vải U Hồng quả lớn, mã đẹp luôn là tín hiệu mở màn nhộn nhịp cho mùa du lịch vải.' + NCHAR(10) + N'' + NCHAR(10) + N'Hai giống sớm phổ biến nhất tại đây mang sắc thái khác nhau rõ rệt: vải U Hồng có kích thước quả lớn, phần vai quả ửng hồng bắt mắt và vị ngọt thanh pha chút chua nhẹ rất dễ ăn; trong khi vải Thanh Hà quả vừa tay, cùi dày ráo nước và giòn sần sật.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi ghé vườn đầu vụ, du khách nên hỏi chủ vườn xem khoảnh cây nào đang cắt giống U Hồng hay Thanh Hà để nếm đối chiếu và đặt chọn đúng khẩu vị của gia đình.',
    characteristics = N'U Hồng: quả to hình tim hơi lệch, vỏ chuyển sắc hồng cam đến đỏ thẫm, vị ngọt mát thanh. Thanh Hà: vỏ đỏ sẫm đều, hạt nhỏ trung bình, cùi dày ráo nước và độ giòn cao.',
    process_steps = N'Canh tác sớm chuẩn VietGAP: Xử lý ra hoa đồng đều để đón nắng đầu hạ giúp quả chín sớm hơn chính vụ 2–3 tuần.' + NCHAR(10) + N'Cắt tỉa chọn lứa chín: Kiểm tra màu vỏ ửng hồng đều ở từng chùm trên tán cây trước khi mở vườn.' + NCHAR(10) + N'Thu hái & đóng thùng sớm: Cắt chùm vào sáng sớm, loại quả nứt và xếp thùng giữ ẩm khi chuyển đi xa.',
    culinary_uses = N'Thưởng thức tươi ngay trong tiết trời đầu hè; vải U Hồng có vị chua thanh nhẹ nên rất hợp làm nước ép giải nhiệt hoặc ăn kèm salad trái cây.',
    storage_guide = N'Vải đầu vụ vỏ dày hơn chính vụ nhưng vẫn cần tránh nắng nóng trực tiếp sau khi hái; giữ mát và tiêu thụ trong 2–3 ngày ở nhiệt độ thường hoặc lâu hơn trong ngăn mát.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-chin-som';

UPDATE dbo.Specialties
SET title = N'Bưởi ngọt & Bưởi da xanh Lục Ngạn',
    origin = N'Xẻ Cũ, Tân Trường (P. Chũ), P. Phượng Sơn & xã Nam Dương',
    summary = N'Canh tác theo hướng VietGAP và hữu cơ tại vùng Xẻ Cũ (P. Chũ), Tân Trường (Thanh Hải cũ) và Tân Mộc, cho tép mọng ngọt đậm suốt mùa thu đông.',
    description = N'Sau sắp xếp hành chính 2025, các vườn bưởi Thanh Hải (cũ) thuộc phường Chũ và khu vực Tân Mộc thuộc xã Nam Dương.',
    source_url = N'https://khuyennongvn.gov.vn/guong-san-xuat-gioi/vuon-buoi-da-xanh-tren-vung-dat-vai-thieu-32068.html',
    certification = N'VietGAP · Canh tác hữu cơ vùng cây ăn quả Lục Ngạn',
    season_window = N'Tháng 9 – tháng 1 dương lịch (tùy giống da xanh hay bưởi ngọt)',
    harvest_months = '9,10,11,12,1',
    story = N'Từ năm 2022, Cục Du lịch Quốc gia đã giới thiệu các vườn bưởi ngọt và bưởi da xanh xen canh tại thôn Tân Trường, xã Thanh Hải cũ (nay thuộc phường Chũ). Bên cạnh thế mạnh vải thiều, cây bưởi giúp các sườn đồi giữ nhịp đón khách quanh mùa thu đông.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo ghi nhận mới của Trung tâm Khuyến nông Quốc gia, các vườn bưởi da xanh và bưởi ngọt tại thôn Xẻ Cũ (cùng thuộc không gian Điểm du lịch sinh thái Hoa Quả Sơn) áp dụng kỹ thuật tưới tiết kiệm, bón phân hữu cơ vi sinh và bao quả chống ruồi vàng, giúp trái đồng đều, sạch bóng.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ kết hợp giữa giống bưởi da xanh ruột hồng thanh mát thu từ tháng 9 và bưởi ngọt vàng ươm để được lâu dịp Tết, du khách đi tham quan mùa quả chín có thể chọn mua trực tiếp từng giống tại gốc.',
    characteristics = N'Bưởi da xanh: vỏ xanh hơi ngả vàng nhẹ khi chín, cùi trắng mỏng, múi ruột hồng ánh, dễ bóc ráo nước và vị ngọt pha chua nhẹ. Bưởi ngọt: quả tròn vừa tay, vỏ vàng hanh, tép vàng giòn ngọt đậm.',
    process_steps = N'Bao quả phòng sâu bệnh: Dùng túi bọc chuyên dụng từ khi quả non để vỏ sáng sạch, hạn chế tối đa thuốc bảo vệ thực vật.' + NCHAR(10) + N'Bón hữu cơ dưỡng ngọt: Tăng cường phân chuồng ủ hoai và kali hữu cơ giai đoạn trước thu hoạch 1–2 tháng.' + NCHAR(10) + N'Thu hái & xuống nước: Cắt quả vào ngày nắng ráo; riêng bưởi ngọt có thể để nơi thoáng 5–7 ngày để vỏ hơi se, vị càng ngọt đậm.',
    culinary_uses = N'Tách múi ăn tươi giải khát, làm gỏi bưởi tôm thịt hoặc chế biến chè bưởi; phần vỏ xanh bưởi da xanh còn có thể xào, nấu chè hoặc cất tinh dầu thơm.',
    storage_guide = N'Xếp bưởi thành lớp mỏng ở nơi khô ráo, thoáng gió; tránh đè nặng làm dập túi tinh dầu vỏ. Bưởi ngọt giữ tươi tự nhiên tốt từ 2–4 tuần nếu vỏ còn nguyên vẹn.',
    related_destination_slug = 'doi-cam-buoi-tan-moc',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'buoi-ngot-luc-ngan';

UPDATE dbo.Specialties
SET title = N'Vải thiều sấy khô & Long vải',
    origin = N'Phường Chũ & xã Lục Ngạn (thôn Sàng Bến, Tân Quang cũ) – Bắc Ninh',
    summary = N'Giữ trọn vị ngọt sắc mùa vải quanh năm bằng công nghệ sấy nhiệt điện khép kín. Tiêu biểu là Vải thiều sấy khô Hằng Hiếu đạt chuẩn OCOP 4 sao.',
    description = N'Kiểm tra rõ quy cách (nguyên vỏ còn hạt hay long vải đã tách hạt), tên hợp tác xã và tem OCOP trước khi mua.',
    source_url = N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html',
    certification = N'OCOP 4 sao (Vải thiều sấy khô Hằng Hiếu) · Nguyên liệu VietGAP',
    season_window = N'Chế biến tháng 6–7 · Bảo quản & làm quà quanh năm',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Rời mùa quả tươi ngắn ngủi, vải thiều Lục Ngạn được chế biến để đồng hành cùng du khách suốt bốn mùa. Theo hồ sơ chuyên trang OCOP của Báo Nhân Dân, sản phẩm Vải thiều sấy khô của HTX Dịch vụ nông nghiệp Hằng Hiếu (tại vùng Chũ) đã đạt chứng nhận OCOP 4 sao nhờ nguồn nguyên liệu VietGAP, GlobalGAP và dây chuyền sấy nhiệt điện năng không khói than.' + NCHAR(10) + N'' + NCHAR(10) + N'Song song với các hợp tác xã chế biến quy mô tại phường Chũ, nhiều cơ sở tại vùng Tân Quang cũ (nay thuộc xã Lục Ngạn) như thôn Sàng Bến cũng chuyển sang lò sấy điện để sấy vải cho HTX Phì Điền. Quy trình điều chỉnh nhiệt độ ổn định giúp vỏ khô giòn màu nâu cánh gián tự nhiên mà phần thịt cùi bên trong vẫn giữ được sắc nâu hổ phách dẻo thơm.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên kệ đặc sản có hai quy cách phổ biến: vải sấy nguyên vỏ (giữ nguyên quả, khi ăn tự bóc) và long vải (đã bóc vỏ, rút hạt sẵn rồi sấy dẻo, đóng túi hút chân không tiện pha trà hoặc làm nguyên liệu món ăn).',
    characteristics = N'Vải sấy nguyên vỏ lắc nhẹ nghe tiếng lách tách ráo khô, cùi bên trong dẻo dai thơm mật, không ám mùi khói; long vải rời từng múi cùi khô ráo, không dính tay và không tẩm đường.',
    process_steps = N'Tuyển chọn nguyên liệu: Chọn vải thiều chính vụ chín đều đạt chuẩn VietGAP/GlobalGAP, loại quả sâu cuống hoặc dập vỏ.' + NCHAR(10) + N'Rửa sạch & xếp khay: Cắt cuống ngắn, làm sạch bề mặt vỏ và rải đều một lớp trên khay lưới inox.' + NCHAR(10) + N'Sấy nhiệt điện khép kín: Sấy theo dải nhiệt kiểm soát nhiều giờ để nước thoát đều từ cùi ra ngoài mà không cháy vỏ.' + NCHAR(10) + N'Tách long hoặc đóng gói: Giữ nguyên vỏ hoặc tách vỏ rút hạt (làm long vải), đóng túi hút chân không dán tem OCOP.',
    culinary_uses = N'Ăn trực tiếp nhâm nhi cùng trà xanh nóng; dùng long vải hầm canh gà thuốc bắc, nấu chè dưỡng nhan, chè hạt sen long vải hoặc ngâm rượu nếp.',
    storage_guide = N'Đóng kín miệng túi zip hoặc để nguyên túi hút chân không nơi khô mát; tránh nơi ẩm dễ làm mềm vỏ hoặc chảy mật. Đọc kỹ hạn sử dụng in trên bao bì cơ sở.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-thieu-say-kho';

UPDATE dbo.Specialties
SET title = N'Rượu men lá Kiên Thành',
    origin = N'Vùng Kiên Thành (nay thuộc xã Kiên Lao – tỉnh Bắc Ninh)',
    summary = N'Sản phẩm OCOP 3 sao tiêu biểu của đồng bào dân tộc Nùng, chưng cất từ gạo nếp ngon, nguồn nước suối mát và men lá thảo mộc rừng gia truyền.',
    description = N'Sản phẩm chỉ dành cho người đủ tuổi theo quy định pháp luật; chọn mua chai có tem nhãn đầy đủ của hợp tác xã hoặc hộ nấu uy tín.',
    source_url = N'https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov',
    certification = N'OCOP 3 sao · Nghề truyền thống đồng bào dân tộc Nùng',
    season_window = N'Ủ nấu quanh năm (thịnh hành dịp lễ Tết & hội xuân vùng cao)',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Rượu men lá là thức uống truyền thống gắn liền với đời sống tiếp khách và lễ tết của đồng bào dân tộc Nùng ở Kiên Thành (từ 01/07/2025 hợp nhất cùng Kiên Lao thành xã Kiên Lao, tỉnh Bắc Ninh). Điểm làm nên bản sắc riêng không nằm ở công cụ chưng cất mà ở viên men lá được nặn thủ công từ cây thuốc rừng.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo ghi nhận của VOV và VnExpress, để làm một mẻ men chuẩn, người Nùng phải vào rừng hái từ 7 đến hơn 20 loại lá, rễ cây thuốc nam bí truyền (như cây trăm rễ, lá puông cai, vạt dính...) đem băm nhỏ, giã hoặc sắc lấy nước trộn cùng bột gạo tẻ, ủ cùng vỏ trấu để gây men tự nhiên. Gạo nấu cơm để nguội sau đó được trộn men hai lượt — ủ khô cho dậy hương rồi mới ủ nước bằng nước suối trong lành.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ liên kết thành hợp tác xã, kiểm soát an toàn thực phẩm và chuẩn hóa đóng chai, dán nhãn truy xuất nguồn gốc, Rượu men lá Kiên Thành đã trở thành sản phẩm OCOP tiêu biểu đầu tiên gắn với đồng bào dân tộc Nùng của vùng, được du khách mua làm quà khi ghé Khuôn Thần hoặc chợ phiên vùng cao.',
    characteristics = N'Rượu trong vắt, thơm dịu mùi thảo mộc rừng và gạo nếp, vị êm nhẹ đầu lưỡi, hậu ngọt thanh và hạn chế cảm giác khát nước sau khi dùng điều độ.',
    process_steps = N'Hái & phối thảo mộc rừng: Chọn các loại lá, rễ cây thuốc truyền thống phơi héo vừa rồi băm giã, sắc lấy nước.' + NCHAR(10) + N'Nặn viên men & ủ trấu: Trộn nước lá thuốc với bột gạo nếp/tẻ nặn viên tròn, xếp lên phên lót trấu ủ lên men tự nhiên.' + NCHAR(10) + N'Nấu cơm – ủ hai giai đoạn: Trộn men vào cơm gạo đồ chín để nguội, ủ khô vài ngày cho thơm rồi chan nước suối ủ ướt trong chum.' + NCHAR(10) + N'Chưng cất lửa nhỏ: Nấu cách thủy hoặc chưng cất truyền thống với lửa đều rồi hạ thổ cho rượu dịu trước khi đóng chai.',
    culinary_uses = N'Dùng tiếp khách với liều lượng vừa phải trong các dịp sum họp hoặc kết hợp ẩm thực vùng cao (thịt quay lá mắc mật, gà đồi, lạp sườn).',
    storage_guide = N'Đậy kín nắp chai, giữ nguyên tem nhãn của hợp tác xã, đặt nơi râm mát tránh nắng nóng; có thể bảo quản trong bình sành sứ để rượu thêm êm.',
    related_destination_slug = 'cho-phien-tan-son',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ruou-men-la-kien-thanh';

UPDATE dbo.Specialties
SET title = N'Xôi ngũ sắc & Bánh trứng kiến vùng cao',
    origin = N'Cộng đồng Tày – Nùng tại Tân Sơn, Sơn Hải, Biên Sơn & Kiên Lao',
    summary = N'Hai món nếp đậm bản sắc Tày – Nùng: xôi ngũ sắc tạo màu 100% từ lá rừng trên mâm lễ và bánh trứng kiến (pẻng rày) chỉ có vào cuối xuân tháng 3 âm lịch.',
    description = N'Xôi ngũ sắc thường bán tại chợ phiên sáng sớm vùng cao; riêng bánh trứng kiến phụ thuộc nguồn trứng kiến non tự nhiên theo mùa cuối xuân.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/trung-kien-thoi-tran-mien-tay-yen-tu-190.html',
    certification = N'Ẩm thực truyền thống đồng bào Tày – Nùng vùng cao Lục Ngạn',
    season_window = N'Xôi có tại các dịp lễ & chợ phiên · Bánh trứng kiến cuối xuân (tháng 3–4)',
    harvest_months = '1,2,3,4,9,10,11,12',
    story = N'Trong sinh hoạt văn hóa của đồng bào Nùng, Tày ở vùng cao Lục Ngạn (như Tân Sơn, Sơn Hải, Biên Sơn, Kiên Lao), mâm xôi ba màu hay năm màu gần như không thể thiếu vào dịp lễ Tết, ngày hội Sloong hao, cưới hỏi và chợ phiên sáng. Báo Bắc Ninh ghi nhận ngũ sắc tượng trưng cho ngũ hành hài hòa, được tạo màu hoàn toàn từ thảo mộc: màu trắng giữ nguyên sắc gạo nếp, màu tím từ lá cẩm, đỏ từ gấc hoặc lá cơm đỏ, vàng từ nghệ hoặc hoa dành dành và xanh từ lá giềng.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào cuối mùa xuân — khoảng tháng 3 âm lịch — vùng núi rừng Tây Yên Tử và Cấm Sơn lại có thêm món bánh trứng kiến (còn gọi là pẻng rày) rất hiếm gặp. Người dân vào rừng tìm những tổ kiến đen làm tổ trên cành cây cao, chọn phần trứng non trắng mẩy rồi sơ chế sạch.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo tư liệu cổng du lịch Bắc Ninh, trứng kiến sau khi phi thơm cùng hành khô và thịt băm (hoặc gia vị riêng từng nhà) được hòa quyện cùng lớp bột gạo nếp dẻo, gói trong lá vả non rồi đem đồ chín. Bánh dọn ra được cắt miếng vuông nhỏ, béo bùi hương rừng rất đặc trưng.',
    characteristics = N'Xôi ngũ sắc hạt nếp dẻo bóng, tách màu rành mạch không phai sang nhau và thoảng mùi lá rừng; bánh trứng kiến có vỏ bột nếp mềm mịn, nhân trứng kiến béo ngậy thơm mùi hành phi và lá vả.',
    process_steps = N'Tạo 5 màu lá rừng: Giã hoặc đun lá cẩm, gấc, hoa dành dành, lá giềng để ngâm riêng từng mẻ gạo nếp thơm trước khi đồ chõ gỗ.' + NCHAR(10) + N'Khai thác trứng kiến non: Cuối xuân tìm tổ kiến rừng lấy trứng non, đãi sạch trong nước ấm cho hết tạp chất rồi phi hành thơm.' + NCHAR(10) + N'Gói hấp bánh trứng kiến: Nhào bột nếp với nước ấm dàn mỏng lên lá vả, đặt nhân trứng kiến ở giữa, gập gọn rồi hấp cách thủy đến chín.',
    culinary_uses = N'Xôi ngũ sắc thưởng thức khi còn ấm cùng muối vừng lạc hoặc thịt gà đồi luộc; bánh trứng kiến dùng nóng vừa mới vớt chõ để cảm nhận vị béo ngậy mà không ngấy.',
    storage_guide = N'Cả hai món đều ngon nhất khi dùng trong ngày; nếu mang xa cần để nguội hẳn trước khi bọc lá chuối giữ ẩm, tránh ủ kín lúc đang nóng khiến xôi nhanh thiu.',
    related_destination_slug = 'ho-cam-son',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'xoi-ngu-sac-banh-trung-kien';

/* 2. Nâng cấp thông tin chính thống 2025-2026 và tọa độ cho 9 Địa điểm + bổ sung Bản Bắc Hoa */
UPDATE dbo.Destinations
SET title = N'Hồ Khuôn Thần',
    category = 'LANDSCAPE',
    area = N'Xã Kiên Lao – tỉnh Bắc Ninh (hợp nhất Kiên Lao & Kiên Thành)',
    summary = N'Mặt hồ rộng ~240 ha với năm đảo thông xanh soi bóng, thuộc quy hoạch Khu du lịch sinh thái – thể thao Khuôn Thần (~873 ha) gần vùng rừng Kiên Thành.',
    description = N'Hồ Khuôn Thần là điểm du lịch sinh thái trọng điểm ở phía Bắc vùng Chũ – Lục Ngạn. Mặt nước phẳng lặng bao bọc bởi rừng thông nhựa tạo tiểu khí hậu mát mẻ quanh năm, thuận tiện kết hợp dạo rừng thông, đi thuyền thăm năm đảo và ghé các vườn vải, vườn cam lân cận.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html',
    best_season = N'Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)',
    ideal_hours = N'06:00 – 09:00 & 15:30 – 17:30',
    suggested_duration = N'Nửa ngày – 1 ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~11 km về phía Bắc',
    landscape_story = N'Nằm gọn giữa vùng đồi xã Kiên Lao (từ 01/07/2025 hợp nhất từ Kiên Lao và Kiên Thành, tỉnh Bắc Ninh), hồ Khuôn Thần sở hữu ~240 ha mặt nước trong xanh cùng năm hòn đảo nhỏ phủ thông đứng soi bóng. Xung quanh lòng hồ là các cánh rừng thông nhựa và keo xanh mướt giúp điều hòa tiểu khí hậu cho cả vùng cây ăn quả xung quanh.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo Quyết định 1496/QĐ-UBND ngày 22/12/2021, khu vực này được quy hoạch thành Khu đô thị, du lịch sinh thái thể thao Khuôn Thần quy mô gần 873 ha. Sáng sớm, làn sương mỏng trên mặt hồ cùng tiếng thông reo mang lại không gian yên tĩnh tách biệt hẳn nhịp sống đô thị.',
    highlights = N'Đi thuyền khám phá 5 đảo thông: Lên thuyền tại khu vực bến đập ngắm thảm thông xanh phủ kín năm hòn đảo giữa lòng hồ.' + NCHAR(10) + N'Đi bộ & chụp ảnh rừng thông ven bờ: Men theo các triền đồi thông rợp bóng, đặc biệt đẹp lúc nắng sớm xuyên tán lá.' + NCHAR(10) + N'Dã ngoại gia đình cuối tuần: Bãi cỏ bằng phẳng gần đập chính rất phù hợp nghỉ trưa cùng giỏ trái cây địa phương.' + NCHAR(10) + N'Kết hợp tuyến Kiên Lao – Kiên Thành: Tham quan vùng vải thiều và tìm hiểu nghề nấu rượu men lá cổ truyền của người Nùng.',
    getting_there = N'Từ trung tâm phường Chũ di chuyển theo hướng Bắc vào xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy vào tận khu vực đập chính hồ Khuôn Thần.',
    visitor_notes = N'Mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ; tuyệt đối không đốt lửa dưới tán rừng thông khô và mang toàn bộ rác cá nhân về điểm tập kết.',
    specialty_slugs = 'vai-thieu,mat-ong,cam-luc-ngan',
    latitude = 21.4092,
    longitude = 106.5618,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ho-khuon-than';

UPDATE dbo.Destinations
SET title = N'Hồ Cấm Sơn',
    category = 'LANDSCAPE',
    area = N'Xã Sơn Hải & xã Tân Sơn – tỉnh Bắc Ninh (vùng Cấm Sơn, Hộ Đáp cũ)',
    summary = N'Công trình đại thủy nông dài gần 30 km, rộng 2.600 – 3.000 ha mặt nước với hàng chục đảo xanh quanh dãy núi Kẹm — nguồn cảm hứng của ca khúc “Hồ trên núi”.',
    description = N'Được ví như “Hạ Long trên núi”, hồ Cấm Sơn mang vẻ đẹp non nước hùng vĩ gắn liền với bản làng Tày, Nùng ven hồ. Du khách có thể thuê thuyền dạo lòng hồ, đón sương sớm giữa dãy núi Kẹm và thưởng thức ẩm thực bản địa.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/cam-son-ha-long-tren-can-dia-diem-du-lich-sinh-thai-thu-vi-o-tinh-bac-giang-802.html',
    best_season = N'Quanh năm (Đẹp nhất tháng 3–5 & 9–11)',
    ideal_hours = N'05:30 – 08:30 & 15:00 – 17:30',
    suggested_duration = N'Nửa ngày – 2 ngày 1 đêm',
    distance_from_center = N'Cách phường Chũ ~30 km về phía Đông Bắc (QL 279 / Sơn Hải)',
    landscape_story = N'Trải dài gần 30 km qua địa bàn xã Sơn Hải (hợp nhất Sơn Hải & Hộ Đáp) và xã Tân Sơn (hợp nhất Tân Sơn & Cấm Sơn) thuộc tỉnh Bắc Ninh, hồ Cấm Sơn có mặt nước bình quân 2.600 ha và mở rộng tới khoảng 3.000 ha vào mùa mưa lũ. Bao quanh lòng hồ là dãy núi Kẹm trùng điệp và hàng chục đảo nổi phủ xanh rợp bóng.' + NCHAR(10) + N'' + NCHAR(10) + N'Vẻ đẹp sơn thủy hữu tình và cuộc sống chài lưới thanh bình của đồng bào Tày, Nùng bên những nếp nhà sàn ven hồ chính là nguồn cảm hứng để nhạc sĩ Phó Đức Phương sáng tác nhạc phẩm nổi tiếng “Hồ trên núi”.',
    highlights = N'Du thuyền giữa dãy núi Kẹm & các đảo nổi: Xuất phát từ bến đập Cấm Sơn len lỏi qua những eo nước xanh thẳm yên bình.' + NCHAR(10) + N'Đón bình minh và sương mù lòng hồ: Khung cảnh mây sà sát mặt nước vào sáng sớm tạo nên bức tranh thủy mặc giữa núi rừng.' + NCHAR(10) + N'Thưởng thức cá lòng hồ & ẩm thực vùng cao: Cá lăng, cá chép lòng hồ ăn cùng xôi ngũ sắc hoặc bánh trứng kiến dịp cuối xuân.' + NCHAR(10) + N'Kết nối bản làng Tày – Nùng Sơn Hải & Tân Sơn: Thăm bến thuyền mộc và trải nghiệm nhịp sống chậm ven hồ.',
    getting_there = N'Từ phường Chũ đi theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 và Quốc lộ 279 lên khu vực Sơn Hải – đập Cấm Sơn khoảng 30 km. Đường vùng núi có nhiều khúc cua dốc, nên đi ban ngày và kiểm tra phanh xe trước khi đi.',
    visitor_notes = N'Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc nghỉ qua đêm; luôn mặc áo phao đúng quy định khi xuống thuyền và hỏi phép trước khi chụp ảnh đời sống gia đình người dân ven hồ.',
    specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    latitude = 21.5198,
    longitude = 106.5264,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ho-cam-son';

UPDATE dbo.Destinations
SET title = N'Vườn vải Lục Ngạn',
    category = 'ORCHARD',
    area = N'Phường Chũ, P. Phượng Sơn, xã Lục Ngạn & xã Đèo Gia – Bắc Ninh',
    summary = N'Thủ phủ vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam), hồ sơ số 107 tại Nhật Bản và sản phẩm đạt OCOP 5 sao cấp Quốc gia (Hồng Xuân), mở đón khách mùa vải chín.',
    description = N'Các triền đồi bát úp phủ kín tán vải xanh chuyển sắc đỏ rực từ cuối tháng 5 đến tháng 7. Trong vùng có hơn 140 vườn vải đẹp được địa phương giới thiệu đón khách trải nghiệm hái quả, từ vùng vải sớm Đèo Gia (Tân Lập cũ) đến vùng chính vụ phường Chũ và xã Lục Ngạn.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/luc-ngan-du-khach-trai-nghiem-ben-vuon-vai-triu-canh-922.html',
    best_season = N'Tháng 5 – Tháng 7 (Sớm Đèo Gia, chính vụ rộ tháng 6)',
    ideal_hours = N'05:30 – 09:00 & 15:30 – 17:30',
    suggested_duration = N'2 – 4 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ 3 – 12 km tùy khoảnh vườn',
    landscape_story = N'Theo Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), vùng lõi trồng vải thiều Lục Ngạn nằm trên địa bàn phường Chũ (gồm Hồng Giang, Thanh Hải, Trù Hựu cũ), phường Phượng Sơn (gồm Quý Sơn cũ), xã Lục Ngạn (gồm Giáp Sơn, Tân Quang, Phì Điền cũ) và xã Đèo Gia (gồm thôn Trại Thập – Tân Lập cũ chuyên vải chín sớm U Hồng, Thanh Hà).' + NCHAR(10) + N'' + NCHAR(10) + N'Vải thiều vùng này được Cục Sở hữu trí tuệ cấp Chỉ dẫn địa lý số 00015 từ năm 2008, bảo hộ tại Nhật Bản theo hồ sơ số 107 (năm 2021) và đạt OCOP 5 sao cấp Quốc gia với sản phẩm của HTX Hồng Xuân (Quyết định 2171/QĐ-BNN-VPĐP). Mỗi độ tháng 3 âm lịch, các triền đồi còn phủ hoa trắng thu hút hàng nghìn đàn ong về làm mật.',
    highlights = N'Chiêm ngưỡng đồi vải chín đỏ mâm xôi: Thu trọn khung cảnh bạt ngàn chùm quả đỏ au từ những điểm cao ven trục đường vườn.' + NCHAR(10) + N'Trải nghiệm hái vải sớm U Hồng & chính vụ: Tham quan vườn chín sớm tại Trại Thập (Đèo Gia) tháng 5–6 hoặc vườn chính vụ chuẩn VietGAP/GlobalGAP tại Chũ – Phượng Sơn.' + NCHAR(10) + N'Thưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát của quả vải vừa cắt cuống lúc sớm mai.' + NCHAR(10) + N'Tìm hiểu khâu tuyển chọn – xuất khẩu: Quan sát quy trình đóng gói, dán tem truy xuất nguồn gốc tại các HTX đón khách.',
    getting_there = N'Từ trung tâm phường Chũ theo Quốc lộ 31 rẽ vào các tuyến đường liên thôn khu vực Hồng Giang, Trù Hựu (P. Chũ), Quý Sơn (P. Phượng Sơn) hoặc hướng Giáp Sơn (xã Lục Ngạn) và Tân Lập cũ (xã Đèo Gia).',
    visitor_notes = N'Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ rộng vành và nước uống. Khi chụp ảnh và cắt quả thử, tuyệt đối không bẻ cành cấp hai hay giẫm lên gốc theo đúng hướng dẫn chủ vườn.',
    specialty_slugs = 'vai-thieu,vai-chin-som,mat-ong',
    latitude = 21.3718,
    longitude = 106.5442,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vuon-vai-luc-ngan';

UPDATE dbo.Destinations
SET title = N'Làng nghề mì Chũ Thủ Dương',
    category = 'CRAFT',
    area = N'Thôn Thủ Dương & Trại Lâm, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Làng nghề truyền thống trăm năm với hàng trăm hộ sản xuất từ gạo Bao Thai Hồng, nổi tiếng cùng những con đường phên mì trắng muốt phơi nắng và sản phẩm OCOP 3–4 sao.',
    description = N'Nằm bên dòng sông Lục Nam, thôn Thủ Dương và xóm nghề Trại Lâm là cái nôi của thương hiệu mì gạo Chũ bảo hộ Nhãn hiệu tập thể. Du khách có thể xem trọn quy trình xay bột cối đá, tráng bánh, phơi phên và chọn mua mì mới tại hợp tác xã.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/bac-ninh-khai-thac-gia-tri-lang-nghe-truyen-thong-de-phat-trien-du-lich-1226.html',
    best_season = N'Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)',
    ideal_hours = N'07:30 – 10:30 & 13:30 – 16:30',
    suggested_duration = N'1 – 2 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ ~3 km về phía Nam',
    landscape_story = N'Ven sông Lục Nam, thôn Thủ Dương và HTX Trại Lâm thuộc xã Nam Dương (tỉnh Bắc Ninh) lưu giữ nghề làm mì gạo truyền thống từ gạo Bao Thai Hồng trồng trên đất đồi kết hợp nước giếng làng trong lành. Hàng trăm hộ dân vẫn giữ nhịp sống nghề cần mẫn suốt bốn mùa.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào những ngày nắng hanh, khắp khoảng sân, bờ rào và bãi thoáng dọc đường làng rực sáng hàng nghìn phên nứa trải bánh tráng trắng ngà. Nhiều hợp tác xã như Hiền Phước, Hằng Hiếu hay Trại Lâm còn phát triển mì gạo lứt, mì ngũ sắc đạt chuẩn OCOP 3–4 sao phục vụ cả siêu thị lẫn xuất khẩu.',
    highlights = N'Tham quan khu xay cối đá & tráng bánh: Quan sát công đoạn nghiền bột nước mịn, ủ qua đêm và tráng lá bánh trên nồi hơi nóng.' + NCHAR(10) + N'Chụp ảnh con đường phên mì phơi nắng: Khung cảnh làng nghề đặc trưng nhất vào sáng nắng hanh ráo từ tháng 9 đến tháng 4.' + NCHAR(10) + N'Xem cắt sợi, bó con đều tăm tắp: Tìm hiểu kỹ thuật gấp cuộn lá bánh để sợi mì dai dẻo, không vụn gãy.' + NCHAR(10) + N'Mua mì OCOP tại cơ sở gốc: Lựa chọn mì gạo truyền thống, mì gạo lứt hoặc mì ngũ sắc rau củ từ Hiền Phước, Trại Lâm.',
    getting_there = N'Từ trung tâm phường Chũ qua cầu Chũ rẽ vào trục đường xã Nam Dương khoảng 3 km. Đường làng đã trải nhựa/bê tông thoáng rộng, xe máy và ô tô con vào thuận tiện.',
    visitor_notes = N'Nên chọn ngày trời nắng ráo (ngày mưa ẩm nhiều hộ nghỉ tráng bánh); liên hệ trước nếu đi theo đoàn và không chạm tay vào phên bánh đang phơi.',
    specialty_slugs = 'mi-chu',
    latitude = 21.3516,
    longitude = 106.5655,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'lang-nghe-mi-chu';

UPDATE dbo.Destinations
SET title = N'Điểm du lịch sinh thái Bầu Tiên',
    category = 'ORCHARD',
    area = N'Tổ dân phố Đồng Dao, P. Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)',
    summary = N'Được Sở VHTTDL công nhận Điểm du lịch cấp tỉnh từ tháng 6/2022, quy mô hơn 140 ha (120 ha mặt nước) do HTX Du lịch Đồng Dao đầu tư giữa thung lũng vải, cam, bưởi.',
    description = N'Điểm du lịch sinh thái cộng đồng Bầu Tiên kết hợp hài hòa giữa mặt hồ Bầu Tiên – Bầu Lầy rộng lớn và những triền đồi cây ăn quả bốn mùa. Đây là một trong 7 điểm du lịch cộng đồng trọng điểm được tỉnh phê duyệt hỗ trợ giai đoạn 2023–2030.',
    source_url = N'https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html',
    best_season = N'Tháng 5 – 7 (Mùa vải) & Tháng 10 – 1 (Mùa cam, bưởi)',
    ideal_hours = N'07:00 – 11:00 & 14:30 – 17:30',
    suggested_duration = N'Nửa ngày – 1 ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~6 km theo hướng P. Phượng Sơn',
    landscape_story = N'Tọa lạc tại tổ dân phố Đồng Dao, phường Phượng Sơn (xã Quý Sơn cũ, tỉnh Bắc Ninh), Điểm du lịch sinh thái Bầu Tiên được Sở VHTTDL công nhận là Điểm du lịch cấp tỉnh vào tháng 6/2022 và thu hút khoảng 20.000 lượt khách mỗi năm. Khuôn viên do HTX Du lịch Đồng Dao vận hành trải rộng hơn 140 ha, trong đó có khoảng 120 ha mặt nước hồ Bầu Tiên – Bầu Lầy.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ kết hợp mô hình sinh thái hồ nước – cắm trại glamping – nhà vườn đa giống cây ăn quả (vải thiều, cam lòng vàng, bưởi da xanh, ổi), Bầu Tiên có cảnh quan đón khách gần như quanh năm và nằm trong 7 điểm du lịch cộng đồng được tỉnh ưu tiên đầu tư đến năm 2030.',
    highlights = N'Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ tháng 6 đến đồi cam lòng vàng, bưởi ngọt trĩu quả mùa thu đông.' + NCHAR(10) + N'Trải nghiệm hồ nước & glamping: Nghỉ ngơi tại lều nghỉ ven hồ, chèo SUP, câu cá thư giãn giữa thung lũng xanh.' + NCHAR(10) + N'Tổ chức teambuilding & gia đình: Mặt bằng sân bãi rộng và đường nội bộ thuận tiện cho nhóm đông lẫn trẻ nhỏ.' + NCHAR(10) + N'Thưởng thức ẩm thực đồng quê bên hồ: Kết hợp gà đồi, mì Chũ và trái cây tươi hái tại vườn.',
    getting_there = N'Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phường Phượng Sơn (khu vực Quý Sơn cũ) khoảng 6 km là tới biển chỉ dẫn vào tổ dân phố Đồng Dao, đường nhựa rộng dễ đi.',
    visitor_notes = N'Liên hệ trước HTX Du lịch Đồng Dao nếu đi đoàn đông, đặt lều glamping nghỉ trưa hoặc đặt trước thực đơn ẩm thực địa phương.',
    specialty_slugs = 'vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan',
    latitude = 21.3845,
    longitude = 106.5122,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'sinh-thai-bau-tien';

UPDATE dbo.Destinations
SET title = N'Thung lũng cam bưởi & Điểm sinh thái Hoa Quả Sơn',
    category = 'ORCHARD',
    area = N'Xẻ Cũ (P. Chũ), Tân Mộc (xã Nam Dương) & P. Phượng Sơn – Bắc Ninh',
    summary = N'Vùng trồng cây có múi trọng điểm mang Chỉ dẫn địa lý Cam Lục Ngạn số 00144 (02/04/2025), nổi bật với Điểm du lịch sinh thái Hoa Quả Sơn tại thôn Xẻ Cũ (công nhận 2023).',
    description = N'Từ tháng 10 đến giáp Tết Nguyên đán, các triền đồi Xẻ Cũ, Tân Trường (phường Chũ), Tân Mộc (xã Nam Dương) và phường Phượng Sơn bước vào mùa cam lòng vàng CS1, cam đường Canh, cam V2 và bưởi da xanh trĩu cành.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/bac-ninh-nhon-nhip-mua-cam-buoi-1103.html',
    best_season = N'Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)',
    ideal_hours = N'07:30 – 10:30 & 14:00 – 16:30',
    suggested_duration = N'2 – 3 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ 5 – 12 km',
    landscape_story = N'Vùng cây có múi tập trung dọc phường Chũ (thôn Xẻ Cũ, Tân Trường – Thanh Hải cũ), xã Nam Dương (vùng Tân Mộc cũ) và phường Phượng Sơn. Ngày 02/04/2025, Cục Sở hữu trí tuệ ban hành Quyết định số 252/QĐ-SHTT cấp Chỉ dẫn địa lý số 00144 cho cam “Lục Ngạn” với 3 giống chủ lực: cam CS1 (lòng vàng), cam đường Canh (cam ngọt) và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Nổi bật trong cụm trải nghiệm là Điểm du lịch sinh thái Hoa Quả Sơn (tại thôn Xẻ Cũ, P. Chũ, rộng khoảng 10 ha do HTX Thanh Hải vận hành, công nhận năm 2023) — nơi du khách dễ dàng kết hợp tham quan vườn cam bưởi VietGAP/hữu cơ, chụp ảnh mùa quả chín vàng và ghé chùa Sẻ cổ lân cận.',
    highlights = N'Tham quan Điểm sinh thái Hoa Quả Sơn (Xẻ Cũ): Vườn mẫu ~10 ha trồng đủ cam lòng vàng, cam ngọt, bưởi da xanh, đào đường.' + NCHAR(10) + N'Nếm đối chiếu 3 giống cam Chỉ dẫn địa lý 00144: Thử vị thanh của cam CS1, ngọt sắc của cam Canh và mọng nước của cam V2.' + NCHAR(10) + N'Tìm hiểu vườn bưởi da xanh & bưởi ngọt Tân Mộc – Tân Trường: Quan sát kỹ thuật bao trái chống ruồi vàng chuẩn hữu cơ.' + NCHAR(10) + N'Chọn quà Tết cắt tại cây: Tự tay chọn những cặp cam bưởi còn cuống lá xanh tươi mang về.',
    getting_there = N'Đi từ Quốc lộ 31 rẽ vào đường liên phường hướng Xẻ Cũ – Thanh Hải cũ (cách trung tâm Chũ ~6 km) hoặc rẽ cầu Chũ sang trục Nam Dương – Tân Mộc.',
    visitor_notes = N'Hỏi nhà vườn trước loại giống đang đúng độ chín hái trong tuần; xin phép trước khi đi sâu vào hàng cây và không bẻ gãy cành mang quả.',
    specialty_slugs = 'cam-luc-ngan,buoi-ngot-luc-ngan',
    latitude = 21.3965,
    longitude = 106.4868,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'doi-cam-buoi-tan-moc';

UPDATE dbo.Destinations
SET title = N'Đền Hả (Di tích lịch sử Quốc gia)',
    category = 'HERITAGE',
    area = N'Thôn Kép 1, phường Chũ – tỉnh Bắc Ninh (xã Hồng Giang cũ)',
    summary = N'Tọa lạc trên gò Kỳ Lân (Rừng Từ), được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo QĐ 154/QĐ ngày 25/01/1991, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần).',
    description = N'Ngôi đền cổ kiến trúc chữ Tam nằm dưới tán cổ thụ xanh mát ngay giữa vùng vải thiều phường Chũ (Hồng Giang cũ). Hàng năm vào mùng 8 tháng Giêng âm lịch, lễ hội Đền Hả diễn ra trang trọng thu hút đông đảo người dân và du khách thập phương.',
    source_url = N'https://dulichbacninh.gov.vn/rMjQwMHY.html',
    best_season = N'Lễ hội mùng 8 tháng Giêng âm lịch & Quanh năm',
    ideal_hours = N'07:30 – 11:00 & 14:00 – 16:30',
    suggested_duration = N'1 – 2 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ ~5 km về phía Tây',
    landscape_story = N'Tọa lạc trên núi/gò Kỳ Lân (Rừng Từ) thuộc thôn Kép 1, phường Chũ (trước đây là xã Hồng Giang, huyện Lục Ngạn), Đền Hả được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo Quyết định số 154/QĐ ngày 25/01/1991 của Bộ Văn hóa – Thông tin.' + NCHAR(10) + N'' + NCHAR(10) + N'Ngôi đền có kiến trúc kiểu chữ Tam truyền thống, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần) – vị phò mã nhà Lý và thủ lĩnh người Tày vùng Động Giáp có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI (1075–1077) bên phòng tuyến sông Như Nguyệt. Vào mùng 8 tháng Giêng hàng năm, lễ hội Đền Hả tái hiện nghi lễ rước kiệu cổ truyền cùng nhiều sinh hoạt văn hóa cộng đồng đặc sắc.',
    highlights = N'Chiêm bái kiến trúc chữ Tam dưới tán cổ thụ: Không gian linh thiêng, rợp bóng cây cổ thụ ngay cạnh triền đồi vải thiều.' + NCHAR(10) + N'Tìm hiểu lịch sử phòng tuyến chống Tống 1075–1077: Dấu ấn hào khí của tướng quân Thân Cảnh Phúc (Vũ Thành tôn thần).' + NCHAR(10) + N'Hòa mình vào Lễ hội Đền Hả (mùng 8 tháng Giêng): Nghi thức rước kiệu truyền thống và các trò chơi dân gian vùng Chũ.' + NCHAR(10) + N'Ghép tuyến thuận đường cùng vườn vải Hồng Giang & Hồ Khuôn Thần: Cách vườn vải chỉ vài phút chạy xe.',
    getting_there = N'Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phía Tây khoảng 4 km tới khu vực ngã ba Kép – Hồng Giang, rẽ vào hơn 1 km là tới cổng Đền Hả (đường lớn cho ô tô du lịch).',
    visitor_notes = N'Ăn mặc trang nghiêm, lịch sự khi bước vào nội tự; giữ gìn vệ sinh và không tự ý chạm vào đồ thờ, sắc phong cổ trong khuôn viên di tích.',
    specialty_slugs = 'vai-thieu,mi-chu',
    latitude = 21.3764,
    longitude = 106.5338,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'den-ha-hong-giang';

UPDATE dbo.Destinations
SET title = N'Chùa Am Vãi (Am Ni Tự)',
    category = 'HERITAGE',
    area = N'Đỉnh núi Am Vãi, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Ngôi cổ tự hơn 700 năm gắn với Thiền phái Trúc Lâm Yên Tử thời Lý – Trần, xếp hạng Di tích cấp Quốc gia năm 2017; nổi tiếng với hai tháp đá cổ, dấu chân Phật và Chợ Âm Dương tháng 3 âm lịch.',
    description = N'Nằm trên sườn Tây dãy Yên Tử (dãy Huyền Đinh), Chùa Am Vãi thu hút du khách hành hương và leo núi săn mây ngắm trọn thung lũng sông Lục Nam, kết hợp trải nghiệm phiên chợ Âm Dương đặc sắc đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch.',
    source_url = N'https://dulichbacninh.gov.vn/rMjM4OXY.html',
    best_season = N'Tháng 1 – 3 âm lịch (Chợ Âm Dương 1/3 âm lịch; Hội 23/3 âm lịch)',
    ideal_hours = N'06:30 – 10:30 & 14:30 – 17:00',
    suggested_duration = N'Nửa ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~10 km về phía Nam',
    landscape_story = N'Chùa Am Vãi (tên chữ là Am Ni Tự) tọa lạc trên núi Am Ni thuộc dãy Huyền Đinh — sườn Tây dãy Yên Tử, địa bàn xã Nam Dương, tỉnh Bắc Ninh. Được xếp hạng Di tích cấp tỉnh năm 2002 và chính thức công nhận Di tích lịch sử – văn hóa cấp Quốc gia năm 2017, ngôi cổ tự hình thành từ thời Lý – Trần với hơn 700 năm lịch sử gắn cùng Thiền phái Trúc Lâm Yên Tử.' + NCHAR(10) + N'' + NCHAR(10) + N'Hiện chùa còn lưu giữ hai ngôi tháp đá cổ, dấu tích Hang Tiền, Hang Gạo, Giếng Tiên quanh năm không cạn, Bàn cờ Tiên và phiến đá dấu chân Phật. Đặc biệt, đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch diễn ra phiên chợ Âm Dương độc đáo, nối tiếp bởi ngày hội chùa vào 23 tháng 3 âm lịch.',
    highlights = N'Chiêm bái Am Ni Tự & hai ngôi tháp đá cổ: Cảm nhận dấu ấn Thiền phái Trúc Lâm Yên Tử trên đỉnh núi thiêng.' + NCHAR(10) + N'Khám phá hệ thống tích cổ trên núi: Giếng Tiên, Bàn cờ Tiên, Hang Tiền, Hang Gạo và tảng đá in dấu chân Phật.' + NCHAR(10) + N'Săn mây & ngắm sông Lục Nam uốn lượn: Mở rộng tầm mắt bao quát vùng đồi vải và cánh đồng Nam Dương bên dưới.' + NCHAR(10) + N'Tìm hiểu Chợ Âm Dương (đêm mùng 1/3 âm lịch) & hội 23/3 âm lịch: Kết hợp ghé làng nghề mì Chũ Thủ Dương ngay dưới chân tuyến đường.',
    getting_there = N'Từ trung tâm phường Chũ qua cầu Chũ vào xã Nam Dương, đi qua thôn Thủ Dương hướng về chân núi Am Vãi (~10 km). Du khách gửi xe dưới chân núi rồi đi bộ theo đường bậc đá lên chùa.',
    visitor_notes = N'Đi giày thể thao bám tốt, mang nước uống và trang phục gọn lịch sự khi hành hương leo bậc núi; nếu dự hội Chợ Âm Dương ban đêm cần chuẩn bị đèn pin và áo khoác ấm.',
    specialty_slugs = 'mi-chu,vai-thieu-say-kho',
    latitude = 21.3268,
    longitude = 106.5685,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'chua-am-vai';

UPDATE dbo.Destinations
SET title = N'Chợ phiên & Hội hát Sloong hao Tân Sơn',
    category = 'CULTURE',
    area = N'Xã Tân Sơn – tỉnh Bắc Ninh (hợp nhất Tân Sơn & Cấm Sơn)',
    summary = N'Không gian giao thương vùng cao nổi tiếng với Chợ tình Thác Lười – Phiên chợ Xuân Tân Sơn (11–14 tháng Giêng) và những làn điệu hát đối đáp Sloong hao, hát Sli của đồng bào Nùng, Tày.',
    description = N'Ghé xã vùng cao Tân Sơn để hòa mình vào phiên chợ sáng sớm còn vương sương núi, thưởng thức xôi ngũ sắc, bánh trứng kiến mùa xuân và lắng nghe làn điệu dân ca giao duyên vang vọng giữa đồi núi Đông Bắc.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
    best_season = N'Phiên chợ sáng quanh năm · Hội Xuân 11–14 tháng Giêng',
    ideal_hours = N'06:00 – 10:30 sáng',
    suggested_duration = N'2 – 3 giờ',
    distance_from_center = N'Cách phường Chũ ~30 – 35 km về phía Bắc (qua ĐT 290 – QL 279)',
    landscape_story = N'Sau Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), xã Tân Sơn mới được hợp nhất từ xã Tân Sơn và xã Cấm Sơn (tỉnh Bắc Ninh). Đây là vùng cư trú lâu đời và đậm đặc bản sắc của đồng bào Nùng, Tày gắn liền với Phiên chợ Xuân vùng cao Tân Sơn (còn gọi là Chợ tình Thác Lười), diễn ra tưng bừng từ ngày 11 đến 14 tháng Giêng âm lịch.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại phiên chợ sáng thường nhật cũng như ngày hội xuân, bà con diện áo chàm truyền thống mang nông sản rừng, mật ong hoa vải, xôi ngũ sắc, măng đắng ra trao đổi và cất tiếng hát Sloong hao đối đáp giao duyên đầy trữ tình.',
    highlights = N'Hòa nhịp Phiên chợ Xuân & Hội hát Sloong hao (11–14 tháng Giêng): Lắng nghe những làn điệu dân ca giao duyên lâu đời của người Nùng.' + NCHAR(10) + N'Khám phá sạp hàng chợ phiên sáng sớm: Tìm mua mật ong vùng hoa vải, nông sản rừng, dụng cụ mây tre và thổ cẩm thủ công.' + NCHAR(10) + N'Thưởng thức ẩm thực vùng cao nóng hổi: Xôi ngũ sắc, bánh dày, phở chua, bánh trứng kiến cuối xuân và rượu men lá.' + NCHAR(10) + N'Ghép tuyến thăm Bản Bắc Hoa & Hồ Cấm Sơn: Chỉ mất vài phút di chuyển sang các điểm du lịch sinh thái – cộng đồng cùng địa bàn xã.',
    getting_there = N'Từ phường Chũ đi Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 qua Phong Vân vào Quốc lộ 279 hướng Lạng Sơn tới trung tâm xã Tân Sơn.',
    visitor_notes = N'Chợ phiên họp rất sớm từ 06:00 và vãn khách sau 10:30 trưa; tôn trọng phong tục văn hóa và xin phép trước khi chụp ảnh chân dung bà con dân tộc.',
    specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    latitude = 21.5462,
    longitude = 106.6085,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'cho-phien-tan-son';

IF NOT EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'ban-bac-hoa')
BEGIN
    INSERT INTO dbo.Destinations (
        slug, title, category, area, summary, description, source_url, sort_order, is_featured, status,
        best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
        highlights, getting_there, visitor_notes, specialty_slugs, latitude, longitude
    )
    VALUES (
        'ban-bac-hoa', N'Bản Bắc Hoa (Làng cổ nhà trình tường)', 'CULTURE', N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh',
        N'Điểm du lịch cộng đồng tiêu biểu trong 7 điểm cộng đồng được tỉnh đầu tư giai đoạn 2023–2030, lưu giữ nguyên vẹn cụm nhà trình tường đất nện dày 40–50 cm lợp ngói âm dương của người Nùng.', N'Nằm yên bình giữa thung lũng núi rừng Tân Sơn gần hồ Cấm Sơn, Bản Bắc Hoa gây ấn tượng bởi kiến trúc nhà trình tường cổ “mùa đông ấm, mùa hè mát”, không hàng rào chia cắt, rực rỡ hoa mận, hoa cải mùa xuân và sinh hoạt văn hóa Sloong hao đặc sắc.', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
        100, 0, 'PUBLISHED',
        N'Đẹp nhất Mùa Xuân (hoa cải – hoa mận) & Quanh năm', N'07:00 – 11:00 & 14:30 – 17:00', N'2 – 4 giờ',
        N'Cách phường Chũ ~24 – 25 km (cách trung tâm xã Tân Sơn ~2 km)', N'Thôn Bắc Hoa (xã Tân Sơn, tỉnh Bắc Ninh) là ngôi làng cổ của đồng bào dân tộc Nùng còn bảo tồn được cụm kiến trúc nhà trình tường truyền thống hiếm có ở vùng Đông Bắc. Những bức tường đất sét nện thủ công trong khuôn gỗ dày 40–50 cm kết hợp mái ngói âm dương rêu phong mang lại đặc tính “mùa đông ấm, mùa hè mát”, quần tụ thành khu lõi không rào chắn kiên cố mà kết nối bằng lối đi chung và bờ đá mộc mạc.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ giá trị nguyên sơ đó, Bản Bắc Hoa là một trong 7 điểm du lịch cộng đồng tiêu biểu được UBND tỉnh phê duyệt danh sách hỗ trợ quy hoạch 1/500 và đầu tư hạ tầng giai đoạn 2023–2030.',
        N'Chiêm ngưỡng cụm nhà trình tường mái ngói âm dương: Khám phá kỹ thuật dựng tường đất nện không cột kèo độc đáo tồn tại qua nhiều thế hệ.' + NCHAR(10) + N'Ngắm thung lũng hoa mùa xuân: Tháng 1–3 âm lịch bản làng rực sắc hoa đào, hoa mận và thảm hoa cải vàng quanh nhà.' + NCHAR(10) + N'Giao lưu văn hóa Nùng & dệt thổ cẩm: Nghe câu hát Sloong hao của câu lạc bộ văn nghệ bản và thưởng thức xôi ngũ sắc nóng.' + NCHAR(10) + N'Kết hợp tham quan Hồ Cấm Sơn & Chợ phiên Tân Sơn: Ba điểm nằm cùng trục không gian du lịch vùng cao Tân Sơn – Sơn Hải.', N'Từ trung tâm phường Chũ theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 khoảng 15 km rồi rẽ Quốc lộ 279 chừng 7 km hướng Lạng Sơn tới trung tâm xã Tân Sơn, đi tiếp đường nhựa ~2 km vào thôn Bắc Hoa.', N'Giữ yên tĩnh cho không gian sinh hoạt của hộ dân vùng lõi; không tự ý bước vào hiên nhà riêng khi chưa được gia chủ đồng ý và mang giày đế bằng dễ di chuyển trên lối đất đá.',
        'xoi-ngu-sac-banh-trung-kien,mat-ong,ruou-men-la-kien-thanh', 21.5711, 106.6389
    );
END
ELSE
BEGIN
    UPDATE dbo.Destinations
    SET title = N'Bản Bắc Hoa (Làng cổ nhà trình tường)',
        category = 'CULTURE',
        area = N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh',
        summary = N'Điểm du lịch cộng đồng tiêu biểu trong 7 điểm cộng đồng được tỉnh đầu tư giai đoạn 2023–2030, lưu giữ nguyên vẹn cụm nhà trình tường đất nện dày 40–50 cm lợp ngói âm dương của người Nùng.',
        description = N'Nằm yên bình giữa thung lũng núi rừng Tân Sơn gần hồ Cấm Sơn, Bản Bắc Hoa gây ấn tượng bởi kiến trúc nhà trình tường cổ “mùa đông ấm, mùa hè mát”, không hàng rào chia cắt, rực rỡ hoa mận, hoa cải mùa xuân và sinh hoạt văn hóa Sloong hao đặc sắc.',
        source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
        best_season = N'Đẹp nhất Mùa Xuân (hoa cải – hoa mận) & Quanh năm',
        ideal_hours = N'07:00 – 11:00 & 14:30 – 17:00',
        suggested_duration = N'2 – 4 giờ',
        distance_from_center = N'Cách phường Chũ ~24 – 25 km (cách trung tâm xã Tân Sơn ~2 km)',
        landscape_story = N'Thôn Bắc Hoa (xã Tân Sơn, tỉnh Bắc Ninh) là ngôi làng cổ của đồng bào dân tộc Nùng còn bảo tồn được cụm kiến trúc nhà trình tường truyền thống hiếm có ở vùng Đông Bắc. Những bức tường đất sét nện thủ công trong khuôn gỗ dày 40–50 cm kết hợp mái ngói âm dương rêu phong mang lại đặc tính “mùa đông ấm, mùa hè mát”, quần tụ thành khu lõi không rào chắn kiên cố mà kết nối bằng lối đi chung và bờ đá mộc mạc.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ giá trị nguyên sơ đó, Bản Bắc Hoa là một trong 7 điểm du lịch cộng đồng tiêu biểu được UBND tỉnh phê duyệt danh sách hỗ trợ quy hoạch 1/500 và đầu tư hạ tầng giai đoạn 2023–2030.',
        highlights = N'Chiêm ngưỡng cụm nhà trình tường mái ngói âm dương: Khám phá kỹ thuật dựng tường đất nện không cột kèo độc đáo tồn tại qua nhiều thế hệ.' + NCHAR(10) + N'Ngắm thung lũng hoa mùa xuân: Tháng 1–3 âm lịch bản làng rực sắc hoa đào, hoa mận và thảm hoa cải vàng quanh nhà.' + NCHAR(10) + N'Giao lưu văn hóa Nùng & dệt thổ cẩm: Nghe câu hát Sloong hao của câu lạc bộ văn nghệ bản và thưởng thức xôi ngũ sắc nóng.' + NCHAR(10) + N'Kết hợp tham quan Hồ Cấm Sơn & Chợ phiên Tân Sơn: Ba điểm nằm cùng trục không gian du lịch vùng cao Tân Sơn – Sơn Hải.',
        getting_there = N'Từ trung tâm phường Chũ theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 khoảng 15 km rồi rẽ Quốc lộ 279 chừng 7 km hướng Lạng Sơn tới trung tâm xã Tân Sơn, đi tiếp đường nhựa ~2 km vào thôn Bắc Hoa.',
        visitor_notes = N'Giữ yên tĩnh cho không gian sinh hoạt của hộ dân vùng lõi; không tự ý bước vào hiên nhà riêng khi chưa được gia chủ đồng ý và mang giày đế bằng dễ di chuyển trên lối đất đá.',
        specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,mat-ong,ruou-men-la-kien-thanh',
        latitude = 21.5711,
        longitude = 106.6389,
        updated_at = SYSUTCDATETIME()
    WHERE slug = 'ban-bac-hoa';
END;

DECLARE @BacHoaId INT = (SELECT destination_id FROM dbo.Destinations WHERE slug = 'ban-bac-hoa');
IF @BacHoaId IS NOT NULL
BEGIN

    IF NOT EXISTS (
        SELECT 1 FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND asset_name = 'ban-bac-hoa-tan-son.webp'
    )
    BEGIN
        INSERT INTO dbo.DestinationImages (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
        VALUES (@BacHoaId, 'ban-bac-hoa-tan-son.webp', 0, N'Du khách tham quan cụm nhà trình tường lợp ngói âm dương tại Bản Bắc Hoa, xã Tân Sơn', N'Bản Bắc Hoa Tân Sơn · Báo Bắc Giang', 0, 10, 1, 1);
    END;

    IF NOT EXISTS (
        SELECT 1 FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND asset_name = 'van-hoa-tan-son.webp'
    )
    BEGIN
        INSERT INTO dbo.DestinationImages (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
        VALUES (@BacHoaId, 'van-hoa-tan-son.webp', 0, N'Người dân bản địa trong trang phục chàm truyền thống tại vùng cao Tân Sơn', N'Văn hóa người Nùng Tân Sơn · Báo Bắc Giang', 0, 20, 1, 1);
    END;

    UPDATE d
    SET d.cover_photo_id = COALESCE(d.cover_photo_id, (
        SELECT TOP 1 photo_id FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND published = 1
        ORDER BY sort_order, photo_id
    ))
    FROM dbo.Destinations AS d
    WHERE d.destination_id = @BacHoaId;
END;

/* 3. Nâng cấp và bổ sung 15 Đầu mối thực địa, HTX OCOP & Điểm du lịch */
DECLARE @Hubs TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    role_badge NVARCHAR(100) NOT NULL,
    location NVARCHAR(220) NOT NULL,
    highlight NVARCHAR(1000) NOT NULL,
    visitor_guide NVARCHAR(1000) NOT NULL,
    destination_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    specialty_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    source_label NVARCHAR(240) NULL,
    source_url NVARCHAR(1500) NULL,
    sort_order INT NOT NULL
);

INSERT INTO @Hubs (slug, name, role_badge, location, highlight, visitor_guide, destination_slugs, specialty_slugs, source_label, source_url, sort_order)
VALUES

    ('htx-mi-chu-trai-lam-thu-duong', N'Hợp tác xã Mì gạo Chũ Trại Lâm & Xóm nghề Thủ Dương', N'HTX Làng nghề & OCOP', N'Thôn Trại Lâm & thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh', N'Tráng bánh từ gạo Bao Thai Hồng xay cối đá, phơi phên nứa dọc ngõ làng những ngày nắng ráo và thái sợi, bó con thủ công.', N'Nên ghé vào buổi sáng ngày nắng (07:30 – 10:30) để xem phơi bánh; khi mua tại xưởng hãy đối chiếu tên cơ sở, ngày đóng gói và hướng dẫn chần mì trên bao bì.', 'lang-nghe-mi-chu,chua-am-vai', 'mi-chu', N'VnExpress · Phóng sự ảnh tại HTX Trại Lâm, Nam Dương', N'https://vnexpress.net/nghe-lam-mi-chu-o-bac-giang-4691042.html', 10),
    ('htx-mi-chu-hien-phuoc-thu-duong', N'HTX Sản xuất Kinh doanh & Tiêu thụ Mỳ gạo Chũ Hiền Phước', N'OCOP 3–4 sao · Làng nghề Thủ Dương', N'Thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh', N'Đơn vị tiêu biểu phát triển các dòng mì Chũ truyền thống, mì gạo lứt và mì ngũ sắc rau củ đạt chuẩn OCOP 3–4 sao từ gạo Bao Thai Hồng.', N'Liên hệ trước khi tham quan theo đoàn để xem quy trình ủ bột qua đêm, phơi phên sạch và chọn mua hộp quà mì Chũ OCOP dán tem truy xuất nguồn gốc.', 'lang-nghe-mi-chu', 'mi-chu', N'Báo Nhân Dân · Đưa hương vị mì Chũ Thủ Dương ra thế giới', N'https://nhandan.vn/dua-huong-vi-viet-nam-den-the-gioi-post891771.html', 20),
    ('htx-nong-nghiep-hong-xuan-ocop-5-sao', N'HTX Nông nghiệp & DV tổng hợp Hồng Xuân (Vải thiều OCOP 5 sao)', N'OCOP 5 sao cấp Quốc gia · GlobalGAP', N'Khu vực Hồng Giang cũ, phường Chũ – tỉnh Bắc Ninh', N'Chủ thể sản phẩm “Vải thiều Lục Ngạn Hồng Xuân” được công nhận OCOP 5 sao cấp Quốc gia theo QĐ 2171/QĐ-BNN-VPĐP (04/07/2024), xuất khẩu Nhật Bản, EU, Mỹ.', N'Đặt lịch trước với hợp tác xã để tham quan vùng nguyên liệu VietGAP/GlobalGAP trong mùa thu hoạch tháng 6 và tìm hiểu quy chuẩn đóng gói xuất khẩu.', 'vuon-vai-luc-ngan,den-ha-hong-giang', 'vai-thieu,vai-thieu-say-kho', N'Báo Nhân Dân · Chuẩn hóa vùng trồng vải thiều xuất khẩu', N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html', 30),
    ('vung-vai-chinh-vu-hong-giang-quy-son', N'Vùng vải thiều chính vụ phường Chũ – Phượng Sơn – xã Lục Ngạn', N'Vùng Chỉ dẫn địa lý 00015 & MAFF 107', N'Phường Chũ, P. Phượng Sơn & xã Lục Ngạn (Giáp Sơn cũ) – Bắc Ninh', N'Tâm điểm vùng vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam) và hồ sơ số 107 tại Nhật Bản với địa hình đồi sỏi cơm thoát nước tốt.', N'Liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để xác nhận khoảnh đồi đang vào độ chín đỏ và khung giờ cắt quả sáng sớm (05:30 – 09:00).', 'vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than', 'vai-thieu,vai-thieu-say-kho', N'Cục Sở hữu trí tuệ · Hồ sơ Chỉ dẫn địa lý Lục Ngạn', N'https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan', 40),
    ('vuon-vai-chin-som-trai-thap-tan-lap', N'Vùng vải chín sớm U Hồng & Thanh Hà thôn Trại Thập (xã Đèo Gia)', N'Vùng vải đầu vụ tháng 5', N'Thôn Trại Thập, xã Đèo Gia (Tân Lập cũ) & P. Phượng Sơn – Bắc Ninh', N'Nơi mở màn mùa thu hoạch vải từ trung tuần tháng 5 với giống vải U Hồng quả lớn, vai ửng hồng và vải Thanh Hà cùi giòn ráo.', N'Khi thăm vườn đầu vụ, hãy hỏi chủ vườn phân biệt cây đang hái giống U Hồng hay Thanh Hà để chọn đúng khẩu vị ngọt thanh hoặc chua dịu nhẹ.', 'vuon-vai-luc-ngan', 'vai-chin-som,vai-thieu', N'Thông tấn xã Việt Nam · Thu hoạch vải sớm tại Tân Lập', N'https://vnanet.vn/vi/anh/anh-thoi-su-trong-nuoc-1014/bac-giang-nong-dan-luc-ngan-thu-hoach-vai-chin-som-6726251.html', 50),
    ('nha-vuon-cam-buoi-xe-cu-tan-truong', N'Nhà vườn cây có múi thôn Xẻ Cũ, Tân Trường & Tân Mộc', N'Chỉ dẫn địa lý 00144 · Cam – Bưởi Thu Đông', N'P. Chũ (Xẻ Cũ, Tân Trường), xã Nam Dương (Tân Mộc) & P. Phượng Sơn', N'Vùng bảo hộ Chỉ dẫn địa lý số 00144 cho cam Lục Ngạn (CS1 lòng vàng, cam đường Canh, cam V2) kết hợp bưởi da xanh, bưởi ngọt theo quy trình VietGAP/hữu cơ.', N'Mùa thu hoạch kéo dài từ tháng 10 đến giáp Tết Nguyên đán. Hãy xin nếm thử từng giống tại cây trước khi nhờ nhà vườn cắt cuống tươi đóng thùng.', 'doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than', 'cam-luc-ngan,buoi-ngot-luc-ngan', N'Trung tâm Khuyến nông Quốc gia · Vùng cây có múi Xẻ Cũ', N'https://khuyennongvn.gov.vn/ky-thuat-trong-trot/bac-giang-hieu-qua-kinh-te-cao-tu-trong-buoi-da-xanh-o-luc-ngan-20653.html', 60),
    ('diem-du-lich-sinh-thai-hoa-qua-son', N'Điểm du lịch sinh thái Hoa Quả Sơn (HTX SXNN & TMDV Thanh Hải)', N'Điểm du lịch sinh thái công nhận 2023', N'Thôn Xẻ Cũ (Thanh Hải cũ), phường Chũ – tỉnh Bắc Ninh', N'Khuôn viên sinh thái rộng ~10 ha công nhận từ năm 2023, trồng tập trung bưởi da xanh, bưởi ngọt, cam lòng vàng, cam ngọt và đào đường kết hợp đón khách trải nghiệm.', N'Thuận tiện ghé cùng chùa Sẻ cổ và các vườn cây phường Chũ trong nửa ngày; hỏi trước HTX các giống quả đang vào kỳ cắt hái trong tuần.', 'doi-cam-buoi-tan-moc', 'cam-luc-ngan,buoi-ngot-luc-ngan', N'Cục Du lịch Quốc gia Việt Nam · Những vườn cây có múi ở Lục Ngạn', N'https://vietnamtourism.gov.vn/post/44118', 70),
    ('khu-sinh-thai-bau-tien-dong-giao', N'Điểm du lịch sinh thái Bầu Tiên & HTX Du lịch Đồng Dao', N'Điểm du lịch cấp tỉnh (2022) · Cộng đồng 2023–2030', N'Tổ dân phố Đồng Dao, phường Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)', N'Diện tích hơn 140 ha (120 ha mặt nước hồ Bầu Tiên – Bầu Lầy) giữa đồi vải, cam, bưởi; được công nhận Điểm du lịch từ 6/2022 và thu hút ~20.000 lượt khách/năm.', N'Đường nhựa vào khu Đồng Dao cách trung tâm phường Chũ ~6 km; nên đặt trước lều glamping hoặc bữa trưa gà đồi – mì Chũ khi đi theo đoàn.', 'sinh-thai-bau-tien,doi-cam-buoi-tan-moc,vuon-vai-luc-ngan', 'vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan', N'Cổng thông tin Du lịch Bắc Ninh · Điểm du lịch sinh thái Hồ Bầu Tiên', N'https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html', 80),
    ('trai-ong-mua-hoa-vai-tan-son', N'Đàn ong mùa hoa vải xã Tân Sơn, Biên Sơn & Kiên Lao', N'Nhãn hiệu chứng nhận · OCOP 3–4 sao', N'Các xã Tân Sơn, Biên Sơn, Kiên Lao & P. Phượng Sơn – Bắc Ninh', N'Mỗi độ tháng 3–4 dương lịch khi hoa vải nở trắng đồi, hàng nghìn đàn ong được đặt dưới tán cây để khai thác mật hoa vải vàng sáng, kết hợp công nghệ hạ thủy phần.', N'Khi chọn mua mật ong hoa vải, hãy hỏi rõ trại ong địa điểm đặt đàn, đợt quay mật tháng 3–4 và kiểm tra tem OCOP trên nhãn chai thủy tinh.', 'vuon-vai-luc-ngan,ho-khuon-than,cho-phien-tan-son,ban-bac-hoa', 'mat-ong', N'Báo Nhân Dân · Mùa ong lấy mật hoa vải Lục Ngạn', N'https://nhandan.vn/anh-mua-ong-lay-mat-hoa-vai-o-luc-ngan-post745203.html', 90),
    ('lo-say-vai-va-long-vai-vung-chu', N'HTX DV nông nghiệp Hằng Hiếu & Lò sấy điện Sàng Bến', N'OCOP 4 sao Vải sấy · Chế biến sau thu hoạch', N'Phường Chũ & xã Lục Ngạn (thôn Sàng Bến, Tân Quang cũ) – Bắc Ninh', N'Chế biến vải thiều tươi đạt chuẩn VietGAP bằng hệ thống sấy nhiệt điện khép kín tạo sản phẩm Vải sấy khô Hằng Hiếu OCOP 4 sao và long vải tách hạt đóng túi chân không.', N'Phân biệt rõ vải sấy nguyên quả (vỏ nâu giòn, còn hạt) và long vải (đã tách vỏ, bỏ hạt); kiểm tra kỹ tem OCOP 4 sao, độ khô ráo và hạn sử dụng.', 'vuon-vai-luc-ngan,chua-am-vai', 'vai-thieu-say-kho,vai-thieu', N'Báo Nhân Dân · Hồ sơ OCOP 4 sao Vải thiều sấy khô Hằng Hiếu', N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html', 100),
    ('ho-nau-ruou-men-la-kien-thanh', N'Làng nghề Rượu men lá Kiên Thành (xã Kiên Lao)', N'OCOP 3 sao · Nghề cổ truyền người Nùng', N'Vùng Kiên Thành cũ (nay thuộc xã Kiên Lao) – tỉnh Bắc Ninh', N'Ủ rượu hai giai đoạn từ gạo ngon kết hợp nước suối và viên men làm từ nhiều loại lá, rễ cây thuốc rừng bí truyền của đồng bào Nùng.', N'Khi mua làm quà, hãy chọn chai có nhãn ghi rõ tên hợp tác xã tại Kiên Lao/Kiên Thành, nồng độ cồn, tem OCOP và ngày đóng chai.', 'cho-phien-tan-son,ho-cam-son,ho-khuon-than,ban-bac-hoa', 'ruou-men-la-kien-thanh', N'VOV · Nghề làm rượu men lá của người Nùng ở Kiên Thành', N'https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov', 110),
    ('ben-thuyen-dao-thong-khuon-than', N'Quy hoạch Khu sinh thái Khuôn Thần, 5 Đảo thông & Bến thuyền', N'Quy hoạch 873 ha (QĐ 1496/QĐ-UBND)', N'Xã Kiên Lao – tỉnh Bắc Ninh (cách trung tâm Chũ ~11 km)', N'Mặt hồ 240 ha với 5 đảo thông nổi xanh mát thuộc quy hoạch Khu đô thị – du lịch sinh thái thể thao Khuôn Thần, thích hợp dã ngoại và đi thuyền lòng hồ.', N'Mặc áo phao đầy đủ khi đi thuyền lòng hồ; tuyệt đối không đốt lửa dưới tán thông khô và thu gom toàn bộ rác sau buổi dã ngoại.', 'ho-khuon-than', 'vai-thieu,mat-ong,cam-luc-ngan', N'Cổng thông tin Du lịch Bắc Ninh · Một thoáng yên bình hồ Khuôn Thần', N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html', 120),
    ('ben-dap-cam-son-va-cho-phien-tan-son', N'Bến thuyền Hồ Cấm Sơn & Phiên chợ Xuân Sloong hao Tân Sơn', N'Vùng hồ 2.600–3.000 ha & Chợ tình Thác Lười', N'Các xã Sơn Hải & Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~30 km)', N'Kết nối du thuyền mặt hồ Cấm Sơn dài gần 30 km quanh dãy núi Kẹm với chợ phiên sáng sớm, Phiên chợ Xuân (11–14 tháng Giêng) và hát Sloong hao Tân Sơn.', N'Chợ phiên họp từ 06:00 – 10:30 sáng; bánh trứng kiến (pẻng rày) có vào cuối xuân tháng 3 âm lịch, còn xôi ngũ sắc bán vào dịp lễ và sáng chợ phiên.', 'ho-cam-son,cho-phien-tan-son,ban-bac-hoa', 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh', N'Cổng thông tin Du lịch Bắc Ninh · Sloong hao và chợ xuân vùng cao', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html', 130),
    ('diem-du-lich-cong-dong-ban-bac-hoa', N'Điểm du lịch cộng đồng Bản Bắc Hoa – Nhà trình tường người Nùng', N'Cụm cộng đồng tỉnh hỗ trợ 2023–2030', N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~24–25 km)', N'Lưu giữ cụm nhà trình tường đất nện dày 40–50 cm, mái ngói âm dương không rào chắn của người Nùng cùng văn hóa dân ca Sloong hao và thung lũng hoa xuân.', N'Tôn trọng không gian riêng tư tại lõi bản cổ; nên đi buổi sáng hoặc chiều nắng dịu kết hợp thăm chợ phiên và hồ Cấm Sơn.', 'ban-bac-hoa,cho-phien-tan-son,ho-cam-son', 'xoi-ngu-sac-banh-trung-kien,mat-ong', N'Cổng thông tin Du lịch Bắc Ninh · Văn hóa bản địa vùng cao Tân Sơn', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html', 140),
    ('cum-di-tich-den-ha-chua-am-vai', N'Quần thể Di tích Quốc gia Đền Hả (1991) & Chùa Am Vãi (2017)', N'Hai Di tích lịch sử cấp Quốc gia', N'Thôn Kép 1 (phường Chũ) & Núi Am Vãi (xã Nam Dương) – Bắc Ninh', N'Đền Hả (xếp hạng 1991, QĐ 154/QĐ) thờ danh tướng Vũ Thành – Thân Cảnh Phúc thời Lý; Chùa Am Vãi (xếp hạng Quốc gia 2017) mang dấu ấn Trúc Lâm thời Trần và Chợ Âm Dương 1/3 âm lịch.', N'Trang phục trang nghiêm khi vào nội tự; khi leo bậc đá lên Chùa Am Vãi nên đi giày bám tốt và khởi hành buổi sáng sớm.', 'den-ha-hong-giang,chua-am-vai', 'vai-thieu,mi-chu,vai-thieu-say-kho', N'Cổng thông tin Du lịch Bắc Ninh · Di tích Chùa Am Vãi', N'https://dulichbacninh.gov.vn/rMjM4OXY.html', 150);

UPDATE target
SET target.name = seed.name,
    target.role_badge = seed.role_badge,
    target.location = seed.location,
    target.highlight = seed.highlight,
    target.visitor_guide = seed.visitor_guide,
    target.destination_slugs = seed.destination_slugs,
    target.specialty_slugs = seed.specialty_slugs,
    target.source_label = seed.source_label,
    target.source_url = seed.source_url,
    target.sort_order = seed.sort_order,
    target.updated_at = SYSUTCDATETIME()
FROM dbo.FieldHubs AS target
INNER JOIN @Hubs AS seed
    ON target.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2;

INSERT INTO dbo.FieldHubs (
    slug, name, role_badge, location, highlight, visitor_guide,
    destination_slugs, specialty_slugs, source_label, source_url, sort_order, status
)
SELECT
    seed.slug, seed.name, seed.role_badge, seed.location, seed.highlight, seed.visitor_guide,
    seed.destination_slugs, seed.specialty_slugs, seed.source_label, seed.source_url, seed.sort_order, 'PUBLISHED'
FROM @Hubs AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.FieldHubs AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
);

/* 4: Cập nhật 6 chuyên đề tại dbo.DestinationTopicPages */
UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 01 · Hồ nước & Rừng thông',
    title = N'Hồ Khuôn Thần & Hồ Cấm Sơn: Hai mặt nước xanh giữa vùng đồi',
    subtitle = N'So sánh trọn vẹn hai hồ sinh thái tiêu biểu của Lục Ngạn — từ không gian rừng thông, 5 đảo nổi dễ đi ở Khuôn Thần đến mặt hồ 2.600 ha kỳ vĩ vùng núi Kẹm Cấm Sơn.',
    cover_image = 'ho-cam-son.webp',
    cover_alt = N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn',
    key_facts = N'Hồ Khuôn Thần: Rộng ~240 ha · 5 đảo thông · Cách Chũ ~11 km (xã Kiên Lao)' + NCHAR(10) + N'Hồ Cấm Sơn: Rộng >2.600 ha · Hàng chục đảo & núi Kẹm · Cách Chũ ~30 km' + NCHAR(10) + N'Khung giờ đẹp: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều' + NCHAR(10) + N'Hoạt động nổi bật: Đi thuyền lòng hồ, dạo rừng thông, cắm trại & ghé bản ven hồ',
    deep_dive_title = N'Chọn hồ Khuôn Thần dịu êm hay hồ Cấm Sơn hùng vĩ cho hành trình của bạn?',
    deep_dive_body = N'Bên cạnh những đồi vải và vườn cam trĩu quả, hệ thống hồ nước lớn chính là lá phổi xanh điều hòa tiểu khí hậu cho toàn vùng Lục Ngạn. Hai hồ lớn nhất là hồ Khuôn Thần và hồ Cấm Sơn, mỗi nơi mang một vẻ đẹp và nhịp trải nghiệm rất khác nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Hồ Khuôn Thần (xã Kiên Lao) chỉ cách thị trấn Chũ khoảng 11 km đường nhựa bằng phẳng, rộng chừng 240 ha với năm đảo thông nổi giữa mặt nước. Nhờ lối tiếp cận thuận tiện và bãi cỏ ven bờ rợp bóng thông, Khuôn Thần cực kỳ phù hợp cho gia đình có trẻ nhỏ, dã ngoại cuối tuần hoặc ghé nghỉ mát buổi chiều sau buổi sáng hái vải tại Hồng Giang.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong khi đó, hồ Cấm Sơn nằm ở vùng núi phía bắc giáp ranh Lạng Sơn (cách thị trấn Chũ khoảng 30 km) sở hữu diện tích mặt nước rộng hơn 2.600 ha (mùa mưa lên tới 3.000 ha) uốn lượn quanh dãy núi Kẹm. Hàng chục đảo nhỏ cùng những bến thuyền mộc và nếp nhà sàn của đồng bào Tày, Nùng ven hồ mang đến không gian khoáng đạt cho hành trình nửa ngày đến 2 ngày 1 đêm.' + NCHAR(10) + N'' + NCHAR(10) + N'Ngoài hai hồ lớn, thung lũng Quý Sơn còn có điểm sinh thái Bầu Tiên — nơi kết hợp mặt hồ yên ả ngay giữa các triền vườn vải, cam, bưởi, rất tiện cho những chuyến đi ngắn tìm không gian xanh.',
    checklist_title = N'5 lưu ý an toàn và giữ cảnh quan khi tham quan vùng hồ',
    checklist_items = N'Kiểm tra thời tiết trước khi đi thuyền: Tránh ra giữa lòng hồ rộng vào thời điểm có gió mạnh hoặc mưa giông mùa hạ.' + NCHAR(10) + N'Mặc áo phao đầy đủ: Luôn tuân thủ quy định an toàn khi lên thuyền tham quan tại Khuôn Thần và Cấm Sơn.' + NCHAR(10) + N'Không đốt lửa dưới tán rừng thông: Giữ gìn phòng cháy rừng, đặc biệt trong mùa thu – đông hanh khô.' + NCHAR(10) + N'Chuẩn bị áo khoác nhẹ khi đi sớm: Sáng sớm trên mặt hồ Cấm Sơn thường có sương mù và gió mát lạnh.' + NCHAR(10) + N'Mang toàn bộ rác cá nhân về điểm tập kết: Giữ mặt nước và bãi cỏ ven hồ luôn sạch đẹp.',
    linked_destinations = 'ho-khuon-than,ho-cam-son,sinh-thai-bau-tien',
    linked_specialties = 'vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien',
    linked_articles = 'tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'LAKES_AND_NATURE';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 02 · Vườn cây & Sinh thái nông nghiệp',
    title = N'Từ vườn vải Hồng Giang – Bầu Tiên đến thung lũng cam bưởi Tân Mộc',
    subtitle = N'Bản đồ các vùng vườn cây ăn quả mở đón khách theo mùa: sắc đỏ vải thiều tháng 5–7, không gian hồ – vườn bốn mùa ở Bầu Tiên và sắc vàng cam bưởi thu đông.',
    cover_image = 'bau-tien-glamping.webp',
    cover_alt = N'Không gian hồ sinh thái Bầu Tiên giữa vùng cây ăn quả xã Quý Sơn',
    key_facts = N'Mùa vải chín: Tháng 5 – Tháng 7 tại Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn' + NCHAR(10) + N'Mùa cam bưởi: Tháng 9 – Tháng 1 tại Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải' + NCHAR(10) + N'Mô hình kết hợp: Điểm sinh thái Bầu Tiên (thôn Đồng Giao, xã Quý Sơn)' + NCHAR(10) + N'Khoảng cách từ Chũ: 3 – 12 km theo Quốc lộ 31 và đường liên xã',
    deep_dive_title = N'Nhịp bốn mùa thay sắc áo trên các triền đồi cây ăn quả Lục Ngạn',
    deep_dive_body = N'Địa hình đồi bát úp thoát nước tốt giúp Lục Ngạn trở thành vùng cây ăn quả trọng điểm suốt bốn mùa. Nếu ghé thăm đúng nhịp thu hoạch, bạn sẽ thấy những sườn đồi liên tục thay màu từ sắc hoa trắng tháng 3 sang sắc đỏ mùa vải tháng 5–7 rồi chuyển sang vàng cam rực rỡ cuối năm.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào mùa hè, vùng trọng điểm vườn vải trải dài dọc Hồng Giang, Giáp Sơn, Quý Sơn và Phượng Sơn. Nhiều nhà vườn và hợp tác xã đã chỉnh trang lối đi bê tông, giữ tán cây vừa tầm và chuẩn bị khu vực đón khách trải nghiệm hái thử, chụp ảnh và thưởng thức vải tươi tại gốc.' + NCHAR(10) + N'' + NCHAR(10) + N'Từ tháng 9 đến tháng 1 dương lịch, tâm điểm lại chuyển về vùng Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải với những đồi bưởi ngọt, cam lòng vàng và cam đường Canh trĩu quả sà sát lối đi. Tiết trời thu đông hanh nắng rất dễ chịu để dạo vườn cả buổi sáng hoặc đầu giờ chiều.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu đi cùng gia đình có trẻ nhỏ và muốn một điểm dừng tích hợp nhiều loại cây ăn quả kèm mặt hồ xanh, điểm sinh thái Bầu Tiên (thôn Đồng Giao, Quý Sơn) là lựa chọn thuận tiện quanh năm.',
    checklist_title = N'5 việc cần làm trước khi ghé vườn cây ăn quả',
    checklist_items = N'Hỏi tình trạng quả chín trước 1–2 ngày: Mỗi khoảnh đồi chín lệch nhau vài ngày nên cần xác nhận vườn đang mở đón khách.' + NCHAR(10) + N'Hỏi rõ chỗ đỗ xe & độ dốc lối đi: Đặc biệt quan trọng nếu đoàn có người cao tuổi hoặc đi xe 16–29 chỗ.' + NCHAR(10) + N'Đi giày đế bám chống trượt: Đất đồi có thể hơi dốc hoặc ẩm sương vào sáng sớm.' + NCHAR(10) + N'Cắt quả theo hướng dẫn chủ vườn: Không tự ý bẻ cành cấp hai, không rung cành làm rụng quả xanh.' + NCHAR(10) + N'Đóng thùng giữ tươi nếu mua mang về: Nhờ nhà vườn tỉa gọn lá và xếp thùng thoáng khí.',
    linked_destinations = 'vuon-vai-luc-ngan,sinh-thai-bau-tien,doi-cam-buoi-tan-moc',
    linked_specialties = 'vai-thieu,vai-chin-som,cam-luc-ngan,buoi-ngot-luc-ngan',
    linked_articles = 'doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,nhin-lai-quang-ba-mua-vai-2026',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'FRUIT_ORCHARDS';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 03 · Làng nghề bên sông Lục Nam',
    title = N'Khám phá Làng nghề mì Chũ Thủ Dương và cung đường phía Nam cầu Chũ',
    subtitle = N'Trải nghiệm nhịp lao động thủ công trăm năm tại thôn Thủ Dương, ngắm con đường phên mì phơi nắng và kết hợp leo đỉnh Am Vãi trong cùng một buổi.',
    cover_image = 'mi-gao.webp',
    cover_alt = N'Những bó mì gạo khô trên mẹt tre tại làng nghề Thủ Dương',
    key_facts = N'Vị trí làng nghề: Thôn Thủ Dương, xã Nam Dương (cách trung tâm Chũ ~3 km)' + NCHAR(10) + N'Thời điểm đẹp nhất: Ngày nắng hanh ráo (đẹp nhất Thu – Đông, mở quanh năm)' + NCHAR(10) + N'Khung giờ xem làm mì: 07:30 – 10:30 sáng & 13:30 – 16:30 chiều' + NCHAR(10) + N'Điểm kết hợp sát cạnh: Chùa Am Vãi trên dãy Huyền Đinh (cùng trục xã Nam Dương)',
    deep_dive_title = N'Dạo bước giữa sắc trắng phên mì phơi nắng dọc thôn Thủ Dương',
    deep_dive_body = N'Chỉ cần qua cầu Chũ rẽ về hướng xã Nam Dương khoảng 3 km là du khách đã chạm tới thôn Thủ Dương — cái nôi trăm năm của thương hiệu mì gạo Chũ bên dòng sông Lục Nam. Khác với những điểm tham quan đóng khung, làng nghề là không gian sinh hoạt sống động của hàng trăm hộ gia đình giữ nghề qua nhiều thế hệ.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào những ngày trời nắng ráo, đặc biệt từ mùa thu sang đông, khắp các khoảng sân, ngõ xóm và bãi đất thoáng dọc làng đều rực sáng những giàn phên nứa trải đầy lá bánh tráng trắng muốt. Hương thơm dịu của bột gạo Bao Thai Hồng mới tráng lan nhẹ trong nắng gió tạo nên ấn tượng rất riêng.' + NCHAR(10) + N'' + NCHAR(10) + N'Ghé thăm đúng nhịp sản xuất buổi sáng từ 07:30 đến 10:30, bạn có thể quan sát trọn vẹn công đoạn vo gạo, xay bột nước, tráng bánh trên nồi hơi, phơi phên rồi cuộn bánh thái thành từng sợi đều tăm tắp. Nhiều cơ sở cũng chia sẻ cách phân biệt mì trắng truyền thống với mì rau củ từ gấc, lá dứa, gạo lứt.' + NCHAR(10) + N'' + NCHAR(10) + N'Sau khi tìm hiểu nghề và chọn mua mì mới tại xưởng, bạn có thể chạy thẳng tiếp trục xã Nam Dương lên chân núi Huyền Đinh để chinh phục bậc đá Chùa Am Vãi và ngắm toàn cảnh thung lũng sông Lục Nam từ trên cao.',
    checklist_title = N'4 lưu ý thực tế khi tham quan cơ sở làm mì Chũ',
    checklist_items = N'Chọn ngày nắng ráo để đi: Những ngày mưa ẩm hầu hết các hộ sẽ tạm nghỉ tráng bánh và không phơi phên ngoài ngõ.' + NCHAR(10) + N'Liên hệ trước nếu đi theo đoàn: Giúp cơ sở sắp xếp khu vực quan sát gọn gàng, không cản trở lối vận chuyển phên bánh.' + NCHAR(10) + N'Giữ an toàn quanh khu vực nồi hơi: Khu tráng bánh có hơi nước nóng, cần đặc biệt chú ý khi đi cùng trẻ nhỏ.' + NCHAR(10) + N'Không chạm tay vào phên bánh đang phơi: Giữ vệ sinh an toàn thực phẩm và tránh làm rách lá bánh đang se nắng.',
    linked_destinations = 'lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang',
    linked_specialties = 'mi-chu,vai-thieu-say-kho',
    linked_articles = 'ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'CRAFT_VILLAGES';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 04 · Di tích lịch sử & Tâm linh',
    title = N'Hành trình di tích Lục Ngạn: Đền Hả linh thiêng & Chùa Am Vãi trên mây',
    subtitle = N'Tìm hiểu dấu ấn phòng tuyến chống Tống thế kỷ XI tại Đền Hả Hồng Giang và nét cổ kính thời Lý – Trần cùng phiên chợ Âm Dương kỳ bí trên đỉnh núi Am Vãi.',
    cover_image = 'den-ha.webp',
    cover_alt = N'Kiến trúc mái ngói cổ kính và sân Đền Từ Hả tại xã Hồng Giang, Lục Ngạn',
    key_facts = N'Đền Hả (Hồng Giang): Di tích Quốc gia · Thờ danh tướng Vũ Thành & Thân Cảnh Phúc' + NCHAR(10) + N'Lễ hội Đền Hả: Tổ chức vào mùng 8 tháng Giêng âm lịch hằng năm' + NCHAR(10) + N'Chùa Am Vãi (Nam Dương): Xây từ thời Lý – Trần trên đỉnh núi thuộc dãy Huyền Đinh' + NCHAR(10) + N'Hội Chợ Âm Dương: Đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch',
    deep_dive_title = N'Những dấu tích lịch sử trầm mặc giữa vùng cây trái trù phú',
    deep_dive_body = N'Không chỉ nổi tiếng với nông sản, Lục Ngạn còn lưu giữ chiều sâu lịch sử lâu đời gắn với công cuộc giữ nước và đời sống tâm linh vùng Đông Bắc. Hai điểm đến tiêu biểu nhất là Đền Hả ở xã Hồng Giang và Chùa Am Vãi trên đỉnh núi thuộc dãy Huyền Đinh.' + NCHAR(10) + N'' + NCHAR(10) + N'Nằm cách thị trấn Chũ chỉ khoảng 5 km về phía Tây ngay giữa vùng vải thiều Hồng Giang, Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia thờ Thân Cảnh Phúc và danh tướng Vũ Thành — những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt. Ngôi đền nép dưới tán cổ thụ xanh mát, rất phù hợp ghé chiêm bái kết hợp cùng buổi thăm vườn vải.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở phía Nam cầu Chũ, Chùa Am Vãi tọa lạc trên đỉnh núi cao khoảng 10 km tính từ trung tâm thị trấn. Ngôi chùa được xây dựng từ thời Lý – Trần và gắn với nhiều tích cổ như dấu chân Phật trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên, mở ra tầm nhìn bao quát cả thung lũng sông Lục Nam.' + NCHAR(10) + N'' + NCHAR(10) + N'Đặc biệt vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch, chùa Am Vãi diễn ra phiên chợ Âm Dương độc đáo, nối tiếp nhịp hội xuân sau lễ hội rước kiệu Đền Hả mùng 8 tháng Giêng.',
    checklist_title = N'5 kinh nghiệm khi tham quan Đền Hả và leo núi Chùa Am Vãi',
    checklist_items = N'Trang phục trang nghiêm, gọn gàng: Lựa chọn quần áo lịch sự khi bước vào không gian thờ tự tại đền và chùa.' + NCHAR(10) + N'Chuẩn bị giày thể thao khi lên Am Vãi: Đường lên chùa có đoạn bậc đá dốc cần giày bám tốt và mang theo nước lọc.' + NCHAR(10) + N'Đi vào sáng sớm để săn mây trên đỉnh Am Vãi: Khoảng 06:30–08:30 không khí mát và tầm nhìn xuống thung lũng rất thoáng.' + NCHAR(10) + N'Mang đèn pin & áo ấm nếu đi hội đêm: Dịp chợ Âm Dương đêm mùng 1/3 âm lịch trên đỉnh núi khá se lạnh.' + NCHAR(10) + N'Ghép tuyến thuận đường theo hai bờ sông: Đền Hả hợp ghép cùng Hồng Giang – Khuôn Thần; Am Vãi hợp ghép cùng làng nghề mì Chũ.',
    linked_destinations = 'den-ha-hong-giang,chua-am-vai,lang-nghe-mi-chu',
    linked_specialties = 'mi-chu,vai-thieu,mat-ong',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HERITAGE_AND_SPIRITUAL';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 05 · Văn hóa dân tộc & Chợ phiên',
    title = N'Chợ phiên Tân Sơn, hát Sloong hao & bản làng đồng bào vùng cao',
    subtitle = N'Hành trình ngược lên vùng núi phía Bắc Lục Ngạn để hòa mình vào phiên chợ sáng Tày – Nùng, nghe dân ca giao duyên mùa xuân và nếp sống ven lòng hồ Cấm Sơn.',
    cover_image = 'cho-phien-tan-son.webp',
    cover_alt = N'Hội hát đối đáp dân ca Sloong hao tại chợ xuân vùng cao Tân Sơn',
    key_facts = N'Không gian văn hóa: Xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp, Kiên Thành' + NCHAR(10) + N'Mùa hội đặc sắc: Tháng Giêng – Tháng 3 (Hội hát Sloong hao, hát Sli, Soọng Cô)' + NCHAR(10) + N'Giờ họp chợ phiên: Rất sớm từ 06:00 – 10:30 sáng tại Tân Sơn' + NCHAR(10) + N'Khoảng cách di chuyển: Cách trung tâm thị trấn Chũ ~30 – 35 km',
    deep_dive_title = N'Tìm về nhịp sống mộc mạc của đồng bào vùng cao phía Bắc Lục Ngạn',
    deep_dive_body = N'Vượt qua vùng đồi vườn trung tâm để đi chừng 30–35 km về phía Bắc là không gian núi rừng và bản làng của đồng bào Tày, Nùng, Sán Chí, Cao Lan ở các xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp. Đây là nơi lưu giữ đậm nét nhất bản sắc văn hóa phi vật thể và tập quán giao thương miền núi.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào các buổi chợ phiên sáng sớm ở Tân Sơn, người dân từ các thôn bản gùi măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông cụ xuống chợ từ lúc sương núi còn giăng lối. Không khí mua bán mộc mạc xen lẫn tiếng trò chuyện râm ran bên những sạp hàng ẩm thực nóng hổi tạo nên bức tranh vùng cao đầy sức sống.' + NCHAR(10) + N'' + NCHAR(10) + N'Mùa xuân từ tháng Giêng đến tháng 3 là thời điểm rộn ràng nhất với Hội hát Sloong hao, hát Sli và Soọng Cô — nơi những làn điệu dân ca đối đáp giao duyên vang vọng qua các sườn đồi và thu hút đông đảo du khách phương xa.' + NCHAR(10) + N'' + NCHAR(10) + N'Vì quãng đường di chuyển qua đèo dốc quanh co và chợ họp rất sớm, du khách thường kết hợp chuyến đi Tân Sơn cùng trải nghiệm du thuyền hồ Cấm Sơn, nghỉ đêm tại bản hoặc thưởng thức rượu men lá Kiên Thành trong hành trình 1–2 ngày.',
    checklist_title = N'4 lưu ý văn hóa và thời gian khi ghé chợ phiên vùng cao',
    checklist_items = N'Xuất phát sớm trước 07:00 nếu đi từ Chũ: Chợ phiên Tân Sơn đông vui nhất từ 06:00–09:00 và thường tan nhanh sau 10:30.' + NCHAR(10) + N'Kiểm tra lịch ngày phiên & hội xuân: Hỏi trước người dân hoặc đơn vị đón tiếp để đi đúng ngày họp chợ.' + NCHAR(10) + N'Xin phép trước khi chụp ảnh chân dung: Tôn trọng đời sống riêng tư và trang phục truyền thống của bà con bản địa.' + NCHAR(10) + N'Chủ động đổ xăng và đi tốc độ vừa phải: Tuyến đường đồi núi hướng Sơn Hải – Tân Sơn có nhiều khúc cua đẹp nhưng dốc.',
    linked_destinations = 'cho-phien-tan-son,ho-cam-son',
    linked_specialties = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HIGHLAND_CULTURE';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 06 · Cung đường, bản đồ & Lưu ý di chuyển',
    title = N'Cách ghép cụm điểm đến Lục Ngạn, xem tọa độ & kinh nghiệm di chuyển',
    subtitle = N'Hướng dẫn chi tiết ba cụm tuyến không chạy vòng vèo từ thị trấn Chũ, cách tra địa chỉ hành chính hiện hành, đỗ xe và chuẩn bị trang phục cho từng địa hình.',
    cover_image = 'ho-khuon-than-ben-thuyen.webp',
    cover_alt = N'Bến thuyền gỗ ven hồ Khuôn Thần giữa vùng đồi xanh Lục Ngạn',
    key_facts = N'Cụm Tây & Trung tâm (3–11 km): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần' + NCHAR(10) + N'Cụm Nam cầu Chũ (3–10 km): Làng nghề mì Chũ Thủ Dương ↔ Núi Chùa Am Vãi' + NCHAR(10) + N'Cụm Đông Bắc vùng cao (30–35 km): Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn' + NCHAR(10) + N'Lưu ý tra bản đồ: Dùng tọa độ cụ thể & địa chỉ xã Lục Ngạn (tỉnh Bắc Ninh từ 2025)',
    deep_dive_title = N'Thiết kế hành trình tự túc thông minh từ thị trấn Chũ theo 3 cụm không gian',
    deep_dive_body = N'Các điểm đến của Lục Ngạn phân bố rất rõ theo ba hướng xuất phát từ trung tâm Chũ và trục Quốc lộ 31. Nếu nắm được cấu trúc ba cụm này, bạn sẽ tiết kiệm hàng chục kilomet chạy xe vòng vèo và tận hưởng trọn vẹn từng khung giờ đẹp trong ngày.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ nhất nằm ở phía Tây – Tây Bắc (chỉ cách Chũ 3–11 km đường nhựa bằng phẳng): buổi sáng ghé vườn vải Hồng Giang hoặc điểm sinh thái Bầu Tiên (Quý Sơn), rẽ vào chiêm bái Đền Hả ngay trên trục Hồng Giang, rồi chiều lên dạo rừng thông ven hồ Khuôn Thần ở Kiên Lao.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ hai nằm ngay phía Nam cầu Chũ (cách 3–10 km): buổi sáng thăm làng nghề mì Chũ tại thôn Thủ Dương (xã Nam Dương) rồi tiếp tục đi lên chân núi Huyền Đinh để vãn cảnh Chùa Am Vãi vào buổi chiều mát.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ ba là hành trình vùng cao phía Đông Bắc (30–35 km): hồ Cấm Sơn và chợ phiên Tân Sơn nên được tách thành chuyến đi riêng trọn ngày hoặc 2 ngày 1 đêm. Ngoài ra, khi tra cứu bản đồ điện tử hiện nay, lưu ý nhiều tài liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang) trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh — hãy dùng ghim tọa độ trên bản đồ khám phá của từng địa điểm để đi chính xác nhất.',
    checklist_title = N'6 bước chuẩn bị đường đi và phương tiện trước khi khởi hành',
    checklist_items = N'Mở bản đồ khám phá trên trang Địa điểm: Xem trước vị trí tương đối giữa các điểm và bấm mở tọa độ trên OpenStreetMap.' + NCHAR(10) + N'Ưu tiên một cụm tuyến cho chuyến đi 1 ngày: Tránh gộp cả phía Nam (Am Vãi) với vùng cao phía Bắc (Cấm Sơn) trong cùng một buổi.' + NCHAR(10) + N'Hỏi bãi đỗ xe với đoàn đi ô tô lớn: Xe 16–29 chỗ nên xác nhận trước điểm quay đầu với chủ vườn hoặc cơ sở làng nghề.' + NCHAR(10) + N'Chuẩn bị 2 kiểu trang phục nếu ghép điểm: Giày bám tốt cho vườn đồi/Am Vãi và trang phục kín đáo khi vào Đền Hả, Chùa Am Vãi.' + NCHAR(10) + N'Mang nước uống & phương án dự phòng thời tiết: Nếu gặp mưa mùa hạ, chuyển từ leo đồi sang thăm làng nghề mì Chũ hoặc nghỉ ven hồ.' + NCHAR(10) + N'Lưu số điện thoại điểm đón trước khi vào vùng núi: Một số đoạn đường ven hồ Cấm Sơn sóng di động có thể chập chờn.',
    linked_destinations = 'ho-khuon-than,vuon-vai-luc-ngan,lang-nghe-mi-chu,den-ha-hong-giang,ho-cam-son,cho-phien-tan-son',
    linked_specialties = 'vai-thieu,mi-chu,cam-luc-ngan',
    linked_articles = 'chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'ROUTES_AND_LOGISTICS';

/* 5: Cập nhật 6 chuyên đề tại dbo.SpecialtyTopicPages */
UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 01 · Nhịp mùa sản vật',
    title = N'Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn',
    subtitle = N'Nhịp sản vật nối tiếp suốt 12 tháng: mật ong hoa vải tháng 3–4, vải chín sớm Đèo Gia tháng 5–6, vải thiều Chỉ dẫn địa lý 00015 & OCOP 5 sao tháng 6–7 và cam Chỉ dẫn địa lý 00144 thu đông.',
    cover_image = 'vuon-hoa-vai-du-khach.webp',
    cover_alt = N'Toàn cảnh thung lũng vườn cây ăn quả vùng Chũ – Lục Ngạn mùa hoa vải nở rộ',
    key_facts = N'Tháng 3–4 (Mùa hoa vải): Quay mật ong hoa vải (Nhãn hiệu chứng nhận · OCOP 3–4 sao) tại Tân Sơn, Biên Sơn, Kiên Lao' + NCHAR(10) + N'Tháng 5–6 (Vải chín sớm): Vải U Hồng & Thanh Hà thôn Trại Thập (xã Đèo Gia / Tân Lập cũ)' + NCHAR(10) + N'Tháng 5–7 (Chính vụ rộ tháng 6): Vải thiều Chỉ dẫn địa lý 00015 · MAFF 107 · OCOP 5 sao Hồng Xuân (P. Chũ)' + NCHAR(10) + N'Tháng 9–1 (Cam – bưởi) & Quanh năm: Cam Chỉ dẫn địa lý 00144, Bưởi da xanh, Mì Chũ & Vải sấy OCOP 4 sao',
    deep_dive_title = N'Theo lịch của cây, của người nuôi ong và người làm nghề',
    deep_dive_body = N'Một sườn đồi vùng Chũ – Lục Ngạn nuôi dưỡng nhiều mùa sản vật gối tiếp nhau. Tháng 3–4 khi hoa vải nở trắng các xã Tân Sơn, Biên Sơn, Kiên Lao, những thùng ong cho ra lứa mật hoa vải vàng sáng thơm dịu. Sang trung tuần tháng 5, vườn vải sớm U Hồng và Thanh Hà ở thôn Trại Thập (xã Đèo Gia) mở màn mùa quả chín, trước khi toàn vùng bước vào chính vụ vải thiều Chỉ dẫn địa lý 00015 rộ nhất vào tháng 6.' + NCHAR(10) + N'' + NCHAR(10) + N'Từ tháng 9 đến tháng 1 dương lịch, không gian ẩm thực chuyển sang thung lũng cam lòng vàng CS1, cam đường Canh, cam V2 (đạt Chỉ dẫn địa lý 00144 ngày 02/04/2025) và bưởi da xanh tại P. Chũ (Xẻ Cũ), Nam Dương (Tân Mộc), P. Phượng Sơn. Suốt cả năm, du khách còn dễ dàng ghé làng nghề Thủ Dương (Nam Dương) chọn mì Chũ OCOP 3–4 sao, vải thiều sấy khô Hằng Hiếu OCOP 4 sao hoặc rượu men lá Kiên Thành (xã Kiên Lao).',
    checklist_title = N'5 gợi ý lên lịch thưởng thức đặc sản đúng mùa',
    checklist_items = N'Xem hoa: Hỏi trước vườn còn hoa và vị trí đứng quan sát trại ong an toàn.' + NCHAR(10) + N'Đi đầu vụ: Chọn vùng vải chín sớm Trại Thập (xã Đèo Gia) từ trung tuần tháng 5.' + NCHAR(10) + N'Đi chính vụ: Xem lịch mùa vải cập nhật và chọn trong nhóm vườn mẫu đạt chuẩn.' + NCHAR(10) + N'Đổi sang cây có múi: Theo độ đường cam CS1 (tháng 10–11) tới cam Canh – V2 (tháng 12–1).' + NCHAR(10) + N'Chọn quà quanh năm: Đối chiếu tem OCOP 3–5 sao, ngày sản xuất và cơ sở trên bao bì.',
    linked_destinations = 'vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,ho-cam-son',
    linked_specialties = 'mat-ong,vai-chin-som,vai-thieu,mi-chu,buoi-ngot-luc-ngan,cam-luc-ngan',
    linked_articles = 'chon-dac-san-lam-qua,doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'SEASONAL_MAP';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 02 · Mùa quả ngọt Thu – Đông',
    title = N'Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn',
    subtitle = N'Ngày 02/04/2025, cam “Lục Ngạn” chính thức được cấp Chỉ dẫn địa lý số 00144 cho ba giống CS1 (lòng vàng), đường Canh và V2 bên cạnh các vườn bưởi da xanh VietGAP tại Xẻ Cũ và Tân Mộc.',
    cover_image = 'cam.webp',
    cover_alt = N'Những trái cam chín vàng rực trong giỏ thu hoạch tại vườn Lục Ngạn',
    key_facts = N'Chỉ dẫn địa lý số 00144: Cấp theo Quyết định 252/QĐ-SHTT ngày 02/04/2025 của Cục Sở hữu trí tuệ' + NCHAR(10) + N'Ba giống cam bảo hộ: Cam lòng vàng (CS1), cam đường Canh (cam ngọt) và cam V2 chín muộn' + NCHAR(10) + N'Vùng trồng & Điểm mẫu: Xẻ Cũ – Hoa Quả Sơn (P. Chũ), Tân Mộc (xã Nam Dương) & P. Phượng Sơn' + NCHAR(10) + N'Mùa thu hoạch: Tháng 9 – Tháng 1 dương lịch (đậm ngọt nhất từ tháng 11 đến giáp Tết)',
    deep_dive_title = N'Bắt đầu từ Chỉ dẫn địa lý 00144 và tên từng giống quả trên vườn đồi',
    deep_dive_body = N'Sau cột mốc ngày 02/04/2025 khi Cục Sở hữu trí tuệ ban hành Quyết định 252/QĐ-SHTT cấp Chỉ dẫn địa lý số 00144 cho sản phẩm cam “Lục Ngạn”, vùng cây có múi càng khẳng định quy trình canh tác bài bản. Ba giống cam được bảo hộ chính thức gồm cam CS1 (cam lòng vàng), cam đường Canh và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên thực địa, du khách có thể ghé thôn Xẻ Cũ (phường Chũ mới — Thanh Hải cũ), nơi có Điểm du lịch sinh thái Hoa Quả Sơn rộng ~10 ha (công nhận từ năm 2023) và các vườn cam bưởi hữu cơ, VietGAP xen canh cả cam lòng vàng, cam ngọt lẫn bưởi da xanh, bưởi ngọt. Cùng tuyến liên thông sang Tân Mộc (xã Nam Dương) và Đồng Dao (P. Phượng Sơn), mỗi nhà vườn đều sẵn sàng cắt mẫu cho khách nếm phân biệt trước khi mua đóng thùng.',
    checklist_title = N'4 kinh nghiệm chọn cam, bưởi ngon tại vườn đồi',
    checklist_items = N'Hỏi tên giống trước khi hái: Phân biệt cam CS1 (vắt nước, ngọt thanh), cam Canh (bóc múi, ngọt đậm) và cam V2.' + NCHAR(10) + N'Xin nếm tại cây: Hỏi chủ vườn trước khi cắt hoặc bổ quả mẫu để đúng độ chín.' + NCHAR(10) + N'Chọn theo ngày dùng: Bưởi ngọt và cam giữ nguyên cuống lá để thoáng bảo quản tốt tới dịp Tết.' + NCHAR(10) + N'Đóng thùng thoáng khí: Lưu tên HTX hoặc vườn mẫu nếu muốn đặt hàng lại những vụ sau.',
    linked_destinations = 'doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than',
    linked_specialties = 'cam-luc-ngan,buoi-ngot-luc-ngan',
    linked_articles = 'chon-dac-san-lam-qua,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'CITRUS_ORCHARDS';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 03 · Làng nghề truyền thống',
    title = N'Mì Chũ Thủ Dương: Từ hạt gạo Bao Thai Hồng đến sợi mì dai',
    subtitle = N'Quy trình truyền thống kết hợp chuẩn OCOP 3–4 sao (Hiền Phước, Hằng Hiếu, Trại Lâm) tại làng nghề Thủ Dương, xã Nam Dương — giữ trọn vị gạo Bao Thai Hồng không hàn the.',
    cover_image = 'mi-chu-ngu-sac.webp',
    cover_alt = N'Những cuộn mì Chũ ngũ sắc rau củ tại làng nghề Thủ Dương',
    key_facts = N'Nguyên liệu: Gạo Bao Thai Hồng trồng đất đồi & nước giếng làng Thủ Dương' + NCHAR(10) + N'Quy trình thủ công: Ngâm gạo → xay cối đá xanh → ủ bột qua đêm → tráng bánh → phơi phên nứa → thái sợi bó con' + NCHAR(10) + N'Thương hiệu & OCOP: Bảo hộ Nhãn hiệu tập thể Mì Chũ · OCOP 3–4 sao (HTX Hiền Phước, Hằng Hiếu, Trại Lâm)',
    deep_dive_title = N'Lúc nào tấm bánh trở thành sợi mì?',
    deep_dive_body = N'Từ hạt Gạo Bao Thai Hồng đã ngâm 6–8 giờ, người thợ làng Thủ Dương xay bằng cối đá xanh rồi ủ bột nước qua đêm cho bột đạt độ kết dính tự nhiên mà tuyệt đối không dùng phụ gia hay hàn the. Mỗi sáng nắng ráo, từng lá bánh mỏng trắng ngà được tráng trên nồi hơi và dàn đều khắp hàng nghìn phên nứa dọc ngõ làng.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại HTX Trại Lâm, phóng sự của Báo Nhân Dân ghi lại rõ nhịp chuyển tiếp sang máy thái sợi đều tăm tắp và nhà màng phơi sạch đảm bảo vệ sinh an toàn thực phẩm. Bên cạnh bó mì gạo trắng truyền thống, HTX Hiền Phước và các cơ sở trong làng còn cho ra mắt mì gạo lứt và mì ngũ sắc rau củ đạt chuẩn OCOP 3–4 sao phục vụ rộng rãi thị trường toàn quốc và xuất khẩu.',
    checklist_title = N'5 bước chọn mua và nấu mì Chũ chuẩn sợi dai',
    checklist_items = N'Đọc tên & tem OCOP: Kiểm tra rõ tên HTX (Hiền Phước, Trại Lâm, Hằng Hiếu...) và ngày sản xuất.' + NCHAR(10) + N'Xem thành phần: Đối chiếu dòng mì gạo Bao Thai Hồng truyền thống, mì gạo lứt hay mì rau củ.' + NCHAR(10) + N'Chọn món nấu: Mì nước chần trực tiếp 1–2 phút trong nước dùng sôi; mì xào ngâm nước nguội 3–5 phút.' + NCHAR(10) + N'Kiểm tra độ khô ráo: Sợi mì đạt chuẩn không ẩm mốc, không mùi chua lạ hay vụn nát.' + NCHAR(10) + N'Giữ nhãn bảo quản: Đậy kín gói mì ở nơi thoáng mát tránh ẩm.',
    linked_destinations = 'lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang',
    linked_specialties = 'mi-chu',
    linked_articles = 'ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'MI_CHU_CRAFT';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 04 · Quà bền vững quanh năm',
    title = N'Mật ong hoa vải, vải sấy khô và rượu men lá Kiên Thành',
    subtitle = N'Ba dòng đặc sản chế biến & khai thác đạt chuẩn OCOP 3–4 sao giúp kéo dài giá trị vùng quả sang cả bốn mùa: mật ong hạ thủy phần, vải sấy nhiệt điện Hằng Hiếu và rượu men lá người Nùng.',
    cover_image = 'mat-ong.webp',
    cover_alt = N'Thùng ong lấy mật đặt dưới tán hoa vải nở rộ tháng 3–4',
    key_facts = N'Mật ong hoa vải: Khai thác tháng 3–4 tại Tân Sơn, Biên Sơn · Công nghệ hạ thủy phần · Nhãn hiệu chứng nhận & OCOP 3–4 sao' + NCHAR(10) + N'Vải thiều sấy khô Hằng Hiếu: Đạt chuẩn OCOP 4 sao · Nguồn vải VietGAP · Công nghệ sấy nhiệt điện khép kín' + NCHAR(10) + N'Rượu men lá Kiên Thành (xã Kiên Lao): Đạt chuẩn OCOP 3 sao · Men làm từ 7–20 loại lá, rễ cây rừng của người Nùng',
    deep_dive_title = N'Từ khu vườn mùa hoa, lò sấy nhiệt điện và bài thuốc men lá rừng',
    deep_dive_body = N'Mật ong hoa vải được quay vào tháng 3–4 khi hoa nở trắng sườn đồi, sau đó được nhiều cơ sở xử lý hạ thủy phần giúp độ sánh đạt chuẩn OCOP 3–4 sao mà vẫn giữ hương hoa vải dịu nhẹ. Tiếp nối sau vụ quả tươi tháng 6–7, nguồn vải thiều VietGAP/GlobalGAP đi qua dây chuyền sấy nhiệt điện không khói tại HTX Hằng Hiếu (P. Chũ) hay các lò điện thôn Sàng Bến (xã Lục Ngạn), cho ra sản phẩm Vải thiều sấy khô Hằng Hiếu đạt OCOP 4 sao và long vải tách hạt đóng túi hút chân không.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở vùng Kiên Thành cũ (từ 01/07/2025 hợp nhất thành xã Kiên Lao, tỉnh Bắc Ninh), đồng bào dân tộc Nùng vẫn giữ nghề làm rượu men lá cổ truyền với viên men phối từ 7 đến hơn 20 loại lá và rễ cây rừng (như cây trăm rễ, lá puông cai, vạt dính...) kết hợp ủ hai giai đoạn và nước suối mát — trở thành sản phẩm OCOP tiêu biểu đầu tiên của cộng đồng Nùng nơi đây.',
    checklist_title = N'5 lưu ý chọn và bảo quản bộ quà quanh năm',
    checklist_items = N'Đọc nơi sản xuất: Ghi tên cơ sở hoặc HTX để đối chiếu chứng nhận OCOP 3–4 sao.' + NCHAR(10) + N'Hỏi nguồn hoa mật ong: Xác nhận vụ quay mật tháng 3–4 và độ sánh, bảo quản nơi râm mát.' + NCHAR(10) + N'Xem quy cách vải sấy: Phân biệt quả sấy nguyên vỏ giòn với long vải tách vỏ bỏ hạt.' + NCHAR(10) + N'Xem nhãn chai rượu: Chỉ chọn sản phẩm đóng chai có nhãn ghi rõ nồng độ, ngày đóng chai của cơ sở Kiên Thành – Kiên Lao.' + NCHAR(10) + N'Đọc hạn dùng: Tuân thủ hướng dẫn đậy kín túi zip hoặc nắp chai sau mỗi lần mở.',
    linked_destinations = 'vuon-vai-luc-ngan,cho-phien-tan-son,ban-bac-hoa,ho-cam-son',
    linked_specialties = 'mat-ong,vai-thieu-say-kho,ruou-men-la-kien-thanh',
    linked_articles = 'bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,nhin-lai-quang-ba-mua-vai-2026',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HONEY_AND_PROCESSED';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 05 · Văn hóa ẩm thực bản địa',
    title = N'Ẩm thực dân tộc vùng cao: Xôi ngũ sắc, bánh trứng kiến & chợ phiên',
    subtitle = N'Khám phá nghệ thuật tạo năm sắc thảo mộc tự nhiên trên mâm xôi Tày – Nùng và hương vị béo bùi của bánh trứng kiến (pẻng rày) chỉ có vào cuối xuân tháng 3 âm lịch.',
    cover_image = 'xoi-ngu-sac.webp',
    cover_alt = N'Mâm xôi ngũ sắc năm màu lá rừng tự nhiên của đồng bào vùng cao',
    key_facts = N'Xôi ngũ sắc: Trắng gạo nếp · Tím lá cẩm · Đỏ gấc/lá cơm đỏ · Vàng nghệ/dành dành · Xanh lá giềng' + NCHAR(10) + N'Bánh trứng kiến (pẻng rày): Khai thác trứng kiến non cuối xuân (tháng 3 âm lịch), gói lá vả hấp chín' + NCHAR(10) + N'Không gian trải nghiệm: Chợ phiên Tân Sơn, Bản Bắc Hoa, Sơn Hải & vùng lòng hồ Cấm Sơn',
    deep_dive_title = N'Từ mâm xôi ngày lễ đến miếng bánh trứng kiến cuối xuân',
    deep_dive_body = N'Trong những dịp lễ hội Sloong hao, ngày cưới hỏi hay phiên chợ sáng của đồng bào Nùng, Tày ở Tân Sơn, Sơn Hải, Biên Sơn và Bản Bắc Hoa, mâm xôi ngũ sắc tượng trưng cho ngũ hành hòa hợp. Từng mẻ nếp được ngâm riêng bằng thảo mộc rừng hoàn toàn tự nhiên nên hạt xôi dẻo thơm, tách màu rõ rệt và không phai sang nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Cuối mùa xuân khoảng tháng 3 âm lịch, khi vào rừng tìm được tổ kiến đen làm tổ trên cành cao, người dân đãi sạch trứng kiến non, phi thơm cùng hành khô, trộn lớp bột gạo nếp dẻo và gói bằng lá vả non để hấp thành bánh trứng kiến (pẻng rày). Khi thưởng thức tại bản hoặc ven hồ Cấm Sơn, bánh cắt vuông nhỏ mang hương vị béo bùi rất riêng của núi rừng Tây Yên Tử.',
    checklist_title = N'4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn',
    checklist_items = N'Chọn dịp lễ & phiên chợ sáng: Xôi ngũ sắc có nhiều ở chợ phiên Tân Sơn (06:00–10:30); bánh trứng kiến cần đi dịp cuối xuân tháng 3 âm lịch.' + NCHAR(10) + N'Hỏi người nấu về thảo mộc tạo màu: Tìm hiểu lá cẩm, lá cơm đỏ hay dành dành tạo nên từng sắc xôi.' + NCHAR(10) + N'Xem thành phần trước khi nếm: Hỏi gia vị đi kèm bánh trứng kiến nếu có người ăn kiêng hoặc dị ứng.' + NCHAR(10) + N'Xin phép trước khi chụp ảnh: Tôn trọng mâm lễ truyền thống và sinh hoạt của bà con tại Bản Bắc Hoa.',
    linked_destinations = 'cho-phien-tan-son,ban-bac-hoa,ho-cam-son,ho-khuon-than',
    linked_specialties = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mi-chu',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HIGHLAND_CUISINE';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 06 · Chọn mua & Bảo quản',
    title = N'Bí quyết đọc nhãn, chọn đặc sản làm quà và bảo quản đi xa',
    subtitle = N'Hướng dẫn kiểm chứng tem Chỉ dẫn địa lý (00015 vải thiều, 00144 cam Lục Ngạn), Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản và hệ thống chứng nhận OCOP 3–5 sao khi chọn mua đặc sản.',
    cover_image = 'mi-chu-bo.webp',
    cover_alt = N'Những bó Mì gạo Chũ đóng gói có tem nhãn cơ sở sản xuất và chứng nhận OCOP',
    key_facts = N'Chỉ dẫn địa lý Quốc gia: Số 00015 (Vải thiều Lục Ngạn, 2008) & Số 00144 (Cam Lục Ngạn, 02/04/2025)' + NCHAR(10) + N'Chỉ dẫn địa lý Quốc tế: Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF) & bảo hộ EU (EVFTA)' + NCHAR(10) + N'Hệ thống OCOP nổi bật: Hồng Xuân 5 sao Quốc gia (vải tươi) · Hằng Hiếu 4 sao (vải sấy, mì) · Hiền Phước 3–4 sao (mì Chũ) · Rượu men lá Kiên Thành 3 sao',
    deep_dive_title = N'Từ tên vùng trồng đến mã QR của từng hợp tác xã OCOP',
    deep_dive_body = N'Khi đứng trước một giỏ đặc sản vùng Chũ – Lục Ngạn, du khách có hai lớp thông tin chuẩn xác để đối chiếu. Thứ nhất là chứng nhận bảo hộ vùng nguồn gốc như Chỉ dẫn địa lý số 00015 (vải thiều), Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản hay Chỉ dẫn địa lý số 00144 mới cấp ngày 02/04/2025 cho cam CS1, cam đường Canh và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Thứ hai là tên chủ thể và phân hạng OCOP ngay trên bao bì từng sản phẩm cụ thể: Vải thiều Lục Ngạn Hồng Xuân OCOP 5 sao cấp Quốc gia (QĐ 2171/QĐ-BNN-VPĐP), Vải thiều sấy khô Hằng Hiếu OCOP 4 sao, Mì Chũ Hiền Phước / Hằng Hiếu OCOP 3–4 sao, Mật ong hoa vải OCOP 3–4 sao và Rượu men lá Kiên Thành OCOP 3 sao. Giữ đầy đủ nhãn mác giúp người nhận quà biết chính xác cách chế biến và bảo quản.',
    checklist_title = N'6 bước kiểm tra trước khi thanh toán và đóng thùng mang về',
    checklist_items = N'Xem tên cơ sở / HTX: Đối chiếu tên đơn vị chịu trách nhiệm in trên bao bì hoặc tem truy xuất QR.' + NCHAR(10) + N'Xác định đúng quy cách: Phân biệt vải tươi (đầu vụ/chính vụ), vải sấy nguyên quả và long vải tách hạt.' + NCHAR(10) + N'Đối chiếu chứng nhận: Tìm tem Chỉ dẫn địa lý (00015, 00144) hoặc phân hạng OCOP 3–5 sao còn nguyên vẹn.' + NCHAR(10) + N'Kiểm tra hạn sử dụng & ngày đóng gói: Đặc biệt quan trọng đối với mì Chũ, mật ong và vải sấy khô.' + NCHAR(10) + N'Đóng gói phù hợp quãng đường: Báo rõ số giờ di chuyển để chọn thùng xốp giữ mát (4–8°C cho vải tươi) hoặc hộp cứng.' + NCHAR(10) + N'Giữ hướng dẫn sử dụng kèm quà: Nhắc người nhận thời gian chần/ngâm mì Chũ hoặc bảo quản trái cây thoáng mát.',
    linked_destinations = 'lang-nghe-mi-chu,vuon-vai-luc-ngan,doi-cam-buoi-tan-moc',
    linked_specialties = 'vai-thieu,mi-chu,mat-ong,cam-luc-ngan,vai-thieu-say-kho',
    linked_articles = 'chon-dac-san-lam-qua,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'GIFT_AND_QUALITY_GUIDE';

COMMIT TRANSACTION;
GO
