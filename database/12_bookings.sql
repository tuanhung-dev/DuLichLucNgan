USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Tours', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 11_tours.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.Bookings', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Bookings (
        booking_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Bookings PRIMARY KEY,
        reference_code VARCHAR(23) COLLATE Latin1_General_100_BIN2 NOT NULL,
        submission_token UNIQUEIDENTIFIER NOT NULL,
        full_name NVARCHAR(120) NOT NULL,
        phone VARCHAR(16) NOT NULL,
        email NVARCHAR(254) NULL,
        visit_date DATE NOT NULL,
        group_size INT NOT NULL,
        note NVARCHAR(1500) NULL,
        tour_id INT NULL CONSTRAINT FK_Bookings_Tour REFERENCES dbo.Tours(tour_id),
        destination_id INT NULL CONSTRAINT FK_Bookings_Destination REFERENCES dbo.Destinations(destination_id),
        target_title NVARCHAR(160) NOT NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_Bookings_Status DEFAULT ('PENDING'),
        revision INT NOT NULL CONSTRAINT DF_Bookings_Revision DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Bookings_CreatedAt DEFAULT SYSUTCDATETIME(),
        changed_at DATETIME2(3) NULL,
        changed_by BIGINT NULL CONSTRAINT FK_Bookings_ChangedBy REFERENCES dbo.Users(user_id),
        archived_at DATETIME2(3) NULL,
        archived_by BIGINT NULL CONSTRAINT FK_Bookings_ArchivedBy REFERENCES dbo.Users(user_id),
        CONSTRAINT UQ_Bookings_Reference UNIQUE (reference_code),
        CONSTRAINT UQ_Bookings_Submission UNIQUE (submission_token),
        CONSTRAINT CK_Bookings_Reference CHECK (
            DATALENGTH(reference_code) = 23 AND LEFT(reference_code, 3) = 'LN-'
            AND SUBSTRING(reference_code, 4, 20) NOT LIKE '%[^0-9A-F]%'),
        CONSTRAINT CK_Bookings_Target CHECK (tour_id IS NULL OR destination_id IS NULL),
        CONSTRAINT CK_Bookings_Group CHECK (group_size >= 1),
        CONSTRAINT CK_Bookings_Revision CHECK (revision >= 0),
        CONSTRAINT CK_Bookings_Status CHECK (status COLLATE Latin1_General_100_BIN2
            IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED')),
        CONSTRAINT CK_Bookings_Changed CHECK ((changed_at IS NULL AND changed_by IS NULL)
            OR (changed_at IS NOT NULL AND changed_by IS NOT NULL)),
        CONSTRAINT CK_Bookings_Archived CHECK ((archived_at IS NULL AND archived_by IS NULL)
            OR (archived_at IS NOT NULL AND archived_by IS NOT NULL AND status IN ('COMPLETED', 'CANCELLED')))
    );
    CREATE INDEX IX_Bookings_Queue ON dbo.Bookings (archived_at, status, visit_date, booking_id);
END;

IF OBJECT_ID(N'dbo.BookingHistory', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.BookingHistory (
        history_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_BookingHistory PRIMARY KEY,
        booking_id BIGINT NOT NULL CONSTRAINT FK_BookingHistory_Booking REFERENCES dbo.Bookings(booking_id),
        event_type VARCHAR(16) NOT NULL,
        from_status VARCHAR(16) NULL,
        to_status VARCHAR(16) NOT NULL,
        actor_id BIGINT NULL CONSTRAINT FK_BookingHistory_Actor REFERENCES dbo.Users(user_id),
        actor_email NVARCHAR(254) NULL,
        note NVARCHAR(400) NULL,
        event_at DATETIME2(3) NOT NULL,
        CONSTRAINT CK_BookingHistory_Type CHECK (event_type COLLATE Latin1_General_100_BIN2
            IN ('RECEIVED', 'STATUS_CHANGED', 'ARCHIVED')),
        CONSTRAINT CK_BookingHistory_From CHECK (from_status IS NULL OR from_status COLLATE Latin1_General_100_BIN2
            IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED')),
        CONSTRAINT CK_BookingHistory_To CHECK (to_status COLLATE Latin1_General_100_BIN2
            IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED')),
        CONSTRAINT CK_BookingHistory_Event CHECK (
            (event_type = 'RECEIVED' AND actor_id IS NULL AND actor_email IS NULL
                AND from_status IS NULL AND to_status = 'PENDING')
            OR (event_type = 'STATUS_CHANGED' AND actor_id IS NOT NULL AND actor_email IS NOT NULL
                AND from_status IS NOT NULL AND (
                (from_status = 'PENDING' AND to_status IN ('CONFIRMED', 'CANCELLED'))
                OR (from_status = 'CONFIRMED' AND to_status IN ('COMPLETED', 'CANCELLED'))))
            OR (event_type = 'ARCHIVED' AND actor_id IS NOT NULL AND actor_email IS NOT NULL
                AND from_status IS NOT NULL AND from_status = to_status AND to_status IN ('COMPLETED', 'CANCELLED')))
    );
    CREATE INDEX IX_BookingHistory_Booking ON dbo.BookingHistory (booking_id, history_id);
END;

COMMIT TRANSACTION;
GO
