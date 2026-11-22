USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan trước khi nạp nội dung trang chủ.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy file 01_create_database.sql để tạo dbo.SiteContents trước.', 16, 1);
    RETURN;
END;

INSERT INTO [dbo].[SiteContents] ([content_key], [title], [description], [status])
SELECT [seed].[content_key], [seed].[title], [seed].[description], 'PUBLISHED'
FROM (VALUES
    ('HOME_KHUON_THAN', N'Hồ Khuôn Thần',
        N'Một điểm dừng ngắm mặt nước và cảnh đồi xanh khi bạn muốn dành thêm thời gian ngoài vườn vải.'),
    ('HOME_CAM_SON', N'Hồ Cấm Sơn',
        N'Gợi ý cho chuyến đi có thêm thời gian khám phá cảnh quan hồ và các sườn đồi quanh vùng.'),
    ('HOME_LYCHEE', N'Vải thiều',
        N'Thưởng thức vải tươi tại vườn khi có hoạt động trải nghiệm. Nếu muốn mua mang về, hãy hỏi nhà vườn cách chọn và bảo quản quả.'),
    ('HOME_MI_CHU', N'Mì Chũ',
        N'Món mì gạo khô gắn với nghề làm mì ở vùng Chũ. Có thể mua mang về để nấu món nước hoặc làm mì xào.'),
    ('HOME_HALF_DAY', N'Ghé vườn vải trong nửa ngày',
        N'Dành buổi sáng để tham quan vườn, tìm hiểu cách thu hoạch và thưởng thức vải khi nhà vườn có tổ chức. Dành thời gian cuối buổi để chọn đặc sản mang về.'),
    ('HOME_FULL_DAY', N'Một ngày từ vườn vải đến ven hồ',
        N'Bắt đầu ở vườn vải, dùng bữa trưa với món địa phương, rồi chọn một điểm dừng ngắm hồ vào buổi chiều nếu thời tiết và đường đi phù hợp.'),
    ('HOME_GUIDE_ORCHARD', N'Hỏi gì trước khi đến vườn?',
        N'Xác nhận giờ đón khách, tình trạng thu hoạch, chi phí trải nghiệm và lối đi vào vườn. Hỏi trước xem có thể tự hái vải hay cần người hướng dẫn.'),
    ('HOME_GUIDE_GIFTS', N'Chọn đặc sản mang về',
        N'Hỏi thời điểm hái và cách giữ vải tươi trên đường về. Với mì Chũ đóng gói, kiểm tra ngày sản xuất, hạn dùng và hướng dẫn bảo quản.')
) AS [seed] ([content_key], [title], [description])
WHERE NOT EXISTS (
    SELECT 1
    FROM [dbo].[SiteContents] AS [existing] WITH (UPDLOCK, HOLDLOCK)
    WHERE [existing].[content_key] = [seed].[content_key]
);
GO
