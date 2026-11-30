USE [DuLichLucNgan];
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Tours', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Bookings', N'U') IS NULL
    OR OBJECT_ID(N'dbo.TourDepartures', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy script 35_operations_finance_reviews_notifications.sql trước.', 16, 1);
    SET NOEXEC ON;
    RETURN;
END;
GO

-- ============================================================================
-- 36_tour_locking_system.sql
-- Hệ thống Khóa Tour 4 cấp độ (giữ hiển thị quảng bá kèm lý do cụ thể):
--   Cấp 1: Khóa đặt tour toàn hệ thống & cấu hình giờ tự khóa sổ đoàn (dbo.SiteSettings)
--   Cấp 2: Khóa nhận đặt theo từng Tour (dbo.Tours.booking_locked, lock_reason, locked_until)
--   Cấp 3: Khóa theo Ngày / Ca - Blackout Calendar (dbo.TourBlackoutDates)
--   Cấp 4: Khóa sổ Đoàn khởi hành (dbo.TourDepartures.booking_locked, lock_reason)
-- ============================================================================

-- 1. Bảng cấu hình vận hành toàn site (Cấp 1 & Cấp 4 auto-cutoff)
IF OBJECT_ID(N'dbo.SiteSettings', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SiteSettings (
        setting_key VARCHAR(48) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT PK_SiteSettings PRIMARY KEY,
        bool_value BIT NOT NULL CONSTRAINT DF_SiteSettings_Bool DEFAULT (0),
        int_value INT NULL,
        text_value NVARCHAR(500) NULL,
        updated_by BIGINT NULL CONSTRAINT FK_SiteSettings_UpdatedBy REFERENCES dbo.Users(user_id),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SiteSettings_UpdatedAt DEFAULT SYSUTCDATETIME(),
        revision INT NOT NULL CONSTRAINT DF_SiteSettings_Revision DEFAULT (0),
        CONSTRAINT CK_SiteSettings_Revision CHECK (revision >= 0)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.SiteSettings WHERE setting_key = 'GLOBAL_BOOKING_LOCK')
BEGIN
    INSERT INTO dbo.SiteSettings (setting_key, bool_value, int_value, text_value)
    VALUES (
        'GLOBAL_BOOKING_LOCK',
        0,
        NULL,
        N'Hệ thống đang tạm khóa nhận đặt tour mới để điều phối mùa vụ. Quý khách vẫn có thể khám phá thông tin du lịch Lục Ngạn và gửi câu hỏi tư vấn.'
    );
END;

IF NOT EXISTS (SELECT 1 FROM dbo.SiteSettings WHERE setting_key = 'DEPARTURE_CUTOFF_HOURS')
BEGIN
    INSERT INTO dbo.SiteSettings (setting_key, bool_value, int_value, text_value)
    VALUES (
        'DEPARTURE_CUTOFF_HOURS',
        0,
        0,
        N'Số giờ tự động khóa sổ đoàn trước giờ khởi hành (0 = tắt tự khóa theo giờ).'
    );
END;
GO

-- 2. Khóa từng Tour nhưng vẫn giữ hiển thị quảng bá kèm lý do (Cấp 2)
IF COL_LENGTH(N'dbo.Tours', N'booking_locked') IS NULL
    ALTER TABLE dbo.Tours ADD booking_locked BIT NOT NULL CONSTRAINT DF_Tours_BookingLocked DEFAULT (0);

IF COL_LENGTH(N'dbo.Tours', N'lock_reason') IS NULL
    ALTER TABLE dbo.Tours ADD lock_reason NVARCHAR(400) NULL;

IF COL_LENGTH(N'dbo.Tours', N'locked_until') IS NULL
    ALTER TABLE dbo.Tours ADD locked_until DATE NULL;

IF COL_LENGTH(N'dbo.Tours', N'locked_by') IS NULL
    ALTER TABLE dbo.Tours ADD locked_by BIGINT NULL CONSTRAINT FK_Tours_LockedBy REFERENCES dbo.Users(user_id);

IF COL_LENGTH(N'dbo.Tours', N'locked_at') IS NULL
    ALTER TABLE dbo.Tours ADD locked_at DATETIME2(3) NULL;
GO

-- 3. Lịch khóa theo Ngày / Ca - Blackout Dates (Cấp 3)
IF OBJECT_ID(N'dbo.TourBlackoutDates', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourBlackoutDates (
        blackout_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_TourBlackoutDates PRIMARY KEY,
        tour_id INT NULL CONSTRAINT FK_TourBlackoutDates_Tour REFERENCES dbo.Tours(tour_id),
        blackout_date DATE NOT NULL,
        session_slot VARCHAR(16) NOT NULL CONSTRAINT DF_TourBlackoutDates_Slot DEFAULT ('ALL_DAY'),
        reason NVARCHAR(400) NOT NULL,
        created_by BIGINT NULL CONSTRAINT FK_TourBlackoutDates_CreatedBy REFERENCES dbo.Users(user_id),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourBlackoutDates_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_TourBlackoutDates_Slot CHECK (
            session_slot COLLATE Latin1_General_100_BIN2 IN ('ALL_DAY', 'MORNING', 'AFTERNOON')
        )
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourBlackoutDates') AND name = N'UX_TourBlackoutDates_Global')
    EXEC sys.sp_executesql N'CREATE UNIQUE INDEX UX_TourBlackoutDates_Global ON dbo.TourBlackoutDates (blackout_date, session_slot) WHERE tour_id IS NULL;';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourBlackoutDates') AND name = N'UX_TourBlackoutDates_Tour')
    EXEC sys.sp_executesql N'CREATE UNIQUE INDEX UX_TourBlackoutDates_Tour ON dbo.TourBlackoutDates (tour_id, blackout_date, session_slot) WHERE tour_id IS NOT NULL;';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourBlackoutDates') AND name = N'IX_TourBlackoutDates_Lookup')
    EXEC sys.sp_executesql N'CREATE INDEX IX_TourBlackoutDates_Lookup ON dbo.TourBlackoutDates (blackout_date, tour_id, session_slot);';
GO

-- 4. Khóa sổ Đoàn khởi hành (Cấp 4)
IF COL_LENGTH(N'dbo.TourDepartures', N'booking_locked') IS NULL
    ALTER TABLE dbo.TourDepartures ADD booking_locked BIT NOT NULL CONSTRAINT DF_TourDepartures_BookingLocked DEFAULT (0);

IF COL_LENGTH(N'dbo.TourDepartures', N'lock_reason') IS NULL
    ALTER TABLE dbo.TourDepartures ADD lock_reason NVARCHAR(300) NULL;

IF COL_LENGTH(N'dbo.TourDepartures', N'locked_by') IS NULL
    ALTER TABLE dbo.TourDepartures ADD locked_by BIGINT NULL CONSTRAINT FK_TourDepartures_LockedBy REFERENCES dbo.Users(user_id);

IF COL_LENGTH(N'dbo.TourDepartures', N'locked_at') IS NULL
    ALTER TABLE dbo.TourDepartures ADD locked_at DATETIME2(3) NULL;
GO
SET NOEXEC OFF;
GO
