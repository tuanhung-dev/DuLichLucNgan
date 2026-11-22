USE [DuLichLucNgan];
GO

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    THROW 51020, N'Hãy chọn database DuLichLucNgan trước khi kiểm tra dữ liệu.', 1;
END;

SELECT [content_key], [title], [description], [updated_at]
FROM [dbo].[SiteContents]
WHERE [status] = 'PUBLISHED'
ORDER BY [content_key];
GO
