USE [DuLichLucNgan];
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Bookings', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nền tảng (01 đến 12) trước khi chạy script 34.', 16, 1);
    SET NOEXEC ON;
    RETURN;
END;
GO

-- ============================================================================
-- 34_customer_portal.sql
-- Customer authentication preferences, booking ownership, and self-cancel
-- support for /dat-tour, /dang-nhap, /dang-ky, and /tai-khoan.
-- ============================================================================

IF COL_LENGTH(N'dbo.Bookings', N'customer_user_id') IS NULL
BEGIN
    ALTER TABLE dbo.Bookings
        ADD customer_user_id BIGINT NULL
            CONSTRAINT FK_Bookings_CustomerUser REFERENCES dbo.Users(user_id);
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Bookings')
      AND name = N'IX_Bookings_Customer'
)
BEGIN
    EXEC sys.sp_executesql N'
        CREATE INDEX IX_Bookings_Customer
            ON dbo.Bookings (customer_user_id, created_at DESC)
            WHERE customer_user_id IS NOT NULL;';
END;
GO

IF COL_LENGTH(N'dbo.Users', N'preferred_slot') IS NULL
BEGIN
    ALTER TABLE dbo.Users
        ADD preferred_slot VARCHAR(16) NOT NULL
            CONSTRAINT DF_Users_PrefSlot DEFAULT ('MORNING')
            CONSTRAINT CK_Users_PrefSlot CHECK (
                preferred_slot COLLATE Latin1_General_100_CI_AS IN ('MORNING', 'AFTERNOON')
            );
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.Users')
      AND name = N'CK_Users_PrefSlot'
)
BEGIN
    EXEC sys.sp_executesql N'
        ALTER TABLE dbo.Users
            ADD CONSTRAINT CK_Users_PrefSlot CHECK (
                preferred_slot COLLATE Latin1_General_100_CI_AS IN (''MORNING'', ''AFTERNOON'')
            );';
END;
GO

IF COL_LENGTH(N'dbo.Users', N'default_private') IS NULL
BEGIN
    ALTER TABLE dbo.Users
        ADD default_private BIT NOT NULL
            CONSTRAINT DF_Users_DefPrivate DEFAULT (0);
END;
GO

IF COL_LENGTH(N'dbo.Users', N'default_note') IS NULL
BEGIN
    ALTER TABLE dbo.Users
        ADD default_note NVARCHAR(400) NULL;
END;
GO

IF COL_LENGTH(N'dbo.Users', N'updated_at') IS NULL
BEGIN
    ALTER TABLE dbo.Users
        ADD updated_at DATETIME2(3) NULL;
END;
GO
SET NOEXEC OFF;
GO
