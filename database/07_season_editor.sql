USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn đúng database DuLichLucNgan.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
    OR OBJECT_ID(N'dbo.SeasonSchedules', N'U') IS NULL
    OR OBJECT_ID(N'dbo.ContactMessages', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy 01_create_database.sql, 02_seed_data.sql và 05_season.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Users (
        user_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Users PRIMARY KEY,
        email NVARCHAR(254) NOT NULL CONSTRAINT UQ_Users_Email UNIQUE,
        display_name NVARCHAR(120) NOT NULL,
        password_hash VARCHAR(100) NOT NULL,
        role VARCHAR(16) NOT NULL,
        is_enabled BIT NOT NULL CONSTRAINT DF_Users_Enabled DEFAULT (1),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Users_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Users_Role CHECK (role COLLATE Latin1_General_100_BIN2 IN ('ADMIN', 'USER'))
    );
END;

IF COL_LENGTH(N'dbo.ContactMessages', N'processed_by') IS NULL
BEGIN
    ALTER TABLE dbo.ContactMessages ADD processed_by BIGINT NULL
        CONSTRAINT FK_ContactMessages_ProcessedBy REFERENCES dbo.Users(user_id);
END;

IF OBJECT_ID(N'dbo.SeasonDrafts', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SeasonDrafts (
        content_key VARCHAR(32) NOT NULL CONSTRAINT PK_SeasonDrafts PRIMARY KEY,
        title NVARCHAR(160) NOT NULL,
        description NVARCHAR(800) NOT NULL,
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SeasonDrafts_UpdatedAt DEFAULT SYSUTCDATETIME()
    );
END;

IF OBJECT_ID(N'dbo.SeasonImages', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.SeasonImages (
        photo_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_SeasonImages PRIMARY KEY,
        asset_name VARCHAR(120) NOT NULL CONSTRAINT UQ_SeasonImages_Asset UNIQUE,
        content_type VARCHAR(20) NOT NULL,
        caption NVARCHAR(160) NOT NULL,
        alt_text NVARCHAR(220) NOT NULL,
        source_url NVARCHAR(1500) NULL,
        sort_order INT NOT NULL CONSTRAINT DF_SeasonImages_Sort DEFAULT (0),
        status VARCHAR(16) NOT NULL CONSTRAINT DF_SeasonImages_Status DEFAULT ('DRAFT'),
        uploaded BIT NOT NULL CONSTRAINT DF_SeasonImages_Uploaded DEFAULT (0),
        is_cover BIT NOT NULL CONSTRAINT DF_SeasonImages_Cover DEFAULT (0),
        illustration BIT NOT NULL CONSTRAINT DF_SeasonImages_Illustration DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_SeasonImages_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_SeasonImages_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
        CONSTRAINT CK_SeasonImages_Cover CHECK (is_cover = 0 OR status = 'PUBLISHED'),
        CONSTRAINT CK_SeasonImages_Source CHECK (source_url IS NULL OR source_url LIKE N'https://%'),
        CONSTRAINT CK_SeasonImages_Type CHECK (
            (uploaded = 1 AND content_type IN ('image/jpeg', 'image/png'))
            OR (uploaded = 0 AND content_type = 'image/webp')
        )
    );
    CREATE UNIQUE INDEX UX_SeasonImages_OnlyOneCover ON dbo.SeasonImages (is_cover) WHERE is_cover = 1;
END;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.title, seed.description, 'PUBLISHED'
FROM (VALUES
    ('SEASON_PLANT', N'Trồng và chăm sóc cây', N'Nhà vườn chọn cây giống phù hợp, trồng và tạo tán. Cành được cắt tỉa để tán thông thoáng và thuận tiện chăm sóc.'),
    ('SEASON_FRUIT', N'Ra hoa và nuôi quả', N'Theo dõi quá trình ra hoa, đậu quả và chăm sóc cây để chùm vải phát triển qua từng giai đoạn.'),
    ('SEASON_HARVEST', N'Hái và phân loại', N'Khi vải đạt độ chín phù hợp, nhà vườn cắt từng chùm, chọn quả và đóng gói.'),
    ('SEASON_PICK', N'Thử hái vải', N'Hỏi nhà vườn khu vực được tham gia. Theo hướng dẫn của người làm vườn để cắt chùm vải.'),
    ('SEASON_PHOTO', N'Chụp ảnh trong vườn', N'Chọn lối đi giữa các hàng cây hoặc một tán vải nhiều quả. Xin phép nếu muốn chụp người làm vườn.'),
    ('SEASON_TASTE', N'Thưởng thức vải tươi', N'Thử vải tại vườn khi có phục vụ. Hỏi cách chọn và bảo quản vải nếu muốn mua mang về.'),
    ('SEASON_PREPARE', N'Trước khi đi', N'Xác nhận giờ mở cửa, lối vào, hoạt động đang tổ chức và các khoản phí nếu có.'),
    ('SEASON_VISIT', N'Trong buổi tham quan', N'Đi theo lối được hướng dẫn. Dành thời gian nghe giới thiệu, hái vải và chụp ảnh khi vườn có tổ chức.'),
    ('SEASON_FINISH', N'Trước khi về', N'Thưởng thức vải, chọn đặc sản địa phương và hỏi cách bảo quản để mang về.')
) AS seed (content_key, title, description)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
                  WHERE existing.content_key = seed.content_key);

INSERT INTO dbo.SeasonImages (asset_name, content_type, caption, alt_text, sort_order, status, illustration)
SELECT seed.asset, 'image/webp', seed.caption, seed.alt, seed.sort_order, 'PUBLISHED', 1
FROM (VALUES
    ('vuon-vai.webp', N'Vườn vải vào mùa quả chín', N'Chùm vải đỏ trên cây', 10),
    ('thu-hoach-vai.webp', N'Thu hoạch vải ở vườn', N'Người làm vườn đang cắt chùm vải', 20),
    ('ro-vai.webp', N'Vải tươi vừa hái', N'Rổ vải với vài quả đã bóc vỏ', 30)
) AS seed (asset, caption, alt, sort_order)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SeasonImages AS existing WITH (UPDLOCK, HOLDLOCK)
                  WHERE existing.asset_name = seed.asset);

COMMIT TRANSACTION;
GO
