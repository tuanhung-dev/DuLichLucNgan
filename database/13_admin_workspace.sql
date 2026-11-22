USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
    OR OBJECT_ID(N'dbo.ContactMessages', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Bookings', N'U') IS NULL
    OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 12_bookings.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF COL_LENGTH(N'dbo.Users', N'revision') IS NULL
    ALTER TABLE dbo.Users ADD revision INT NOT NULL CONSTRAINT DF_Users_Revision DEFAULT (0)
        CONSTRAINT CK_Users_Revision CHECK (revision >= 0);

IF COL_LENGTH(N'dbo.Users', N'auth_version') IS NULL
    ALTER TABLE dbo.Users ADD auth_version INT NOT NULL CONSTRAINT DF_Users_AuthVersion DEFAULT (0)
        CONSTRAINT CK_Users_AuthVersion CHECK (auth_version >= 0);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.Users')
                                               AND name = N'IX_Users_Role_Enabled')
    CREATE INDEX IX_Users_Role_Enabled ON dbo.Users (role, is_enabled, user_id);

IF COL_LENGTH(N'dbo.ContactMessages', N'source_type') IS NULL
BEGIN
    ALTER TABLE dbo.ContactMessages ADD source_type VARCHAR(16) NOT NULL
        CONSTRAINT DF_ContactMessages_Source DEFAULT ('SEASON')
        CONSTRAINT CK_ContactMessages_Source CHECK (source_type COLLATE Latin1_General_100_BIN2 IN ('GENERAL','SEASON'));

    EXEC sys.sp_executesql N'
        UPDATE dbo.ContactMessages SET source_type = ''GENERAL''
        WHERE subject <> N''Tư vấn mùa vải chín'';';
END;

IF COL_LENGTH(N'dbo.ContactMessages', N'archived_by') IS NULL
    ALTER TABLE dbo.ContactMessages ADD archived_by BIGINT NULL
        CONSTRAINT FK_ContactMessages_ArchivedBy REFERENCES dbo.Users(user_id);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.ContactMessages')
                                               AND name = N'IX_ContactMessages_Inbox')
    EXEC sys.sp_executesql N'CREATE INDEX IX_ContactMessages_Inbox
        ON dbo.ContactMessages (archived_at, status, source_type, created_at, message_id);';

COMMIT TRANSACTION;
GO
