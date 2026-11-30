USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 22_rich_specialties_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.SeasonTopicPages cho 6 trang thông tin chuyên đề Mùa vải chín */
IF OBJECT_ID(N'dbo.SeasonTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.SeasonTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_SeasonTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_SeasonTopicPages_Slug UNIQUE,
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
            status VARCHAR(12) NOT NULL CONSTRAINT DF_SeasonTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SeasonTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_SeasonTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_SeasonTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_SeasonTopicPages_Status
            ON dbo.SeasonTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Mùa vải chín (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.SeasonTopicPages (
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
        ''TIMING'',
        ''nhip-mua-vai'',
        N''Chuyên đề 01 · Mùa vụ Lục Ngạn'',
        N''Từ vải chín sớm đến chính vụ vải thiều'',
        N''Hướng dẫn chi tiết cách đọc nhịp thu hoạch từng đợt tháng 5 đến tháng 7, phân biệt độ chín giữa các giống vải và chốt đúng tuần đẹp nhất cho chuyến đi.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên tán cây giữa đồi xanh'',
        N''Khung thu hoạch: Tháng 5 – Tháng 7 dương lịch'' + NCHAR(10)
            + N''Đợt vải chín sớm: Giữa tháng 5 – Đầu tháng 6 (U Hồng, Thanh Hà)'' + NCHAR(10)
            + N''Đợt chính vụ: Giữa tháng 6 – Đầu tháng 7 (Vải thiều Lục Ngạn)'' + NCHAR(10)
            + N''Độ lệch giữa các vườn: Chênh nhau 5 – 12 ngày tùy giống và thế đất đồi'',
        N''Hiểu đúng nhịp chín của từng giống và từng triền đồi'',
        N''Mùa vải Lục Ngạn không chín đồng loạt trong một tuần mà trải dài hơn hai tháng nhờ cơ cấu giống hợp lý. Vải chín sớm (như U Hồng, Thanh Hà) thường mở màn từ trung tuần tháng 5 với ưu thế quả to, vai quả ửng hồng và vị ngọt thanh pha chút chua nhẹ rất hợp giải nhiệt đầu hè.'' + NCHAR(10) + NCHAR(10)
            + N''Bước sang khoảng giữa tháng 6 đến đầu tháng 7 là đỉnh điểm của vải thiều chính vụ. Lúc này toàn bộ các sườn đồi bát úp ở Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn chuyển sang sắc đỏ thẫm rực rỡ. Quả vải chính vụ tròn đều, hạt nhỏ, cùi dày trắng đục và mang hương vị ngọt dịu đặc trưng.'' + NCHAR(10) + NCHAR(10)
            + N''Ngay trong cùng một xã, các khoảnh đồi đón nắng sớm thường chín trước vườn nằm trong thung lũng từ một đến hai tuần. Ngoài ra, nắng gắt hay mưa rào đầu hạ cũng làm ngày cắt chùm xê dịch vài ngày, vì vậy khung tháng chỉ đóng vai trò dự kiến còn ngày đi đẹp nhất luôn cần xác nhận trực tiếp với nhà vườn.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu mục tiêu chuyến đi là chụp ảnh tán cây sai quả đỏ rực và tự tay cắt chùm tại gốc, bạn nên ưu tiên 10 ngày đầu của mỗi đợt thu hoạch thay vì đợi tới sát cuối vụ khi nhà vườn đã chuyển sang thu tỉa hoặc sấy khô.'',
        N''5 bước chốt ngày đi vườn vải chuẩn xác'',
        N''Theo dõi lịch công bố mới nhất: Kiểm tra khung ngày ở đầu trang Mùa vải chín trước khi lên lịch 1–2 tuần.'' + NCHAR(10)
            + N''Hỏi rõ giống vải đang cắt: Phân biệt nhà vườn đang thu vải U Hồng chín sớm hay vải thiều chính vụ để chọn đúng hương vị mong muốn.'' + NCHAR(10)
            + N''Kiểm tra khu cây còn quả trên cành: Xác nhận với chủ vườn còn khoảnh đồi mở cho khách tham quan, tránh ngày vườn đã thu hoạch xong.'' + NCHAR(10)
            + N''Ưu tiên khung giờ 06:00 – 09:00 sáng: Không khí mát mẻ, ánh sáng đẹp và đúng lúc bà con cắt chùm, gom giỏ nhộn nhịp nhất.'' + NCHAR(10)
            + N''Chuẩn bị phương án dự phòng thời tiết: Nếu dự báo mưa lớn, cân nhắc dời lịch hoặc kết hợp thăm làng nghề mì Chũ, Đền Hả.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than'',
        ''vai-chin-som,vai-thieu,mat-ong'',
        ''doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai'',
        10
    ),
    (
        ''ORIGINS'',
        ''cau-chuyen-vai-thieu'',
        N''Chuyên đề 02 · Vùng đất & Chỉ dẫn địa lý'',
        N''Câu chuyện vải thiều Lục Ngạn và giá trị thổ nhưỡng'',
        N''Hành trình hơn nửa thế kỷ bén rễ trên nền đất đồi sỏi cơm, tiêu chuẩn VietGAP – GlobalGAP và dấu mốc Chỉ dẫn địa lý tại Việt Nam cùng Nhật Bản.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả giữa các triền đồi Lục Ngạn'',
        N''Lịch sử phát triển: Bén rễ từ thập niên 1960, mở rộng từ đầu thập niên 1990'' + NCHAR(10)
            + N''Chỉ dẫn địa lý Việt Nam: Được Cục Sở hữu trí tuệ cấp bảo hộ năm 2008'' + NCHAR(10)
            + N''Chỉ dẫn địa lý Nhật Bản: Đăng ký số 107 ngày 12/3/2021 (MAFF)'' + NCHAR(10)
            + N''Tiểu khí hậu đặc trưng: Đất đồi sỏi cơm kết hợp hơi ẩm từ hồ Cấm Sơn & Khuôn Thần'',
        N''Vì sao đất đồi Lục Ngạn tạo nên hương vị vải thiều khó nhầm lẫn?'',
        N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng tại vùng đất Lục Ngạn từ thập niên 1960 và bắt đầu phát triển thành vùng chuyên canh quy mô lớn từ đầu thập niên 1990. Qua nhiều thế hệ nông dân cần mẫn tuyển chọn và cải tiến kỹ thuật tỉa tán, khoanh vỏ, vùng đồi nơi đây đã hình thành nên thương hiệu nông sản nổi tiếng trong nước và quốc tế.'' + NCHAR(10) + NCHAR(10)
            + N''Yếu tố làm nên độ ngọt thanh và cùi dày của vải thiều Lục Ngạn nằm ở cấu trúc đất đồi sỏi cơm giàu khoáng chất và thoát nước nhanh. Kết hợp với biên độ nhiệt ngày – đêm thuận lợi cùng hơi nước điều hòa từ hai hồ lớn là hồ Cấm Sơn và hồ Khuôn Thần, cây vải dễ phân hóa mầm hoa và tích tụ lượng đường tự nhiên cao mà không bị nhạt vị.'' + NCHAR(10) + NCHAR(10)
            + N''Giá trị này được khẳng định bằng chứng nhận Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là dấu mốc Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) cấp bảo hộ Chỉ dẫn địa lý số 107 vào ngày 12/3/2021. Nhiều hợp tác xã và hộ trồng áp dụng chặt chẽ quy trình VietGAP, GlobalGAP, ghi chép nhật ký chăm sóc và quản lý mã số vùng trồng phục vụ truy xuất nguồn gốc.'' + NCHAR(10) + NCHAR(10)
            + N''Một lưu ý thực tế cho du khách tra bản đồ hiện nay: nhiều tư liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Hãy dùng địa chỉ hiện hành và ghim tọa độ cụ thể của điểm đến khi di chuyển.'',
        N''4 điều đáng khám phá khi tìm hiểu vùng trồng vải'',
        N''Quan sát địa hình đồi mâm xôi: Nhận thấy cách nhà vườn bố trí hàng cây theo đường đồng mức và hệ thống dẫn nước tưới trên đất sỏi.'' + NCHAR(10)
            + N''Tìm hiểu quy trình VietGAP & GlobalGAP: Trò chuyện cùng chủ vườn về cách tỉa cành sau thu hoạch, bón phân hữu cơ và giữ cỏ bảo vệ ẩm đất.'' + NCHAR(10)
            + N''Đọc thông tin truy xuất nguồn gốc: Đối chiếu mã số vùng trồng, tên hợp tác xã và lô đóng gói trên bao bì xuất xứ Lục Ngạn.'' + NCHAR(10)
            + N''Khám phá vòng đời 4 mùa của vườn vải: Ngoài mùa quả tháng 5–7, tháng 3 âm lịch còn là mùa hoa vải nở trắng đồi và mùa quay mật ong.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son'',
        ''vai-thieu,vai-chin-som,mat-ong'',
        ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan,nhin-lai-quang-ba-mua-vai-2026'',
        20
    ),
    (
        ''VISIT'',
        ''chuan-bi-ghe-vuon'',
        N''Chuyên đề 03 · Kinh nghiệm thực địa'',
        N''Chuẩn bị trọn vẹn cho một buổi ghé nhà vườn'',
        N''Toàn bộ kinh nghiệm thực tế về nhịp thu hái buổi sớm, trang phục, lối đi cho gia đình có trẻ nhỏ và quy tắc ứng xử văn minh giữa mùa thu hoạch.'',
        ''thu-hoach-vai.webp'',
        N''Người làm vườn thu hoạch chùm vải chín trong buổi sáng'',
        N''Khung giờ đẹp nhất: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều'' + NCHAR(10)
            + N''Thời lượng trải nghiệm: 2 – 4 giờ tại một nhà vườn'' + NCHAR(10)
            + N''Độ phù hợp: Cá nhân, gia đình có trẻ nhỏ, đoàn trường học & nhiếp ảnh'' + NCHAR(10)
            + N''Trang phục khuyên dùng: Giày đế bám chống trượt, mũ rộng vành, áo sáng màu thoáng khí'',
        N''Hòa vào nhịp lao động mùa vải một cách an toàn và trọn vẹn'',
        N''Khác với công viên giải trí nhân tạo, các vườn vải ở Lục Ngạn là không gian sản xuất nông nghiệp đang vào cao điểm bận rộn nhất trong năm. Từ khoảng 5 giờ sáng, bà con đã lên đồi cắt chùm, gom giỏ và chở về điểm cân hàng trước khi nắng trưa gay gắt. Đến vườn sớm trong khoảng 6:00–8:00 giúp bạn cảm nhận trọn bầu không khí mát lành và xem rõ công việc thật của nhà vườn.'' + NCHAR(10) + NCHAR(10)
            + N''Để chuyến đi diễn ra suôn sẻ, hãy liên hệ trước với chủ vườn hoặc hợp tác xã ít nhất 1–2 ngày để thống nhất rõ số lượng khách, thời điểm đến, các hoạt động được phép tham gia (hái thử, nếm quả, chụp ảnh) và mức phí nếu có. Nếu đi cùng trẻ nhỏ hoặc người cao tuổi, cần hỏi thêm về độ dốc lối đi, khu vực có bóng râm và chỗ nghỉ chân.'' + NCHAR(10) + NCHAR(10)
            + N''Khi trực tiếp cầm kéo cắt chùm vải, hãy làm theo đúng hướng dẫn của người làm vườn: chỉ cắt đoạn cành mang chùm quả vừa đủ, tuyệt đối không bẻ gãy cành cấp hai, không rung cành làm rụng quả xanh và không giẫm lên gốc cây non. Một cành vải khỏe được bảo vệ hôm nay chính là nguồn quả cho mùa vụ sang năm.'' + NCHAR(10) + NCHAR(10)
            + N''Trong trường hợp muốn mua vải mang về ngay tại vườn, hãy trao đổi rõ giá theo cân, quy cách cắt bớt cành lá và thời gian nhận hàng cuối buổi để chủ vườn tiện chọn những chùm chín đều tươi mới nhất cho cả đoàn.'',
        N''6 việc cần chuẩn bị trước khi vào vườn vải'',
        N''Xác nhận trước với nhà vườn: Chốt giờ mở cổng, tọa độ đỗ xe (nhất là với xe 16–29 chỗ) và tình trạng thu hái trong ngày.'' + NCHAR(10)
            + N''Mang giày đế thấp chống trượt: Lối đi giữa các tán vải có thể hơi dốc hoặc ẩm sương sớm, tránh đi giày cao gót hay đế trơn.'' + NCHAR(10)
            + N''Chuẩn bị đồ chống nắng & nước uống: Mũ rộng vành, khăn thấm mồ hôi, nước lọc và quạt tay nhỏ cho ngày nắng hè.'' + NCHAR(10)
            + N''Tuân thủ khu vực tham quan: Đi theo lối đã hướng dẫn, nhường lối tại khu vực bà con đang gánh giỏ, cân hàng và đóng thùng.'' + NCHAR(10)
            + N''Xin phép trước khi chụp chân dung: Hỏi ý kiến người làm vườn khi muốn ghi hình cận cảnh công việc thu hái của họ.'' + NCHAR(10)
            + N''Mang toàn bộ rác cá nhân ra khỏi vườn: Không để lại chai nhựa, khăn giấy hay vỏ quả bừa bãi dưới gốc cây.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien'',
        ''vai-thieu,vai-chin-som'',
        ''chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai,tu-vuon-vai-den-ho-khuon-than'',
        30
    ),
    (
        ''STOPS'',
        ''diem-dung-mua-vai'',
        N''Chuyên đề 04 · Tuyến kết hợp vùng Lục Ngạn'',
        N''Từ vườn vải đến hồ nước, di tích và làng nghề'',
        N''Gợi ý các cụm điểm dừng tự túc thuận đường quanh vùng vải thiều: từ Bầu Tiên, hồ Khuôn Thần, hồ Cấm Sơn đến Đền Hả, Chùa Am Vãi và làng nghề mì Chũ.'',
        ''doi-ho.webp'',
        N''Mặt hồ xanh biếc nép giữa những triền đồi Lục Ngạn'',
        N''Cụm Vườn vải ↔ Đền Hả: Cách 2 – 5 km ngay trên trục xã Hồng Giang'' + NCHAR(10)
            + N''Cụm Vườn vải ↔ Hồ Khuôn Thần: Cách ~11 km đường nhựa bằng phẳng'' + NCHAR(10)
            + N''Cụm Mì Chũ ↔ Chùa Am Vãi: Cùng trục xã Nam Dương phía Nam cầu Chũ'' + NCHAR(10)
            + N''Cụm Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn: Phù hợp chuyến đi trọn ngày hoặc 2 ngày 1 đêm'',
        N''Thiết kế cung đường mùa vải mát lành, không chạy vòng vèo'',
        N''Thế mạnh lớn của du lịch Lục Ngạn là các vườn vải chín nằm đan xen ngay cạnh hồ nước sinh thái, di tích lịch sử Quốc gia và làng nghề truyền thống. Thay vì chỉ ghé vườn trong 2 giờ rồi quay về, bạn có thể ghép thành chuyến đi nửa ngày hoặc trọn 1 ngày rất cân bằng giữa trải nghiệm nông nghiệp buổi sáng và nghỉ dưỡng mát mẻ buổi chiều.'' + NCHAR(10) + NCHAR(10)
            + N''Lựa chọn dễ đi nhất cho gia đình là cụm Hồng Giang – Quý Sơn – Khuôn Thần: sáng 06:30 tham quan vườn vải hoặc điểm sinh thái Bầu Tiên, sau đó rẽ qua chiêm bái Đền Hả cổ kính thờ danh tướng Vũ Thành, trưa thưởng thức gà đồi – mì Chũ và chiều thư giãn dưới tán rừng thông ven hồ Khuôn Thần rộng 240 ha.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu yêu thích nghề thủ công và cảnh núi non, hãy chọn tuyến phía Nam cầu Chũ: sáng ghé vườn vải, giữa trưa rẽ vào thôn Thủ Dương (xã Nam Dương) ngắm những phên mì gạo Chũ phơi nắng dọc ngõ làng và mua mì khô tại xưởng, rồi chiều leo bậc đá ngắm toàn cảnh thung lũng sông Lục Nam từ đỉnh Chùa Am Vãi.'' + NCHAR(10) + NCHAR(10)
            + N''Với nhóm thích thiên nhiên rộng lớn và văn hóa vùng cao Tày – Nùng, hồ Cấm Sơn (rộng hơn 2.600 ha) cùng chợ phiên Tân Sơn là hành trình riêng đáng dành ít nhất nửa ngày tới một ngày trọn vẹn vì cách trung tâm thị trấn Chũ khoảng 30–35 km đường đồi uốn lượn.'',
        N''4 gợi ý ghép tuyến tự túc quanh mùa vải'',
        N''Tuyến nửa ngày nhẹ nhàng: Vườn vải Hồng Giang → Chiêm bái Đền Hả → Thưởng thức đặc sản trưa rồi quay về.'' + NCHAR(10)
            + N''Tuyến 1 ngày Vườn & Hồ: Sáng hái vải tại Hồng Giang / Bầu Tiên → Trưa ăn gà đồi, mì Chũ → Chiều dạo rừng thông & đi thuyền hồ Khuôn Thần.'' + NCHAR(10)
            + N''Tuyến 1 ngày Vườn & Làng nghề: Sáng thăm vườn vải → Đầu chiều ghé Làng nghề mì Chũ Thủ Dương → Cuối chiều ngắm hoàng hôn từ núi Am Vãi.'' + NCHAR(10)
            + N''Tuyến cuối tuần 2 ngày 1 đêm: Ngày 1 vùng vườn vải & Khuôn Thần → Ngày 2 du thuyền hồ Cấm Sơn, thưởng thức cá lòng hồ và ghé chợ phiên vùng cao Tân Sơn.'',
        ''sinh-thai-bau-tien,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu,den-ha-hong-giang,chua-am-vai'',
        ''vai-thieu,mi-chu,mat-ong,xoi-ngu-sac-banh-trung-kien'',
        ''tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
        40
    ),
    (
        ''GIFTS'',
        ''mua-vai-mang-ve'',
        N''Chuyên đề 05 · Chọn quà & Bảo quản'',
        N''Bí quyết chọn vải tươi, đọc nhãn và bảo quản đi xa'',
        N''Hướng dẫn chi tiết cách chọn từng chùm vải chuẩn vị tại gốc, kỹ thuật đóng thùng giữ tươi nhiều giờ và gợi ý kết hợp đặc sản khô Lục Ngạn mang đi xa.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều Lục Ngạn tươi ngon vừa hái tại vườn'',
        N''Độ tươi sau thu hoạch: 5 – 7 ngày nếu giữ mát đúng cách (4 – 8°C)'' + NCHAR(10)
            + N''Quy cách cắt cành: Giữ cuống cành dài 10 – 15 cm, tỉa bớt lá già'' + NCHAR(10)
            + N''Quà giữ lâu 6 – 12 tháng: Vải thiều sấy khô, Long vải, Mì gạo Chũ, Mật ong hoa vải'' + NCHAR(10)
            + N''Lưu ý vận chuyển xa: Thùng xốp/carton lót giấy thấm ẩm + túi đá gel cách nhiệt'',
        N''Giữ trọn vị giòn ngọt của trái vải từ sườn đồi về tới nhà'',
        N''Trái vải chín rất nhạy cảm với nắng nóng và độ ẩm kín khí: chỉ cần phơi nắng trong cốp xe nóng hoặc buộc chặt trong túi nilon kín hơi vài giờ là vỏ quả sẽ nhanh chóng chuyển màu nâu sẫm và giảm độ giòn. Vì vậy, khâu chọn quả ngay tại vườn và đóng gói đúng kỹ thuật quyết định gần như toàn bộ chất lượng món quà khi bạn mang về.'' + NCHAR(10) + NCHAR(10)
            + N''Khi chọn mua vải tươi, hãy nhìn kỹ phần gai trên vỏ quả: quả đạt độ chín ngon có gai phẳng, thưa và mịn tay, sắc vỏ đỏ đều từ vai tới đáy quả, không nứt vỏ hay ướt ở đầu cuống. Hỏi chủ vườn cắt chùm mới trong buổi sáng, giữ đoạn cành ngắn khoảng 10–15 cm để hạn chế mất nước nhưng tỉa bỏ bớt lá già cho gọn thùng.'' + NCHAR(10) + NCHAR(10)
            + N''Với hành trình di chuyển trên 4 tiếng bằng ô tô hoặc gửi quà liên tỉnh, hãy nhờ cơ sở xếp thành lớp vừa phải trong thùng xốp hoặc hộp carton thoáng khí có lót giấy báo/giấy thấm ẩm. Nếu dùng đá gel làm mát, luôn bọc giấy cách nhiệt ở một khoang riêng để đá không chạm trực tiếp vào vỏ quả gây bỏng lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Bên cạnh vải tươi, Lục Ngạn còn có bộ quà bền vững dùng được quanh năm rất tiện mang đi xa: vải thiều sấy khô và long vải sấy dẻo (được nhiều cơ sở như Hợp tác xã Phì Điền sản xuất), mật ong hoa vải thu hoạch tháng 3–4 và mì gạo Chũ Thủ Dương. Đừng quên đối chiếu tên cơ sở, địa chỉ, hạn dùng và mã truy xuất nguồn gốc nếu có trên bao bì.'',
        N''5 bước chọn và bảo quản đặc sản mùa vải mang về'',
        N''Nếm thử trước khi mua số lượng lớn: Kiểm tra độ ráo cùi, kích thước hạt và vị ngọt dịu tự nhiên của đúng lô vải đang cắt.'' + NCHAR(10)
            + N''Kiểm tra bao bì & mã truy xuất: Đọc rõ tên hợp tác xã/cơ sở sản xuất, ngày đóng gói và hướng dẫn bảo quản trên tem hộp.'' + NCHAR(10)
            + N''Đóng thùng thoáng và tránh nắng: Đặt thùng vải ở khoang có điều hòa hoặc nơi râm mát, không xếp hành lý nặng đè lên trên.'' + NCHAR(10)
            + N''Cất giữ ngăn mát sau khi về nhà: Tỉa rời quả còn cuống ngắn khoảng 1 cm, cho vào hộp lót giấy khô đặt ngăn mát 4–8°C dùng ngon nhất trong 5–7 ngày.'' + NCHAR(10)
            + N''Kết hợp thêm đặc sản khô: Ghép thêm 1–2 bó mì Chũ, hũ mật ong hoa vải hoặc túi vải sấy khô nếu cần biếu tặng người ở xa.'',
        ''vuon-vai-luc-ngan,lang-nghe-mi-chu'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong,mi-chu'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        50
    ),
    (
        ''RECAP'',
        ''mua-vai-2026'',
        N''Chuyên đề 06 · Hồ sơ tư liệu niên vụ'',
        N''Nhìn lại niên vụ vải thiều Lục Ngạn năm 2026'',
        N''Tổng hợp đầy đủ các mốc thời gian, quy mô sản lượng tại xã Lục Ngạn, danh sách 143 vườn vải đẹp đợt đầu và hoạt động xúc tiến du lịch mùa vải 2026.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Toàn cảnh vùng đồi vải và cây ăn quả Lục Ngạn mùa xúc tiến 2026'',
        N''Khung kế hoạch 2026: Vải sớm dự kiến từ 25/5 · Chính vụ từ 10/6 đến cuối tháng 6'' + NCHAR(10)
            + N''Diện tích xã Lục Ngạn: 3.320 ha (1.000 ha chín sớm · 2.320 ha chính vụ)'' + NCHAR(10)
            + N''Sản lượng ước 2026: Khoảng 10.000 tấn (500 tấn sớm · 9.500 tấn chính vụ)'' + NCHAR(10)
            + N''Vườn vải đẹp & Sự kiện: 143 vườn đợt đầu (QĐ 1165) · Hội nghị Bầu Tiên ngày 4/6/2026'',
        N''Toàn cảnh các dấu mốc đáng chú ý của niên vụ 2026'',
        N''Niên vụ 2026 ghi nhận nhiều tư liệu công khai hữu ích cho cả du khách lần đầu tìm hiểu Lục Ngạn lẫn các đơn vị tổ chức hành trình trải nghiệm. Trong kế hoạch sản xuất và tiêu thụ vụ 2026, xã Lục Ngạn dự kiến mở màn thu hoạch vải chín sớm từ khoảng ngày 25/5, sau đó bước vào chính vụ vải thiều từ khoảng ngày 10/6 kéo dài tới cuối tháng 6.'' + NCHAR(10) + NCHAR(10)
            + N''Theo số liệu xã Lục Ngạn công bố ngày 11/6/2026, tổng diện tích trồng vải trong phạm vi xã đạt 3.320 ha với sản lượng ước tính khoảng 10.000 tấn. Trong đó, nhóm vải chín sớm chiếm khoảng 1.000 ha (ước đạt 500 tấn) và vải thiều chính vụ chiếm phần lớn với 2.320 ha (ước đạt 9.500 tấn). Việc theo dõi rõ phạm vi số liệu giúp du khách hiểu chính xác quy mô vùng sản xuất trọng điểm.'' + NCHAR(10) + NCHAR(10)
            + N''Song song với sản xuất và kiểm tra mã số vùng trồng, Quyết định 1165/QĐ-UBND (đăng trên Cổng thông tin tỉnh Bắc Ninh) đã công nhận 143 vườn vải đẹp trong đợt đầu năm 2026 trên địa bàn 15 xã, phường của tỉnh. Đây là bước định hướng quan trọng nhằm nâng chuẩn cảnh quan, lối đi và khả năng đón khách du lịch sinh thái nông nghiệp.'' + NCHAR(10) + NCHAR(10)
            + N''Đặc biệt vào ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh đã tổ chức Hội nghị kết nối và xúc tiến quảng bá du lịch mùa vải thiều năm 2026 tại điểm sinh thái Bầu Tiên, quy tụ đại diện các nhà vườn, điểm đến và doanh nghiệp lữ hành. Sự kiện khẳng định hướng đi bền vững: kết hợp trải nghiệm hái vải với cảnh quan hồ nước, di tích và đặc sản địa phương.'',
        N''Cách tham khảo dữ liệu niên vụ 2026 cho chuyến đi mới'',
        N''Dùng các mốc ngày làm khung tham chiếu: Mốc 25/5 và 10/6 giúp ước lượng sớm kỳ nghỉ, nhưng vẫn cần kiểm tra lịch mới công bố hằng năm.'' + NCHAR(10)
            + N''Phân biệt số liệu lịch sử và lịch hiện tại: Mọi con số 3.320 ha hay 10.000 tấn là hồ sơ ghi nhận của niên vụ 2026 tại xã Lục Ngạn.'' + NCHAR(10)
            + N''Chọn cụm điểm đến theo mô hình Bầu Tiên: Ưu tiên các tuyến kết nối nhà vườn với hồ nước, làng nghề như định hướng hội nghị xúc tiến.'' + NCHAR(10)
            + N''Liên hệ trực tiếp trước khi khởi hành: Dù vườn thuộc danh sách vườn đẹp năm 2026, giờ đón khách của từng hộ có thể thay đổi theo từng vụ.'',
        ''sinh-thai-bau-tien,vuon-vai-luc-ngan'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho'',
        ''nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SeasonTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

/* 3. Bổ sung 3 bài viết chuyên sâu cho Cẩm nang & các trang chuyên đề mùa vải */
IF OBJECT_ID(N'dbo.Articles', N'U') IS NOT NULL
BEGIN
    IF COL_LENGTH(N'dbo.Articles', N'linked_destinations') IS NOT NULL
    BEGIN
        EXEC (N'
        INSERT INTO dbo.Articles (
            slug, topic, title, summary, body, static_image, image_alt,
            image_credit, featured, sort_order, status, published_at,
            linked_destinations, linked_specialties, source_title, source_url
        )
        SELECT
            seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
            N''Ảnh minh họa của dự án'', 0, seed.sort_order, ''PUBLISHED'', SYSUTCDATETIME(),
            seed.linked_destinations, seed.linked_specialties, seed.source_title, seed.source_url
        FROM (VALUES
            (
                ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
                ''SEASON'',
                N''Hành trình Chỉ dẫn địa lý của vải thiều Lục Ngạn'',
                N''Từ những gốc vải đầu tiên thập niên 1960 trên đất đồi sỏi cơm đến chứng nhận Chỉ dẫn địa lý tại Việt Nam và Nhật Bản.'',
                N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và mở rộng mạnh mẽ từ đầu thập niên 1990. Qua nhiều thế hệ nông dân bền bỉ chọn lọc kỹ thuật tỉa tán, khoanh vỏ và giữ ẩm đất đồi, trái vải nơi đây đã trở thành nông sản biểu tượng mỗi mùa hè.'' + NCHAR(10) + NCHAR(10)
                    + N''Điểm làm nên chất lượng khác biệt của vải thiều Lục Ngạn là nền đất đồi sỏi cơm thoát nước nhanh kết hợp cùng tiểu khí hậu điều hòa từ hồ Cấm Sơn và hồ Khuôn Thần. Nhờ đó, chùm vải chín có vỏ mỏng đỏ tươi, gai vỏ phẳng mịn, cùi trắng ráo nước, hạt nhỏ và vị ngọt thanh dịu không gắt.'' + NCHAR(10) + NCHAR(10)
                    + N''Năm 2008, vải thiều Lục Ngạn được bảo hộ Chỉ dẫn địa lý tại Việt Nam. Đến ngày 12/3/2021, Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) tiếp tục cấp bằng bảo hộ Chỉ dẫn địa lý theo hồ sơ đăng ký số 107. Khi ghé vườn hoặc chọn mua sản vật, du khách có thể tìm hiểu thêm quy trình VietGAP, GlobalGAP và mã số vùng trồng trên bao bì để yên tâm về xuất xứ.'',
                ''vuon-vai.webp'',
                N''Chùm vải thiều chín đỏ trên sườn đồi Lục Ngạn'',
                80,
                ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son'',
                ''vai-thieu,vai-chin-som,mat-ong'',
                N''Cục Sở hữu trí tuệ Việt Nam về Chỉ dẫn địa lý vải thiều Lục Ngạn'',
                N''https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam''
            ),
            (
                ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
                ''GUIDE'',
                N''Bí quyết chọn và bảo quản vải thiều tươi mang đi xa'',
                N''Cách nhìn gai vỏ, chọn cành cắt buổi sáng và kỹ thuật đóng thùng xốp giữ vải tươi giòn từ 5 đến 7 ngày.'',
                N''Để chọn được chùm vải ngon ngay tại vườn, hãy quan sát phần gai trên vỏ quả: quả chín đều đạt chuẩn có gai phẳng, thưa và mịn tay, sắc vỏ đỏ tươi hoặc đỏ thẫm tự nhiên, không bị nứt vỏ hay thâm ướt ở đầu cuống. Nên ưu tiên những bó vải vừa cắt trong buổi sáng sớm khi lá còn xanh và cuống cành còn dẻo.'' + NCHAR(10) + NCHAR(10)
                    + N''Khi cần vận chuyển đường dài trên 4 tiếng bằng ô tô hoặc gửi quà đi tỉnh xa, hãy nhờ nhà vườn cắt chừa đoạn cuống cành dài khoảng 10–15 cm và tỉa bớt lá già. Xếp vải gọn vào thùng xốp hoặc hộp carton thoáng có lót giấy thấm ẩm ở đáy và thành thùng. Nếu dùng túi đá gel giữ lạnh, luôn bọc giấy cách nhiệt ở ngăn riêng để tránh đá chạm trực tiếp làm thâm vỏ quả.'' + NCHAR(10) + NCHAR(10)
                    + N''Về tới nhà, bỏ vải ra khỏi túi kín hơi, cắt rời từng quả còn lại một đoạn cuống ngắn khoảng 1 cm rồi xếp vào hộp lót giấy ăn khô đặt trong ngăn mát tủ lạnh ở nhiệt độ 4–8°C. Cách này giúp giữ được độ giòn, ráo cùi và hương ngọt dịu từ 5 đến 7 ngày; nếu muốn gửi quà xa hơn, bạn có thể chọn thêm vải thiều sấy khô, mật ong hoa vải hoặc mì gạo Chũ.'',
                ''ro-vai.webp'',
                N''Rổ vải thiều tươi chín đỏ mới hái tại vườn'',
                90,
                ''vuon-vai-luc-ngan,lang-nghe-mi-chu'',
                ''vai-thieu,vai-chin-som,vai-thieu-say-kho'',
                N''Thông tin du lịch Bắc Ninh về trải nghiệm hái vải'',
                N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html''
            ),
            (
                ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
                ''GUIDE'',
                N''Kết hợp hái vải tại vườn với Đền Hả và hồ Cấm Sơn'',
                N''Gợi ý phân bổ thời gian hợp lý giữa vườn vải Hồng Giang, di tích Đền Hả và hành trình ngắm mặt hồ rộng lớn phía Bắc.'',
                N''Nếu muốn chuyến đi mùa vải có đủ trải nghiệm nông nghiệp, di tích lịch sử và cảnh quan sông nước, bạn nên chia lịch trình theo cụm không gian thay vì di chuyển dàn trải. Buổi sáng từ 06:00 đến 09:30 là khung giờ lý tưởng nhất để vào các nhà vườn ở Hồng Giang, Quý Sơn hoặc điểm sinh thái Bầu Tiên khi tiết trời mát và bà con đang thu hoạch.'' + NCHAR(10) + NCHAR(10)
                    + N''Ngay sau buổi thăm vườn, chỉ mất khoảng 10 phút di chuyển trong khu vực Hồng Giang để ghé chiêm bái Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc. Không gian cổ kính dưới tán cây xanh là điểm dừng nghỉ rất dễ chịu trước bữa trưa với gà đồi và mì gạo Chũ.'' + NCHAR(10) + NCHAR(10)
                    + N''Với hồ Cấm Sơn nằm cách trung tâm Chũ khoảng 30–35 km về phía Bắc, mặt nước rộng hơn 2.600 ha cùng những đảo nhỏ và bản làng ven hồ phù hợp nhất cho buổi chiều thư thả hoặc chuyến đi 2 ngày 1 đêm kết hợp chợ phiên Tân Sơn. Trước khi khởi hành, hãy kiểm tra thời tiết và xác nhận trước dịch vụ thuyền hồ để chủ động thời gian quay về.'',
                ''doi-ho.webp'',
                N''Mặt hồ xanh trong giữa các triền đồi cây ăn quả'',
                100,
                ''vuon-vai-luc-ngan,den-ha-hong-giang,ho-cam-son,ho-khuon-than'',
                ''vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien'',
                N''Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm'',
                N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html''
            )
        ) AS seed (
            slug, topic, title, summary, body, static_image, image_alt, sort_order,
            linked_destinations, linked_specialties, source_title, source_url
        )
        WHERE NOT EXISTS (
            SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK)
            WHERE target.slug = seed.slug
        );
        ');
    END
    ELSE
    BEGIN
        EXEC (N'
        INSERT INTO dbo.Articles (
            slug, topic, title, summary, body, static_image, image_alt,
            image_credit, featured, sort_order, status, published_at
        )
        SELECT
            seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
            N''Ảnh minh họa của dự án'', 0, seed.sort_order, ''PUBLISHED'', SYSUTCDATETIME()
        FROM (VALUES
            (
                ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
                ''SEASON'',
                N''Hành trình Chỉ dẫn địa lý của vải thiều Lục Ngạn'',
                N''Từ những gốc vải đầu tiên thập niên 1960 trên đất đồi sỏi cơm đến chứng nhận Chỉ dẫn địa lý tại Việt Nam và Nhật Bản.'',
                N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và mở rộng mạnh mẽ từ đầu thập niên 1990. Qua nhiều thế hệ nông dân bền bỉ chọn lọc kỹ thuật tỉa tán, khoanh vỏ và giữ ẩm đất đồi, trái vải nơi đây đã trở thành nông sản biểu tượng mỗi mùa hè.'' + NCHAR(10) + NCHAR(10)
                    + N''Điểm làm nên chất lượng khác biệt của vải thiều Lục Ngạn là nền đất đồi sỏi cơm thoát nước nhanh kết hợp cùng tiểu khí hậu điều hòa từ hồ Cấm Sơn và hồ Khuôn Thần. Nhờ đó, chùm vải chín có vỏ mỏng đỏ tươi, gai vỏ phẳng mịn, cùi trắng ráo nước, hạt nhỏ và vị ngọt thanh dịu không gắt.'' + NCHAR(10) + NCHAR(10)
                    + N''Năm 2008, vải thiều Lục Ngạn được bảo hộ Chỉ dẫn địa lý tại Việt Nam. Đến ngày 12/3/2021, Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) tiếp tục cấp bằng bảo hộ Chỉ dẫn địa lý theo hồ sơ đăng ký số 107. Khi ghé vườn hoặc chọn mua sản vật, du khách có thể tìm hiểu thêm quy trình VietGAP, GlobalGAP và mã số vùng trồng trên bao bì để yên tâm về xuất xứ.'',
                ''vuon-vai.webp'',
                N''Chùm vải thiều chín đỏ trên sườn đồi Lục Ngạn'',
                80
            ),
            (
                ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
                ''GUIDE'',
                N''Bí quyết chọn và bảo quản vải thiều tươi mang đi xa'',
                N''Cách nhìn gai vỏ, chọn cành cắt buổi sáng và kỹ thuật đóng thùng xốp giữ vải tươi giòn từ 5 đến 7 ngày.'',
                N''Để chọn được chùm vải ngon ngay tại vườn, hãy quan sát phần gai trên vỏ quả: quả chín đều đạt chuẩn có gai phẳng, thưa và mịn tay, sắc vỏ đỏ tươi hoặc đỏ thẫm tự nhiên, không bị nứt vỏ hay thâm ướt ở đầu cuống. Nên ưu tiên những bó vải vừa cắt trong buổi sáng sớm khi lá còn xanh và cuống cành còn dẻo.'' + NCHAR(10) + NCHAR(10)
                    + N''Khi cần vận chuyển đường dài trên 4 tiếng bằng ô tô hoặc gửi quà đi tỉnh xa, hãy nhờ nhà vườn cắt chừa đoạn cuống cành dài khoảng 10–15 cm và tỉa bớt lá già. Xếp vải gọn vào thùng xốp hoặc hộp carton thoáng có lót giấy thấm ẩm ở đáy và thành thùng. Nếu dùng túi đá gel giữ lạnh, luôn bọc giấy cách nhiệt ở ngăn riêng để tránh đá chạm trực tiếp làm thâm vỏ quả.'' + NCHAR(10) + NCHAR(10)
                    + N''Về tới nhà, bỏ vải ra khỏi túi kín hơi, cắt rời từng quả còn lại một đoạn cuống ngắn khoảng 1 cm rồi xếp vào hộp lót giấy ăn khô đặt trong ngăn mát tủ lạnh ở nhiệt độ 4–8°C. Cách này giúp giữ được độ giòn, ráo cùi và hương ngọt dịu từ 5 đến 7 ngày; nếu muốn gửi quà xa hơn, bạn có thể chọn thêm vải thiều sấy khô, mật ong hoa vải hoặc mì gạo Chũ.'',
                ''ro-vai.webp'',
                N''Rổ vải thiều tươi chín đỏ mới hái tại vườn'',
                90
            ),
            (
                ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
                ''GUIDE'',
                N''Kết hợp hái vải tại vườn với Đền Hả và hồ Cấm Sơn'',
                N''Gợi ý phân bổ thời gian hợp lý giữa vườn vải Hồng Giang, di tích Đền Hả và hành trình ngắm mặt hồ rộng lớn phía Bắc.'',
                N''Nếu muốn chuyến đi mùa vải có đủ trải nghiệm nông nghiệp, di tích lịch sử và cảnh quan sông nước, bạn nên chia lịch trình theo cụm không gian thay vì di chuyển dàn trải. Buổi sáng từ 06:00 đến 09:30 là khung giờ lý tưởng nhất để vào các nhà vườn ở Hồng Giang, Quý Sơn hoặc điểm sinh thái Bầu Tiên khi tiết trời mát và bà con đang thu hoạch.'' + NCHAR(10) + NCHAR(10)
                    + N''Ngay sau buổi thăm vườn, chỉ mất khoảng 10 phút di chuyển trong khu vực Hồng Giang để ghé chiêm bái Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc. Không gian cổ kính dưới tán cây xanh là điểm dừng nghỉ rất dễ chịu trước bữa trưa với gà đồi và mì gạo Chũ.'' + NCHAR(10) + NCHAR(10)
                    + N''Với hồ Cấm Sơn nằm cách trung tâm Chũ khoảng 30–35 km về phía Bắc, mặt nước rộng hơn 2.600 ha cùng những đảo nhỏ và bản làng ven hồ phù hợp nhất cho buổi chiều thư thả hoặc chuyến đi 2 ngày 1 đêm kết hợp chợ phiên Tân Sơn. Trước khi khởi hành, hãy kiểm tra thời tiết và xác nhận trước dịch vụ thuyền hồ để chủ động thời gian quay về.'',
                ''doi-ho.webp'',
                N''Mặt hồ xanh trong giữa các triền đồi cây ăn quả'',
                100
            )
        ) AS seed (slug, topic, title, summary, body, static_image, image_alt, sort_order)
        WHERE NOT EXISTS (
            SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK)
            WHERE target.slug = seed.slug
        );
        ');
    END;
