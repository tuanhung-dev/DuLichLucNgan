USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy 10_destinations.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.Tours', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Tours (
        tour_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Tours PRIMARY KEY,
        slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_Tours_Slug UNIQUE,
        title NVARCHAR(160) NOT NULL,
        summary NVARCHAR(800) NOT NULL,
        description NVARCHAR(3000) NOT NULL,
        duration_minutes INT NOT NULL,
        min_group INT NOT NULL CONSTRAINT DF_Tours_MinGroup DEFAULT (1),
        max_group INT NULL,
        lychee_only BIT NOT NULL CONSTRAINT DF_Tours_Lychee DEFAULT (0),
        price DECIMAL(14,0) NULL,
        price_unit NVARCHAR(32) NULL,
        price_source_url NVARCHAR(1500) NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_Tours_Status DEFAULT ('DRAFT'),
        revision INT NOT NULL CONSTRAINT DF_Tours_Revision DEFAULT (0),
        draft_content NVARCHAR(MAX) NULL,
        cover_photo_id BIGINT NULL,
        draft_cover_id BIGINT NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Tours_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_Tours_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Tours_Slug CHECK (DATALENGTH(slug) BETWEEN 1 AND 100
            AND slug NOT LIKE '%[^a-z0-9-]%' AND slug NOT LIKE '-%' AND slug NOT LIKE '%-'
            AND slug NOT LIKE '%--%'),
        CONSTRAINT CK_Tours_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT','PUBLISHED','ARCHIVED')),
        CONSTRAINT CK_Tours_Duration CHECK (duration_minutes BETWEEN 1 AND 43200),
        CONSTRAINT CK_Tours_Group CHECK (min_group >= 1 AND (max_group IS NULL OR max_group >= min_group)),
        CONSTRAINT CK_Tours_Price CHECK (
            (price IS NULL AND price_unit IS NULL AND price_source_url IS NULL)
            OR (price IS NOT NULL AND price > 0 AND price_unit IS NOT NULL
                AND price_source_url IS NOT NULL AND price_source_url LIKE N'https://%')),
        CONSTRAINT CK_Tours_Revision CHECK (revision >= 0),
        CONSTRAINT CK_Tours_Draft CHECK (draft_content IS NULL OR ISJSON(draft_content) = 1)
    );
    CREATE INDEX IX_Tours_Catalog ON dbo.Tours (status, lychee_only, tour_id);
END;

IF OBJECT_ID(N'dbo.TourItineraryItems', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourItineraryItems (
        itinerary_item_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_TourItineraryItems PRIMARY KEY,
        tour_id INT NOT NULL CONSTRAINT FK_TourItineraryItems_Tour REFERENCES dbo.Tours(tour_id),
        day_number INT NOT NULL,
        sort_order INT NOT NULL,
        destination_id INT NULL CONSTRAINT FK_TourItineraryItems_Destination REFERENCES dbo.Destinations(destination_id),
        title NVARCHAR(160) NOT NULL,
        note NVARCHAR(800) NULL,
        CONSTRAINT UQ_TourItineraryItems_Order UNIQUE (tour_id, day_number, sort_order),
        CONSTRAINT CK_TourItineraryItems_Day CHECK (day_number BETWEEN 1 AND 30),
        CONSTRAINT CK_TourItineraryItems_Order CHECK (sort_order BETWEEN 1 AND 10000)
    );
    CREATE INDEX IX_TourItineraryItems_Destination ON dbo.TourItineraryItems (destination_id,tour_id);
END;

IF OBJECT_ID(N'dbo.TourImages', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TourImages (
        photo_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_TourImages PRIMARY KEY,
        tour_id INT NOT NULL CONSTRAINT FK_TourImages_Tour REFERENCES dbo.Tours(tour_id),
        asset_name VARCHAR(80) COLLATE Latin1_General_100_BIN2 NOT NULL,
        is_uploaded BIT NOT NULL,
        alt NVARCHAR(180) NOT NULL,
        caption NVARCHAR(260) NULL,
        is_illustration BIT NOT NULL CONSTRAINT DF_TourImages_Illustration DEFAULT (0),
        sort_order INT NOT NULL CONSTRAINT DF_TourImages_Order DEFAULT (50),
        selected BIT NOT NULL CONSTRAINT DF_TourImages_Selected DEFAULT (1),
        published BIT NOT NULL CONSTRAINT DF_TourImages_Published DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_TourImages_CreatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_TourImages_Order CHECK (sort_order BETWEEN 0 AND 10000),
        CONSTRAINT CK_TourImages_Asset CHECK (asset_name NOT LIKE '%[^a-z0-9.-]%'
            AND asset_name NOT LIKE '%..%' AND
            ((is_uploaded = 0 AND asset_name LIKE '%.webp') OR
             (is_uploaded = 1 AND (asset_name LIKE '%.jpg' OR asset_name LIKE '%.png')))),
        CONSTRAINT UQ_TourImages_Tour_Photo UNIQUE (tour_id, photo_id)
    );
    CREATE INDEX IX_TourImages_Album ON dbo.TourImages (tour_id, published, sort_order, photo_id);
    CREATE UNIQUE INDEX UX_TourImages_Upload ON dbo.TourImages (asset_name) WHERE is_uploaded = 1;
END;

IF OBJECT_ID(N'dbo.FK_Tours_Cover', N'F') IS NULL
    ALTER TABLE dbo.Tours ADD CONSTRAINT FK_Tours_Cover
        FOREIGN KEY (tour_id, cover_photo_id) REFERENCES dbo.TourImages(tour_id, photo_id);

IF OBJECT_ID(N'dbo.FK_Tours_DraftCover', N'F') IS NULL
    ALTER TABLE dbo.Tours ADD CONSTRAINT FK_Tours_DraftCover
        FOREIGN KEY (tour_id, draft_cover_id) REFERENCES dbo.TourImages(tour_id, photo_id);

DECLARE @SeedTours TABLE (tour_id INT PRIMARY KEY, slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL);
INSERT INTO dbo.Tours (slug, title, summary, description, duration_minutes, min_group, max_group, lychee_only, status)
OUTPUT inserted.tour_id, inserted.slug INTO @SeedTours
SELECT seed.slug, seed.title, seed.summary, seed.description, seed.minutes, seed.min_group,
       seed.max_group, seed.lychee_only, 'PUBLISHED'
FROM (VALUES
    ('mot-buoi-ghe-vuon-vai', N'Một buổi ghé vườn vải',
     N'Dành một buổi để tìm hiểu nhịp làm việc ở vườn khi đến mùa vải.',
     N'Lịch trình tham khảo cho nhóm nhỏ. Hãy xác nhận với nhà vườn về giờ đón khách và hoạt động có thể tham gia trong ngày.',
     240, 2, 10, 1),
    ('mot-ngay-qua-ho-va-lang-nghe', N'Một ngày qua hồ và làng nghề',
     N'Kết hợp ngắm cảnh hồ với tìm hiểu một sản vật địa phương.',
     N'Lịch trình tham khảo cho một ngày ở Lục Ngạn. Điều chỉnh thời gian giữa các điểm theo điều kiện di chuyển và giờ đón khách đã xác nhận.',
     480, 2, 16, 0)
) AS seed(slug,title,summary,description,minutes,min_group,max_group,lychee_only)
WHERE NOT EXISTS (SELECT 1 FROM dbo.Tours AS t WITH (UPDLOCK,HOLDLOCK)
                  WHERE t.slug = seed.slug COLLATE Latin1_General_100_BIN2)
  AND (
      (seed.lychee_only = 1 AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'vuon-vai-luc-ngan'))
       OR (seed.lychee_only = 0 AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'ho-khuon-than')
           AND EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'lang-nghe-mi-chu'))
  );

