USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan trước khi nâng cấp trang mùa vải.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.SeasonSchedules', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SeasonSchedules (
        schedule_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_SeasonSchedules PRIMARY KEY,
        starts_on DATE NOT NULL,
        ends_on DATE NOT NULL,
        source_url NVARCHAR(1500) NOT NULL,
        published BIT NOT NULL CONSTRAINT DF_SeasonSchedules_Published DEFAULT (0),
        CONSTRAINT CK_SeasonSchedules_Dates CHECK (starts_on <= ends_on),
        CONSTRAINT CK_SeasonSchedules_Source CHECK (source_url LIKE N'https://%'),
        CONSTRAINT UQ_SeasonSchedules_Window UNIQUE (starts_on, ends_on)
    );
END;

IF OBJECT_ID(N'dbo.ContactMessages', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ContactMessages (
        message_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ContactMessages PRIMARY KEY,
        full_name NVARCHAR(120) NOT NULL,
        email NVARCHAR(254) NOT NULL,
        phone NVARCHAR(24) NULL,
        subject NVARCHAR(160) NOT NULL,
        message NVARCHAR(1500) NOT NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_ContactMessages_Status DEFAULT ('NEW'),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_ContactMessages_CreatedAt DEFAULT SYSUTCDATETIME(),
        processed_at DATETIME2(3) NULL,
        archived_at DATETIME2(3) NULL,
        CONSTRAINT CK_ContactMessages_Status CHECK (status IN ('NEW', 'PROCESSED'))
    );
END;

COMMIT TRANSACTION;
GO
