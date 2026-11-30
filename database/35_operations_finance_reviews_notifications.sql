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
    OR OBJECT_ID(N'dbo.BookingHistory', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nền tảng (01 đến 13) trước.', 16, 1);
    SET NOEXEC ON;
    RETURN;
END;
GO

-- ============================================================================
-- 35_operations_finance_reviews_notifications.sql
-- Self-healing & idempotent upgrade:
-- - Đảm bảo đầy đủ bảng/cột của 33_tour_departures_and_rbac.sql & 34_customer_portal.sql
-- - Bổ sung PromoCodes, cột tài chính/đặt cọc 30%/hoàn tiền trên Bookings,
--   TourReviews, Notifications và NotificationOutbox (Gmail SMTP).
-- ============================================================================

-- 0. Đảm bảo nền tảng từ script 33 & 34 đã sẵn sàng
DECLARE @DropRoleConstraint NVARCHAR(MAX) = N'';
SELECT @DropRoleConstraint = @DropRoleConstraint
    + N'ALTER TABLE dbo.Users DROP CONSTRAINT ' + QUOTENAME(cc.name) + N';'
FROM sys.check_constraints AS cc
WHERE cc.parent_object_id = OBJECT_ID(N'dbo.Users')
  AND (cc.name = N'CK_Users_Role' OR (cc.definition LIKE N'%ADMIN%' AND cc.definition LIKE N'%USER%'))
  AND cc.definition NOT LIKE N'%OPERATOR%';
IF LEN(@DropRoleConstraint) > 0
    EXEC sys.sp_executesql @DropRoleConstraint;

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.Users') AND name = N'CK_Users_Role'
)
BEGIN
    ALTER TABLE dbo.Users ADD CONSTRAINT CK_Users_Role
        CHECK (role COLLATE Latin1_General_100_BIN2 IN ('ADMIN', 'OPERATOR', 'USER'));
END;

IF COL_LENGTH(N'dbo.Users', N'phone') IS NULL
    ALTER TABLE dbo.Users ADD phone VARCHAR(16) NULL;

IF COL_LENGTH(N'dbo.Users', N'can_guide') IS NULL
    ALTER TABLE dbo.Users ADD can_guide BIT NOT NULL CONSTRAINT DF_Users_CanGuide DEFAULT (1);

IF COL_LENGTH(N'dbo.Users', N'guide_specialty') IS NULL
    ALTER TABLE dbo.Users ADD guide_specialty NVARCHAR(200) NULL;

IF COL_LENGTH(N'dbo.Users', N'preferred_slot') IS NULL
    ALTER TABLE dbo.Users ADD preferred_slot VARCHAR(16) NOT NULL
        CONSTRAINT DF_Users_PrefSlot DEFAULT ('MORNING')
        CONSTRAINT CK_Users_PrefSlot CHECK (preferred_slot COLLATE Latin1_General_100_CI_AS IN ('MORNING', 'AFTERNOON'));

IF COL_LENGTH(N'dbo.Users', N'default_private') IS NULL
    ALTER TABLE dbo.Users ADD default_private BIT NOT NULL CONSTRAINT DF_Users_DefPrivate DEFAULT (0);

IF COL_LENGTH(N'dbo.Users', N'default_note') IS NULL
    ALTER TABLE dbo.Users ADD default_note NVARCHAR(400) NULL;

IF COL_LENGTH(N'dbo.Users', N'updated_at') IS NULL
    ALTER TABLE dbo.Users ADD updated_at DATETIME2(3) NULL;

DECLARE @DropTourPriceConstraint NVARCHAR(MAX) = N'';
SELECT @DropTourPriceConstraint = @DropTourPriceConstraint
    + N'ALTER TABLE dbo.Tours DROP CONSTRAINT ' + QUOTENAME(cc.name) + N';'
