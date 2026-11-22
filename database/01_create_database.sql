SET NOCOUNT ON;
GO

IF DB_ID(N'DuLichLucNgan') IS NULL
BEGIN
    EXEC (N'CREATE DATABASE [DuLichLucNgan];');
END;
GO

USE [DuLichLucNgan];
GO

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    THROW 51020, N'Hãy chọn database DuLichLucNgan trước khi tạo bảng.', 1;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[SiteContents] (
        [content_key] VARCHAR(32) NOT NULL,
        [title] NVARCHAR(160) NOT NULL,
        [description] NVARCHAR(800) NOT NULL,
        [status] VARCHAR(16) NOT NULL CONSTRAINT [DF_SiteContents_Status] DEFAULT ('DRAFT'),
        [created_at] DATETIME2(3) NOT NULL CONSTRAINT [DF_SiteContents_CreatedAt] DEFAULT SYSUTCDATETIME(),
        [updated_at] DATETIME2(3) NOT NULL CONSTRAINT [DF_SiteContents_UpdatedAt] DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [PK_SiteContents] PRIMARY KEY ([content_key]),
        CONSTRAINT [CK_SiteContents_Status] CHECK ([status] IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
    );
END;
GO
