USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
    OR COL_LENGTH(N'dbo.Specialties', N'revision') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nâng cấp đến 08_specialty_admin.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.CK_Specialties_Category', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Specialties DROP CONSTRAINT CK_Specialties_Category;
END;

ALTER TABLE dbo.Specialties
    ADD CONSTRAINT CK_Specialties_Category CHECK (
        category COLLATE Latin1_General_100_BIN2 IN ('FRUIT', 'PROCESSED', 'NOODLES', 'HONEY', 'CUISINE')
    );

IF COL_LENGTH(N'dbo.Specialties', N'certification') IS NULL
    ALTER TABLE dbo.Specialties ADD certification NVARCHAR(240) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'season_window') IS NULL
    ALTER TABLE dbo.Specialties ADD season_window NVARCHAR(160) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'harvest_months') IS NULL
    ALTER TABLE dbo.Specialties ADD harvest_months VARCHAR(32) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'story') IS NULL
    ALTER TABLE dbo.Specialties ADD story NVARCHAR(2500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'characteristics') IS NULL
    ALTER TABLE dbo.Specialties ADD characteristics NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'process_steps') IS NULL
    ALTER TABLE dbo.Specialties ADD process_steps NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'culinary_uses') IS NULL
    ALTER TABLE dbo.Specialties ADD culinary_uses NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'storage_guide') IS NULL
    ALTER TABLE dbo.Specialties ADD storage_guide NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'related_destination_slug') IS NULL
    ALTER TABLE dbo.Specialties ADD related_destination_slug VARCHAR(100) NULL;

