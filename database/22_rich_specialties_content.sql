USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 17_rich_specialties.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

EXEC (N'
UPDATE dbo.SiteContents
SET title = N''Đặc sản Lục Ngạn'',
    description = N''Từ biểu tượng vải thiều chín đỏ, mì gạo Chũ Thủ Dương, mật ong hoa vải đến cam lòng vàng, rượu men lá và ẩm thực dân tộc — khám phá câu chuyện, mùa vụ, cách chọn mua và bảo quản trọn vị Lục Ngạn.'',
    updated_at = SYSUTCDATETIME()
WHERE content_key = ''SPECIALTIES''
  AND (
      description = N''Tìm hiểu vải thiều, mì Chũ và những hương vị bạn có thể khám phá trong chuyến đi.''
      OR NULLIF(LTRIM(RTRIM(description)), N'''') IS NULL
  );
');

COMMIT TRANSACTION;
GO
