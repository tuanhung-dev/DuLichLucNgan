USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationImages', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 10_destinations.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.CK_Destinations_Category', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Destinations DROP CONSTRAINT CK_Destinations_Category;
END;

ALTER TABLE dbo.Destinations
    ADD CONSTRAINT CK_Destinations_Category CHECK (
        category COLLATE Latin1_General_100_BIN2 IN ('ORCHARD', 'LANDSCAPE', 'CRAFT', 'HERITAGE', 'CULTURE')
    );

IF COL_LENGTH(N'dbo.Destinations', N'best_season') IS NULL
    ALTER TABLE dbo.Destinations ADD best_season NVARCHAR(160) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'ideal_hours') IS NULL
    ALTER TABLE dbo.Destinations ADD ideal_hours NVARCHAR(120) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'suggested_duration') IS NULL
    ALTER TABLE dbo.Destinations ADD suggested_duration NVARCHAR(100) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'distance_from_center') IS NULL
    ALTER TABLE dbo.Destinations ADD distance_from_center NVARCHAR(180) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'landscape_story') IS NULL
    ALTER TABLE dbo.Destinations ADD landscape_story NVARCHAR(2500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'highlights') IS NULL
    ALTER TABLE dbo.Destinations ADD highlights NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'getting_there') IS NULL
    ALTER TABLE dbo.Destinations ADD getting_there NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'visitor_notes') IS NULL
    ALTER TABLE dbo.Destinations ADD visitor_notes NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'specialty_slugs') IS NULL
    ALTER TABLE dbo.Destinations ADD specialty_slugs VARCHAR(300) NULL;

EXEC (N'
UPDATE dbo.Destinations
SET area = N''Xã Kiên Lao – Lục Ngạn'',
    summary = N''Mặt hồ rộng 240 ha với năm đảo thông xanh soi bóng, là điểm dã ngoại và ngắm cảnh yên bình giữa vùng đồi cây ăn quả.'',
    best_season = N''Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)'',
    ideal_hours = N''06:00 – 09:00 & 15:30 – 17:30'',
    suggested_duration = N''Nửa ngày – 1 ngày'',
    distance_from_center = N''Cách trung tâm thị trấn Chũ ~11 km về phía Bắc'',
    landscape_story = N''Nằm gọn giữa vùng đồi xã Kiên Lao, hồ Khuôn Thần rộng khoảng 240 ha với năm hòn đảo nhỏ nổi lên giữa làn nước xanh biếc như những đồi thông thu nhỏ. Phía bờ hồ là cánh rừng thông nhựa và keo xanh mướt rì rào quanh năm, tạo nên bầu không khí mát lành giúp điều hòa tiểu khí hậu cho cả vùng vườn vải xung quanh.'' + CHAR(10) + CHAR(10) +
                      N''Vào sáng sớm, làn sương mỏng bảng lảng trên mặt hồ cùng bóng thông nghiêng soi mặt nước tạo nên khung cảnh tĩnh lặng rất hợp cho người muốn rời xa phố thị ồn ào.'',
    highlights = N''Đạp vịt hoặc đi thuyền ngắm 5 đảo thông: Thuê thuyền nhỏ dạo quanh các đảo và ngắm rừng thông xanh từ giữa lòng hồ.'' + CHAR(10) +
                 N''Đi bộ & chụp ảnh rừng thông ven bờ: Dạo dưới tán thông mát rượi, đặc biệt rực rỡ vào nắng sớm hoặc hoàng hôn.'' + CHAR(10) +
                 N''Cắm trại & dã ngoại cuối tuần: Bãi cỏ thoai thoải ven hồ thích hợp cho các nhóm gia đình chuẩn bị đồ ăn nhẹ.'' + CHAR(10) +
                 N''Kết hợp ghé vườn vải lân cận: Chỉ mất vài phút di chuyển sang các sườn đồi Kiên Lao, Hồng Giang.'',
    getting_there = N''Từ thị trấn Chũ theo đường đi xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy đều di chuyển thuận tiện. Có bãi gửi xe rộng tại khu vực đập hồ.'',
    visitor_notes = N''Giữ vệ sinh chung, thu gom toàn bộ rác sau khi dã ngoại hoặc cắm trại. Không tự ý đốt lửa trong khu vực rừng thông và mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ.'',
    specialty_slugs = ''vai-thieu,mat-ong,cam-luc-ngan''
WHERE slug = ''ho-khuon-than'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET area = N''Sơn Hải, Hộ Đáp, Cấm Sơn, Tân Sơn – Lục Ngạn'',
    summary = N''Hồ nước ngọt rộng hơn 2.600 ha được ví như Hạ Long trên núi, bao bọc bởi hàng chục hòn đảo và bản làng dân tộc vùng cao.'',
    best_season = N''Quanh năm (Rực rỡ nhất tháng 3–5 & 9–11)'',
    ideal_hours = N''05:30 – 08:30 & 15:00 – 17:30'',
    suggested_duration = N''Nửa ngày – 1 ngày'',
    distance_from_center = N''Cách thị trấn Chũ ~30 km về phía Đông Bắc'',
    landscape_story = N''Nằm ở vùng núi phía bắc Lục Ngạn giáp ranh Lạng Sơn, hồ Cấm Sơn có diện tích mặt nước trung bình 2.600 ha (mùa mưa lên tới 3.000 ha), len lỏi giữa dãy núi Kẹm trập trùng. Mặt hồ mênh mông với hàng chục đảo lớn nhỏ tạo nên khung cảnh sơn thủy hữu tình, từng đi vào bài hát nổi tiếng "Hồ trên núi".'' + CHAR(10) + CHAR(10) +
                      N''Ven lòng hồ là nơi sinh sống lâu đời của đồng bào Tày, Nùng với những nếp nhà sàn, bến thuyền mộc và nhịp sống chậm rãi gắn liền với nghề chài lưới, trồng rừng.'',
    highlights = N''Du thuyền ngắm núi Kẹm và các đảo nổi: Lên thuyền từ bến đập Cấm Sơn khám phá những eo hồ tĩnh lặng.'' + CHAR(10) +
                 N''Đón bình minh & sương sớm trên mặt hồ: Khoảnh khắc mây sà xuống mặt nước giữa bốn bề núi xanh.'' + CHAR(10) +
                 N''Thưởng thức cá lòng hồ & ẩm thực bản địa: Cá chép, cá lăng lòng hồ cùng xôi ngũ sắc của đồng bào vùng cao.'' + CHAR(10) +
                 N''Ghé thăm bản làng ven hồ: Tìm hiểu đời sống của người Tày, Nùng xã Sơn Hải, Cấm Sơn.'',
    getting_there = N''Từ ngã ba Kép hoặc thị trấn Chũ đi theo Quốc lộ 279 hoặc tuyến đường Sơn Hải qua vùng đồi cao. Đoạn cuối đường đèo uốn lượn cảnh đẹp nhưng nhiều khúc cua, nên đi tốc độ vừa phải.'',
    visitor_notes = N''Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc chiều muộn. Luôn mặc áo phao khi đi thuyền trên hồ rộng và xin phép trước khi chụp ảnh tại các hộ gia đình bản địa.'',
    specialty_slugs = ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh''
WHERE slug = ''ho-cam-son'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET area = N''Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn – Lục Ngạn'',
    summary = N''Những triền đồi bát úp phủ kín tán vải xanh mướt, chuyển sang sắc đỏ rực rỡ mỗi độ tháng 5 đến tháng 7.'',
    best_season = N''Tháng 5 – Tháng 7 (Đỉnh điểm tháng 6)'',
    ideal_hours = N''06:00 – 09:30 & 15:30 – 17:30'',
    suggested_duration = N''2 – 4 giờ'',
    distance_from_center = N''Cách thị trấn Chũ 3 – 10 km tùy nhà vườn'',
    landscape_story = N''Vùng trồng vải Lục Ngạn trải dài qua các xã Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn, Thanh Hải. Địa hình đồi thoải hình mâm xôi tạo nên cảnh tượng ngoạn mục vào mùa hè khi hàng vạn cây vải đồng loạt sai trĩu quả đỏ au từ chân đồi lên tới đỉnh.'' + CHAR(10) + CHAR(10) +
                      N''Ngoài mùa quả chín, vào tháng 3 âm lịch nơi đây còn có mùa hoa vải nở trắng xóa phủ khắp các triền đồi và tiếng ong đi lấy mật rộn ràng.'',
    highlights = N''Ngắm toàn cảnh đồi vải chín đỏ: Từ các điểm cao trên đồi có thể thu trọn khung cảnh thung lũng vải đỏ rực.'' + CHAR(10) +
                 N''Trải nghiệm tự tay cắt chùm vải: Nghe nhà vườn chia sẻ cách chọn chùm vải chín ngon và cắt cuống đúng kỹ thuật.'' + CHAR(10) +
                 N''Thưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát vừa hái khỏi cành.'' + CHAR(10) +
                 N''Tìm hiểu công việc đóng gói, cân vải: Theo dõi nhịp thu hoạch sôi động buổi sáng tại vườn.'',
    getting_there = N''Từ Quốc lộ 31 qua thị trấn Chũ rẽ vào đường liên xã Hồng Giang hoặc Quý Sơn. Các tuyến đường vào hợp tác xã và vườn mẫu đã được trải nhựa/bê tông thuận tiện.'',
    visitor_notes = N''Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ nón và nước uống. Khi chụp ảnh và hái thử, tuyệt đối không bẻ cành lớn hay giẫm lên rễ cây theo hướng dẫn của chủ vườn.'',
    specialty_slugs = ''vai-thieu,vai-chin-som,mat-ong''
WHERE slug = ''vuon-vai-luc-ngan'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET title = N''Làng nghề mì Chũ Thủ Dương'',
    area = N''Thôn Thủ Dương, xã Nam Dương – Lục Ngạn'',
    summary = N''Làng nghề truyền thống hàng trăm năm với hình ảnh hàng nghìn phên mì gạo trắng muốt phơi dọc đường làng trong nắng.'',
    best_season = N''Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)'',
    ideal_hours = N''07:30 – 10:30 & 13:30 – 16:30'',
    suggested_duration = N''1 – 2 giờ'',
    distance_from_center = N''Cách thị trấn Chũ ~3 km về phía Nam'',
    landscape_story = N''Nằm ven dòng sông Lục Nam, thôn Thủ Dương (xã Nam Dương) là cái nôi của thương hiệu mì gạo Chũ nổi tiếng. Vào những ngày trời nắng đẹp, khắp sân nhà, dọc con đường làng và những bãi đất rộng đều rực sáng sắc trắng ngà của hàng nghìn phên bánh tráng phơi trên giàn nứa.'' + CHAR(10) + CHAR(10) +
                      N''Ghé thăm làng nghề, du khách dễ dàng cảm nhận mùi thơm dịu của bột gạo Bao Thai Hồng mới tráng hòa quyện cùng không khí lao động cần mẫn của các gia đình giữ nghề qua nhiều thế hệ.'',
    highlights = N''Tham quan khu tráng bánh thủ công: Quan sát đôi tay thoăn thoắt tráng từng lá bánh mỏng trên bếp hơi nóng.'' + CHAR(10) +
                 N''Chụp ảnh con đường phên mì phơi nắng: Khung cảnh đặc trưng chỉ có ở làng nghề Thủ Dương những ngày nắng ráo.'' + CHAR(10) +
                 N''Xem công đoạn cắt sợi & bó con: Tìm hiểu cách bó con mì đều tăm tắp không bị vụn gãy.'' + CHAR(10) +
                 N''Mua mì Chũ mới làm tại xưởng: Chọn trực tiếp các loại mì gạo truyền thống hoặc mì rau củ.'',
    getting_there = N''Từ trung tâm thị trấn Chũ đi qua cầu Chũ rẽ hướng xã Nam Dương chỉ khoảng 3 km. Đường làng rộng, xe máy và ô tô con vào tận đầu xóm nghề.'',
    visitor_notes = N''Liên hệ trước cơ sở sản xuất nếu đi theo đoàn. Giữ khoảng cách an toàn quanh khu vực nồi hơi, bếp tráng nóng và không chạm tay vào các phên bánh đang phơi.'',
    specialty_slugs = ''mi-chu''
