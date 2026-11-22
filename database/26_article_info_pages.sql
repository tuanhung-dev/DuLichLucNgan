USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL OR OBJECT_ID(N'dbo.Articles', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 16_editorial_topics.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.ArticleTopicPages cho 6 trang thông tin chuyên đề Cẩm nang */
IF OBJECT_ID(N'dbo.ArticleTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.ArticleTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_ArticleTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_ArticleTopicPages_Slug UNIQUE,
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
            status VARCHAR(12) NOT NULL CONSTRAINT DF_ArticleTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_ArticleTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_ArticleTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_ArticleTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_ArticleTopicPages_Status
            ON dbo.ArticleTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Cẩm nang (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.ArticleTopicPages (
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
        ''HALF_DAY_AND_ONE_DAY'',
        ''lich-trinh-tu-di-mot-ngay'',
        N''Chuyên đề 01 · Lịch trình mẫu tự túc'',
        N''Thiết kế chuyến đi Lục Ngạn nửa ngày và 1 ngày trọn vẹn'',
        N''Cách ghép khung giờ sáng – trưa – chiều hợp lý theo từng mùa: từ hái vải bình minh, thăm làng nghề mì Chũ đến nghỉ mát bên hồ Khuôn Thần.'',
        ''thu-hoach-vai.webp'',
        N''Người hái vải mang giỏ tre giữa vườn cây buổi sáng tại Lục Ngạn'',
        N''Nhịp buổi sáng (06:00 – 10:30): Vườn cây ăn quả, làng nghề mì Chũ hoặc chợ phiên'' + NCHAR(10)
            + N''Nhịp buổi trưa (11:00 – 13:30): Thưởng thức gà đồi, mì Chũ & nghỉ mát tránh nắng'' + NCHAR(10)
            + N''Nhịp buổi chiều (14:00 – 17:00): Rừng thông hồ Khuôn Thần, Đền Hả hoặc Chùa Am Vãi'' + NCHAR(10)
            + N''Quỹ thời gian khuyên dùng: Nửa ngày (4–5 giờ) hoặc trọn 1 ngày (06:30 – 17:00)'',
        N''Chia nhịp sáng – trưa – chiều để chuyến đi nhẹ nhàng, không chạy ngược đường'',
        N''Điểm hấp dẫn của Lục Ngạn là các vườn cây ăn quả, làng nghề truyền thống, di tích và hồ nước nằm đan xen chỉ cách trung tâm Chũ 3–12 km. Vì vậy, bạn không cần chạy xe quá nhiều giờ mà vẫn có một chuyến đi 1 ngày rất cân bằng nếu sắp xếp đúng khung giờ nắng mát.'' + NCHAR(10) + NCHAR(10)
            + N''Khoảng thời gian vàng của buổi sáng từ 06:00 đến 09:30 nên dành trọn cho các hoạt động ngoài trời hoặc nhịp lao động bản địa: vào vườn vải Hồng Giang – Quý Sơn cắt chùm buổi sớm, dạo đồi cam bưởi Tân Mộc mùa thu đông hoặc xem bà con Thủ Dương tráng bánh, phơi phên mì Chũ.'' + NCHAR(10) + NCHAR(10)
            + N''Từ 11:00 đến 13:30 là lúc nắng lên cao, rất hợp rẽ về nghỉ ngơi tại điểm sinh thái Bầu Tiên hoặc khu vực trung tâm Chũ để dùng bữa trưa với gà đồi, mì gạo Chũ và kiểm tra lại đóng gói quà tươi.'' + NCHAR(10) + NCHAR(10)
            + N''Buổi chiều mát từ 14:00 trở đi, hãy di chuyển sang khu vực có bóng mát tự nhiên như tán rừng thông ven hồ Khuôn Thần, không gian cổ thụ Đền Hả hoặc leo bậc đá ngắm hoàng hôn trên núi Chùa Am Vãi trước khi quay về.'',
        N''5 bước lập lịch trình tự đi 1 ngày không bị cập rập'',
        N''Chọn 1 điểm trọng tâm buổi sáng: Vườn vải (mùa hạ), đồi cam bưởi (thu đông) hoặc làng nghề mì Chũ (quanh năm).'' + NCHAR(10)
            + N''Ghép thêm 1 điểm phụ cùng hướng: Hồng Giang đi kèm Đền Hả – Khuôn Thần; Thủ Dương đi kèm Chùa Am Vãi.'' + NCHAR(10)
            + N''Liên hệ trước 1–2 ngày với điểm đến: Xác nhận giờ mở cổng, tình trạng quả chín hoặc lịch tráng mì trong ngày.'' + NCHAR(10)
            + N''Chừa khoảng nghỉ trưa 1,5 – 2 tiếng: Giúp trẻ nhỏ và người cao tuổi giữ sức cho chặng chiều.'' + NCHAR(10)
            + N''Hẹn giờ lấy quà tươi trước khi rời vùng: Nếu mua trái cây mang về, dặn nhà vườn cắt vào cuối buổi để giữ độ tươi.'',
        ''vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than,lang-nghe-mi-chu'',
        ''vai-thieu,mi-chu,mat-ong'',
        ''chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        10
    ),
    (
        ''WEEKEND_AND_HIGHLAND'',
        ''hanh-trinh-cuoi-tuan-cam-son'',
        N''Chuyên đề 02 · Chuyến đi 2 ngày 1 đêm'',
        N''Cẩm nang cuối tuần 2 ngày 1 đêm: Vùng đồi trung tâm & Hồ Cấm Sơn'',
        N''Hướng dẫn phân bổ sức và thời gian cho chuyến đi dài hơi kết hợp vườn cây – hồ Khuôn Thần ngày đầu và du thuyền hồ Cấm Sơn – chợ phiên Tân Sơn sáng hôm sau.'',
        ''doi-ho.webp'',
        N''Mặt hồ phẳng lặng giữa những triền đồi xanh tại Lục Ngạn'',
        N''Ngày 1 (Khu vực Chũ – 11 km): Vườn cây theo mùa ↔ Đền Hả ↔ Hồ Khuôn Thần'' + NCHAR(10)
            + N''Ngày 2 (Vùng cao – 35 km): Chợ phiên Tân Sơn sáng sớm ↔ Hồ Cấm Sơn'' + NCHAR(10)
            + N''Thời điểm lý tưởng: Mùa xuân hội Sloong hao (T1–3), mùa vải (T6) & thu mát (T9–11)'' + NCHAR(10)
            + N''Chuẩn bị đặc biệt: Đặt trước thuyền hồ, homestay/ẩm thực bản địa & kiểm tra thời tiết'',
        N''Kết hợp trọn vẹn nhịp vườn đồi trung tâm và vùng hồ núi phía Bắc'',
        N''Nếu bạn muốn vượt ra ngoài khung cảnh vườn quả quen thuộc để cảm nhận không gian sông núi vùng cao Đông Bắc, hành trình 2 ngày 1 đêm kết hợp vùng đồi Chũ với hồ Cấm Sơn và xã Tân Sơn là lựa chọn hợp lý nhất.'' + NCHAR(10) + NCHAR(10)
            + N''Ngày đầu tiên, bạn giữ nhịp di chuyển nhẹ quanh bán kính 3–11 km từ thị trấn Chũ: sáng tham quan vườn vải Hồng Giang, điểm sinh thái Bầu Tiên hoặc làng nghề mì Chũ, trưa chiêm bái Đền Hả và chiều dạo rừng thông ven hồ Khuôn Thần.'' + NCHAR(10) + NCHAR(10)
            + N''Ngày thứ hai dành trọn cho tuyến đường đồi hướng lên Sơn Hải – Tân Sơn – Cấm Sơn (cách Chũ khoảng 30–35 km). Xuất phát từ sáng sớm giúp bạn kịp hòa vào phiên chợ vùng cao Tân Sơn trước 09:00, thưởng thức xôi ngũ sắc, bánh trứng kiến rồi lên thuyền ngắm mặt hồ Cấm Sơn rộng hơn 2.600 ha.'' + NCHAR(10) + NCHAR(10)
            + N''Do đường lên hồ Cấm Sơn và Tân Sơn có nhiều đoạn đèo dốc uốn lượn và dịch vụ thuyền hoặc bữa ăn bản địa thường chuẩn bị theo đặt trước, việc liên hệ chốt lịch trước với điểm đón sẽ quyết định chất lượng toàn chuyến đi.'',
        N''5 việc cần chuẩn bị cho chuyến đi cuối tuần lên vùng cao'',
        N''Đặt trước chỗ nghỉ, thuyền hồ & bữa ăn bản địa: Đặc biệt khi muốn thưởng thức cá lòng hồ, xôi ngũ sắc hay bánh trứng kiến.'' + NCHAR(10)
            + N''Kiểm tra dự báo thời tiết vùng núi: Tránh đi thuyền hồ Cấm Sơn khi có cảnh báo mưa lớn hoặc gió mạnh.'' + NCHAR(10)
            + N''Đổ đầy nhiên liệu tại khu vực trung tâm Chũ: Chủ động lộ trình trên tuyến đèo hướng Sơn Hải – Tân Sơn.'' + NCHAR(10)
            + N''Mang áo khoác mỏng & giày bám tốt: Sáng sớm trên lòng hồ và đường bản có sương và gió mát.'' + NCHAR(10)
            + N''Lưu bản đồ ngoại tuyến & số điện thoại chủ đón: Một số khe núi sóng điện thoại có thể yếu hơn khu trung tâm.'',
        ''ho-cam-son,cho-phien-tan-son,ho-khuon-than,sinh-thai-bau-tien'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,vai-thieu'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,tu-vuon-vai-den-ho-khuon-than,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''FAMILY_AND_SCHOOL_TRIPS'',
        ''kinh-nghiem-di-cung-gia-dinh-tre-nho'',
        N''Chuyên đề 03 · Gia đình & Nhóm đoàn'',
        N''Kinh nghiệm đi Lục Ngạn cho gia đình có trẻ nhỏ, người cao tuổi và nhóm đoàn'',
        N''Tiêu chí chọn nhà vườn lối đi phẳng, điểm dừng có bóng râm, chuẩn bị đồ dùng y tế – chống nắng và cách liên hệ trước khi đi xe 16–29 chỗ.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả rộng thoáng giữa các triền đồi Lục Ngạn'',
        N''Điểm ưu tiên dễ đi: Điểm sinh thái Bầu Tiên, Đền Hả, bờ hồ Khuôn Thần, đầu làng Thủ Dương'' + NCHAR(10)
            + N''Khung giờ dễ chịu nhất: Trước 09:00 sáng và sau 15:30 chiều để tránh nắng gắt'' + NCHAR(10)
            + N''Lưu ý xe đoàn (16–29 chỗ): Xác nhận trước điểm đỗ & quay đầu xe với chủ vườn/cơ sở'' + NCHAR(10)
            + N''Vật dụng thiết yếu: Giày đế bám, mũ rộng vành, nước uống, khăn ướt & túi rác cá nhân'',
        N''Chọn đúng điểm đến dễ tiếp cận để cả trẻ nhỏ và người lớn tuổi đều thấy thoải mái'',
        N''Không gian du lịch Lục Ngạn gắn liền với vườn đồi sản xuất và núi hồ tự nhiên, nên độ dốc, bóng râm và chỗ nghỉ chân ở từng điểm sẽ khác nhau đáng kể. Với chuyến đi có trẻ em, ông bà hoặc đoàn trường học, việc chọn điểm đến lối đi bằng phẳng sẽ giúp mọi người tận hưởng trọn vẹn hơn.'' + NCHAR(10) + NCHAR(10)
            + N''Những điểm ưu tiên hàng đầu là điểm sinh thái Bầu Tiên (có hồ nước, lối đi thoáng và chòi nghỉ), khuôn viên Đền Hả rợp bóng cổ thụ, khu vực đập và bờ rừng thông hồ Khuôn Thần hay các xưởng mì Chũ nằm ngay đầu ngõ bê tông thôn Thủ Dương.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu đưa các em nhỏ vào vườn vải hoặc vườn cam, hãy hỏi trước chủ vườn khu cây thấp gần đường lớn thay vì leo lên đỉnh đồi dốc. Nên bắt đầu từ 06:30–08:30 sáng và kết thúc hoạt động ngoài trời trước 10:00 vào mùa hè để tránh say nắng.'' + NCHAR(10) + NCHAR(10)
            + N''Đối với đoàn đi xe 16–29 chỗ, cần thống nhất trước tọa độ cổng vào, bãi đỗ xe và số lượng người tham gia để cơ sở cử người hướng dẫn, đảm bảo an toàn khi đi qua khu vực bà con đang cân hàng hoặc bếp tráng bánh nóng.'',
        N''5 nguyên tắc an toàn khi đưa gia đình và nhóm đông đi trải nghiệm'',
        N''Hỏi trước độ dốc & chỗ ngồi nghỉ: Ưu tiên nhà vườn có đường bê tông/nhựa phẳng và mái che râm mát.'' + NCHAR(10)
            + N''Thống nhất rõ quy tắc an toàn cho trẻ: Tránh xa bếp hơi nóng ở xưởng mì và luôn mặc áo phao khi xuống thuyền hồ.'' + NCHAR(10)
            + N''Chốt điểm đỗ xe 16–29 chỗ trước khi vào ngõ: Tránh kẹt xe tại đường liên thôn vào cao điểm sáng mùa vải.'' + NCHAR(10)
            + N''Mang nước lọc, mũ nón & đồ sơ cứu cơ bản: Chuẩn bị băng gạc nhỏ, thuốc chống côn trùng và quạt tay.'' + NCHAR(10)
            + N''Chỉ định người phụ trách tập hợp đoàn: Quy định giờ quay lại xe và điểm tập kết rõ ràng trước khi vào vườn.'',
        ''sinh-thai-bau-tien,ho-khuon-than,den-ha-hong-giang,lang-nghe-mi-chu'',
        ''vai-chin-som,cam-luc-ngan,mi-chu'',
        ''chuan-bi-chuyen-tham-vuon-vai,chuan-bi-cho-chuyen-di-trong-ngay,doc-lich-mua-vai-luc-ngan'',
        30
    ),
    (
        ''FOUR_SEASONS_GUIDE'',
        ''cam-nang-di-luc-ngan-bon-mua'',
        N''Chuyên đề 04 · Đọc thời tiết & Bốn mùa'',
        N''Đi Lục Ngạn mùa nào đẹp nhất? Cẩm nang thời tiết và trải nghiệm 12 tháng'',
        N''Tổng hợp bức tranh trọn năm từ lễ hội xuân – hoa vải tháng 3, mùa vải chín rộ tháng 5–7, nắng thu phơi mì tháng 8–10 đến mùa cam bưởi vàng rực tháng 11–1.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên cành xanh tại vùng đồi Lục Ngạn'',
        N''Xuân (Tháng 1 – 4): Hội Đền Hả (8/1 ÂL), Chợ Âm Dương (1/3 ÂL), hoa vải & mật ong'' + NCHAR(10)
            + N''Hạ (Tháng 5 – 7): Vải chín sớm (U Hồng, Thanh Hà) & Chính vụ vải thiều Lục Ngạn'' + NCHAR(10)
            + N''Thu (Tháng 8 – 10): Phơi mì gạo Chũ dưới nắng hanh, cắm trại Khuôn Thần, bưởi đầu vụ'' + NCHAR(10)
            + N''Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt Tân Mộc – Quý Sơn & mua quà cuối năm'',
        N''Mỗi mùa ở Lục Ngạn mang một sắc màu cảnh quan và trải nghiệm khác biệt'',
        N''Nhiều người nghĩ du lịch Lục Ngạn chỉ có vài tuần tháng 6, nhưng thực tế vùng đất này có sức hút rõ rệt suốt cả bốn mùa nhờ sự chuyển tiếp nhịp nhàng giữa lễ hội văn hóa, mùa hoa và các vụ cây ăn quả.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Xuân (Tháng 1 – Tháng 4) mở màn với không khí lễ hội Đền Hả (mùng 8 tháng Giêng), phiên chợ Âm Dương trên đỉnh Am Vãi (đêm mùng 1/3 âm lịch), hội hát Sloong hao Tân Sơn và sắc hoa vải trắng ngần tháng 3 gọi ong về làm mật.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – Tháng 7) là cao điểm rực rỡ nhất với vải chín sớm U Hồng, Thanh Hà rồi đến chính vụ vải thiều nhuộm đỏ các sườn đồi Hồng Giang, Quý Sơn, Giáp Sơn, đi kèm những buổi chiều dạo mát bên hồ Khuôn Thần và hồ Cấm Sơn.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – Tháng 10) mang đến nắng hanh dịu mát, cực kỳ lý tưởng để thăm làng nghề mì Chũ Thủ Dương ngập tràn phên mì phơi nắng và cắm trại rừng thông. Cuối cùng, Mùa Đông (Tháng 11 – Tháng 1) là mùa thung lũng Tân Mộc – Quý Sơn rực vàng cam lòng vàng, cam ngọt và bưởi Lục Ngạn phục vụ dịp lễ Tết.'',
        N''4 gợi ý chọn thời điểm đi Lục Ngạn đúng sở thích của bạn'',
        N''Yêu văn hóa lễ hội & hoa rừng: Chọn tháng Giêng – tháng 3 âm lịch cho Đền Hả, Am Vãi, Tân Sơn và mùa hoa vải.'' + NCHAR(10)
            + N''Thích không khí thu hoạch sôi động: Lên lịch giữa tháng 5 đến cuối tháng 6 cho mùa vải chín sớm và chính vụ.'' + NCHAR(10)
            + N''Muốn dã ngoại mát mẻ & chụp ảnh làng nghề: Đi vào những ngày nắng hanh tháng 8–10.'' + NCHAR(10)
            + N''Săn vườn cam vàng & sắm quà cuối năm: Ghé Tân Mộc – Quý Sơn từ tháng 11 đến tháng 1 dương lịch.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang'',
        ''mat-ong,vai-thieu,mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai'',
        40
    ),
    (
        ''PACKING_AND_PHOTO_TIPS'',
        ''meo-chup-anh-va-mang-qua-ve'',
        N''Chuyên đề 05 · Nhiếp ảnh & Đóng gói quà'',
        N''Mẹo săn ảnh đẹp giữa mùa thu hoạch và quy tắc ứng xử – mang quà đi xa'',
        N''Cách chọn khung giờ ánh sáng xiên 06:30–08:30 tại vườn vải – làng nghề, xin phép khi chụp người lao động và giữ trái cây, đặc sản khô nguyên vị về tới nhà.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều tươi vừa thu hoạch được sắp xếp gọn gàng'',
        N''Giờ vàng chụp ảnh: 06:30 – 08:30 sáng (sương tan, nắng xiên) & 16:00 – 17:15 chiều'' + NCHAR(10)
            + N''Điểm ghi hình đặc trưng: Đồi vải Hồng Giang, phên mì Thủ Dương, rừng thông Khuôn Thần'' + NCHAR(10)
            + N''Quy tắc tại điểm đến: Xin phép trước khi chụp chân dung, không giẫm gốc cây/phên mì'' + NCHAR(10)
            + N''Mang quà đường dài: Tách riêng hộp trái cây tươi giữ mát (4–8°C) và túi đồ khô'',
        N''Ghi lại khoảnh khắc đẹp mà vẫn tôn trọng không gian lao động của người dân'',
        N''Ảnh đẹp nhất ở Lục Ngạn không đến từ những tiểu cảnh dàn dựng mà từ nhịp lao động chân thật: người làm vườn cắt chùm vải trong sương sớm, con đường phên mì trắng tinh dưới nắng thu Thủ Dương hay mặt hồ Khuôn Thần phẳng lặng soi bóng thông.'' + NCHAR(10) + NCHAR(10)
            + N''Để bắt được ánh sáng trong và màu sắc tự nhiên nhất, hãy đến điểm chụp vào khung 06:30–08:30 sáng hoặc 16:00–17:15 chiều. Tránh chụp giữa trưa nắng gắt vì màu lá và mặt nước dễ bị lóa.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tác nghiệp giữa khu vực bà con đang cân vải, bó chùm hoặc khiêng phên mì, hãy đứng nép gọn ở lối đi chính, luôn hỏi ý kiến trước khi chụp cận mặt người lao động và tuyệt đối không kéo cành cây hay chạm tay vào thực phẩm đang phơi.'' + NCHAR(10) + NCHAR(10)
            + N''Lúc mua đặc sản mang về, hãy tách riêng trái cây tươi (xếp thùng thoáng, lót giấy thấm ẩm, dùng đá gel bọc cách nhiệt nếu đi trên 4 tiếng) với các gói mì Chũ, vải sấy khô hay chai mật ong hoa vải để quà không bị ẩm hay va đập.'',
        N''5 quy tắc vàng khi chụp ảnh và đóng gói đặc sản mang về'',
        N''Xin phép trước khi chụp chân dung & vào vườn: Luôn hỏi ý kiến chủ vườn, thợ làm mì và người dân bản địa.'' + NCHAR(10)
            + N''Giữ khoảng cách tại khu vực sản xuất: Nhường đường cho xe chở giỏ quả và khu vực nồi tráng bánh nóng.'' + NCHAR(10)
            + N''Chọn quả còn cuống lá khi mua tại gốc: Hỏi nhà vườn cắt mới trong buổi sáng để giữ tươi lâu hơn.'' + NCHAR(10)
            + N''Đọc kỹ nhãn mác & hạn sử dụng: Đối chiếu tên cơ sở/hợp tác xã, tem OCOP và cách bảo quản trên bao bì.'' + NCHAR(10)
            + N''Không cất mật ong trong tủ lạnh & tách riêng đồ khô: Giữ mì Chũ, vải sấy nơi khô thoáng; bảo quản vải tươi 4–8°C.'',
        ''vuon-vai-luc-ngan,lang-nghe-mi-chu,ho-khuon-than'',
        ''vai-thieu,mi-chu,vai-thieu-say-kho,mat-ong'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,mot-buoi-theo-nhip-thu-hoach-vai'',
        50
    ),
    (
        ''ADMIN_UPDATES_AND_SOURCES'',
        ''cap-nhat-thong-tin-va-nguon-chinh-thuc'',
        N''Chuyên đề 06 · Tra cứu & Xác minh'',
        N''Hướng dẫn tra cứu địa chỉ mới, lịch công bố và nguồn tin chính thức'',
        N''Lưu ý quan trọng về địa giới hành chính xã Lục Ngạn (tỉnh Bắc Ninh từ 2025), cách kiểm tra lịch mùa vải đang hiệu lực và các kênh tư liệu chính thức của tỉnh.'',
        ''cam.webp'',
        N''Những trái cam Lục Ngạn chín vàng đặt trong giỏ mây truyền thống'',
        N''Cập nhật hành chính (từ 2025): Xã Lục Ngạn trực thuộc tỉnh Bắc Ninh'' + NCHAR(10)
            + N''Tư liệu cũ tham khảo: Một số nguồn trước 2025 ghi huyện Lục Ngạn, tỉnh Bắc Giang'' + NCHAR(10)
            + N''Kiểm tra lịch mùa vải: Đối chiếu trạng thái lịch công bố mới nhất trên trang Mùa vải chín'' + NCHAR(10)
            + N''Nguồn xác minh chính thức: Cổng Du lịch Bắc Ninh, Cục SHTT, Cổng Xã Lục Ngạn & MAFF'',
        N''Cách kiểm tra thông tin chính xác trước mỗi chuyến đi mới'',
        N''Khi tìm kiếm thông tin du lịch Lục Ngạn trên mạng, du khách rất dễ gặp hai vướng mắc: các bài viết cũ còn giữ tên địa danh hành chính trước năm 2025, và các dự báo mùa quả chín thay đổi theo thời tiết từng năm.'' + NCHAR(10) + NCHAR(10)
            + N''Về địa giới hành chính, nhiều tư liệu trước đây ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Vì vậy, khi tìm đường trên ứng dụng bản đồ, bạn nên đối chiếu theo địa danh hiện hành và sử dụng trực tiếp ghim tọa độ của từng điểm đến trên trang Địa điểm.'' + NCHAR(10) + NCHAR(10)
            + N''Về lịch thu hoạch mùa vải, mọi con số như mốc 25/5 hay 10/6 hoặc quy mô 3.320 ha – 10.000 tấn trong hồ sơ niên vụ 2026 chỉ mang tính tư liệu tham chiếu theo từng năm. Trước mỗi chuyến đi, hãy xem khung Lịch mùa vải công bố mới nhất trên trang Mùa vải chín.'' + NCHAR(10) + NCHAR(10)
            + N''Mọi thông tin về Chỉ dẫn địa lý, chứng nhận OCOP, giá tham khảo hay lễ hội trên website đều ưu tiên dẫn kèm nguồn xác minh từ cơ quan quản lý nhà nước để du khách thuận tiện đối chiếu.'',
        N''4 bước kiểm chứng thông tin trước khi chốt kế hoạch khởi hành'',
        N''Kiểm tra lịch công bố hiện hành: Xem mục Khi nào nên đi? ở đầu trang Mùa vải chín hoặc trạng thái mùa của từng đặc sản.'' + NCHAR(10)
            + N''Dùng ghim tọa độ thay vì chỉ gõ tên chung: Mở trực tiếp bản đồ tương tác hoặc liên kết OpenStreetMap ở trang Địa điểm.'' + NCHAR(10)
            + N''Phân biệt dữ liệu lịch sử với lịch năm mới: Đọc rõ ghi chú niên vụ trên các bài viết tổng hợp và hồ sơ tư liệu.'' + NCHAR(10)
            + N''Xác nhận trực tiếp với điểm đón khách: Gọi hoặc nhắn hỏi nhà vườn, cơ sở làng nghề về giờ mở cửa trong ngày đi thực tế.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,den-ha-hong-giang'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.ArticleTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO
