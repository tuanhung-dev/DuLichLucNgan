USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 22_rich_specialties_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.SpecialtyTopicPages cho 6 trang thông tin chuyên đề Đặc sản */
IF OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.SpecialtyTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_SpecialtyTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_SpecialtyTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_SpecialtyTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SpecialtyTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_SpecialtyTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_SpecialtyTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_SpecialtyTopicPages_Status
            ON dbo.SpecialtyTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Đặc sản (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.SpecialtyTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''SEASONAL_MAP'',
        ''lich-dac-san-bon-mua'',
        N''Chuyên đề 01 · Nhịp mùa sản vật'',
        N''Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn'',
        N''Theo dõi trọn vẹn 12 tháng thu hoạch sản vật Lục Ngạn: từ mật ong hoa vải tháng 3, vải chín sớm – vải thiều tháng 5–7 đến nắng thu phơi mì Chũ và mùa cam bưởi thu đông.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả xanh tươi giữa các triền đồi Lục Ngạn'',
        N''Mùa Xuân (Tháng 1 – Tháng 4): Mật ong hoa vải, hoa nhãn · Xôi ngũ sắc & bánh trứng kiến'' + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – Tháng 7): Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – Tháng 10): Mì Chũ phơi nắng hanh Thủ Dương · Bưởi ngọt đầu vụ'' + NCHAR(10)
            + N''Mùa Đông (Tháng 11 – Tháng 1): Cam lòng vàng, cam ngọt & Rượu men lá Kiên Thành'',
        N''Vì sao mỗi mùa Lục Ngạn lại có một thức quà riêng khó trộn lẫn?'',
        N''Nhờ địa hình đồi sỏi cơm thoát nước nhanh đan xen cùng lưu vực sông Lục Nam và hai hồ lớn là hồ Khuôn Thần, hồ Cấm Sơn, vùng Lục Ngạn sở hữu vòng tuần hoàn nông sản trải dài suốt bốn mùa chứ không chỉ dừng lại ở mùa vải tháng 6.'' + NCHAR(10) + NCHAR(10)
            + N''Đầu xuân từ tháng 1 đến tháng 4 âm – dương lịch giao hòa là thời điểm lễ hội Đền Hả, chợ phiên Tân Sơn và mùa hoa vải nở trắng các triền đồi tháng 3. Đây cũng là mùa đồng bào vùng cao làm xôi ngũ sắc, bánh trứng kiến và các hộ nuôi ong khai thác những mẻ mật ong hoa vải thơm dịu đầu năm.'' + NCHAR(10) + NCHAR(10)
            + N''Bước sang mùa hạ (tháng 5 đến tháng 7), cả vùng đất chuyển sang sắc đỏ của vải chín sớm U Hồng, Thanh Hà rồi bùng nổ vào chính vụ vải thiều Lục Ngạn. Ngay sau mùa quả tươi, những lò sấy lại đỏ lửa chế biến vải sấy khô và long vải dẻo để giữ vị ngọt quanh năm.'' + NCHAR(10) + NCHAR(10)
            + N''Từ tháng 8 trở đi, tiết trời thu hanh nắng tạo điều kiện lý tưởng cho hàng nghìn phên mì gạo Chũ phơi dọc thôn Thủ Dương, nối tiếp bằng mùa bưởi ngọt, bưởi da xanh tháng 9–12 và thung lũng cam lòng vàng, cam ngọt rực rỡ dịp cuối năm.'',
        N''5 gợi ý lên lịch thưởng thức đặc sản đúng mùa'',
        N''Ghé tháng 3 – tháng 5: Ngắm mùa hoa vải, tìm hiểu mật ong hoa vải và thưởng thức ẩm thực vùng cao dịp chợ phiên.'' + NCHAR(10)
            + N''Đi tháng 5 – tháng 7: Ưu tiên trải nghiệm vải chín sớm và vải thiều chính vụ ngay tại nhà vườn.'' + NCHAR(10)
            + N''Ghé tháng 8 – tháng 10: Chọn ngày nắng ráo thăm làng nghề mì Chũ Thủ Dương và thưởng thức bưởi ngọt đầu mùa.'' + NCHAR(10)
            + N''Đi tháng 10 – tháng 1: Khám phá đồi cam lòng vàng, cam đường Canh ở Tân Mộc – Quý Sơn và sắm quà cuối năm.'' + NCHAR(10)
            + N''Quà sẵn sàng quanh năm: Mì Chũ, vải thiều sấy khô, mật ong hoa vải và rượu men lá Kiên Thành luôn thuận tiện mang đi xa.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,ho-cam-son'',
        ''mat-ong,vai-chin-som,vai-thieu,mi-chu,buoi-ngot-luc-ngan,cam-luc-ngan'',
        ''chon-dac-san-lam-qua,doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than'',
        10
    ),
    (
        ''CITRUS_ORCHARDS'',
        ''cam-buoi-va-trai-cay-co-mui'',
        N''Chuyên đề 02 · Mùa quả ngọt Thu – Đông'',
        N''Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn'',
        N''Khám phá bộ ba cây ăn quả có múi tạo nên sắc vàng rực rỡ mỗi độ thu đông tại Tân Mộc, Quý Sơn, Thanh Hải: đặc điểm từng giống, cách thử tại vườn và bảo quản đón Tết.'',
        ''cam.webp'',
        N''Những trái cam chín vàng rực trong giỏ mây Lục Ngạn'',
        N''Vùng trồng trọng điểm: Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải, Kiên Lao'' + NCHAR(10)
            + N''Mùa bưởi ngọt & da xanh: Tháng 9 – Tháng 12 dương lịch'' + NCHAR(10)
            + N''Mùa cam lòng vàng & cam ngọt: Tháng 10 – Tháng 1 (gần giáp Tết Nguyên đán)'' + NCHAR(10)
            + N''Chứng nhận & canh tác: Nhãn hiệu chứng nhận Cam Lục Ngạn · Quy trình VietGAP'',
        N''Hiểu rõ sự khác biệt giữa cam lòng vàng, cam ngọt và bưởi đồi'',
        N''Nếu mùa hè Lục Ngạn mang sắc đỏ của vải thiều thì từ cuối thu sang đông, những sườn đồi Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải lại bừng lên sắc vàng cam của vùng cây ăn quả có múi. Biên độ nhiệt ngày – đêm rõ rệt cuối năm giúp trái cam, trái bưởi tích tụ vị ngọt đậm tự nhiên cùng hương tinh dầu vỏ rất thơm.'' + NCHAR(10) + NCHAR(10)
            + N''Cam lòng vàng là giống phổ biến sớm hơn trong vụ thu đông: quả vừa tay, vỏ mỏng bóng, ruột vàng óng nhiều nước và có vị ngọt thanh dễ chịu, hợp cả ăn tươi lẫn ép nước. Trong khi đó, cam ngọt (cam đường Canh) chín rộ gần dịp cuối năm có kích thước nhỏ hơn, vỏ mỏng dính sát múi, dễ bóc và vị ngọt đậm hậu.'' + NCHAR(10) + NCHAR(10)
            + N''Song hành với hai giống cam là bưởi ngọt và bưởi da xanh trồng trên nền đồi thoát nước tốt tại Thanh Hải, Hồng Giang, Quý Sơn. Trái bưởi cầm chắc tay, múi ráo, tép giòn tan không he đắng và có lợi thế để ráo tự nhiên nhiều tuần mà vẫn giữ độ ngọt.'' + NCHAR(10) + NCHAR(10)
            + N''Nhiều nhà vườn hiện áp dụng bón phân hữu cơ vi sinh, bọc quả trên cây và canh tác theo chuẩn VietGAP. Khi ghé thăm điểm sinh thái Bầu Tiên hay thung lũng cam bưởi Tân Mộc, du khách có thể vừa dạo vườn chụp ảnh vừa nếm thử từng giống trước khi nhờ chủ vườn cắt quả còn nguyên cuống lá đóng thùng mang về.'',
        N''4 kinh nghiệm chọn cam, bưởi ngon tại vườn đồi'',
        N''Hỏi đúng giống quả đang độ ngọt: Phân biệt cam lòng vàng, cam ngọt và bưởi thu hoạch trong tuần để chọn hợp khẩu vị.'' + NCHAR(10)
            + N''Quan sát vỏ và cuống quả: Chọn quả vỏ căng mịn đều màu, còn nguyên đài cuống xanh tươi và không có vết dập.'' + NCHAR(10)
            + N''Cầm thử độ nặng tay với bưởi: Quả bưởi chắc nặng, tinh dầu vỏ thơm mát thường có múi mọng nước và ít bị khô đầu.'' + NCHAR(10)
            + N''Đóng thùng carton nhiều lớp thưa: Không chất quá cao hoặc đè nặng lên nhau để tránh rách vỏ tinh dầu khi đi đường dài.'',
        ''doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than'',
        ''cam-luc-ngan,buoi-ngot-luc-ngan'',
        ''chon-dac-san-lam-qua,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''MI_CHU_CRAFT'',
        ''nghe-lam-mi-gao-chu'',
        N''Chuyên đề 03 · Làng nghề truyền thống'',
        N''Mì Chũ Thủ Dương: Từ hạt gạo Bao Thai Hồng đến sợi mì dai'',
        N''Hành trình trăm năm của làng nghề bên sông Lục Nam — bí quyết chọn gạo đồi, tráng bánh thủ công, phơi nắng trên giàn nứa và cách nhận biết, nấu mì chuẩn vị.'',
        ''mi-gao.webp'',
        N''Những bó mì gạo Chũ khô xếp gọn trên mẹt tre'',
        N''Cái nôi làng nghề: Thôn Thủ Dương, xã Nam Dương (cách Chũ ~3 km)'' + NCHAR(10)
            + N''Nguyên liệu cốt lõi: Gạo Bao Thai Hồng trồng đất đồi & nước giếng trong mát'' + NCHAR(10)
            + N''Bảo hộ & chuẩn hóa: Nhãn hiệu tập thể Mì Chũ · Sản phẩm OCOP'' + NCHAR(10)
            + N''Thời gian giữ & chế biến: Bảo quản khô 6 – 12 tháng · Trụng nước sôi 2 – 3 phút'',
        N''Điều gì tạo nên độ dai mượt tự nhiên không phụ gia của sợi mì Chũ?'',
        N''Nằm bên dòng sông Lục Nam, thôn Thủ Dương (xã Nam Dương) là cái nôi hàng trăm năm của thương hiệu Mì Chũ nổi tiếng khắp trong và ngoài nước. Mỗi ngày nắng đẹp, đặc biệt vào mùa nắng hanh thu – đông, dọc các ngõ làng lại trắng muốt hàng nghìn phên bánh tráng phơi trên giàn nứa.'' + NCHAR(10) + NCHAR(10)
            + N''Linh hồn tạo nên chất sợi khác biệt của mì Chũ nằm ở hạt gạo Bao Thai Hồng trồng trên vùng đất đồi – loại gạo dẻo vừa, giàu tinh bột thơm, không bị bở nát khi gặp nước nóng. Gạo được vo kỹ, ngâm đủ giờ rồi xay thành bột nước sánh mịn bằng nguồn nước sạch bản địa.'' + NCHAR(10) + NCHAR(10)
            + N''Trên bếp hơi nóng, người thợ tráng từng lá bánh mỏng đều tay, đặt lên phên nứa phơi dưới nắng nhẹ cho tới khi bánh đạt độ se dẻo vừa phải mà không giòn gãy. Sau đó bánh được cuộn tròn, thái thành từng sợi đều tăm tắp rồi bó thành từng con mì gọn gàng mà không dùng hàn the hay chất bảo quản.'' + NCHAR(10) + NCHAR(10)
            + N''Bên cạnh mì gạo trắng truyền thống, nhiều cơ sở tại Thủ Dương còn sáng tạo các dòng mì rau củ tạo màu tự nhiên từ gấc, lá dứa, gạo lứt hay chùm ngây. Du khách ghé thăm làng nghề chỉ cách thị trấn Chũ khoảng 3 km và rất thuận đường kết hợp leo núi vãn cảnh Chùa Am Vãi ngay phía Nam.'',
        N''5 bước chọn mua và nấu mì Chũ chuẩn sợi dai'',
        N''Quan sát màu và bề mặt sợi: Chọn bó mì thẳng đều, màu trắng ngà tự nhiên (hoặc sắc rau củ dịu), không lốm đốm ẩm mốc.'' + NCHAR(10)
            + N''Ngửi hương gạo mới: Mì chuẩn có mùi thơm dịu tự nhiên của bột gạo sạch, không có mùi chua hay hóa chất lạ.'' + NCHAR(10)
            + N''Kiểm tra bao bì tại cơ sở: Xem rõ tên hộ sản xuất/HTX tại Thủ Dương – Nam Dương, trọng lượng, ngày đóng gói và hạn dùng.'' + NCHAR(10)
            + N''Trụng nước sôi 2–3 phút: Đun sôi nước rồi thả mì vào trụng nhanh, vớt ra xả qua nước mát để sợi săn dai trước khi nấu hoặc xào.'' + NCHAR(10)
            + N''Cất giữ nơi khô thoáng: Đóng kín phần mì chưa dùng hết trong túi khô ráo, tránh ẩm ướt hoặc ánh nắng chiếu trực tiếp.'',
        ''lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang'',
        ''mi-chu'',
        ''ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua'',
        30
    ),
    (
        ''HONEY_AND_PROCESSED'',
        ''mat-ong-va-san-vat-che-bien'',
        N''Chuyên đề 04 · Quà bền vững quanh năm'',
        N''Mật ong hoa vải, vải sấy khô và rượu men lá Kiên Thành'',
        N''Bộ ba đặc sản bảo quản tự nhiên từ 6 đến 12 tháng giúp du khách mang trọn hương vị vùng đồi Lục Ngạn về làm quà bất kể thời điểm nào trong năm.'',
        ''mat-ong.webp'',
        N''Hũ mật ong hoa vải vàng hổ phách bên hoa thơm'',
        N''Mật ong hoa vải: Khai thác tháng 3 – 5 khi ong vít nắp sáp, màu vàng hổ phách'' + NCHAR(10)
            + N''Vải sấy khô & Long vải: Sấy nhiều giai đoạn giữ vị ngọt mật, bảo quản 6 – 12 tháng'' + NCHAR(10)
            + N''Rượu men lá Kiên Thành: Gạo nếp ủ hơn 20 loại lá thuốc rừng vùng cao'' + NCHAR(10)
            + N''Lợi thế mang đi xa: Không cần giữ lạnh, phù hợp gửi biếu liên tỉnh quanh năm'',
        N''Cách người Lục Ngạn lưu giữ hương hoa trái bốn mùa trong từng món quà'',
        N''Không phải du khách nào cũng có dịp đến Lục Ngạn đúng vài tuần vải chín rộ tháng 6. Chính vì vậy, người dân bản địa đã phát triển những dòng đặc sản khai thác theo mùa hoa và chế biến sâu để giữ trọn hương vị đất đồi suốt bốn mùa mà vẫn cực kỳ gọn nhẹ khi vận chuyển.'' + NCHAR(10) + NCHAR(10)
            + N''Vào tháng 3 âm lịch, khi hàng chục nghìn hecta vải thiều và nhãn bung nở sắc hoa trắng vàng, người nuôi ong đưa đàn ong đặt giữa các sườn đồi không phun thuốc. Mật ong hoa vải Lục Ngạn chuẩn chỉ được quay ly tâm khi ong đã luyện mật đủ độ sánh và tự vít nắp sáp, cho màu vàng hổ phách sáng trong, thơm nhẹ và vị ngọt thanh.'' + NCHAR(10) + NCHAR(10)
            + N''Sau mùa trái tươi tháng 6–7, những trái vải thiều chín mọng được tuyển chọn đưa vào lò sấy truyền thống hoặc lò sấy tuần hoàn khí nóng trong nhiều ngày đêm. Thành phẩm là vải thiều sấy khô nguyên vỏ nâu giòn cùng long vải tách hạt dẻo mềm, cô đọng vị ngọt như mật để ăn cùng trà nóng hoặc nấu chè.'' + NCHAR(10) + NCHAR(10)
            + N''Ở vùng núi phía đông bắc xã Kiên Thành, đồng bào còn lưu giữ bí quyết làm men rượu từ hơn hai mươi loại lá thuốc rừng giã nhuyễn, ủ cùng gạo nếp và nước khe núi rồi chưng cất chậm trong chum sành. Nhờ quy trình chuẩn hóa sản phẩm OCOP và nhãn hiệu tập thể, du khách có thể yên tâm lựa chọn bộ quà bền vững này bất cứ lúc nào.'',
        N''5 lưu ý chọn và bảo quản bộ quà quanh năm'',
        N''Kiểm tra độ sánh và màu mật ong: Chọn mật vàng hổ phách đồng nhất, thơm mùi hoa vải nhẹ và đọc kỹ thông tin nguồn hoa trên nhãn.'' + NCHAR(10)
            + N''Không cho mật ong vào tủ lạnh: Để chai thủy tinh nắp kín ở nhiệt độ phòng mát mẻ để tránh mật bị kết tinh tự nhiên.'' + NCHAR(10)
            + N''Chọn vải sấy khô đều tay: Vỏ nâu cánh gián giòn nhẹ không cháy khét, phần cùi dẻo thơm, không bị ẩm dính tay.'' + NCHAR(10)
            + N''Bảo quản kín khí cho đồ sấy: Đựng long vải, vải sấy trong hũ thủy tinh hoặc túi zip hai lớp nơi thoáng mát dùng tốt 6–12 tháng.'' + NCHAR(10)
            + N''Gói chống sốc khi mang chai thủy tinh: Bọc kỹ chai mật ong và rượu men lá bằng giấy/xốp mềm trước khi xếp vào cốp xe.'',
        ''vuon-vai-luc-ngan,cho-phien-tan-son,ho-cam-son'',
        ''mat-ong,vai-thieu-say-kho,ruou-men-la-kien-thanh'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,nhin-lai-quang-ba-mua-vai-2026'',
        40
    ),
    (
        ''HIGHLAND_CUISINE'',
        ''am-thuc-vung-cao-va-cho-phien'',
        N''Chuyên đề 05 · Văn hóa ẩm thực bản địa'',
        N''Ẩm thực dân tộc vùng cao: Xôi ngũ sắc, bánh trứng kiến & chợ phiên'',
        N''Khám phá nét tinh hoa ẩm thực của đồng bào Tày, Nùng, Sán Dìu quanh hồ Cấm Sơn – Tân Sơn, từ màu lá rừng tự nhiên đến thời điểm đặt món chuẩn vị tại bản.'',
        ''doi-ho.webp'',
        N''Mặt hồ Cấm Sơn và vùng núi cao nơi lưu giữ ẩm thực bản địa Lục Ngạn'',
        N''Không gian bản địa: Tân Sơn, Phong Vân, Cấm Sơn, Sơn Hải, Kiên Thành'' + NCHAR(10)
            + N''Mùa lễ hội & đặc sản: Tháng 1 – Tháng 5 (nổi bật tiết Thanh minh tháng 3 âm lịch)'' + NCHAR(10)
            + N''Món đặc trưng: Xôi ngũ sắc nhuộm lá rừng, bánh trứng kiến (pẻng rày), gà đồi'' + NCHAR(10)
            + N''Khung giờ chợ phiên: Họp sớm 06:00 – 10:30 sáng tại các xã vùng cao'',
        N''Hương vị rừng núi trong mâm cơm và phiên chợ vùng cao Lục Ngạn'',
        N''Rời các triền đồi vải và làng nghề ven sông Lục Nam để ngược lên phía Bắc về vùng hồ Cấm Sơn và xã Tân Sơn, du khách sẽ bắt gặp một bức tranh ẩm thực mang đậm dấu ấn văn hóa của đồng bào Tày, Nùng, Sán Dìu. Đây là những món ăn ít khi bày bán sẵn quanh năm mà gắn chặt với tiết trời và nếp sinh hoạt cộng đồng.'' + NCHAR(10) + NCHAR(10)
            + N''Nổi bật nhất vào các dịp lễ hội đầu xuân và chợ phiên là xôi ngũ sắc với năm màu trắng, đỏ, tím, vàng, xanh tươi tắn. Toàn bộ sắc màu đều lấy tự nhiên từ lá cẩm, gấc, nghệ, hoa dành dành hay lá gừng giã lấy nước ngâm gạo nếp cái hoa vàng trước khi đồ trong chõ gỗ, tạo nên hương thơm thoang thoảng rất riêng.'' + NCHAR(10) + NCHAR(10)
            + N''Đặc biệt vào khoảng tiết Thanh minh (tháng 3 âm lịch), người dân vùng cao còn chế biến món bánh trứng kiến (pẻng rày). Nhân trứng kiến rừng sạch xào cùng hành phi thơm ngậy được bọc trong lớp bột nếp dẻo và gói bằng lá vả non hấp chín, tạo vị béo bùi hòa quyện cùng mùi lá rừng.'' + NCHAR(10) + NCHAR(10)
            + N''Trong hành trình khám phá vùng cao, du khách thường kết hợp dạo chợ phiên Tân Sơn sáng sớm, lắng nghe làn điệu hát Sli, Sloong hao mùa xuân và thưởng thức thêm cá lòng hồ Cấm Sơn, gà đồi cùng một chén nhỏ rượu men lá Kiên Thành ấm nồng.'',
        N''4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn'',
        N''Đi chợ phiên Tân Sơn từ sáng sớm: Chợ vùng cao họp nhộn nhịp nhất từ 06:00 đến 09:30 và thường tan trước 10:30 trưa.'' + NCHAR(10)
            + N''Đặt món trước ít nhất 1 ngày: Với xôi ngũ sắc hoặc bánh trứng kiến cho nhóm đông, hãy liên hệ trước với homestay hoặc hộ dân bản địa.'' + NCHAR(10)
            + N''Thưởng thức khi món còn ấm: Các món bánh gói lá và xôi đồ chõ gỗ giữ trọn độ dẻo thơm nhất ngay trong ngày.'' + NCHAR(10)
            + N''Kết hợp tuyến Hồ Cấm Sơn – Tân Sơn: Dành nửa ngày đến 2 ngày 1 đêm để trải nghiệm trọn vẹn cả cảnh quan mặt hồ và văn hóa bản địa.'',
        ''cho-phien-tan-son,ho-cam-son,ho-khuon-than'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mi-chu'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay'',
        50
    ),
    (
        ''GIFT_AND_QUALITY_GUIDE'',
        ''cam-nang-chon-qua-va-truy-xuat'',
        N''Chuyên đề 06 · Chọn mua & Bảo quản'',
        N''Bí quyết đọc nhãn, chọn đặc sản làm quà và bảo quản đi xa'',
        N''Hướng dẫn thực tế cách đối chiếu Chỉ dẫn địa lý, tem OCOP – mã truy xuất nguồn gốc, phân loại quà tươi – quà khô và mẹo đóng gói an toàn cho từng chặng đường.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều chín đỏ và các sản vật Lục Ngạn sẵn sàng mang làm quà'',
        N''Chứng nhận địa phương: Chỉ dẫn địa lý Vải thiều (VN & Nhật Bản) · Nhãn hiệu Mì Chũ, Cam, Mật ong'' + NCHAR(10)
            + N''Quà giữ 6 – 12 tháng: Mì Chũ, Vải sấy khô, Long vải, Mật ong hoa vải, Rượu men lá'' + NCHAR(10)
            + N''Trái cây giữ tươi: Vải tươi 5–7 ngày (4–8°C) · Cam 2–3 tuần · Bưởi 3–6 tuần'' + NCHAR(10)
            + N''Kiểm tra trước khi mua: Tên cơ sở/HTX, ngày đóng gói, hạn dùng & mã truy xuất'',
        N''Chọn đúng món quà theo quãng đường di chuyển và thói quen người nhận'',
        N''Niềm vui sau mỗi chuyến đi Lục Ngạn thường là những giỏ quà mang đậm hương vị quê hương gửi tặng gia đình, đồng nghiệp. Tuy nhiên, mỗi nhóm đặc sản lại có yêu cầu bảo quản khác nhau hoàn toàn: trái cây tươi cần độ thoáng mát và tránh va đập, trong khi đặc sản khô lại ưu tiên kín ẩm.'' + NCHAR(10) + NCHAR(10)
            + N''Với hành trình về trong ngày hoặc di chuyển dưới 4 tiếng, bạn có thể thoải mái chọn vải thiều tươi cắt chùm giữ nguyên cuống lá, cam lòng vàng, cam ngọt hoặc bưởi Lục Ngạn. Nếu phải đi xe đường dài hơn 4–6 tiếng trong mùa hè, hãy nhờ nhà vườn xếp vải vào thùng xốp/carton lót giấy thấm ẩm và bọc riêng túi đá gel cách nhiệt để vỏ quả không bị bỏng lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Với nhu cầu gửi quà liên tỉnh hoặc biếu tặng người cao tuổi, trẻ nhỏ ưa dùng quanh năm, bộ quà kết hợp mì gạo Chũ Thủ Dương, mật ong hoa vải, vải thiều sấy khô và long vải là lựa chọn cực kỳ an toàn vì có thể bảo quản tự nhiên từ 6 đến 12 tháng không cần tủ lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Dù mua trực tiếp tại vườn, tại xưởng làng nghề hay điểm trưng bày OCOP, thói quen quan trọng nhất là đọc kỹ bao bì: đối chiếu tên hợp tác xã hoặc cơ sở sản xuất tại Lục Ngạn, ngày đóng gói, hạn sử dụng, tem truy xuất nguồn gốc (nếu có) và ghi chú lại cách chế biến hay bảo quản cho người được tặng.'',
        N''6 bước kiểm tra trước khi thanh toán và đóng thùng mang về'',
        N''Xác định quãng đường & thời gian về: Chốt nhóm quà tươi giữ lạnh hay đồ khô bền vững trước khi mua số lượng lớn.'' + NCHAR(10)
            + N''Nếm thử đúng lô hàng định mua: Kiểm tra độ ráo cùi của vải, độ ngọt thanh của cam bưởi hoặc mùi thơm gạo mới của mì khô.'' + NCHAR(10)
            + N''Đọc tên cơ sở & địa chỉ sản xuất: Ưu tiên sản phẩm ghi rõ nguồn gốc hợp tác xã, làng nghề hoặc vùng trồng tại Lục Ngạn.'' + NCHAR(10)
            + N''Kiểm tra tem OCOP & mã truy xuất: Quét thử mã QR (nếu có) để xem thông tin vùng trồng, tiêu chuẩn VietGAP và chứng nhận.'' + NCHAR(10)
            + N''Đóng gói tách biệt đồ tươi và đồ khô: Không đặt bó mì Chũ hay hộp vải sấy chung thùng có đá gel hoặc trái cây dễ chảy nước.'' + NCHAR(10)
            + N''Ghi hướng dẫn bảo quản cho người nhận: Nhắc bỏ vải vào ngăn mát 4–8°C, để mật ong ở nhiệt độ phòng và trụng mì 2–3 phút.'',
        ''lang-nghe-mi-chu,vuon-vai-luc-ngan,doi-cam-buoi-tan-moc'',
        ''vai-thieu,mi-chu,mat-ong,cam-luc-ngan,vai-thieu-say-kho'',
        ''chon-dac-san-lam-qua,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SpecialtyTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO
