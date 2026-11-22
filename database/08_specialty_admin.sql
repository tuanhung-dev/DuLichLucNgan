USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.Specialties', N'U') IS NULL OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy 06_specialties.sql và 07_season_editor.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF COL_LENGTH(N'dbo.Specialties', N'image_key') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD image_key VARCHAR(100) NULL;
END;

IF COL_LENGTH(N'dbo.Specialties', N'revision') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD revision INT NOT NULL CONSTRAINT DF_Specialties_Revision DEFAULT (0);
END;

IF COL_LENGTH(N'dbo.Specialties', N'is_featured') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD is_featured BIT NOT NULL CONSTRAINT DF_Specialties_Featured DEFAULT (0);
    EXEC sys.sp_executesql N'UPDATE dbo.Specialties SET is_featured = 1 WHERE slug IN (''vai-thieu'', ''mi-chu'');';
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.Specialties') AND name = N'IX_Specialties_StatusSort')
BEGIN
    CREATE INDEX IX_Specialties_StatusSort ON dbo.Specialties (status, sort_order, specialty_id);
END;

COMMIT TRANSACTION;
GO