INSERT INTO dbo.TourItineraryItems (tour_id, day_number, sort_order, destination_id, title, note)
SELECT t.tour_id, seed.day_number, seed.sort_order, d.destination_id, seed.title, seed.note
FROM @SeedTours AS t
JOIN (VALUES
    ('mot-buoi-ghe-vuon-vai', 1, 10, 'vuon-vai-luc-ngan', N'Ghé vườn vải',
     N'Tìm hiểu cách chăm cây và khu vực tham quan theo hướng dẫn của nhà vườn.'),
    ('mot-buoi-ghe-vuon-vai', 1, 20, NULL, N'Tìm hiểu cách thu hoạch',
     N'Hỏi trước hoạt động có mở trong ngày và cách chọn quả khi mua mang về.'),
    ('mot-ngay-qua-ho-va-lang-nghe', 1, 10, 'ho-khuon-than', N'Ngắm cảnh ven hồ',
     N'Dành buổi sáng cho cảnh quan hồ và các sườn đồi.'),
    ('mot-ngay-qua-ho-va-lang-nghe', 1, 20, NULL, N'Nghỉ giữa chặng',
     N'Dùng bữa trưa trước khi ghé làng nghề.'),
    ('mot-ngay-qua-ho-va-lang-nghe', 1, 30, 'lang-nghe-mi-chu', N'Tìm hiểu nghề làm mì',
     N'Hỏi cơ sở về thời gian có thể ghé và xem sản phẩm mì gạo.')
) AS seed(slug,day_number,sort_order,destination_slug,title,note)
ON seed.slug COLLATE Latin1_General_100_BIN2 = t.slug
LEFT JOIN dbo.Destinations AS d ON d.slug = seed.destination_slug COLLATE Latin1_General_100_BIN2;

INSERT INTO dbo.TourImages (tour_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
SELECT t.tour_id, seed.asset, 0, seed.alt, seed.caption, 1, seed.sort_order, 1, 1
FROM @SeedTours AS t
JOIN (VALUES
    ('mot-buoi-ghe-vuon-vai', 'vuon-vai.webp', N'Vải chín trên cành', N'Vườn vải', 10),
    ('mot-buoi-ghe-vuon-vai', 'thu-hoach-vai.webp', N'Người làm vườn thu hoạch vải', N'Thu hoạch tại vườn', 20),
    ('mot-ngay-qua-ho-va-lang-nghe', 'doi-ho.webp', N'Mặt hồ bên đồi xanh', N'Cảnh quan vùng hồ', 10),
    ('mot-ngay-qua-ho-va-lang-nghe', 'mi-gao.webp', N'Những bó mì gạo', N'Mì gạo Chũ', 20)
) AS seed(slug,asset,alt,caption,sort_order)
ON seed.slug COLLATE Latin1_General_100_BIN2 = t.slug;

COMMIT TRANSACTION;
GO
