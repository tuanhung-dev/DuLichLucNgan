USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy 01_create_database.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.title, seed.description, 'PUBLISHED'
FROM (VALUES
    ('ABOUT', N'Du lịch Lục Ngạn',
        N'Tìm hiểu vùng đất Lục Ngạn qua mùa vải chín, trải nghiệm miệt vườn và đặc sản địa phương.'),
    ('ABOUT_LANDSCAPE', N'Giữa đồi vườn và mặt hồ',
        N'Cảnh quan Lục Ngạn thay đổi từ những đồi cây ăn quả đến mặt nước rộng của hồ Khuôn Thần và hồ Cấm Sơn. Với người thích thiên nhiên, chuyến ghé vườn có thể kết hợp một điểm dừng ven hồ để nhìn vùng đất này từ một góc khác.'),
    ('ABOUT_CULTURE', N'Từ câu hát đến nghề làm mì',
        N'Sloong hao là một trong những làn điệu dân ca được gìn giữ ở vùng Lục Ngạn. Nghề làm mì gạo Chũ cũng kể câu chuyện về đời sống địa phương, từ cách làm sợi mì đến những sản phẩm du khách có thể tìm hiểu khi ghé làng nghề.'),
    ('ABOUT_LYCHEE', N'Cây vải và nhịp sống nhà vườn',
        N'Mùa vải gắn với công việc của nhà vườn, từ chăm cây đến hái, phân loại và đưa quả ra thị trường. Khi vải chín, các hoạt động tham quan và thưởng thức tại vườn giúp du khách hiểu thêm về công việc phía sau từng chùm quả.')
) AS seed (content_key, title, description)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);

COMMIT TRANSACTION;
GO