WHERE slug = ''lang-nghe-mi-chu'' AND landscape_story IS NULL;

DECLARE @LandscapeSource NVARCHAR(1500) =
    N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html'';
DECLARE @OrchardSource NVARCHAR(1500) =
    N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html'';

DECLARE @NewDestinations TABLE (
    destination_id INT PRIMARY KEY,
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL
);

INSERT INTO dbo.Destinations (
    slug, title, category, area, summary, description, source_url, sort_order, is_featured, status,
    best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
    highlights, getting_there, visitor_notes, specialty_slugs
)
OUTPUT inserted.destination_id, inserted.slug INTO @NewDestinations
SELECT seed.slug, seed.title, seed.category, seed.area, seed.summary, seed.description,
       seed.source_url, seed.sort_order, 0, ''PUBLISHED'',
       seed.best_season, seed.ideal_hours, seed.suggested_duration, seed.distance_from_center, seed.landscape_story,
       seed.highlights, seed.getting_there, seed.visitor_notes, seed.specialty_slugs
FROM (VALUES
    (''sinh-thai-bau-tien'', N''Điểm sinh thái Bầu Tiên'', ''ORCHARD'',
        N''Thôn Đồng Giao, xã Quý Sơn – Lục Ngạn'',
        N''Không gian hồ nước sinh thái kết hợp vườn vải, cam, bưởi xanh mát, thường được chọn tổ chức các hoạt động quảng bá du lịch cộng đồng.'',
        N''Điểm sinh thái Bầu Tiên kết hợp hài hòa giữa mặt hồ yên ả và những triền đồi cây ăn quả đặc sản. Du khách có thể dạo vườn cây theo mùa, nghỉ ngơi bên hồ và tìm hiểu mô hình du lịch nông nghiệp của địa phương.'',
        @OrchardSource, 50,
        N''Tháng 5 – Tháng 7 (Mùa vải) & Tháng 10 – 12 (Mùa cam, bưởi)'',
        N''07:00 – 11:00 & 14:30 – 17:30'', N''Nửa ngày'', N''Cách thị trấn Chũ ~6 km theo hướng xã Quý Sơn'',
        N''Ẩn mình giữa thung lũng cây ăn quả xã Quý Sơn, Bầu Tiên sở hữu không gian xanh mát quanh năm với hồ nước trong lành nằm lọt giữa các đồi vải thiều, cam lòng vàng và bưởi ngọt. Đây cũng là địa điểm từng đăng cai các hội nghị xúc tiến du lịch mùa vải của tỉnh và địa phương.'' + CHAR(10) + CHAR(10) +
        N''Nhờ kết hợp nhiều loại cây ăn quả theo mùa, Bầu Tiên đón khách gần như quanh năm với mỗi thời điểm mang một sắc màu quả chín khác nhau.'',
        N''Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ mùa hạ tới đồi cam bưởi trĩu quả mùa đông.'' + CHAR(10) +
        N''Nghỉ ngơi & chụp ảnh bên hồ Bầu Tiên: Không gian thoáng đãng, có chòi nghỉ và lối đi dạo quanh bờ hồ.'' + CHAR(10) +
        N''Thưởng thức ẩm thực địa phương: Kết hợp bữa trưa nhẹ với gà đồi, mì Chũ và trái cây tươi tại vườn.'',
        N''Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về xã Quý Sơn khoảng 6 km, đường vào khu Đồng Giao rộng rãi và có biển chỉ dẫn.'',
        N''Hỏi trước lịch mở cửa đón khách trong ngày đối với các đoàn lớn hoặc nếu muốn đặt trước bữa ăn đặc sản tại điểm sinh thái.'',
        ''vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan''),
    (''doi-cam-buoi-tan-moc'', N''Thung lũng cam bưởi Tân Mộc – Quý Sơn'', ''ORCHARD'',
        N''Tân Mộc, Quý Sơn, Trù Hựu – Lục Ngạn'',
        N''Mỗi độ thu đông, những triền đồi cam lòng vàng, cam ngọt và bưởi da xanh tại đây lại khoác lên sắc vàng rực rỡ dưới nắng hanh.'',
        N''Nếu mùa hè Lục Ngạn nổi tiếng với sắc đỏ của vải thiều thì từ tháng 10 đến giáp Tết Nguyên đán, vùng Tân Mộc – Quý Sơn lại trở thành điểm hẹn của những vườn cam, vườn bưởi sai trĩu quả.'',
        @OrchardSource, 60,
        N''Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)'',
        N''07:30 – 10:30 & 14:00 – 16:30'', N''2 – 3 giờ'', N''Cách thị trấn Chũ 5 – 12 km'',
        N''Khi mùa vải khép lại, vùng đồi Tân Mộc, Quý Sơn và Trù Hựu lại bước vào vụ thu hoạch cây ăn quả có múi rực rỡ nhất trong năm. Những hàng cam lòng vàng, cam đường Canh và bưởi ngọt xếp tầng theo sườn đồi tạo nên bức tranh sắc vàng óng ánh dưới nắng thu đông.'' + CHAR(10) + CHAR(10) +
        N''Tiết trời hanh khô, mát mẻ cuối năm cực kỳ dễ chịu cho các chuyến dạo vườn cuối tuần và chọn trái cây tươi làm quà biếu.'',
        N''Tham quan & chụp ảnh vườn cam chín vàng: Những hàng cây trĩu quả sà xuống tận lối đi giữa sườn đồi.'' + CHAR(10) +
        N''Thưởng thức vị cam bưởi ngọt thanh tại gốc: Tìm hiểu sự khác biệt giữa cam lòng vàng, cam ngọt và bưởi Lục Ngạn.'' + CHAR(10) +
        N''Chọn mua quà Tết trực tiếp tại nhà vườn: Cắt tại cây với cuống lá xanh tươi.'',
        N''Đi từ Quốc lộ 31 rẽ vào trục đường đi Quý Sơn hoặc hướng xã Tân Mộc. Có thể di chuyển bằng xe máy hoặc ô tô gia đình.'',
        N''Xin phép chủ vườn trước khi vào hàng cây chụp ảnh và không chạm mạnh làm rụng quả chín trên cành.'',
        ''cam-luc-ngan,buoi-ngot-luc-ngan''),
    (''den-ha-hong-giang'', N''Đền Hả (Di tích lịch sử Quốc gia)'', ''HERITAGE'',
        N''Thôn Kép 1, xã Hồng Giang – Lục Ngạn'',
        N''Ngôi đền cổ linh thiêng thờ danh tướng Vũ Thành thời Lý, lưu giữ dấu ấn lịch sử chống giặc Tống và lễ hội truyền thống mùng 8 tháng Giêng.'',
        N''Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia tiêu biểu của Lục Ngạn, nằm giữa vùng vườn cây xanh mát xã Hồng Giang. Du khách tới đây vừa chiêm bái cảnh quan cổ kính vừa tìm hiểu truyền thống yêu nước của vùng đất.'',
        @LandscapeSource, 70,
        N''Tháng Giêng (Lễ hội mùng 8/1 âm lịch) & Quanh năm'',
        N''07:30 – 11:00 & 14:00 – 16:30'', N''1 – 2 giờ'', N''Cách trung tâm thị trấn Chũ ~5 km về phía Tây'',
        N''Tọa lạc trên gò đất cao rợp bóng cổ thụ tại xã Hồng Giang, Đền Hả thờ Thân Cảnh Phúc và danh tướng Vũ Thành – những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt.'' + CHAR(10) + CHAR(10) +
        N''Ngôi đền vẫn lưu giữ nhiều hiện vật cổ quý giá cùng không gian trầm mặc bên sông Lục Nam. Hàng năm vào mùng 8 tháng Giêng, lễ hội Đền Hả thu hút đông đảo người dân và du khách thập phương về dâng hương, xem rước kiệu và các trò chơi dân gian.'',
        N''Chiêm bái kiến trúc đền cổ & cổ thụ trăm năm: Không gian thanh tịnh tách biệt khỏi nhịp sống ồn ào.'' + CHAR(10) +
        N''Tìm hiểu lịch sử phòng tuyến chống Tống thế kỷ XI: Câu chuyện về tướng quân Vũ Thành vùng đất Lục Ngạn.'' + CHAR(10) +
        N''Trải nghiệm lễ hội Đền Hả đầu xuân: Nghi lễ rước kiệu truyền thống và sinh hoạt văn hóa cộng đồng.'' + CHAR(10) +
        N''Kết hợp ghé vườn vải Hồng Giang ngay lân cận: Đền nằm ngay trung tâm vùng vải thiều nổi tiếng.'',
        N''Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về TP. Bắc Giang khoảng 4 km rồi rẽ vào xã Hồng Giang hơn 1 km. Đường lớn, xe du lịch vào tận cổng đền.'',
        N''Ăn mặc trang nghiêm, lịch sự khi vào khu vực thờ tự; giữ gìn trật tự và không xả rác trong khuôn viên di tích.'',
        ''vai-thieu,mi-chu''),
    (''chua-am-vai'', N''Chùa Am Vãi (Núi Am Vãi)'', ''HERITAGE'',
        N''Đỉnh núi Am Vãi, xã Nam Dương – Lục Ngạn'',
        N''Ngôi chùa cổ ẩn mình trên đỉnh núi Am Vãi gắn với truyền thuyết bàn cờ Tiên, dấu chân Phật và phiên chợ Âm Dương độc đáo đêm mùng 1 tháng 3 âm lịch.'',
        N''Chùa Am Vãi là điểm đến tâm linh và trekking nhẹ hấp dẫn của Lục Ngạn, nổi bật với cảnh mây núi bao la nhìn xuống thung lũng sông Lục Nam và những nét sinh hoạt văn hóa cổ truyền.'',
        @LandscapeSource, 80,
        N''Tháng 1 – Tháng 3 âm lịch (Đặc biệt đêm mùng 1/3 âm lịch)'',
        N''06:30 – 10:30 & 14:30 – 17:00'', N''Nửa ngày'', N''Cách thị trấn Chũ ~10 km về phía Nam'',
        N''Nằm trên đỉnh núi Am Vãi thuộc dãy Huyền Đinh (xã Nam Dương), chùa Am Vãi được xây dựng từ thời Lý – Trần và gắn với nhiều truyền thuyết dân gian như dấu chân Phật in trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên.'' + CHAR(10) + CHAR(10) +
        N''Từ sân chùa nhìn xuống là thung lũng Chũ xanh thẳm với dòng sông Lục Nam uốn lượn. Đặc biệt, vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch hàng năm, nơi đây diễn ra phiên chợ Âm Dương mang đậm màu sắc tín ngưỡng cầu may và giao lưu văn hóa bản địa.'',
        N''Leo núi & săn mây buổi sớm trên đỉnh Am Vãi: Ngắm toàn cảnh vùng đồi Lục Ngạn từ trên cao.'' + CHAR(10) +
        N''Khám phá các điểm tích cổ trên núi: Giếng Tiên, bàn cờ Tiên và phiến đá in dấu chân.'' + CHAR(10) +
        N''Tìm hiểu phiên chợ Âm Dương truyền thống: Nét văn hóa tâm linh đặc sắc vào tháng 3 âm lịch hàng năm.'' + CHAR(10) +
        N''Kết hợp ghé làng nghề mì Chũ Thủ Dương: Cùng nằm trên trục xã Nam Dương.'',
        N''Từ thị trấn Chũ đi qua cầu Chũ hướng xã Nam Dương, đi qua thôn Thủ Dương để lên chân núi Am Vãi. Du khách gửi xe dưới chân núi và đi bộ theo đường bậc lên chùa.'',
        N''Đi giày thể thao bám tốt và mang đủ nước uống khi leo bậc đá. Nếu đi vào dịp hội đêm tháng 3 âm lịch, mang theo đèn pin nhỏ và áo ấm mỏng.'',
        ''mi-chu,vai-thieu-say-kho''),
    (''cho-phien-tan-son'', N''Chợ phiên & Không gian văn hóa Tân Sơn'', ''CULTURE'',
        N''Xã Tân Sơn – vùng cao Lục Ngạn'',
        N''Điểm hẹn giao thương nông sản rừng và lưu giữ làn điệu dân ca hát Sli, hát Sloong hao truyền thống của đồng bào vùng cao Lục Ngạn.'',
        N''Ghé thăm xã vùng cao Tân Sơn để cảm nhận nhịp sống mộc mạc của đồng bào Tày, Nùng, thưởng thức ẩm thực chợ phiên và lắng nghe những làn điệu dân ca vang vọng qua các sườn đồi.'',
        @LandscapeSource, 90,
        N''Các ngày phiên chợ & Tháng Giêng – Tháng 3 (Mùa hội hát Sloong hao)'',
        N''06:00 – 10:30 sáng'', N''2 – 3 giờ'', N''Cách thị trấn Chũ ~35 km về phía Bắc'',
        N''Tân Sơn là xã vùng cao giàu bản sắc văn hóa dân tộc nhất của Lục Ngạn, nổi tiếng với Hội hát Sloong hao (hát Sli) mùa xuân của đồng bào Nùng, Tày thu hút hàng nghìn người từ khắp vùng Đông Bắc về giao duyên, kết bạn.'' + CHAR(10) + CHAR(10) +
        N''Vào mỗi buổi chợ phiên sáng sớm, người dân các bản mang xuống chợ đủ loại sản vật núi rừng như măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông sản địa phương, tạo nên bức tranh sinh hoạt vùng cao đầy sức sống.'',
        N''Hòa mình vào phiên chợ vùng cao sáng sớm: Khám phá sản vật địa phương, nông cụ và trang phục truyền thống.'' + CHAR(10) +
        N''Nghe làn điệu hát Sli, Sloong hao & Soọng Cô: Trải nghiệm di sản văn hóa phi vật thể độc đáo vào dịp lễ hội xuân.'' + CHAR(10) +
        N''Thưởng thức ẩm thực chợ phiên: Xôi ngũ sắc, bánh dày, phở chua và rượu men lá vùng cao.'',
        N''Từ thị trấn Chũ theo đường đi Sơn Hải – Tân Sơn hoặc từ Quốc lộ 279 hướng Lạng Sơn rẽ vào. Đường đồi núi uốn lượn, nên đi vào buổi sáng sớm khi chợ đông vui nhất.'',
        N''Chợ phiên vùng cao họp rất sớm và tan nhanh từ khoảng 10h30 trưa. Tôn trọng phong tục tập quán địa phương và hỏi ý kiến trước khi chụp ảnh chân dung người dân.'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh'')
) AS seed (
    slug, title, category, area, summary, description, source_url, sort_order,
    best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
    highlights, getting_there, visitor_notes, specialty_slugs
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Destinations AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug = seed.slug COLLATE Latin1_General_100_BIN2
);

