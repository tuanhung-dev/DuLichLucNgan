USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy 01_create_database.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Destinations (
        destination_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Destinations PRIMARY KEY,
        slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_Destinations_Slug UNIQUE,
        title NVARCHAR(160) NOT NULL,
        category VARCHAR(16) NOT NULL,
        area NVARCHAR(180) NOT NULL,
        summary NVARCHAR(800) NOT NULL,
        description NVARCHAR(3000) NOT NULL,
        source_url NVARCHAR(1500) NULL,
        map_url NVARCHAR(1500) NULL,
        sort_order INT NOT NULL CONSTRAINT DF_Destinations_Order DEFAULT (50),
        is_featured BIT NOT NULL CONSTRAINT DF_Destinations_Featured DEFAULT (0),
        cover_photo_id BIGINT NULL,
        draft_content NVARCHAR(MAX) NULL,
        draft_cover_id BIGINT NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_Destinations_Status DEFAULT ('DRAFT'),
        revision INT NOT NULL CONSTRAINT DF_Destinations_Revision DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Destinations_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_Destinations_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Destinations_Slug CHECK (DATALENGTH(slug) BETWEEN 1 AND 100
            AND slug NOT LIKE '%[^a-z0-9-]%' AND slug NOT LIKE '-%' AND slug NOT LIKE '%-'
            AND slug NOT LIKE '%--%'),
        CONSTRAINT CK_Destinations_Category CHECK (category COLLATE Latin1_General_100_BIN2
            IN ('ORCHARD', 'LANDSCAPE', 'CRAFT', 'CULTURE')),
        CONSTRAINT CK_Destinations_Status CHECK (status COLLATE Latin1_General_100_BIN2
            IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
        CONSTRAINT CK_Destinations_Order CHECK (sort_order BETWEEN 0 AND 10000),
        CONSTRAINT CK_Destinations_Revision CHECK (revision >= 0),
        CONSTRAINT CK_Destinations_Draft CHECK (draft_content IS NULL OR ISJSON(draft_content) = 1),
        CONSTRAINT CK_Destinations_Source CHECK (source_url IS NULL OR source_url LIKE N'https://%'),
        CONSTRAINT CK_Destinations_Map CHECK (map_url IS NULL OR map_url LIKE N'https://%')
    );

    CREATE INDEX IX_Destinations_Category
        ON dbo.Destinations (status, category, sort_order, destination_id);
    CREATE INDEX IX_Destinations_Featured
        ON dbo.Destinations (status, is_featured, sort_order, destination_id);
END;

IF OBJECT_ID(N'dbo.DestinationImages', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DestinationImages (
        photo_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_DestinationImages PRIMARY KEY,
        destination_id INT NOT NULL CONSTRAINT FK_DestinationImages_Destination
            REFERENCES dbo.Destinations(destination_id),
        asset_name VARCHAR(80) COLLATE Latin1_General_100_BIN2 NOT NULL,
        is_uploaded BIT NOT NULL,
        alt NVARCHAR(180) NOT NULL,
        caption NVARCHAR(260) NULL,
        is_illustration BIT NOT NULL CONSTRAINT DF_DestinationImages_Illustration DEFAULT (0),
        sort_order INT NOT NULL CONSTRAINT DF_DestinationImages_Order DEFAULT (50),
        selected BIT NOT NULL CONSTRAINT DF_DestinationImages_Selected DEFAULT (1),
        published BIT NOT NULL CONSTRAINT DF_DestinationImages_Published DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_DestinationImages_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_DestinationImages_Order CHECK (sort_order BETWEEN 0 AND 10000),
        CONSTRAINT CK_DestinationImages_Asset CHECK (asset_name NOT LIKE '%[^a-z0-9.-]%'
            AND asset_name NOT LIKE '%..%' AND
            ((is_uploaded = 0 AND asset_name LIKE '%.webp') OR
             (is_uploaded = 1 AND (asset_name LIKE '%.jpg' OR asset_name LIKE '%.png')))),
        CONSTRAINT UQ_DestinationImages_Destination_Photo UNIQUE (destination_id, photo_id)
    );

    CREATE INDEX IX_DestinationImages_Album
        ON dbo.DestinationImages (destination_id, published, sort_order, photo_id);
    CREATE UNIQUE INDEX UX_DestinationImages_Upload
        ON dbo.DestinationImages (asset_name) WHERE is_uploaded = 1;
END;

IF OBJECT_ID(N'dbo.FK_Destinations_Cover', N'F') IS NULL
    ALTER TABLE dbo.Destinations ADD CONSTRAINT FK_Destinations_Cover
        FOREIGN KEY (destination_id, cover_photo_id)
        REFERENCES dbo.DestinationImages(destination_id, photo_id);

IF OBJECT_ID(N'dbo.FK_Destinations_DraftCover', N'F') IS NULL
    ALTER TABLE dbo.Destinations ADD CONSTRAINT FK_Destinations_DraftCover
        FOREIGN KEY (destination_id, draft_cover_id)
        REFERENCES dbo.DestinationImages(destination_id, photo_id);

DECLARE @LandscapeSource NVARCHAR(1500) =
    N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html';
DECLARE @OrchardSource NVARCHAR(1500) =
    N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html';
DECLARE @CraftSource NVARCHAR(1500) =
    N'https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html';

DECLARE @NewDestinations TABLE (
    destination_id INT PRIMARY KEY,
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL
);
INSERT INTO dbo.Destinations
    (slug, title, category, area, summary, description, source_url, sort_order, is_featured, status)
OUTPUT inserted.destination_id, inserted.slug INTO @NewDestinations
SELECT seed.slug, COALESCE(legacy.title, seed.title), seed.category, seed.area,
       COALESCE(legacy.description, seed.summary), seed.description, seed.source_url, seed.sort_order,
       seed.is_featured, COALESCE(UPPER(legacy.status), 'PUBLISHED')
FROM (VALUES
    ('ho-khuon-than', 'HOME_KHUON_THAN', N'Hồ Khuôn Thần', 'LANDSCAPE', N'Vùng Lục Ngạn',
        N'Một điểm dừng ngắm mặt nước và cảnh đồi xanh khi bạn muốn dành thêm thời gian ngoài vườn vải.',
        N'Hồ Khuôn Thần là một trong những điểm cảnh quan được giới thiệu trong hành trình khám phá Lục Ngạn. Bạn có thể dành thời gian ngắm cảnh ven hồ và ghé thêm vườn cây trong cùng chuyến đi.',
        @LandscapeSource, 10, 1),
    ('ho-cam-son', 'HOME_CAM_SON', N'Hồ Cấm Sơn', 'LANDSCAPE', N'Vùng Lục Ngạn',
        N'Gợi ý cho chuyến đi có thêm thời gian khám phá cảnh quan hồ và các sườn đồi quanh vùng.',
        N'Hồ Cấm Sơn là điểm dừng dành cho người muốn dành thêm thời gian với cảnh quan mặt nước. Có thể kết hợp tham quan hồ với trải nghiệm vườn cây và các điểm đến khác trong vùng.',
        @LandscapeSource, 20, 1),
    ('vuon-vai-luc-ngan', NULL, N'Vườn vải Lục Ngạn', 'ORCHARD', N'Vùng trồng vải Lục Ngạn',
        N'Gợi ý trải nghiệm theo mùa dành cho khách muốn ghé vườn và tìm hiểu công việc nhà vườn.',
        N'Các nhà vườn trong vùng có thể tổ chức trải nghiệm khi có điều kiện đón khách. Hãy xem mục Mùa vải chín và xác nhận với nhà vườn về ngày, lối vào và hoạt động có thể tham gia trước khi đi.',
        @OrchardSource, 30, 1),
    ('lang-nghe-mi-chu', NULL, N'Làng nghề mì Chũ', 'CRAFT', N'Vùng Chũ',
        N'Tìm hiểu nghề làm mì gạo và chọn đặc sản mang về sau chuyến đi.',
        N'Làng nghề mì Chũ là một trong các điểm được giới thiệu trong chương trình khảo sát du lịch vùng cây ăn quả. Khách có thể tìm hiểu thêm sản phẩm mì gạo trong mục Đặc sản và hỏi trước cơ sở về khả năng đón khách.',
        @CraftSource, 40, 0)
) AS seed (slug, legacy_key, title, category, area, summary, description, source_url, sort_order, is_featured)
LEFT JOIN dbo.SiteContents AS legacy ON legacy.content_key = seed.legacy_key
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Destinations AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug = seed.slug COLLATE Latin1_General_100_BIN2
);

INSERT INTO dbo.DestinationImages
    (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
SELECT destination.destination_id, image.asset, 0, image.alt, image.caption, 1, image.sort_order, 1, 1
FROM @NewDestinations AS destination
JOIN (VALUES
    ('ho-khuon-than', 'doi-ho.webp', N'Mặt hồ và các sườn đồi xanh', N'Cảnh quan hồ và vùng đồi', 10),
    ('ho-cam-son', 'doi-ho.webp', N'Mặt nước rộng giữa các triền đồi', N'Cảnh quan vùng hồ', 10),
    ('vuon-vai-luc-ngan', 'vuon-vai.webp', N'Chùm vải chín trên cành', N'Vải chín trong vườn', 10),
    ('vuon-vai-luc-ngan', 'thu-hoach-vai.webp', N'Người làm vườn thu hoạch vải', N'Thu hoạch vải ở nhà vườn', 20),
    ('lang-nghe-mi-chu', 'mi-gao.webp', N'Những bó mì gạo khô trên mẹt tre', N'Mì gạo Chũ', 10)
) AS image (slug, asset, alt, caption, sort_order) ON image.slug COLLATE Latin1_General_100_BIN2 = destination.slug;

COMMIT TRANSACTION;
GO
