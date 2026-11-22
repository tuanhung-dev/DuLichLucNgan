USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    THROW 51020, N'Hãy chọn database DuLichLucNgan trước khi thêm dữ liệu mẫu.', 1;
END;

INSERT INTO [dbo].[SiteContents] ([content_key], [title], [description], [status])
SELECT [seed].[content_key], [seed].[title], [seed].[description], 'PUBLISHED'
FROM (VALUES
    ('HOME', N'Khám phá Lục Ngạn – mùa vải chín',
        N'Trải nghiệm mùa quả ngọt, khám phá vẻ đẹp thiên nhiên và thưởng thức đặc sản vùng đất Lục Ngạn.'),
    ('SEASON', N'Trải nghiệm mùa vải chín',
        N'Một chuyến đi miệt vườn với những tán cây xanh, chùm vải chín và câu chuyện từ người trồng vải.'),
    ('SPECIALTIES', N'Đặc sản Lục Ngạn',
        N'Tìm hiểu vải thiều, mì Chũ và những hương vị bạn có thể khám phá trong chuyến đi.'),
    ('ABOUT', N'Du lịch Lục Ngạn',
        N'Tìm hiểu vùng đất Lục Ngạn qua mùa vải chín, trải nghiệm miệt vườn và đặc sản địa phương.')
) AS [seed] ([content_key], [title], [description])
WHERE NOT EXISTS (
    SELECT 1
    FROM [dbo].[SiteContents] AS [existing] WITH (UPDLOCK, HOLDLOCK)
    WHERE [existing].[content_key] = [seed].[content_key]
);
GO