FROM sys.check_constraints AS cc
WHERE cc.parent_object_id = OBJECT_ID(N'dbo.Tours')
  AND (cc.name = N'CK_Tours_Price' OR cc.definition COLLATE Latin1_General_100_CI_AS LIKE N'%price_source_url%LIKE%')
  AND cc.definition COLLATE Latin1_General_100_CI_AS NOT LIKE N'%price_source_url%IS NULL%';
IF LEN(@DropTourPriceConstraint) > 0
    EXEC sys.sp_executesql @DropTourPriceConstraint;

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.Tours') AND name = N'CK_Tours_Price'
)
BEGIN
    ALTER TABLE dbo.Tours ADD CONSTRAINT CK_Tours_Price CHECK (
        (price IS NULL AND price_unit IS NULL AND price_source_url IS NULL)
        OR (price IS NOT NULL AND price > 0 AND price_unit IS NOT NULL AND LEN(LTRIM(price_unit)) > 0
            AND (price_source_url IS NULL OR price_source_url LIKE N'https://%'))
    );
END;

UPDATE dbo.Tours
SET min_group = 1,
    max_group = 10,
    price = COALESCE(price, 250000),
    price_unit = COALESCE(price_unit, N'người'),
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mot-buoi-ghe-vuon-vai' COLLATE Latin1_General_100_BIN2;

UPDATE dbo.Tours
SET min_group = 1,
    max_group = 10,
    price = COALESCE(price, 480000),
    price_unit = COALESCE(price_unit, N'người'),
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mot-ngay-qua-ho-va-lang-nghe' COLLATE Latin1_General_100_BIN2;
GO

