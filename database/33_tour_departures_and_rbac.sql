USE [DuLichLucNgan];
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Tours', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Bookings', N'U') IS NULL
    OR OBJECT_ID(N'dbo.BookingHistory', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script 01 đến 13 (và 18, 32 nếu muốn nạp thêm 2 tour mở rộng) trước khi chạy script 33.', 16, 1);
    SET NOEXEC ON;
    RETURN;
END;

BEGIN TRANSACTION;

-- 1. Nâng cấp bảng Users: thêm vai trò OPERATOR (Quản trị viên) và hồ sơ dẫn tour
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

-- 2. Cho phép Tour đặt giá niêm yết nội bộ (không bắt buộc URL nguồn ngoài)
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

-- 3. Bảng Đoàn khởi hành (TourDepartures) - ghép các nhóm nhỏ thành đoàn 5-10 khách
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

-- 4. Nâng cấp bảng Bookings: ca xuất phát, đi riêng (+30% khi < 5 khách), tự động duyệt >= 5, gắn đoàn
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
BEGIN
    ALTER TABLE dbo.Bookings ADD departure_id BIGINT NULL
        CONSTRAINT FK_Bookings_Departure REFERENCES dbo.TourDepartures(departure_id);
END;

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Bookings') AND name = N'IX_Bookings_Departure'
)
BEGIN
    EXEC sys.sp_executesql N'CREATE INDEX IX_Bookings_Departure ON dbo.Bookings (departure_id, status, archived_at);';
END;

-- 5. Nâng cấp ràng buộc BookingHistory để ghi nhận tự động duyệt >= 5 và điều phối đoàn
DECLARE @DropHistoryConstraints NVARCHAR(MAX) = N'';
SELECT @DropHistoryConstraints = @DropHistoryConstraints
    + N'ALTER TABLE dbo.BookingHistory DROP CONSTRAINT ' + QUOTENAME(cc.name) + N';'
FROM sys.check_constraints AS cc
WHERE cc.parent_object_id = OBJECT_ID(N'dbo.BookingHistory')
  AND cc.name IN (N'CK_BookingHistory_Type', N'CK_BookingHistory_Event');
IF LEN(@DropHistoryConstraints) > 0
    EXEC sys.sp_executesql @DropHistoryConstraints;

ALTER TABLE dbo.BookingHistory ALTER COLUMN event_type VARCHAR(32) NOT NULL;

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.BookingHistory') AND name = N'CK_BookingHistory_Type'
)
BEGIN
    ALTER TABLE dbo.BookingHistory ADD CONSTRAINT CK_BookingHistory_Type CHECK (
        event_type COLLATE Latin1_General_100_BIN2
            IN ('RECEIVED', 'AUTO_APPROVED', 'STATUS_CHANGED', 'DEPARTURE_CHANGED', 'ARCHIVED'));
END;

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.BookingHistory') AND name = N'CK_BookingHistory_Event'
)
BEGIN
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
END;

-- 6. Lịch báo bận của hướng dẫn viên (Admin / Quản trị viên)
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

-- 7. Nhật ký Kiểm toán toàn hệ thống (Admin điều hành xem tại /admin/kiem-tra)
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

COMMIT TRANSACTION;
GO
SET NOEXEC OFF;
GO

BEGIN TRANSACTION;

-- 8. Mở nhận từ 1 khách & bổ sung giá niêm yết mẫu cho Tour hiện có để tính toán ghép đoàn / phụ thu +30%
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

-- 9. Bổ sung 2 tour chuyên đề Lục Ngạn mới (dùng địa điểm và ảnh thật đã có)
DECLARE @ExtraTours TABLE (tour_id INT PRIMARY KEY, slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL);

INSERT INTO dbo.Tours (slug, title, summary, description, duration_minutes, min_group, max_group, lychee_only, price, price_unit, status)
OUTPUT inserted.tour_id, inserted.slug INTO @ExtraTours
SELECT seed.slug, seed.title, seed.summary, seed.description, seed.minutes, seed.min_group,
       seed.max_group, seed.lychee_only, seed.price, seed.price_unit, 'PUBLISHED'