INSERT INTO dbo.DestinationImages
    (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
SELECT destination.destination_id, image.asset, 0, image.alt, image.caption, 1, image.sort_order, 1, 1
FROM @NewDestinations AS destination
JOIN (VALUES
    (''sinh-thai-bau-tien'', ''gioi-thieu-luc-ngan.webp'', N''Thung lũng vườn cây xanh giữa triền đồi'', N''Không gian sinh thái vùng Quý Sơn'', 10),
    (''doi-cam-buoi-tan-moc'', ''cam.webp'', N''Những trái cam chín vàng trong giỏ'', N''Mùa cam chín tại Lục Ngạn'', 10),
    (''den-ha-hong-giang'', ''gioi-thieu-luc-ngan.webp'', N''Cảnh quan vùng đồi cây xanh xã Hồng Giang'', N''Vùng di tích và đồi vườn Hồng Giang'', 10),
    (''chua-am-vai'', ''doi-ho.webp'', N''Khung cảnh núi đồi và mây trời Lục Ngạn'', N''Vùng núi đồi phía Nam Lục Ngạn'', 10),
    (''cho-phien-tan-son'', ''gioi-thieu-luc-ngan.webp'', N''Triền đồi xanh vùng cao Lục Ngạn'', N''Không gian vùng cao Tân Sơn'', 10)
) AS image (slug, asset, alt, caption, sort_order) ON image.slug COLLATE Latin1_General_100_BIN2 = destination.slug;
');

COMMIT TRANSACTION;
GO
