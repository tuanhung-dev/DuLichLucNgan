USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 07_season_editor.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

EXEC (N'
DECLARE @RichSeason TABLE (
    content_key VARCHAR(32) NOT NULL PRIMARY KEY,
    new_title NVARCHAR(160) NOT NULL,
    new_description NVARCHAR(800) NOT NULL,
    old_description NVARCHAR(800) NOT NULL
);

INSERT INTO @RichSeason (content_key, new_title, new_description, old_description)
VALUES
    (''SEASON'',
        N''Trải nghiệm mùa vải chín'',
        N''Mỗi độ tháng 5 đến tháng 7, những triền đồi sỏi cơm Lục Ngạn lại bừng sắc đỏ rực rỡ của hàng triệu chùm vải chín. Hãy tìm hiểu lịch mùa vụ, vùng trồng tiêu biểu, trải nghiệm hái quả tại vườn và các sản vật đặc trưng trước khi khởi hành.'',
        N''Một chuyến đi miệt vườn với những tán cây xanh, chùm vải chín và câu chuyện từ người trồng vải.''),
    (''SEASON_PLANT'',
        N''Chăm sóc cây trên nền đất đồi sỏi cơm'',
        N''Vải thiều được trồng men theo các triền đồi thoải hình mâm xôi để thoát nước tốt. Sau mỗi vụ thu hoạch, nhà vườn tiến hành đốn tỉa tạo tán thông thoáng, bón phân hữu cơ và giữ thảm cỏ tự nhiên giúp rễ cây bền sức suốt mùa khô.'',
        N''Nhà vườn chọn cây giống phù hợp, trồng và tạo tán. Cành được cắt tỉa để tán thông thoáng và thuận tiện chăm sóc.''),
    (''SEASON_FRUIT'',
        N''Mùa hoa vải tháng 3 và hành trình nuôi quả'',
        N''Khoảng tháng 3 dương lịch, hoa vải nở trắng vàng phủ khắp sườn đồi và thu hút hàng vạn đàn ong về lấy mật hoa vải. Nhà vườn thực hiện khoanh vỏ, tỉa chồi non đúng thời điểm và theo dõi độ ẩm để chùm quả đậu sai, cùi phát triển dày và ngọt thanh.'',
        N''Theo dõi quá trình ra hoa, đậu quả và chăm sóc cây để chùm vải phát triển qua từng giai đoạn.''),
    (''SEASON_HARVEST'',
        N''Thu hái lúc bình minh và đóng gói phân loại'',
        N''Khi vỏ quả chuyển đỏ thẫm, gai vải phẳng mịn là lúc thu hoạch bắt đầu từ 5–6 giờ sáng khi sương vừa tan để giữ quả tươi giòn. Chùm vải được cắt chọn lọc, tỉa gọn lá thừa, bó chùm theo trọng lượng và làm mát trước khi xuất vườn.'',
        N''Khi vải đạt độ chín phù hợp, nhà vườn cắt từng chùm, chọn quả và đóng gói.''),
    (''SEASON_PICK'',
        N''Tự tay cắt những chùm vải đỏ trên cành'',
        N''Hỏi trước chủ vườn khu cây đang vào độ chín đẹp và dụng cụ cắt chùm chuyên dụng. Đi theo lối bậc đồi được hướng dẫn, dùng kéo cắt phần cành nhỏ vừa đủ để không làm gãy cành cấp hai và bảo vệ tán cây cho mùa vụ năm sau.'',
        N''Hỏi nhà vườn khu vực được tham gia. Theo hướng dẫn của người làm vườn để cắt chùm vải.''),
    (''SEASON_PHOTO'',
        N''Ghi lại sắc đỏ mùa hạ giữa vườn đồi'',
        N''Ánh nắng xiên lúc 6:30–8:30 sáng hoặc 16:00–17:15 chiều giúp màu đỏ của chùm vải nổi bật trên nền lá xanh mà không gắt bóng. Luôn xin phép trước khi chụp ảnh bà con đang cân, bó vải và ưu tiên đứng nép gọn ở lối đi chính.'',
        N''Chọn lối đi giữa các hàng cây hoặc một tán vải nhiều quả. Xin phép nếu muốn chụp người làm vườn.''),
    (''SEASON_TASTE'',
        N''Nếm vải tươi tại gốc và chọn quà mang về'',
        N''Vị vải vừa hái vào buổi sớm có độ giòn nhẹ, ráo cùi và ngọt dịu đặc trưng nhờ hơi sương đêm đồi núi. Hãy hỏi nhà vườn phân biệt vải U Hồng chín sớm với vải thiều chính vụ, đồng thời nhờ đóng thùng xốp giữ mát nếu di chuyển đường dài.'',
        N''Thử vải tại vườn khi có phục vụ. Hỏi cách chọn và bảo quản vải nếu muốn mua mang về.''),
    (''SEASON_PREPARE'',
        N''Chuẩn bị kỹ trước khi khởi hành'',
        N''Kiểm tra khung mùa vụ thực tế và liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để hỏi giờ đón khách, tình trạng quả chín tại khu đón, lối đỗ xe và các chi phí trải nghiệm. Chuẩn bị giày đế bám tốt, mũ rộng vành và nước uống cá nhân.'',
        N''Xác nhận giờ mở cửa, lối vào, hoạt động đang tổ chức và các khoản phí nếu có.''),
    (''SEASON_VISIT'',
        N''Dành trọn buổi sáng khám phá nhịp sống nhà vườn'',
        N''Có mặt tại vườn trước 8 giờ sáng để tránh nắng trưa và kịp xem không khí bà con cắt quả, gánh giỏ, bó chùm. Dành thời gian nghe chủ vườn kể chuyện chăm vải VietGAP, tự tay hái thử ở khu quy định và chụp ảnh dưới tán cây.'',
        N''Đi theo lối được hướng dẫn. Dành thời gian nghe giới thiệu, hái vải và chụp ảnh khi vườn có tổ chức.''),
    (''SEASON_FINISH'',
        N''Chọn đặc sản địa phương và kết nối điểm lân cận'',
        N''Nhờ nhà vườn đóng gói vải cắt cuống gọn vào thùng thoáng khí hoặc túi giữ nhiệt trước khi ra về. Buổi chiều có thể nghỉ ăn trưa đặc sản gà đồi, mì Chũ rồi rẽ sang hồ Khuôn Thần hoặc Đền Hả để chuyến đi trọn vẹn mà không vội vã.'',
        N''Thưởng thức vải, chọn đặc sản địa phương và hỏi cách bảo quản để mang về.'');

UPDATE existing
SET existing.title = seed.new_title,
    existing.description = seed.new_description,
    existing.updated_at = SYSUTCDATETIME()
FROM dbo.SiteContents AS existing
INNER JOIN @RichSeason AS seed ON existing.content_key = seed.content_key
WHERE existing.description = seed.old_description
   OR NULLIF(LTRIM(RTRIM(existing.description)), N'''') IS NULL;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.new_title, seed.new_description, ''PUBLISHED''
FROM @RichSeason AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);
');

COMMIT TRANSACTION;
GO