FROM (VALUES
    ('hanh-trinh-cam-buoi-va-chua-co',
     N'Hành trình cam bưởi & Chùa cổ Am Vãi',
     N'Khám phá vùng cây có múi Xẻ Cũ – Tân Mộc kết hợp hành hương ngôi cổ tự hơn 700 năm trên đỉnh Am Vãi.',
     N'Hành trình nửa ngày đến một ngày quanh vùng Chũ – Nam Dương. Du khách tham quan thung lũng cam bưởi Chỉ dẫn địa lý 00144, ghé làng nghề mì Chũ và lên đỉnh Chùa Am Vãi ngắm toàn cảnh sông Lục Nam. Nhận đặt từ 1 khách để ghép đoàn chuẩn 5–10 người.',
     360, 1, 10, 0, CAST(380000 AS DECIMAL(14,0)), N'người'),
    ('kham-pha-bau-tien-ban-bac-hoa',
     N'Khám phá Sinh thái Bầu Tiên & Bản Bắc Hoa',
     N'Trải nghiệm không gian sinh thái hồ Bầu Tiên và thăm cụm nhà trình tường cổ của đồng bào Nùng tại Bản Bắc Hoa.',
     N'Hành trình trọn ngày từ thung lũng Bầu Tiên lên vùng cao Tân Sơn. Đón nắng dịu bên mặt nước Bầu Tiên, tìm hiểu nét sinh hoạt chợ phiên vùng cao và ngắm kiến trúc nhà trình tường lợp ngói âm dương tại Bản Bắc Hoa. Nhận từ 1 khách ghép đoàn 5–10 người.',
     540, 1, 10, 0, CAST(550000 AS DECIMAL(14,0)), N'người')
) AS seed(slug, title, summary, description, minutes, min_group, max_group, lychee_only, price, price_unit)
WHERE NOT EXISTS (SELECT 1 FROM dbo.Tours AS t WITH (UPDLOCK, HOLDLOCK)
                  WHERE t.slug = seed.slug COLLATE Latin1_General_100_BIN2)
  AND (
      (seed.slug = 'hanh-trinh-cam-buoi-va-chua-co'
          AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'doi-cam-buoi-tan-moc' AND status = 'PUBLISHED')
          AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'chua-am-vai' AND status = 'PUBLISHED'))
      OR
      (seed.slug = 'kham-pha-bau-tien-ban-bac-hoa'
          AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'sinh-thai-bau-tien' AND status = 'PUBLISHED')
          AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'ban-bac-hoa' AND status = 'PUBLISHED'))
  );

INSERT INTO dbo.TourItineraryItems (tour_id, day_number, sort_order, destination_id, title, note)
SELECT t.tour_id, seed.day_number, seed.sort_order, d.destination_id, seed.title, seed.note
FROM @ExtraTours AS t
JOIN (VALUES
    ('hanh-trinh-cam-buoi-va-chua-co', 1, 10, 'doi-cam-buoi-tan-moc', N'Thăm Điểm sinh thái Hoa Quả Sơn',
     N'Tìm hiểu vùng cam bưởi Chỉ dẫn địa lý 00144 tại Xẻ Cũ – Nam Dương và thưởng thức quả theo mùa.'),
    ('hanh-trinh-cam-buoi-va-chua-co', 1, 20, 'chua-am-vai', N'Hành hương Chùa Am Vãi',
     N'Tham quan hai tháp đá cổ thời Trần và ngắm trọn thung lũng sông Lục Nam từ trên cao.'),
    ('kham-pha-bau-tien-ban-bac-hoa', 1, 10, 'sinh-thai-bau-tien', N'Tham quan Điểm sinh thái Bầu Tiên',
     N'Dạo bước giữa thung lũng cây ăn quả bốn mùa và không gian ven hồ Bầu Tiên.'),
    ('kham-pha-bau-tien-ban-bac-hoa', 1, 20, 'cho-phien-tan-son', N'Ghé không gian văn hóa Tân Sơn',
     N'Tìm hiểu ẩm thực vùng cao, xôi ngũ sắc và dân ca Sloong hao.'),
    ('kham-pha-bau-tien-ban-bac-hoa', 1, 30, 'ban-bac-hoa', N'Tham quan Bản Bắc Hoa',
     N'Khám phá cụm nhà trình tường đất nện mái ngói âm dương của người Nùng.')
) AS seed(slug, day_number, sort_order, destination_slug, title, note)
ON seed.slug COLLATE Latin1_General_100_BIN2 = t.slug
LEFT JOIN dbo.Destinations AS d ON d.slug = seed.destination_slug COLLATE Latin1_General_100_BIN2;

INSERT INTO dbo.TourImages (tour_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
SELECT t.tour_id, seed.asset, 0, seed.alt, seed.caption, 0, seed.sort_order, 1, 1
FROM @ExtraTours AS t
JOIN (VALUES
    ('hanh-trinh-cam-buoi-va-chua-co', 'vuon-cam-tan-moc.webp', N'Vườn cam vàng chín rộ trên sườn đồi Lục Ngạn', N'Vùng cây có múi Chũ – Nam Dương · Báo Bắc Ninh', 10),
    ('hanh-trinh-cam-buoi-va-chua-co', 'chua-am-vai.webp', N'Chùa Am Vãi mái đỏ cổ kính trên núi Am Ni', N'Chùa Am Vãi · Cổng Du lịch Bắc Ninh', 20),
    ('kham-pha-bau-tien-ban-bac-hoa', 'bau-tien-glamping.webp', N'Không gian sinh thái và glamping bên hồ Bầu Tiên', N'Sinh thái Bầu Tiên · Hồ Bầu Tiên', 10),
    ('kham-pha-bau-tien-ban-bac-hoa', 'ban-bac-hoa-tan-son.webp', N'Cụm nhà trình tường cổ tại Bản Bắc Hoa xã Tân Sơn', N'Bản Bắc Hoa Tân Sơn · Báo Bắc Giang', 20)
) AS seed(slug, asset, alt, caption, sort_order)
ON seed.slug COLLATE Latin1_General_100_BIN2 = t.slug;

COMMIT TRANSACTION;
GO
SET NOEXEC OFF;
GO
SET NOEXEC OFF;
GO