END;

/* 4. Làm giàu mô tả trang Giới thiệu (ABOUT_LANDSCAPE, ABOUT_CULTURE, ABOUT_LYCHEE) nếu đang ở bản seed cũ */
EXEC (N'
DECLARE @RichAbout TABLE (
    content_key VARCHAR(32) NOT NULL PRIMARY KEY,
    new_title NVARCHAR(160) NOT NULL,
    new_description NVARCHAR(800) NOT NULL,
    old_description NVARCHAR(800) NOT NULL
);

INSERT INTO @RichAbout (content_key, new_title, new_description, old_description)
VALUES
    (''ABOUT_LANDSCAPE'',
        N''Giữa đồi vườn và mặt hồ'',
        N''Cảnh quan Lục Ngạn trải rộng từ những triền đồi cây ăn quả hình mâm xôi ở Hồng Giang, Quý Sơn, Tân Mộc đến hai mặt hồ sinh thái lớn là hồ Khuôn Thần (khoảng 240 ha) và hồ Cấm Sơn (hơn 2.600 ha). Sự giao hòa giữa đồi sỏi cơm và làn gió mát mặt nước tạo nên tiểu khí hậu đặc trưng, giúp du khách dễ dàng kết hợp ghé vườn quả buổi sáng với nghỉ mát ven hồ buổi chiều.'',
        N''Cảnh quan Lục Ngạn thay đổi từ những đồi cây ăn quả đến mặt nước rộng của hồ Khuôn Thần và hồ Cấm Sơn. Với người thích thiên nhiên, chuyến ghé vườn có thể kết hợp một điểm dừng ven hồ để nhìn vùng đất này từ một góc khác.''),
    (''ABOUT_CULTURE'',
        N''Từ câu hát đến nghề làm mì'',
        N''Đời sống văn hóa Lục Ngạn lưu giữ nét giao thoa mộc mạc của các dân tộc Kinh, Tày, Nùng, Sán Chí, Cao Lan qua làn điệu dân ca Sloong hao, lễ hội Đền Hả tưởng nhớ danh tướng Vũ Thành và phiên chợ vùng cao Tân Sơn. Dọc sông Lục Nam, làng nghề mì gạo Chũ Thủ Dương gìn giữ bí quyết tráng bánh, phơi nắng sợi mì từ gạo Bao Thai Hồng, tạo nên thức quà nức tiếng gần xa.'',
        N''Sloong hao là một trong những làn điệu dân ca được gìn giữ ở vùng Lục Ngạn. Nghề làm mì gạo Chũ cũng kể câu chuyện về đời sống địa phương, từ cách làm sợi mì đến những sản phẩm du khách có thể tìm hiểu khi ghé làng nghề.''),
    (''ABOUT_LYCHEE'',
        N''Cây vải và nhịp sống nhà vườn'',
        N''Bén rễ từ thập niên 1960 trên đất đồi sỏi cơm, cây vải thiều đã gắn bó trọn bốn mùa cùng người nông dân Lục Ngạn — từ mùa hoa trắng tháng 3 gọi ong về làm mật đến mùa thu hái đỏ rực tháng 5–7. Được bảo hộ Chỉ dẫn địa lý tại Việt Nam (2008) và Nhật Bản số 107 (2021), mỗi chùm vải chín là kết tinh của quy trình chăm tỉa VietGAP, GlobalGAP và bàn tay cần mẫn của nhà vườn.'',
        N''Mùa vải gắn với công việc của nhà vườn, từ chăm cây đến hái, phân loại và đưa quả ra thị trường. Khi vải chín, các hoạt động tham quan và thưởng thức tại vườn giúp du khách hiểu thêm về công việc phía sau từng chùm quả.'');

UPDATE existing
SET existing.title = seed.new_title,
    existing.description = seed.new_description,
    existing.updated_at = SYSUTCDATETIME()
FROM dbo.SiteContents AS existing
INNER JOIN @RichAbout AS seed ON existing.content_key = seed.content_key
WHERE existing.description = seed.old_description
   OR NULLIF(LTRIM(RTRIM(existing.description)), N'''') IS NULL;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.new_title, seed.new_description, ''PUBLISHED''
FROM @RichAbout AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);
');

/* 5. Nạp 1 lịch mùa vải mẫu ở trạng thái nháp (published = 0) nếu bảng SeasonSchedules còn trống */
IF OBJECT_ID(N'dbo.SeasonSchedules', N'U') IS NOT NULL
BEGIN
    EXEC (N'
    INSERT INTO dbo.SeasonSchedules (starts_on, ends_on, source_url, published)
    SELECT ''2026-05-25'', ''2026-07-05'',
           N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html'',
           0
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.SeasonSchedules WITH (UPDLOCK, HOLDLOCK)
    );
    ');
END;

COMMIT TRANSACTION;
GO