IF OBJECT_ID(N'dbo.TourDepartures', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourDepartures (
        departure_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_TourDepartures PRIMARY KEY,
        departure_code VARCHAR(24) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_TourDepartures_Code UNIQUE,
        tour_id INT NOT NULL CONSTRAINT FK_TourDepartures_Tour REFERENCES dbo.Tours(tour_id),
        visit_date DATE NOT NULL,
        session_slot VARCHAR(16) NOT NULL CONSTRAINT DF_TourDepartures_Slot DEFAULT ('MORNING'),
        min_guests INT NOT NULL CONSTRAINT DF_TourDepartures_Min DEFAULT (5),
        max_guests INT NOT NULL CONSTRAINT DF_TourDepartures_Max DEFAULT (10),
        allow_combine BIT NOT NULL CONSTRAINT DF_TourDepartures_Combine DEFAULT (1),
        status VARCHAR(20) NOT NULL CONSTRAINT DF_TourDepartures_Status DEFAULT ('FORMING'),
        guide_id BIGINT NULL CONSTRAINT FK_TourDepartures_Guide REFERENCES dbo.Users(user_id),
        meeting_point NVARCHAR(240) NULL,
        departure_time VARCHAR(16) NULL,
        internal_note NVARCHAR(800) NULL,
        under_min_approved_by BIGINT NULL CONSTRAINT FK_TourDepartures_UnderMinBy REFERENCES dbo.Users(user_id),
        under_min_reason NVARCHAR(400) NULL,
        approved_by BIGINT NULL CONSTRAINT FK_TourDepartures_ApprovedBy REFERENCES dbo.Users(user_id),
        approved_at DATETIME2(3) NULL,
        started_at DATETIME2(3) NULL,
        actual_guests INT NULL,
        guide_report_note NVARCHAR(1000) NULL,
        completed_at DATETIME2(3) NULL,
        completed_by BIGINT NULL CONSTRAINT FK_TourDepartures_CompletedBy REFERENCES dbo.Users(user_id),
        audited_by BIGINT NULL CONSTRAINT FK_TourDepartures_AuditedBy REFERENCES dbo.Users(user_id),
        audited_at DATETIME2(3) NULL,
        audit_note NVARCHAR(500) NULL,
        revision INT NOT NULL CONSTRAINT DF_TourDepartures_Revision DEFAULT (0),
        created_by BIGINT NULL CONSTRAINT FK_TourDepartures_CreatedBy REFERENCES dbo.Users(user_id),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourDepartures_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourDepartures_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_TourDepartures_Slot CHECK (session_slot COLLATE Latin1_General_100_BIN2 IN ('MORNING', 'AFTERNOON')),
        CONSTRAINT CK_TourDepartures_Capacity CHECK (min_guests >= 1 AND max_guests >= min_guests),
        CONSTRAINT CK_TourDepartures_Status CHECK (
            status COLLATE Latin1_General_100_BIN2 IN ('FORMING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'AUDITED', 'CANCELLED')),
        CONSTRAINT CK_TourDepartures_ActualGuests CHECK (actual_guests IS NULL OR actual_guests >= 0),
        CONSTRAINT CK_TourDepartures_Revision CHECK (revision >= 0)
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourDepartures') AND name = N'IX_TourDepartures_Lookup')
    EXEC sys.sp_executesql N'CREATE INDEX IX_TourDepartures_Lookup ON dbo.TourDepartures (visit_date, session_slot, status, tour_id);';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourDepartures') AND name = N'IX_TourDepartures_Guide')
    EXEC sys.sp_executesql N'CREATE INDEX IX_TourDepartures_Guide ON dbo.TourDepartures (guide_id, visit_date, session_slot, status);';
GO

IF OBJECT_ID(N'dbo.GuideUnavailability', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.GuideUnavailability (
        unavailability_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_GuideUnavailability PRIMARY KEY,
        user_id BIGINT NOT NULL CONSTRAINT FK_GuideUnavailability_User REFERENCES dbo.Users(user_id),
        busy_date DATE NOT NULL,
        session_slot VARCHAR(16) NOT NULL CONSTRAINT DF_GuideUnavailability_Slot DEFAULT ('ALL_DAY'),
        reason NVARCHAR(300) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_GuideUnavailability_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_GuideUnavailability_Slot CHECK (
            session_slot COLLATE Latin1_General_100_BIN2 IN ('MORNING', 'AFTERNOON', 'ALL_DAY')),
        CONSTRAINT UQ_GuideUnavailability_Slot UNIQUE (user_id, busy_date, session_slot)
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.GuideUnavailability') AND name = N'IX_GuideUnavailability_Date')
    EXEC sys.sp_executesql N'CREATE INDEX IX_GuideUnavailability_Date ON dbo.GuideUnavailability (busy_date, session_slot, user_id);';

IF OBJECT_ID(N'dbo.AdminAuditLogs', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.AdminAuditLogs (
        audit_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_AdminAuditLogs PRIMARY KEY,
        actor_id BIGINT NULL CONSTRAINT FK_AdminAuditLogs_Actor REFERENCES dbo.Users(user_id),
        actor_email NVARCHAR(254) NOT NULL,
        actor_role VARCHAR(16) NOT NULL,
        action_type VARCHAR(40) NOT NULL,
        target_type VARCHAR(32) NOT NULL,
        target_id BIGINT NULL,
        target_code NVARCHAR(80) NULL,
        summary NVARCHAR(500) NOT NULL,
        detail_note NVARCHAR(1000) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_AdminAuditLogs_CreatedAt DEFAULT SYSUTCDATETIME()
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.AdminAuditLogs') AND name = N'IX_AdminAuditLogs_Time')
    EXEC sys.sp_executesql N'CREATE INDEX IX_AdminAuditLogs_Time ON dbo.AdminAuditLogs (created_at DESC, audit_id DESC);';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.AdminAuditLogs') AND name = N'IX_AdminAuditLogs_Action')
    EXEC sys.sp_executesql N'CREATE INDEX IX_AdminAuditLogs_Action ON dbo.AdminAuditLogs (action_type, target_type, created_at DESC);';
GO

IF COL_LENGTH(N'dbo.Bookings', N'session_slot') IS NULL
    ALTER TABLE dbo.Bookings ADD session_slot VARCHAR(16) NOT NULL CONSTRAINT DF_Bookings_Slot DEFAULT ('MORNING')
        CONSTRAINT CK_Bookings_Slot CHECK (session_slot COLLATE Latin1_General_100_BIN2 IN ('MORNING', 'AFTERNOON'));

IF COL_LENGTH(N'dbo.Bookings', N'is_private') IS NULL
    ALTER TABLE dbo.Bookings ADD is_private BIT NOT NULL CONSTRAINT DF_Bookings_Private DEFAULT (0);

IF COL_LENGTH(N'dbo.Bookings', N'surcharge_percent') IS NULL
    ALTER TABLE dbo.Bookings ADD surcharge_percent INT NOT NULL CONSTRAINT DF_Bookings_Surcharge DEFAULT (0)
        CONSTRAINT CK_Bookings_Surcharge CHECK (surcharge_percent BETWEEN 0 AND 100);

IF COL_LENGTH(N'dbo.Bookings', N'base_unit_price') IS NULL
    ALTER TABLE dbo.Bookings ADD base_unit_price DECIMAL(14,0) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'applied_unit_price') IS NULL
    ALTER TABLE dbo.Bookings ADD applied_unit_price DECIMAL(14,0) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'total_price') IS NULL
    ALTER TABLE dbo.Bookings ADD total_price DECIMAL(14,0) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'auto_approved') IS NULL
    ALTER TABLE dbo.Bookings ADD auto_approved BIT NOT NULL CONSTRAINT DF_Bookings_AutoApproved DEFAULT (0);

IF COL_LENGTH(N'dbo.Bookings', N'departure_id') IS NULL
    ALTER TABLE dbo.Bookings ADD departure_id BIGINT NULL
        CONSTRAINT FK_Bookings_Departure REFERENCES dbo.TourDepartures(departure_id);

IF COL_LENGTH(N'dbo.Bookings', N'customer_user_id') IS NULL
    ALTER TABLE dbo.Bookings ADD customer_user_id BIGINT NULL
        CONSTRAINT FK_Bookings_CustomerUser REFERENCES dbo.Users(user_id);
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Bookings') AND name = N'IX_Bookings_Departure'
)
BEGIN
    EXEC sys.sp_executesql N'CREATE INDEX IX_Bookings_Departure ON dbo.Bookings (departure_id, status, archived_at);';
END;

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Bookings') AND name = N'IX_Bookings_Customer'
)
BEGIN
    EXEC sys.sp_executesql N'
        CREATE INDEX IX_Bookings_Customer
            ON dbo.Bookings (customer_user_id, created_at DESC)
            WHERE customer_user_id IS NOT NULL;';
END;
GO

DECLARE @DropHistoryConstraints NVARCHAR(MAX) = N'';
SELECT @DropHistoryConstraints = @DropHistoryConstraints
    + N'ALTER TABLE dbo.BookingHistory DROP CONSTRAINT ' + QUOTENAME(cc.name) + N';'
FROM sys.check_constraints AS cc
WHERE cc.parent_object_id = OBJECT_ID(N'dbo.BookingHistory')
  AND cc.name IN (N'CK_BookingHistory_Type', N'CK_BookingHistory_Event');
IF LEN(@DropHistoryConstraints) > 0
    EXEC sys.sp_executesql @DropHistoryConstraints;

ALTER TABLE dbo.BookingHistory ALTER COLUMN event_type VARCHAR(32) NOT NULL;

ALTER TABLE dbo.BookingHistory ADD CONSTRAINT CK_BookingHistory_Type CHECK (
    event_type COLLATE Latin1_General_100_BIN2
        IN ('RECEIVED', 'AUTO_APPROVED', 'STATUS_CHANGED', 'DEPARTURE_CHANGED', 'ARCHIVED'));

ALTER TABLE dbo.BookingHistory ADD CONSTRAINT CK_BookingHistory_Event CHECK (
    (event_type IN ('RECEIVED', 'AUTO_APPROVED') AND actor_id IS NULL AND actor_email IS NULL
        AND from_status IS NULL AND to_status IN ('PENDING', 'CONFIRMED'))
    OR (event_type = 'DEPARTURE_CHANGED' AND actor_id IS NOT NULL AND actor_email IS NOT NULL)
    OR (event_type = 'STATUS_CHANGED' AND actor_id IS NOT NULL AND actor_email IS NOT NULL
        AND from_status IS NOT NULL AND (
            (from_status = 'PENDING' AND to_status IN ('CONFIRMED', 'CANCELLED'))
            OR (from_status = 'CONFIRMED' AND to_status IN ('COMPLETED', 'CANCELLED'))))
    OR (event_type = 'ARCHIVED' AND actor_id IS NOT NULL AND actor_email IS NOT NULL
        AND from_status IS NOT NULL AND from_status = to_status AND to_status IN ('COMPLETED', 'CANCELLED'))
);
GO

-- 1. Mã ưu đãi & giảm giá theo tour / mùa / số khách
IF OBJECT_ID(N'dbo.PromoCodes', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.PromoCodes (
        promo_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_PromoCodes PRIMARY KEY,
        code VARCHAR(32) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_PromoCodes_Code UNIQUE,
        title NVARCHAR(160) NOT NULL,
        description NVARCHAR(400) NULL,
        discount_type VARCHAR(20) NOT NULL,
        discount_value DECIMAL(14,0) NOT NULL,
        max_discount_amount DECIMAL(14,0) NULL,
        min_group_size INT NOT NULL CONSTRAINT DF_PromoCodes_MinGroup DEFAULT (1),
        tour_id INT NULL CONSTRAINT FK_PromoCodes_Tour REFERENCES dbo.Tours(tour_id),
        valid_from DATE NOT NULL,
        valid_to DATE NOT NULL,
        max_uses INT NULL,
        used_count INT NOT NULL CONSTRAINT DF_PromoCodes_UsedCount DEFAULT (0),
        is_active BIT NOT NULL CONSTRAINT DF_PromoCodes_Active DEFAULT (1),
        created_by BIGINT NULL CONSTRAINT FK_PromoCodes_CreatedBy REFERENCES dbo.Users(user_id),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_PromoCodes_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_PromoCodes_UpdatedAt DEFAULT SYSUTCDATETIME(),
        revision INT NOT NULL CONSTRAINT DF_PromoCodes_Revision DEFAULT (0),
        CONSTRAINT CK_PromoCodes_Code CHECK (DATALENGTH(code) BETWEEN 3 AND 32 AND code NOT LIKE '%[^A-Z0-9_-]%'),
        CONSTRAINT CK_PromoCodes_Type CHECK (discount_type COLLATE Latin1_General_100_BIN2 IN ('PERCENT', 'FIXED_AMOUNT')),
        CONSTRAINT CK_PromoCodes_Value CHECK (
            (discount_type = 'PERCENT' AND discount_value BETWEEN 1 AND 100)
            OR (discount_type = 'FIXED_AMOUNT' AND discount_value > 0)
        ),
        CONSTRAINT CK_PromoCodes_MaxDiscount CHECK (max_discount_amount IS NULL OR max_discount_amount > 0),
        CONSTRAINT CK_PromoCodes_Dates CHECK (valid_to >= valid_from),
        CONSTRAINT CK_PromoCodes_MinGroup CHECK (min_group_size >= 1),
        CONSTRAINT CK_PromoCodes_Uses CHECK (used_count >= 0 AND (max_uses IS NULL OR max_uses >= 1)),
        CONSTRAINT CK_PromoCodes_Revision CHECK (revision >= 0)
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.PromoCodes') AND name = N'IX_PromoCodes_Active')
    EXEC sys.sp_executesql N'CREATE INDEX IX_PromoCodes_Active ON dbo.PromoCodes (is_active, valid_from, valid_to, tour_id);';
GO

IF NOT EXISTS (SELECT 1 FROM dbo.PromoCodes WHERE code = 'VAITHIEU2027')
BEGIN
    INSERT INTO dbo.PromoCodes (code, title, description, discount_type, discount_value, max_discount_amount, min_group_size, tour_id, valid_from, valid_to, max_uses, is_active)
    VALUES ('VAITHIEU2027', N'Ưu đãi khám phá mùa vải Lục Ngạn', N'Giảm 10% tối đa 300.000đ cho nhóm từ 2 khách trở lên.', 'PERCENT', 10, 300000, 2, NULL, '2026-01-01', '2028-12-31', 500, 1);
END;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.PromoCodes WHERE code = 'CHUDU200K')
BEGIN
    INSERT INTO dbo.PromoCodes (code, title, description, discount_type, discount_value, max_discount_amount, min_group_size, tour_id, valid_from, valid_to, max_uses, is_active)
    VALUES ('CHUDU200K', N'Quà tặng đoàn đủ chuẩn từ 5 khách', N'Giảm trực tiếp 200.000đ cho đơn từ 5 khách trở lên.', 'FIXED_AMOUNT', 200000, NULL, 5, NULL, '2026-01-01', '2028-12-31', 300, 1);
END;
GO

-- 2. Mở rộng bảng Bookings: giảm giá đoàn đông tự động, mã ưu đãi, đặt cọc 30% & hoàn hủy
IF COL_LENGTH(N'dbo.Bookings', N'subtotal_price') IS NULL
    ALTER TABLE dbo.Bookings ADD subtotal_price DECIMAL(14,0) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'bulk_discount_percent') IS NULL
    ALTER TABLE dbo.Bookings ADD bulk_discount_percent INT NOT NULL CONSTRAINT DF_Bookings_BulkDiscountPct DEFAULT (0)
        CONSTRAINT CK_Bookings_BulkDiscountPct CHECK (bulk_discount_percent BETWEEN 0 AND 100);

IF COL_LENGTH(N'dbo.Bookings', N'bulk_discount_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD bulk_discount_amount DECIMAL(14,0) NOT NULL CONSTRAINT DF_Bookings_BulkDiscountAmt DEFAULT (0)
        CONSTRAINT CK_Bookings_BulkDiscountAmt CHECK (bulk_discount_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'promo_id') IS NULL
    ALTER TABLE dbo.Bookings ADD promo_id BIGINT NULL CONSTRAINT FK_Bookings_Promo REFERENCES dbo.PromoCodes(promo_id);

IF COL_LENGTH(N'dbo.Bookings', N'promo_code') IS NULL
    ALTER TABLE dbo.Bookings ADD promo_code VARCHAR(32) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'promo_discount_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD promo_discount_amount DECIMAL(14,0) NOT NULL CONSTRAINT DF_Bookings_PromoDiscount DEFAULT (0)
        CONSTRAINT CK_Bookings_PromoDiscount CHECK (promo_discount_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'payment_status') IS NULL
    ALTER TABLE dbo.Bookings ADD payment_status VARCHAR(20) NOT NULL CONSTRAINT DF_Bookings_PaymentStatus DEFAULT ('UNPAID')
        CONSTRAINT CK_Bookings_PaymentStatus CHECK (payment_status COLLATE Latin1_General_100_BIN2
            IN ('UNPAID', 'DEPOSIT_PAID', 'PAID', 'REFUND_PENDING', 'REFUNDED', 'WAIVED'));

IF COL_LENGTH(N'dbo.Bookings', N'deposit_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD deposit_amount DECIMAL(14,0) NULL
        CONSTRAINT CK_Bookings_DepositAmt CHECK (deposit_amount IS NULL OR deposit_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'deposit_due_at') IS NULL
    ALTER TABLE dbo.Bookings ADD deposit_due_at DATETIME2(3) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'paid_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD paid_amount DECIMAL(14,0) NOT NULL CONSTRAINT DF_Bookings_PaidAmount DEFAULT (0)
        CONSTRAINT CK_Bookings_PaidAmt CHECK (paid_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'payment_reference') IS NULL
    ALTER TABLE dbo.Bookings ADD payment_reference NVARCHAR(120) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'paid_at') IS NULL
    ALTER TABLE dbo.Bookings ADD paid_at DATETIME2(3) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'cancellation_fee_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD cancellation_fee_amount DECIMAL(14,0) NOT NULL CONSTRAINT DF_Bookings_CancelFee DEFAULT (0)
        CONSTRAINT CK_Bookings_CancelFee CHECK (cancellation_fee_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'refund_amount') IS NULL
    ALTER TABLE dbo.Bookings ADD refund_amount DECIMAL(14,0) NOT NULL CONSTRAINT DF_Bookings_RefundAmt DEFAULT (0)
        CONSTRAINT CK_Bookings_RefundAmt CHECK (refund_amount >= 0);

IF COL_LENGTH(N'dbo.Bookings', N'refunded_at') IS NULL
    ALTER TABLE dbo.Bookings ADD refunded_at DATETIME2(3) NULL;

IF COL_LENGTH(N'dbo.Bookings', N'refunded_by') IS NULL
    ALTER TABLE dbo.Bookings ADD refunded_by BIGINT NULL CONSTRAINT FK_Bookings_RefundedBy REFERENCES dbo.Users(user_id);

IF COL_LENGTH(N'dbo.Bookings', N'payment_note') IS NULL
    ALTER TABLE dbo.Bookings ADD payment_note NVARCHAR(400) NULL;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Bookings') AND name = N'IX_Bookings_Payment'
)
BEGIN
    EXEC sys.sp_executesql N'
        CREATE INDEX IX_Bookings_Payment
            ON dbo.Bookings (payment_status, visit_date, deposit_due_at)
            WHERE archived_at IS NULL;';
END;
GO

IF COL_LENGTH(N'dbo.Bookings', N'total_price') IS NOT NULL
    AND COL_LENGTH(N'dbo.Bookings', N'subtotal_price') IS NOT NULL
    AND COL_LENGTH(N'dbo.Bookings', N'deposit_amount') IS NOT NULL
BEGIN
    EXEC sys.sp_executesql N'
        UPDATE dbo.Bookings
        SET subtotal_price = total_price,
            deposit_amount = CASE WHEN total_price IS NULL THEN NULL ELSE ROUND(total_price * 0.30, -3) END
        WHERE total_price IS NOT NULL AND subtotal_price IS NULL;';
END;
GO

-- 3. Đánh giá tour xác thực từ đơn đã COMPLETED
IF OBJECT_ID(N'dbo.TourReviews', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourReviews (
        review_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_TourReviews PRIMARY KEY,
        booking_id BIGINT NOT NULL CONSTRAINT FK_TourReviews_Booking REFERENCES dbo.Bookings(booking_id),
        tour_id INT NOT NULL CONSTRAINT FK_TourReviews_Tour REFERENCES dbo.Tours(tour_id),
        customer_user_id BIGINT NOT NULL CONSTRAINT FK_TourReviews_Customer REFERENCES dbo.Users(user_id),
        author_name NVARCHAR(120) NOT NULL,
        rating TINYINT NOT NULL,
        title NVARCHAR(160) NULL,
        comment NVARCHAR(1500) NOT NULL,
        is_visible BIT NOT NULL CONSTRAINT DF_TourReviews_Visible DEFAULT (1),
        moderated_by BIGINT NULL CONSTRAINT FK_TourReviews_ModBy REFERENCES dbo.Users(user_id),
        moderated_at DATETIME2(3) NULL,
        moderation_note NVARCHAR(400) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourReviews_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourReviews_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT UQ_TourReviews_Booking UNIQUE (booking_id),
        CONSTRAINT CK_TourReviews_Rating CHECK (rating BETWEEN 1 AND 5)
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourReviews') AND name = N'IX_TourReviews_Tour')
    EXEC sys.sp_executesql N'CREATE INDEX IX_TourReviews_Tour ON dbo.TourReviews (tour_id, is_visible, created_at DESC);';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.TourReviews') AND name = N'IX_TourReviews_Customer')
    EXEC sys.sp_executesql N'CREATE INDEX IX_TourReviews_Customer ON dbo.TourReviews (customer_user_id, created_at DESC);';
GO

-- 4. Trung tâm thông báo trong web cho khách hàng & Admin/QTV/HDV
IF OBJECT_ID(N'dbo.Notifications', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Notifications (
        notification_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Notifications PRIMARY KEY,
        recipient_user_id BIGINT NULL CONSTRAINT FK_Notifications_User REFERENCES dbo.Users(user_id),
        recipient_role VARCHAR(16) NULL,
        category VARCHAR(32) NOT NULL,
        title NVARCHAR(200) NOT NULL,
        body NVARCHAR(800) NOT NULL,
        link_path NVARCHAR(240) NULL,
        related_type VARCHAR(24) NULL,
        related_id BIGINT NULL,
        dedup_key VARCHAR(100) NULL,
        is_read BIT NOT NULL CONSTRAINT DF_Notifications_Read DEFAULT (0),
        read_at DATETIME2(3) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Notifications_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Notifications_Target CHECK (recipient_user_id IS NOT NULL OR recipient_role IS NOT NULL),
        CONSTRAINT CK_Notifications_Role CHECK (recipient_role IS NULL OR recipient_role IN ('ADMIN', 'OPERATOR', 'USER'))
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.Notifications') AND name = N'UX_Notifications_Dedup')
    EXEC sys.sp_executesql N'CREATE UNIQUE INDEX UX_Notifications_Dedup ON dbo.Notifications (dedup_key) WHERE dedup_key IS NOT NULL;';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.Notifications') AND name = N'IX_Notifications_UserUnread')
    EXEC sys.sp_executesql N'CREATE INDEX IX_Notifications_UserUnread ON dbo.Notifications (recipient_user_id, is_read, created_at DESC) WHERE recipient_user_id IS NOT NULL;';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.Notifications') AND name = N'IX_Notifications_RoleUnread')
    EXEC sys.sp_executesql N'CREATE INDEX IX_Notifications_RoleUnread ON dbo.Notifications (recipient_role, is_read, created_at DESC) WHERE recipient_role IS NOT NULL;';
GO

-- 5. Hàng đợi gửi Email qua SMTP Gmail
IF OBJECT_ID(N'dbo.NotificationOutbox', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.NotificationOutbox (
        outbox_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_NotificationOutbox PRIMARY KEY,
        recipient_email NVARCHAR(254) NOT NULL,
        recipient_name NVARCHAR(120) NULL,
        subject NVARCHAR(240) NOT NULL,
        body_text NVARCHAR(MAX) NOT NULL,
        category VARCHAR(32) NOT NULL,
        related_type VARCHAR(24) NULL,
        related_id BIGINT NULL,
        dedup_key VARCHAR(100) NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_Outbox_Status DEFAULT ('PENDING'),
        attempts INT NOT NULL CONSTRAINT DF_Outbox_Attempts DEFAULT (0),
        last_error NVARCHAR(500) NULL,
        scheduled_for DATETIME2(3) NOT NULL CONSTRAINT DF_Outbox_Scheduled DEFAULT SYSUTCDATETIME(),
        sent_at DATETIME2(3) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Outbox_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Outbox_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('PENDING', 'SENT', 'FAILED', 'SKIPPED')),
        CONSTRAINT CK_Outbox_Attempts CHECK (attempts >= 0)
    );
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.NotificationOutbox') AND name = N'UX_NotificationOutbox_Dedup')
    EXEC sys.sp_executesql N'CREATE UNIQUE INDEX UX_NotificationOutbox_Dedup ON dbo.NotificationOutbox (dedup_key) WHERE dedup_key IS NOT NULL;';

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.NotificationOutbox') AND name = N'IX_NotificationOutbox_Queue')
    EXEC sys.sp_executesql N'CREATE INDEX IX_NotificationOutbox_Queue ON dbo.NotificationOutbox (status, scheduled_for, outbox_id);';
GO
SET NOEXEC OFF;
GO
