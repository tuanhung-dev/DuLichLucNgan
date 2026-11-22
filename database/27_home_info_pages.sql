USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 04_homepage_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.HomeTopicPages cho 6 trang thông tin chuyên đề Trang chủ */
IF OBJECT_ID(N'dbo.HomeTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.HomeTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_HomeTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_HomeTopicPages_Slug UNIQUE,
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
            status VARCHAR(12) NOT NULL CONSTRAINT DF_HomeTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_HomeTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_HomeTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_HomeTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_HomeTopicPages_Status
            ON dbo.HomeTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Trang chủ (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.HomeTopicPages (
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
        ''OVERVIEW_LAND_HERITAGE'',
        ''tong-quan-vung-dat-luc-ngan'',
        N''Chuyên đề 01 · Tổng quan vùng đất'',
        N''Bức tranh toàn cảnh Lục Ngạn: Địa hình đồi – hồ – thung lũng và cập nhật địa giới'',
        N''Nắm nhanh vị trí cửa ngõ Đông Bắc, cấu trúc 3 tầng địa hình đồi cây ăn quả – hồ lớn – núi rừng, và thông tin hành chính xã Lục Ngạn thuộc tỉnh Bắc Ninh từ năm 2025.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả rộng mở giữa các triền đồi Lục Ngạn'',
        N''Vị trí cửa ngõ: Cách Hà Nội ~90 km về phía Đông Bắc theo trục Quốc lộ 31'' + NCHAR(10)
            + N''Cấu trúc địa hình: Đồi bát úp sỏi cơm · Hồ Khuôn Thần & Cấm Sơn · Núi Huyền Đinh'' + NCHAR(10)
            + N''Địa giới từ 2025: Xã Lục Ngạn (tỉnh Bắc Ninh), trước đây ghi huyện Lục Ngạn (Bắc Giang)'' + NCHAR(10)
            + N''Nền văn hóa giao thoa: Cộng đồng Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí, Hoa'',
        N''Vì sao vùng đồi và hai hồ nước lớn làm nên bản sắc riêng của Lục Ngạn?'',
        N''Nằm bên dòng sông Lục Nam trên sườn chuyển tiếp giữa vùng đồng bằng và núi rừng Đông Bắc, Lục Ngạn sở hữu địa hình đồi bát úp xen kẽ thung lũng màu mỡ. Nhờ hai mặt nước điều hòa khí hậu rộng lớn là hồ Khuôn Thần (~240 ha) và hồ Cấm Sơn (hơn 2.600 ha), khu vực này có tiểu khí hậu mát ẩm vào đêm và nắng ráo ban ngày — điều kiện vàng để hình thành vùng cây ăn quả chuyên canh lớn bậc nhất miền Bắc.'' + NCHAR(10) + NCHAR(10)
            + N''Đời sống văn hóa Lục Ngạn là sự gặp gỡ tự nhiên của nhiều cộng đồng dân tộc Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí... Từ tiếng hát Sloong hao giao duyên trong chợ phiên vùng cao Tân Sơn, nếp nhà sàn ven hồ Cấm Sơn đến nghề tráng mì gạo trăm năm bên sông Lục Nam ở Thủ Dương hay lễ hội Đền Hả đầu năm, mỗi nẻo đường đều lưu giữ một câu chuyện lao động và tín ngưỡng bản địa.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tra cứu bản đồ hoặc hồ sơ cũ trước năm 2025, du khách thường gặp tên hành chính cũ là huyện Lục Ngạn, tỉnh Bắc Giang. Hiện nay, theo sắp xếp hành chính từ năm 2025, xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành trên cơ sở Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền); do đó cách chuẩn nhất khi tự lái xe là lưu thẳng ghim tọa độ và tên điểm đến cụ thể.'',
        N''4 điều cần biết ngay trong lần đầu tìm hiểu Lục Ngạn'',
        N''Lục Ngạn đẹp suốt cả bốn mùa: Không chỉ có mùa vải thiều tháng 5–7 mà còn rộn ràng hoa vải tháng 3, mì Chũ nắng thu và thung lũng cam bưởi thu đông.'' + NCHAR(10)
            + N''Khoảng cách giữa các điểm quanh Chũ rất gần: Vườn vải Hồng Giang, Đền Hả, Bầu Tiên, làng nghề Thủ Dương và Khuôn Thần chỉ cách trung tâm 3–12 km.'' + NCHAR(10)
            + N''Khu vực vùng cao phía Bắc giàu bản sắc: Hồ Cấm Sơn và chợ phiên Tân Sơn cách trung tâm 30–35 km, thích hợp cho lịch 1 ngày dài hoặc cuối tuần 2N1Đ.'' + NCHAR(10)
            + N''Đối chiếu địa danh trên bản đồ trước khi đi: Kết hợp tên xã/thôn và tọa độ GPS trên mục Địa điểm để dẫn đường chính xác.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,den-ha-hong-giang,sinh-thai-bau-tien'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
        10
    ),
    (
        ''FOUR_SEASONS_CALENDAR'',
        ''hanh-trinh-bon-mua-luc-ngan'',
        N''Chuyên đề 02 · Nhịp điệu 4 mùa'',
        N''Đi Lục Ngạn cả bốn mùa: Từ hoa vải tháng 3 đến cam bưởi thu đông'',
        N''Không chỉ có vài tuần vải chín tháng 6, Lục Ngạn đón khách quanh năm với lễ hội xuân, cao điểm mùa hạ, phên mì Chũ nắng thu và thung lũng cam vàng mùa đông.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên tán lá xanh giữa vùng đồi Lục Ngạn'',
        N''Mùa Xuân (Tháng 1 – 4): Lễ hội Đền Hả, Chợ Âm Dương, mùa hoa vải & mật ong tháng 3'' + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – 7): Vải chín sớm U Hồng – Thanh Hà (T5) & Vải thiều chính vụ (T6)'' + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – 10): Mùa nắng đẹp phơi mì Chũ Thủ Dương, cắm trại hồ Khuôn Thần'' + NCHAR(10)
            + N''Mùa Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt, bưởi Tân Mộc & đặc sản Tết'',
        N''Khám phá vòng tuần hoàn lễ hội, mùa hoa và mùa quả suốt 12 tháng'',
        N''Nhiều du khách từng nghĩ Lục Ngạn chỉ nhộn nhịp trong khoảng ba tuần vải thiều chín rộ giữa tháng 6. Thực tế, vùng đất này vận hành như một bảo tàng nông nghiệp và lễ hội sống động suốt 12 tháng, mỗi quý mang một gam màu cảnh quan và hương vị đặc trưng.'' + NCHAR(10) + NCHAR(10)
            + N''Tháng Giêng đến tháng Ba âm lịch là mùa du xuân tâm linh và giao duyên vùng cao: trẩy hội Đền Hả mùng 8 tháng Giêng, phiên chợ Âm Dương Chùa Am Vãi đêm mùng 1/3 âm lịch, nghe hát Sloong hao Tân Sơn và ngắm các sườn đồi phủ sắc hoa vải trắng gọi đàn ong về làm mật tinh khiết.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Hạ (tháng 5–7) bước vào mùa quả ngọt biểu tượng với đợt vải chín sớm (U Hồng, Thanh Hà) từ giữa tháng 5 và cao điểm vải thiều chính vụ tháng 6, kết hợp giải nhiệt dưới rừng thông hồ Khuôn Thần hay lòng hồ Cấm Sơn. Sang Thu (tháng 8–10), tiết trời hanh khô mang đến con đường phên mì gạo Chũ trắng muốt ở Thủ Dương, rồi nhường chỗ cho Mùa Đông (tháng 11–1) rực sắc vàng cam bưởi vùng Tân Mộc – Quý Sơn.'',
        N''4 cách chọn mùa ghé thăm Lục Ngạn hợp gu trải nghiệm'',
        N''Yêu lễ hội văn hóa & mật ong mới quay: Chọn tháng 1–4 dương lịch (ghé Đền Hả, Chùa Am Vãi, Chợ phiên Tân Sơn).'' + NCHAR(10)
            + N''Mê chụp ảnh quả đỏ & tự tay cắt chùm tại gốc: Chọn giữa tháng 5 (vải chín sớm) hoặc giữa tháng 6 (chính vụ vải thiều).'' + NCHAR(10)
            + N''Thích thời tiết mát, nhiếp ảnh làng nghề & cắm trại: Chọn tháng 8–10 nắng hanh ghé Thủ Dương và hồ Khuôn Thần.'' + NCHAR(10)
            + N''Tìm cam bưởi ngọt & sắm quà cuối năm: Chọn tháng 11–1 tại các đồi cam Tân Mộc, Quý Sơn kết hợp mua mì Chũ, vải sấy.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang'',
        ''mat-ong,vai-thieu,mi-chu,cam-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''LYCHEE_SEASON_HIGHLIGHT'',
        ''tam-diem-mua-vai-thieu'',
        N''Chuyên đề 03 · Mùa quả biểu tượng'',
        N''Vải thiều Lục Ngạn: Từ đất đồi sỏi cơm đến Chỉ dẫn địa lý Nhật Bản'',
        N''Giải mã sức hút của thức quả mùa hạ: khung thu hoạch tháng 5–7, hai nhóm vải sớm và chính vụ, tiêu chuẩn VietGAP – GlobalGAP và cách ghé vườn đúng nhịp.'',
        ''thu-hoach-vai.webp'',
        N''Người làm vườn thu hoạch chùm vải thiều đỏ mọng vào buổi sáng sớm'',
        N''Khung mùa vụ: Tháng 5 – Đầu tháng 7 (Chính vụ thường rộ nhất trong tháng 6)'' + NCHAR(10)
            + N''Bảo hộ chất lượng: Chỉ dẫn địa lý Việt Nam (2008) & Nhật Bản số 107 (12/3/2021)'' + NCHAR(10)
            + N''Hai nhóm giống chính: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Vùng vườn tiêu biểu: Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn & điểm Bầu Tiên'',
        N''Hành trình đưa trái vải thiều vùng đồi trở thành thương hiệu quốc tế'',
        N''Theo tư liệu của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều bén rễ tại vùng đất đồi sỏi cơm Lục Ngạn từ thập niên 1960 và phát triển mạnh từ đầu thập niên 1990. Chính nền đất sỏi thoát nước nhanh kết hợp hơi ẩm từ hồ Khuôn Thần và hồ Cấm Sơn đã giúp trái vải nơi đây tích tụ vị ngọt thanh dịu, cùi trắng ráo nước và hạt nhỏ.'' + NCHAR(10) + NCHAR(10)
            + N''Quá trình canh tác chuẩn hóa theo VietGAP và GlobalGAP đã mang về cho vải thiều Lục Ngạn bằng bảo hộ Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là giấy chứng nhận bảo hộ Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF) ngày 12/3/2021 — đánh dấu cột mốc nông sản đặc sản Việt Nam chinh phục các thị trường khó tính.'' + NCHAR(10) + NCHAR(10)
            + N''Khi đến vườn vào mùa hạ, bạn có thể quan sát trọn vẹn không khí lao động từ 05:30 sáng: bà con lên đồi cắt chùm, bó sọt, cân hàng và chọn lọc quả theo tiêu chuẩn. Để chuyến đi trọn vẹn, hãy xem trạng thái lịch công bố mới nhất trên trang Mùa vải chín và liên hệ trước nhà vườn về khu vực đang cho quả chín trong ngày.'',
        N''5 nguyên tắc để một buổi tham quan mùa vải diễn ra suôn sẻ'',
        N''Hỏi nhà vườn trước 1–2 ngày: Xác nhận khu cây đang chín (U Hồng hay chính vụ), giờ mở cổng và điểm đỗ xe.'' + NCHAR(10)
            + N''Đi vào khung giờ vàng 06:00 – 09:00 sáng: Thời tiết còn mát mẻ, ánh sáng đẹp và thấy trọn nhịp thu hái đầu ngày.'' + NCHAR(10)
            + N''Chuẩn bị giày bám tốt & mũ rộng vành: Đường đồi có độ dốc tự nhiên, nắng hè lên nhanh sau 9 giờ.'' + NCHAR(10)
            + N''Tuân thủ hướng dẫn khi hái thử: Cắt đúng phần cuống nhỏ mang chùm, không rung hay bẻ cành lớn của cây.'' + NCHAR(10)
            + N''Bảo quản vải tươi đúng cách: Giữ cuống cành 10–15 cm, lót giấy hút ẩm và giữ mát ở 4–8°C nếu đi xa.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong'',
        ''chuan-bi-chuyen-tham-vuon-vai,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
        30
    ),
    (
        ''SPECIALTIES_GIFT_HUB'',
        ''he-sinh-thai-dac-san-va-qua-tang'',
        N''Chuyên đề 04 · Sản vật & Làng nghề'',
        N''Từ mì gạo Chũ Thủ Dương đến cam bưởi Tân Mộc, mật ong và vải sấy khô'',
        N''Tổng hợp 8 đặc sản chủ lực theo từng mùa và cách nhận biết hàng chuẩn làng nghề, đọc nhãn xuất xứ và đóng gói mang đi xa.'',
        ''mi-gao.webp'',
        N''Mì gạo Chũ phơi nắng trên mẹt tre tại làng nghề Thủ Dương Lục Ngạn'',
        N''Sản vật mùa hạ: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Sản vật thu đông: Cam lòng vàng, cam ngọt & bưởi ngọt vùng Tân Mộc – Quý Sơn'' + NCHAR(10)
            + N''Đặc sản quanh năm: Mì gạo Chũ Thủ Dương, mật ong hoa vải, vải sấy khô & men lá Kiên Thành'' + NCHAR(10)
            + N''Ẩm thực vùng cao: Xôi ngũ sắc & bánh trứng kiến theo mùa tại chợ phiên Tân Sơn'',
        N''Hệ sinh thái nông sản – làng nghề tạo nên món quà đậm chất Lục Ngạn'',
        N''Sức hấp dẫn của đặc sản Lục Ngạn nằm ở sự tiếp nối quanh năm giữa cây ăn quả tươi và sản vật thủ công chế biến. Mỗi thức quà đều gắn với một vùng nguyên liệu hoặc một cộng đồng làm nghề cụ thể: vải thiều ở Hồng Giang – Quý Sơn, mì gạo Chũ từ gạo Bao Thai Hồng ở làng nghề Thủ Dương (Nam Dương), cam bưởi ngọt tại Tân Mộc và rượu men lá hay ẩm thực nếp cẩm từ vùng núi Kiên Thành – Tân Sơn.'' + NCHAR(10) + NCHAR(10)
            + N''Với du khách ghé thăm ngoài mùa quả tươi, mì gạo Chũ dẻo dai không hàn the, mật ong hoa vải quay vào tháng 3 và vải thiều sấy khô nguyên cành hoặc tách long vẫn là bộ quà dễ mang đi xa với thời hạn bảo quản ổn định từ 6 đến 12 tháng.'' + NCHAR(10) + NCHAR(10)
            + N''Khi chọn mua đặc sản tại cơ sở sản xuất hoặc hợp tác xã, hãy dành ít phút kiểm tra tên đơn vị sản xuất, ngày đóng gói, chứng nhận chất lượng (OCOP, VietGAP nếu có trên nhãn) và hỏi rõ hướng dẫn sơ chế hoặc bảo quản nhiệt độ để giữ trọn hương vị khi về nhà.'',
        N''5 kinh nghiệm chọn mua và tách đóng gói quà mang về an toàn'',
        N''Phân nhóm hành lý tươi và khô: Tách riêng hộp trái cây tươi giữ mát với túi mì gạo khô, lọ mật ong thủy tinh hoặc chai men lá.'' + NCHAR(10)
            + N''Kiểm tra bao bì & thông tin nguồn gốc: Xem rõ tên cơ sở/hợp tác xã, ngày sản xuất, hạn dùng trên nhãn sản phẩm.'' + NCHAR(10)
            + N''Ưu tiên mua vào cuối buổi tham quan: Đặc biệt với vải tươi, cam bưởi mới cắt tại vườn để tránh phơi nắng lâu trong xe.'' + NCHAR(10)
            + N''Chống va đập cho đồ dễ vỡ & dễ nát: Bọc chống sốc cho hũ mật ong và không xếp đồ nặng đè lên giỏ mì gạo hay thùng trái cây.'' + NCHAR(10)
            + N''Tra cứu trước thông tin bảo quản: Xem hồ sơ từng đặc sản trong mục Đặc sản để chọn đúng khẩu vị và cách chế biến.'',
        ''lang-nghe-mi-chu,doi-cam-buoi-tan-moc,cho-phien-tan-son'',
        ''mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan,mat-ong,vai-thieu-say-kho'',
        ''chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
        40
    ),
    (
        ''ECOTOURISM_AND_HERITAGE'',
        ''du-lich-sinh-thai-va-di-san'',
        N''Chuyên đề 05 · Thiên nhiên & Di sản'',
        N''Hồ Khuôn Thần, hồ Cấm Sơn, Đền Hả, Chùa Am Vãi và chợ phiên vùng cao'',
        N''Khám phá mặt hồ xanh rộng hàng nghìn hecta, rừng thông mát lành, các ngôi đền chùa gắn với hào khí Đông Bắc và phiên chợ vùng cao Tân Sơn.'',
        ''doi-ho.webp'',
        N''Mặt hồ sinh thái phẳng lặng giữa những triền đồi thông xanh tại Lục Ngạn'',
        N''Hồ gần trung tâm: Hồ Khuôn Thần (~240 ha, 5 đảo thông, cách Chũ ~11 km)'' + NCHAR(10)
            + N''Hồ vùng núi phía Bắc: Hồ Cấm Sơn (>2.600 ha, quanh dãy núi Kẹm, cách Chũ ~30 km)'' + NCHAR(10)
            + N''Di tích lịch sử: Đền Hả (Quốc gia, thờ Vũ Thành) & Chùa Am Vãi (núi Huyền Đinh)'' + NCHAR(10)
            + N''Không gian văn hóa: Chợ phiên vùng cao Tân Sơn & điểm sinh thái Bầu Tiên'',
        N''Kết nối mặt hồ xanh biếc với chiều sâu di tích và văn hóa vùng cao'',
        N''Không chỉ là thủ phủ cây ăn quả, Lục Ngạn còn sở hữu những điểm dừng cảnh quan và di sản văn hóa đặc sắc. Ở cự ly gần, hồ Khuôn Thần nổi bật với mặt nước tĩnh lặng được bao bọc bởi đồi thông xanh, rất lý tưởng cho buổi dạo chơi buổi chiều sau khi thăm vườn vải hoặc làng nghề.'' + NCHAR(10) + NCHAR(10)
            + N''Về phía Nam cầu Chũ là quần thể Chùa Am Vãi tọa lạc trên sườn núi Huyền Đinh nhìn ra thung lũng sông Lục Nam, còn ngay trung tâm Hồng Giang có Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc thời Trần. Cả hai di tích đều giữ được vẻ trang nghiêm cổ kính dưới bóng cây lâu năm.'' + NCHAR(10) + NCHAR(10)
            + N''Hướng lên phía Bắc qua Sơn Hải là hồ Cấm Sơn rộng hơn 2.600 ha uốn quanh hàng chục hòn đảo lớn nhỏ và chợ phiên vùng cao Tân Sơn. Đây là nơi du khách có thể đi thuyền ngắm cảnh núi non trùng điệp, gặp gỡ đồng bào Tày, Nùng và thưởng thức nét sinh hoạt văn hóa truyền thống khó tìm ở vùng đồng bằng.'',
        N''5 lưu ý khi tham quan vùng hồ, di tích và chợ phiên bản địa'',
        N''Mặc áo phao đầy đủ khi đi thuyền hồ: Luôn kiểm tra áo phao và theo dõi dự báo thời tiết trước khi xuống bến tại Khuôn Thần, Cấm Sơn.'' + NCHAR(10)
            + N''Ăn mặc lịch sự tại nơi thờ tự: Giữ trang phục kín đáo, bước nhẹ nói khẽ khi chiêm bái Đền Hả và Chùa Am Vãi.'' + NCHAR(10)
            + N''Đến chợ phiên Tân Sơn vào sáng sớm: Phiên chợ thường họp nhộn nhịp nhất từ 06:00 đến 09:00 sáng.'' + NCHAR(10)
            + N''Không đốt lửa dưới rừng thông: Bảo vệ cảnh quan tự nhiên và an toàn phòng cháy rừng quanh hồ Khuôn Thần.'' + NCHAR(10)
            + N''Xin phép trước khi chụp ảnh chân dung: Tôn trọng không gian sinh hoạt và giao tiếp văn minh với bà con vùng cao.'',
        ''ho-khuon-than,ho-cam-son,den-ha-hong-giang,chua-am-vai,cho-phien-tan-son'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong'',
        ''tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,nhin-lai-quang-ba-mua-vai-2026'',
        50
    ),
    (
        ''TRIP_PLANNER_AND_ROUTES'',
        ''len-ke-hoach-va-cung-duong-tu-di'',
        N''Chuyên đề 06 · Lập kế hoạch tự túc'',
        N''Từ Hà Nội đi Lục Ngạn: Khoảng cách, cung đường QL31 và 3 tuyến ghép thuận đường'',
        N''Hướng dẫn chọn phương tiện qua cao tốc Hà Nội – Bắc Giang sang QL31, cách ghép cụm điểm đến nửa ngày – 1 ngày – 2N1Đ và danh sách kiểm tra trước giờ xuất phát.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều chín đỏ sẵn sàng cho chuyến đi trải nghiệm Lục Ngạn trong ngày'',
        N''Xuất phát từ Hà Nội: ~90 km (khoảng 1,5 – 2 giờ qua cao tốc + Quốc lộ 31)'' + NCHAR(10)
            + N''Tuyến 1 (Cụm Tây · Nửa/1 ngày): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần'' + NCHAR(10)
            + N''Tuyến 2 (Cụm Nam · Nửa/1 ngày): Làng nghề mì Chũ Thủ Dương ↔ Chùa Am Vãi ↔ Đồi cam Tân Mộc'' + NCHAR(10)
            + N''Tuyến 3 (Vùng cao · 2 ngày 1 đêm): Cụm trung tâm Chũ ↔ Chợ phiên Tân Sơn ↔ Hồ Cấm Sơn'',
        N''Sắp xếp cung đường hợp lý để đi nhẹ nhàng và có nhiều thời gian trải nghiệm'',
        N''Từ Hà Nội hoặc các tỉnh lân cận, trục di chuyển thuận tiện nhất tới Lục Ngạn là theo tuyến cao tốc Hà Nội – Bắc Giang (qua khu vực thành phố Bắc Giang cũ), sau đó rẽ sang Quốc lộ 31 hướng về khu vực trung tâm Chũ. Mặt đường QL31 rộng và thuận tiện cho xe máy, ô tô gia đình lẫn xe khách hợp đồng.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tới vùng Chũ, bí quyết để không mất sức chạy xe ngược chiều là ghép điểm đến theo cụm không gian. Nếu chọn hướng Tây Bắc cho một buổi hoặc trọn 1 ngày, bạn đi liền mạch qua vườn vải Hồng Giang – Bầu Tiên (3–6 km), rẽ vào Đền Hả rồi chạy thẳng lên rừng thông hồ Khuôn Thần (11 km). Nếu đi hướng Nam qua cầu Chũ, làng nghề mì Chũ Thủ Dương (3 km), Chùa Am Vãi và thung lũng cam bưởi Tân Mộc nằm gọn trên một trục rất thuận đường.'' + NCHAR(10) + NCHAR(10)
            + N''Riêng tuyến lên hồ Cấm Sơn và chợ phiên Tân Sơn dài khoảng 30–35 km về phía Bắc với nhiều đoạn đèo dốc quanh co, phù hợp nhất khi đi sớm trong ngày hoặc dành trọn 2 ngày 1 đêm để có thêm thời gian nghỉ ngơi ven hồ.'',
        N''5 bước hoàn thiện kế hoạch tự túc trước ngày lên đường'',
        N''Chốt mùa & chọn 1 trong 3 cụm tuyến: Không cố ghép cả vùng cao Cấm Sơn lẫn vườn đồi phía Nam trong nửa ngày.'' + NCHAR(10)
            + N''Mở bản đồ trên trang Địa điểm: Xem ghim tọa độ cụ thể của từng điểm và lưu bản đồ ngoại tuyến nếu lên hồ Cấm Sơn.'' + NCHAR(10)
            + N''Gọi điện hoặc hỏi trước nơi đón tiếp: Xác nhận giờ mở cửa, tình trạng quả chín, lịch tráng mì hoặc thuyền hồ trước 1–2 ngày.'' + NCHAR(10)
            + N''Chủ động đổ xăng & chuẩn bị đồ dùng tại trung tâm Chũ: Đặc biệt trước khi rẽ vào các tuyến đèo dốc phía Bắc.'' + NCHAR(10)
            + N''Tham khảo thêm khung giờ trong Tour & Cẩm nang: Dùng trang Tour và Cẩm nang như bộ gợi ý thời lượng linh hoạt cho nhóm bạn hoặc gia đình.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''chuan-bi-cho-chuyen-di-trong-ngay,chuan-bi-chuyen-tham-vuon-vai,tu-vuon-vai-den-ho-khuon-than'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.HomeTopicPages AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.topic_key = seed.topic_key
);
');

COMMIT TRANSACTION;
GO