EXEC (N'
UPDATE dbo.Specialties
SET origin = N''Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn – Lục Ngạn'',
    summary = N''Đặc sản biểu tượng của vùng đồi Lục Ngạn: quả tròn đều, vỏ đỏ thẫm, cùi dày trắng ngần và vị ngọt thanh không gắt.'',
    certification = N''Chỉ dẫn địa lý Lục Ngạn · VietGAP / GlobalGAP'',
    season_window = N''Tháng 6 – Tháng 7 (Chính vụ)'',
    harvest_months = ''6,7'',
    story = N''Vải thiều Lục Ngạn phát triển trên nền đất đồi sỏi cơm giàu khoáng chất, đón gió mát và hơi ẩm điều hòa từ hai hồ lớn Cấm Sơn và Khuôn Thần. Nhờ sự chăm chút của người dân bản địa theo quy trình VietGAP, GlobalGAP, quả vải nơi đây nổi tiếng với cùi dày mọng nước, hạt nhỏ, vị ngọt dịu thanh tao và hương thơm đặc trưng hiếm vùng nào sánh kịp.'',
    characteristics = N''Quả chín có hình cầu tròn đều, vỏ chuyển sang đỏ tươi đến đỏ thẫm, gai vỏ phẳng mịn và thưa dần. Khi bóc lớp vỏ mỏng không bị dính cùi, lớp cùi trắng đục, khô ráo, giòn ngọt và rất ít hạt hoặc hạt lép nhỏ.'',
    process_steps = N''Thu hái lúc sáng sớm: Người trồng cắt chùm vải khi sương vừa tan để quả giữ độ tươi lâu nhất.'' + CHAR(10) +
                    N''Chọn lọc tại vườn: Phân loại những chùm quả chín đều, vỏ đỏ tự nhiên và không dập nát.'' + CHAR(10) +
                    N''Bó chùm hoặc đóng hộp: Bó thành từng chùm gọn, cắt bớt lá già để giảm thoát hơi nước khi vận chuyển.'' + CHAR(10) +
                    N''Thưởng thức tươi tại chỗ: Ngon nhất là thưởng thức ngay dưới tán cây hoặc ướp lạnh nhẹ trước khi ăn.'',
    culinary_uses = N''Ngoài ăn tươi trực tiếp, vải thiều Lục Ngạn rất hợp để pha trà vải hoa hồng, nấu chè vải hạt sen thanh mát ngày hè, làm gỏi tôm vải thiều hoặc ngâm rượu vang vải nhẹ.'',
    storage_guide = N''Nếu di chuyển quãng đường dài, nên giữ nguyên cành lá ngắn, xếp vào thùng xốp có lót giấy hút ẩm hoặc đá gel cách nhiệt (tránh để đá chạm trực tiếp vào vỏ làm thâm quả). Bảo quản ngăn mát tủ lạnh giúp giữ độ tươi ngon từ 5 đến 7 ngày.'',
    related_destination_slug = ''vuon-vai-luc-ngan''
WHERE slug = ''vai-thieu'' AND story IS NULL;

UPDATE dbo.Specialties
SET origin = N''Làng nghề Thủ Dương, xã Nam Dương – Lục Ngạn'',
    summary = N''Mì gạo truyền thống làm hoàn toàn từ gạo Bao Thai Hồng, sợi dẻo dai tự nhiên, không hàn the hay chất bảo quản.'',
    certification = N''Nhãn hiệu tập thể Mì Chũ · Sản phẩm OCOP'',
    season_window = N''Quanh năm (Đẹp nhất mùa nắng Thu – Đông)'',
    harvest_months = ''1,2,3,4,5,6,7,8,9,10,11,12'',
    story = N''Làng nghề mì gạo Thủ Dương (xã Nam Dương) đã giữ nghề làm mì thủ công hàng trăm năm bên dòng sông Lục Nam. Linh hồn của mì Chũ nằm ở hạt gạo Bao Thai Hồng trồng trên đất đồi – loại gạo dẻo vừa phải nhưng giàu tinh bột thơm, kết hợp với nguồn nước giếng đá ong trong mát và nắng gió vùng đồi.'',
    characteristics = N''Sợi mì khô màu trắng ngà tự nhiên của gạo (hoặc sắc nâu, tím, vàng từ gấc, lá dứa, gạo lứt ở các dòng mì rau củ), thẳng đều, bề mặt mịn và có mùi thơm thoang thoảng của gạo mới. Khi nấu chín, sợi mì nở đều, dai mượt, không bị bở nát dù để nguội.'',
    process_steps = N''Ngâm và vo gạo: Chọn gạo Bao Thai Hồng già vụ, vo sạch và ngâm đủ giờ để hạt gạo mềm đều.'' + CHAR(10) +
                    N''Xay bột nước: Xay nhuyễn thành dòng bột trắng sánh mịn cùng nước sạch vùng Thủ Dương.'' + CHAR(10) +
                    N''Tráng bánh thủ công: Tráng từng lá bánh mỏng trên nồi hơi rồi xếp lên phên nứa.'' + CHAR(10) +
                    N''Phơi nắng đồi: Phơi bánh dưới nắng nhẹ để bánh se dẻo mà không giòn gãy.'' + CHAR(10) +
                    N''Thái sợi & bó con: Cuộn tròn bánh và thái thành từng sợi nhỏ, buộc thành từng con mì gọn gàng.'',
    culinary_uses = N''Thích hợp nhất để nấu mì gà đồi Lục Ngạn, mì nấu sườn chua, mì cá hồ Cấm Sơn hoặc chần nhanh để làm mì xào hải sản, xào rau cải. Nhúng mì qua nước sôi khoảng 2–3 phút rồi vớt ra xả nhanh nước lọc là sợi mì đạt độ dai lý tưởng.'',
    storage_guide = N''Mì khô dễ bảo quản ở nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp và độ ẩm cao. Đóng gói hút chân không hoặc bọc kín sau khi mở túi có thể dùng tốt trong 6–12 tháng.'',
    related_destination_slug = ''lang-nghe-mi-chu''
WHERE slug = ''mi-chu'' AND story IS NULL;

UPDATE dbo.Specialties
SET title = N''Mật ong hoa vải Lục Ngạn'',
    origin = N''Các vùng rừng đồi vải thiều, nhãn tại Lục Ngạn'',
    summary = N''Mật ong tự nhiên khai thác vào mùa hoa vải tháng 3–4, màu vàng hổ phách óng ánh, vị ngọt thanh và hương thơm hoa rừng dịu nhẹ.'',
    certification = N''Nhãn hiệu tập thể Mật ong Lục Ngạn'',
    season_window = N''Tháng 3 – Tháng 5 (Mùa hoa vải & hoa nhãn)'',
    harvest_months = ''3,4,5'',
    story = N''Mỗi độ tháng 3 âm lịch, hàng chục nghìn hecta vải thiều và nhãn ở Lục Ngạn bung nở sắc hoa trắng vàng phủ kín triền đồi. Đó là mùa những đàn ong đi lấy mật tinh túy nhất trong năm, tạo nên thứ mật ong hoa vải có mùi thơm dịu dàng mà không bị gắt cổ.'',
    characteristics = N''Mật ong hoa vải chuẩn có màu vàng hổ phách sáng trong, độ sánh mịn đồng nhất, hương thơm hoa vải thoang thoảng. Khi nếm có vị ngọt dịu, thanh mát nơi đầu lưỡi và để rất lâu không bị kết tinh đường ở đáy chai.'',
    process_steps = N''Đặt thùng ong tại vườn hoa: Người nuôi di chuyển đàn ong vào các đồi vải đang nở rộ và không phun thuốc bảo vệ thực vật.'' + CHAR(10) +
                    N''Chờ vít nắp tự nhiên: Chỉ quay mật khi ong đã luyện mật đủ độ đặc và vít nắp sáp.'' + CHAR(10) +
                    N''Quay ly tâm & lọc sạch: Tách mật bằng thùng quay sạch, lọc qua lưới mịn giữ nguyên dưỡng chất.'',
    culinary_uses = N''Pha cùng nước ấm và chanh tươi vào buổi sáng, ngâm gừng tươi, làm trà cam mật ong hoặc dùng làm gia vị ướp món nướng (vịt quay, gà đồi nướng) để tạo màu vàng óng và hương vị hấp dẫn.'',
    storage_guide = N''Đựng trong chai thủy tinh sẫm màu hoặc chai sạch đậy kín nắp, đặt tại nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp. Không bảo quản mật ong trong tủ lạnh để tránh mật bị đông đặc tự nhiên.''
WHERE slug = ''mat-ong'' AND story IS NULL;

UPDATE dbo.Specialties
SET origin = N''Tân Mộc, Quý Sơn, Trù Hựu, Kiên Lao – Lục Ngạn'',
    summary = N''Bao gồm cam lòng vàng mọng nước và cam ngọt (cam đường Canh) vỏ mỏng, sắc cam rực rỡ trên các triền đồi mùa đông.'',
    certification = N''Nhãn hiệu chứng nhận Cam Lục Ngạn · VietGAP'',
    season_window = N''Tháng 10 – Tháng 1 (Thu – Đông)'',
    harvest_months = ''10,11,12,1'',
    story = N''Khi tiết trời chuyển sang thu đông cũng là lúc những sườn đồi Lục Ngạn đổi màu từ xanh thẫm sang vàng cam rực rỡ. Khí hậu hanh khô có biên độ nhiệt ngày – đêm lớn vào cuối năm giúp trái cam tích tụ lượng đường tự nhiên dồi dào, mang lại vị ngọt đậm hòa quyện hương thơm tinh dầu vỏ cam rất dễ chịu.'',
    characteristics = N''Cam lòng vàng có kích thước vừa phải, vỏ mỏng bóng, ruột vàng óng nhiều nước và vị ngọt thanh. Cam ngọt (cam đường Canh) quả nhỏ hơn, vỏ mỏng dính sát múi, dễ bóc, vị ngọt đậm đà và ít xơ.'',
    process_steps = N''Chăm sóc hữu cơ: Nhà vườn bón phân hữu cơ vi sinh và giữ cỏ tự nhiên bảo vệ độ ẩm đất đồi.'' + CHAR(10) +
                    N''Đợi quả ngả màu tự nhiên: Thu hoạch khi lượng đường đạt đỉnh vào cuối thu sang đông.'' + CHAR(10) +
                    N''Cắt cuống từng quả: Dùng kéo chuyên dụng cắt sát đài quả để tránh làm rách vỏ khi xếp giỏ.'',
    culinary_uses = N''Cam lòng vàng rất thích hợp ép nước tươi nguyên chất hoặc làm món tráng miệng. Cam ngọt thường được tách múi ăn tươi trực tiếp, rất được ưa chuộng làm quà biếu dịp lễ Tết.'',
    storage_guide = N''Chọn những quả còn nguyên cuống xanh, vỏ căng bóng không bị dập. Xếp thành từng lớp thưa vào thùng carton thoáng khí; có thể bảo quản ở nơi thoáng mát 7–10 ngày hoặc ngăn mát tủ lạnh tới 3 tuần.''
WHERE slug = ''cam-luc-ngan'' AND story IS NULL;

INSERT INTO dbo.Specialties (
    slug, title, category, origin, summary, description, image_file, source_url, status, sort_order, is_featured,
    certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide, related_destination_slug
)
SELECT seed.slug, seed.title, seed.category, seed.origin, seed.summary, seed.description, seed.image_file, seed.source_url,
       ''PUBLISHED'', seed.sort_order, 0,
       seed.certification, seed.season_window, seed.harvest_months, seed.story, seed.characteristics,
       seed.process_steps, seed.culinary_uses, seed.storage_guide, seed.related_destination_slug
FROM (VALUES
    (''vai-chin-som'', N''Vải chín sớm (U Hồng, Thanh Hà)'', ''FRUIT'',
        N''Phúc Hòa, Tân Quang, Phượng Sơn – vùng Lục Ngạn'',
        N''Những chùm vải mở màn mùa hè từ tháng 5, quả to tròn, vỏ đỏ hồng bắt mắt, cùi dày và vị ngọt dịu pha chút chua thanh.'',
        N''Vải chín sớm thường xuất hiện trước chính vụ khoảng 3 tuần, là lựa chọn lý tưởng cho những chuyến ghé vườn đầu mùa nắng.'',
        ''vuon-vai.webp'', N''https://txng.bacgiang.gov.vn/Portal/ChiTietSanPham?dn=2209&id=4042&loai=159'', 15,
        N''Vùng trồng VietGAP · Đạt chuẩn xuất khẩu'',
        N''Tháng 5 – Đầu tháng 6'', ''5,6'',
        N''Trước khi vải thiều chính vụ nhuộm đỏ khắp các sườn đồi vào tháng 6, giống vải U Hồng và Thanh Hà tại Lục Ngạn đã bắt đầu cho thu hoạch từ giữa tháng 5. Đây là giống vải sớm mang hương vị tươi mát đầu hè, giúp kéo dài mùa du lịch miệt vườn Lục Ngạn suốt hơn 2 tháng.'',
        N''Vải U Hồng có quả lớn hơn vải thiều chính vụ, vỏ hơi hồng ửng đỏ ở vai quả; cùi trắng dày và vị ngọt dịu mát. Vải Thanh Hà quả tròn vừa, cùi giòn thơm và dễ bảo quản.'',
        N''Chăm sóc đầu xuân: Khoanh vỏ, tỉa tán giữ nắng cho từng chùm quả đậu đều.'' + CHAR(10) +
        N''Thu hoạch đầu mùa: Hái tỉa những chùm quả đạt độ chín sinh lý trước.'' + CHAR(10) +
        N''Đóng gói giữ mát: Chuyển ngay về điểm tập kết râm mát sau khi hái.'',
        N''Ăn tươi ướp lạnh giải nhiệt ngày hè, làm sinh tố vải bạc hà hoặc dùng kèm đá bào sữa chua.'',
        N''Giữ nguyên bó cành nhỏ, tránh phơi nắng lâu sau khi hái. Nên bảo quản ở nhiệt độ 4–8°C trong túi thoáng khí.'',
        ''vuon-vai-luc-ngan''),
    (''buoi-ngot-luc-ngan'', N''Bưởi ngọt & Bưởi da xanh Lục Ngạn'', ''FRUIT'',
        N''Thanh Hải, Hồng Giang, Quý Sơn – Lục Ngạn'',
        N''Bưởi trồng trên đất đồi Lục Ngạn có tép giòn ráo, mọng nước, vị ngọt thanh và hương tinh dầu vỏ thơm mát kéo dài suốt mùa thu đông.'',
        N''Bên cạnh cam lòng vàng, bưởi ngọt là món quà cây ăn quả rất dễ mang đi xa nhờ lớp vỏ bảo vệ tự nhiên.'',
        ''gioi-thieu-luc-ngan.webp'', NULL, 45,
        N''Vùng cây ăn quả có múi VietGAP'',
        N''Tháng 9 – Tháng 12'', ''9,10,11,12'',
        N''Nhờ địa hình đồi bát úp thoát nước tốt cùng nguồn phân hữu cơ dồi dào, các giống bưởi ngọt và bưởi da xanh ở Thanh Hải, Hồng Giang phát triển ổn định, ít sâu bệnh. Cuối thu khi sương sớm giăng nhẹ trên vườn cây cũng là lúc từng trái bưởi vào độ chín ngọt nhất.'',
        N''Trái bưởi cầm nặng tay, vỏ mỏng vừa, tinh dầu thơm dịu. Múi bưởi ráo, tép giòn tan, dễ tách khỏi vách múi, vị ngọt đậm hậu và không bị he đắng.'',
        N''Bọc quả trên cây: Bảo vệ vỏ quả khỏi côn trùng từ khi quả còn non.'' + CHAR(10) +
        N''Thu hái đúng độ già: Cắt quả vào ngày nắng ráo để vỏ không bị úng nước.'' + CHAR(10) +
        N''Ủ xuống nước nhẹ: Để bưởi vài ngày ở nơi thoáng mát giúp quả thêm ngọt và róc vỏ.'',
        N''Tách múi ăn tươi trực tiếp, làm gỏi bưởi tôm thịt, ép nước bưởi thanh lọc cơ thể hoặc tận dụng cùi bưởi nấu chè bưởi truyền thống.'',
        N''Bưởi dễ bảo quản nhất trong các loại trái cây Lục Ngạn: chỉ cần đặt ở nơi khô ráo, thoáng gió có thể giữ được từ 3 đến 6 tuần, càng xuống vỏ múi càng ngọt đậm.'',
        NULL),
    (''vai-thieu-say-kho'', N''Vải thiều sấy khô & Long vải'', ''PROCESSED'',
        N''Các cơ sở chế biến nông sản vùng Chũ – Hồng Giang'',
        N''Những trái vải tươi chín mọng được sấy giữ nguyên vị ngọt mật cô đọng và hương thơm đặc trưng, tiện lợi thưởng thức quanh năm.'',
        N''Sản phẩm chế biến sâu giúp du khách dễ dàng mang hương vị mùa vải Lục Ngạn về làm quà dù đi vào bất cứ tháng nào trong năm.'',
        ''thu-hoach-vai.webp'', NULL, 55,
        N''Đặc sản chế biến truyền thống & sấy lạnh'',
        N''Quanh năm'', ''1,2,3,4,5,6,7,8,9,10,11,12'',
        N''Từ bao đời nay, người dân Lục Ngạn sáng tạo ra kỹ thuật sấy vải bằng lò than củi hay lò sấy tuần hoàn khí nóng để lưu giữ trọn vẹn vị ngọt của mùa vải thiều. Ngày nay, bên cạnh vải sấy cả vỏ truyền thống còn có long vải tách hạt sấy dẻo tiện lợi và vệ sinh.'',
        N''Vải sấy đạt chuẩn có lớp vỏ ngoài màu nâu cánh gián khô giòn nhưng không cháy sém; bên trong cùi vải co lại dẻo mềm màu nâu sẫm, vị ngọt sắc như mật nhưng vẫn giữ mùi thơm vải đặc trưng.'',
        N''Chọn vải tươi chín mọng: Loại bỏ hoàn toàn quả dập hoặc sâu cuống.'' + CHAR(10) +
        N''Sấy nhiều giai đoạn: Duy trì nhiệt độ ổn định qua nhiều ngày đêm để quả khô đều từ trong ra ngoài.'' + CHAR(10) +
        N''Ủ nguội & phân loại: Làm nguội tự nhiên rồi đóng túi kín chống ẩm.'',
        N''Dùng bóc vỏ ăn trực tiếp như món mứt ngọt tự nhiên khi uống trà nóng ngày đông, hãm trà long nhãn – long vải táo đỏ, hoặc nấu chè dưỡng nhan.'',
        N''Đựng trong hũ thủy tinh nắp kín hoặc túi zip hai lớp đặt nơi khô ráo; thời gian sử dụng từ 6 đến 12 tháng mà không cần phụ gia.'',
        NULL),
    (''ruou-men-la-kien-thanh'', N''Rượu men lá Kiên Thành'', ''PROCESSED'',
        N''Xã Kiên Thành – vùng cao Lục Ngạn'',
        N''Thức uống truyền thống của đồng bào vùng cao Kiên Thành, chưng cất từ gạo nếp và hơn hai mươi loại lá thuốc rừng tạo hương thơm êm dịu.'',
        N''Tìm hiểu nghề nấu rượu truyền thống và các sản phẩm OCOP vùng cao khi ghé thăm Lục Ngạn dịp lễ hội hoặc mùa đông.'',
        ''doi-ho.webp'', NULL, 65,
        N''Sản phẩm OCOP · Men lá rừng truyền thống'',
        N''Quanh năm (Đậm đà nhất dịp Lễ hội & Mùa Đông)'', ''1,2,3,4,5,6,7,8,9,10,11,12'',
        N''Ở vùng núi Kiên Thành phía đông bắc Lục Ngạn, bí quyết làm men từ hàng chục loại thảo mộc hái trên rừng được truyền qua nhiều thế hệ. Nguồn nước khe núi trong lành kết hợp thời gian ủ men tự nhiên tạo nên chất rượu trong vắt, thơm mùi lá rừng và uống rất êm.'',
        N''Rượu trong suốt, hương thơm dịu đặc trưng của thảo mộc vùng cao, vị ngọt hậu ở cổ họng và không gây cảm giác gắt hay nặng đầu khi dùng điều độ.'',
        N''Thu hái lá rừng & giã men: Trộn bột gạo với các loại lá rừng giã nhuyễn, vo viên ủ men.'' + CHAR(10) +
        N''Đồ xôi & ủ bỗng: Nấu cơm nếp dẻo, để nguội rồi rắc men lá ủ kín trong chum sành.'' + CHAR(10) +
        N''Chưng cất thủ công: Cất rượu bằng lửa nhỏ đều để giữ trọn hương thơm thảo mộc.'',
        N''Thường xuất hiện trong các mâm cơm tiếp khách quý của đồng bào vùng cao Lục Ngạn bên món lợn quay, khâu nhục hoặc gà đồi nướng.'',
        N''Bảo quản trong bình thủy tinh hoặc chum sành đậy kín ở nơi mát mẻ, tránh ánh nắng trực tiếp; rượu để càng lâu càng đằm vị.'',
        NULL),
    (''xoi-ngu-sac-banh-trung-kien'', N''Xôi ngũ sắc & Bánh trứng kiến vùng cao'', ''CUISINE'',
        N''Tân Sơn, Phong Vân, Cấm Sơn – vùng cao Lục Ngạn'',
        N''Nét tinh hoa ẩm thực của đồng bào Tày, Nùng, Sán Dìu với màu sắc hoàn toàn từ lá cây rừng tự nhiên và hương vị dẻo thơm khó quên.'',
        N''Khám phá ẩm thực bản địa tại các phiên chợ vùng cao hoặc đặt trước tại các homestay, nhà dân quanh khu vực hồ Cấm Sơn.'',
        ''gioi-thieu-luc-ngan.webp'', NULL, 75,
        N''Ẩm thực truyền thống các dân tộc Lục Ngạn'',
        N''Tháng 1 – Tháng 5 (Mùa lễ hội & tiết Thanh minh)'', ''1,2,3,4,5'',
        N''Vào những dịp lễ hội đầu xuân, chợ phiên Tân Sơn hay tiết Thanh minh (tháng 3 âm lịch), đồng bào Tày, Nùng ở các xã vùng cao quanh hồ Cấm Sơn lại làm món xôi ngũ sắc rực rỡ và bánh trứng kiến (pẻng rày). Mỗi màu xôi biểu trưng cho ngũ hành và ước vọng một năm mưa thuận gió hòa, mùa màng bội thu.'',
        N''Xôi ngũ sắc có 5 màu trắng, đỏ, tím, vàng, xanh tươi tắn hoàn toàn nhuộm từ lá cẩm, gấc, nghệ, hoa dành dành hay lá gừng. Bánh trứng kiến gói bằng lá vả non, nhân trứng kiến rừng xào hành phi thơm bùi ngậy.'',
        N''Tìm lá nhuộm & trứng kiến: Hái lá rừng nấu lấy nước màu và tìm tổ kiến đen trên cây vầu, cây xoan vào tiết Thanh minh.'' + CHAR(10) +
        N''Ngâm gạo nếp cái hoa vàng: Chia gạo làm 5 phần ngâm nước màu tự nhiên suốt nhiều giờ.'' + CHAR(10) +
        N''Đồ xôi & hấp bánh: Đồ xôi bằng chõ gỗ thơm mùi gỗ rừng; bánh trứng kiến hấp cách thủy chín mềm.'',
        N''Xôi ngũ sắc ăn nóng cùng muối vừng đen hoặc thịt gà đồi luộc; bánh trứng kiến ăn khi còn ấm để cảm nhận vị béo bùi của nhân hòa quyện mùi thơm lá vả.'',
        N''Các món ẩm thực truyền thống nên thưởng thức ngay trong ngày để giữ độ dẻo thơm tự nhiên nhất.'',
        ''ho-cam-son'')
) AS seed (
    slug, title, category, origin, summary, description, image_file, source_url, sort_order,
    certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide, related_destination_slug
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Specialties AS existing WITH (UPDLOCK, HOLDLOCK) WHERE existing.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO
