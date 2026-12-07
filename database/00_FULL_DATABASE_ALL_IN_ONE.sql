
/* ========================================================================= */
/* FILE: 01_create_database.sql */
/* ========================================================================= */

SET NOCOUNT ON;
GO

IF DB_ID(N'DuLichLucNgan') IS NULL
BEGIN
    EXEC (N'CREATE DATABASE [DuLichLucNgan];');
END;
GO

USE [DuLichLucNgan];
GO

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    THROW 51020, N'Hãy chọn database DuLichLucNgan trước khi tạo bảng.', 1;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[SiteContents] (
        [content_key] VARCHAR(32) NOT NULL,
        [title] NVARCHAR(160) NOT NULL,
        [description] NVARCHAR(800) NOT NULL,
        [status] VARCHAR(16) NOT NULL CONSTRAINT [DF_SiteContents_Status] DEFAULT ('DRAFT'),
        [created_at] DATETIME2(3) NOT NULL CONSTRAINT [DF_SiteContents_CreatedAt] DEFAULT SYSUTCDATETIME(),
        [updated_at] DATETIME2(3) NOT NULL CONSTRAINT [DF_SiteContents_UpdatedAt] DEFAULT SYSUTCDATETIME(),
        CONSTRAINT [PK_SiteContents] PRIMARY KEY ([content_key]),
        CONSTRAINT [CK_SiteContents_Status] CHECK ([status] IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
    );
END;
GO

GO

/* ========================================================================= */
/* FILE: 02_seed_data.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    THROW 51020, N'Hãy chọn database DuLichLucNgan trước khi thêm dữ liệu mẫu.', 1;
END;

INSERT INTO [dbo].[SiteContents] ([content_key], [title], [description], [status])
SELECT [seed].[content_key], [seed].[title], [seed].[description], 'PUBLISHED'
FROM (VALUES
    ('HOME', N'Khám phá Lục Ngạn – mùa vải chín',
        N'Trải nghiệm mùa quả ngọt, khám phá vẻ đẹp thiên nhiên và thưởng thức đặc sản vùng đất Lục Ngạn.'),
    ('SEASON', N'Trải nghiệm mùa vải chín',
        N'Một chuyến đi miệt vườn với những tán cây xanh, chùm vải chín và câu chuyện từ người trồng vải.'),
    ('SPECIALTIES', N'Đặc sản Lục Ngạn',
        N'Tìm hiểu vải thiều, mì Chũ và những hương vị bạn có thể khám phá trong chuyến đi.'),
    ('ABOUT', N'Du lịch Lục Ngạn',
        N'Tìm hiểu vùng đất Lục Ngạn qua mùa vải chín, trải nghiệm miệt vườn và đặc sản địa phương.')
) AS [seed] ([content_key], [title], [description])
WHERE NOT EXISTS (
    SELECT 1
    FROM [dbo].[SiteContents] AS [existing] WITH (UPDLOCK, HOLDLOCK)
    WHERE [existing].[content_key] = [seed].[content_key]
);
GO

GO

/* ========================================================================= */
/* FILE: 04_homepage_content.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan trước khi nạp nội dung trang chủ.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy file 01_create_database.sql để tạo dbo.SiteContents trước.', 16, 1);
    RETURN;
END;

INSERT INTO [dbo].[SiteContents] ([content_key], [title], [description], [status])
SELECT [seed].[content_key], [seed].[title], [seed].[description], 'PUBLISHED'
FROM (VALUES
    ('HOME_KHUON_THAN', N'Hồ Khuôn Thần',
        N'Một điểm dừng ngắm mặt nước và cảnh đồi xanh khi bạn muốn dành thêm thời gian ngoài vườn vải.'),
    ('HOME_CAM_SON', N'Hồ Cấm Sơn',
        N'Gợi ý cho chuyến đi có thêm thời gian khám phá cảnh quan hồ và các sườn đồi quanh vùng.'),
    ('HOME_LYCHEE', N'Vải thiều',
        N'Thưởng thức vải tươi tại vườn khi có hoạt động trải nghiệm. Nếu muốn mua mang về, hãy hỏi nhà vườn cách chọn và bảo quản quả.'),
    ('HOME_MI_CHU', N'Mì Chũ',
        N'Món mì gạo khô gắn với nghề làm mì ở vùng Chũ. Có thể mua mang về để nấu món nước hoặc làm mì xào.'),
    ('HOME_HALF_DAY', N'Ghé vườn vải trong nửa ngày',
        N'Dành buổi sáng để tham quan vườn, tìm hiểu cách thu hoạch và thưởng thức vải khi nhà vườn có tổ chức. Dành thời gian cuối buổi để chọn đặc sản mang về.'),
    ('HOME_FULL_DAY', N'Một ngày từ vườn vải đến ven hồ',
        N'Bắt đầu ở vườn vải, dùng bữa trưa với món địa phương, rồi chọn một điểm dừng ngắm hồ vào buổi chiều nếu thời tiết và đường đi phù hợp.'),
    ('HOME_GUIDE_ORCHARD', N'Hỏi gì trước khi đến vườn?',
        N'Xác nhận giờ đón khách, tình trạng thu hoạch, chi phí trải nghiệm và lối đi vào vườn. Hỏi trước xem có thể tự hái vải hay cần người hướng dẫn.'),
    ('HOME_GUIDE_GIFTS', N'Chọn đặc sản mang về',
        N'Hỏi thời điểm hái và cách giữ vải tươi trên đường về. Với mì Chũ đóng gói, kiểm tra ngày sản xuất, hạn dùng và hướng dẫn bảo quản.')
) AS [seed] ([content_key], [title], [description])
WHERE NOT EXISTS (
    SELECT 1
    FROM [dbo].[SiteContents] AS [existing] WITH (UPDLOCK, HOLDLOCK)
    WHERE [existing].[content_key] = [seed].[content_key]
);
GO

GO

/* ========================================================================= */
/* FILE: 05_season.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 06_specialties.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan trước khi nâng cấp đặc sản.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;
IF OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Specialties (
        specialty_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Specialties PRIMARY KEY,
        slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_Specialties_Slug UNIQUE,
        title NVARCHAR(180) NOT NULL,
        category VARCHAR(16) NOT NULL,
        origin NVARCHAR(220) NOT NULL,
        summary NVARCHAR(400) NOT NULL,
        description NVARCHAR(2000) NOT NULL,
        image_file VARCHAR(69) NULL,
        source_url NVARCHAR(1500) NULL,
        reference_price DECIMAL(12,0) NULL,
        price_unit NVARCHAR(32) NULL,
        price_source_url NVARCHAR(1500) NULL,
        status VARCHAR(16) NOT NULL CONSTRAINT DF_Specialties_Status DEFAULT ('DRAFT'),
        sort_order INT NOT NULL CONSTRAINT DF_Specialties_SortOrder DEFAULT (0),
        created_at DATETIME2(3) NOT NULL CONSTRAINT DF_Specialties_CreatedAt DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_Specialties_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_Specialties_Category CHECK (category COLLATE Latin1_General_100_BIN2 IN ('FRUIT','NOODLES','HONEY')),
        CONSTRAINT CK_Specialties_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT','PUBLISHED','ARCHIVED')),
        CONSTRAINT CK_Specialties_Slug CHECK (LEN(slug) > 0 AND slug NOT LIKE '%[^a-z0-9-]%'),
        CONSTRAINT CK_Specialties_ReferencePrice CHECK (
            reference_price IS NULL OR (
                reference_price > 0 AND price_unit IS NOT NULL AND LEN(LTRIM(price_unit)) > 0
                AND price_source_url IS NOT NULL AND price_source_url LIKE N'https://%'
            )
        )
    );
END;

INSERT INTO dbo.Specialties (slug,title,category,origin,summary,description,image_file,source_url,status,sort_order)
SELECT seed.slug,seed.title,seed.category,seed.origin,seed.summary,seed.description,seed.image_file,seed.source_url,'PUBLISHED',seed.sort_order
FROM (VALUES
    ('vai-thieu',N'Vải thiều Lục Ngạn','FRUIT',N'Vùng trồng vải thiều Lục Ngạn',
        N'Quả vải chín có vỏ đỏ, cùi trắng và vị ngọt. Có thể thưởng thức vải tươi trong chuyến ghé vườn.',
        N'Khi chọn vải mang về, hỏi người bán về thời điểm thu hoạch và cách giữ quả tươi. Nếu muốn hái hoặc ăn thử tại vườn, hãy hỏi nhà vườn về các hoạt động đang mở trong ngày.',
        'ro-vai.webp',N'https://txng.bacgiang.gov.vn/Portal/ChiTietSanPham?dn=2209&id=4042&loai=159',10),
    ('mi-chu',N'Mì Chũ','NOODLES',N'Làng nghề làm mì gạo ở vùng Chũ',
        N'Mì làm từ gạo, dạng sợi khô. Mì có thể chế biến thành món nước hoặc món xào.',
        N'Nếu mua về làm quà, xem thành phần, ngày sản xuất và hạn dùng trên bao bì. Chế biến theo hướng dẫn của nhà sản xuất để sợi mì giữ được độ dai phù hợp.',
        'mi-gao.webp',N'https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301',20),
    ('mat-ong',N'Mật ong','HONEY',N'Sản vật địa phương tại vùng Lục Ngạn',
        N'Mật ong là một trong các sản vật địa phương có thể tìm mua khi ghé Lục Ngạn.',
        N'Khi chọn mật ong, kiểm tra thông tin nơi sản xuất và nguồn hoa nếu có ghi trên nhãn. Đọc hướng dẫn bảo quản của từng sản phẩm trước khi mua mang về.',
        'mat-ong.webp',N'https://nhiemvukhcn.bacgiang.gov.vn/sites/default/files/2025-03/025178008614.1.004460.2.18.BAOCAOKETQUANUNGDAO_signed.pdf',30),
    ('cam-luc-ngan',N'Cam Lục Ngạn','FRUIT',N'Vùng trồng cam Lục Ngạn',
        N'Cam là một trong các loại trái cây địa phương có thể tìm hiểu khi lên kế hoạch tham quan vườn.',
        N'Hỏi nhà vườn về giống cam đang thu hoạch, vị và thời điểm có thể ghé mua. Nếu mua để đi xa, chọn quả nguyên vẹn và đóng gói để hạn chế dập.',
        'cam.webp',N'https://nhiemvukhcn.bacgiang.gov.vn/sites/default/files/2025-03/025178008614.1.004460.2.18.BAOCAOKETQUANUNGDAO_signed.pdf',40)
) AS seed (slug,title,category,origin,summary,description,image_file,source_url,sort_order)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Specialties AS existing WITH (UPDLOCK, HOLDLOCK) WHERE existing.slug = seed.slug
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 07_season_editor.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 08_specialty_admin.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.Specialties', N'U') IS NULL OR OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy 06_specialties.sql và 07_season_editor.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF COL_LENGTH(N'dbo.Specialties', N'image_key') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD image_key VARCHAR(100) NULL;
END;

IF COL_LENGTH(N'dbo.Specialties', N'revision') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD revision INT NOT NULL CONSTRAINT DF_Specialties_Revision DEFAULT (0);
END;

IF COL_LENGTH(N'dbo.Specialties', N'is_featured') IS NULL
BEGIN
    ALTER TABLE dbo.Specialties ADD is_featured BIT NOT NULL CONSTRAINT DF_Specialties_Featured DEFAULT (0);
    EXEC sys.sp_executesql N'UPDATE dbo.Specialties SET is_featured = 1 WHERE slug IN (''vai-thieu'', ''mi-chu'');';
END;

IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE object_id = OBJECT_ID(N'dbo.Specialties') AND name = N'IX_Specialties_StatusSort')
BEGIN
    CREATE INDEX IX_Specialties_StatusSort ON dbo.Specialties (status, sort_order, specialty_id);
END;

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 09_about_content.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
BEGIN
    RAISERROR(N'Hãy chọn database DuLichLucNgan.', 16, 1);
    RETURN;
END;

IF OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Cần chạy 01_create_database.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.title, seed.description, 'PUBLISHED'
FROM (VALUES
    ('ABOUT', N'Du lịch Lục Ngạn',
        N'Tìm hiểu vùng đất Lục Ngạn qua mùa vải chín, trải nghiệm miệt vườn và đặc sản địa phương.'),
    ('ABOUT_LANDSCAPE', N'Giữa đồi vườn và mặt hồ',
        N'Cảnh quan Lục Ngạn thay đổi từ những đồi cây ăn quả đến mặt nước rộng của hồ Khuôn Thần và hồ Cấm Sơn. Với người thích thiên nhiên, chuyến ghé vườn có thể kết hợp một điểm dừng ven hồ để nhìn vùng đất này từ một góc khác.'),
    ('ABOUT_CULTURE', N'Từ câu hát đến nghề làm mì',
        N'Sloong hao là một trong những làn điệu dân ca được gìn giữ ở vùng Lục Ngạn. Nghề làm mì gạo Chũ cũng kể câu chuyện về đời sống địa phương, từ cách làm sợi mì đến những sản phẩm du khách có thể tìm hiểu khi ghé làng nghề.'),
    ('ABOUT_LYCHEE', N'Cây vải và nhịp sống nhà vườn',
        N'Mùa vải gắn với công việc của nhà vườn, từ chăm cây đến hái, phân loại và đưa quả ra thị trường. Khi vải chín, các hoạt động tham quan và thưởng thức tại vườn giúp du khách hiểu thêm về công việc phía sau từng chùm quả.')
) AS seed (content_key, title, description)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 10_destinations.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 11_tours.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 12_bookings.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 13_admin_workspace.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 14_editorial_content.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR COL_LENGTH(N'dbo.Users', N'revision') IS NULL
    OR OBJECT_ID(N'dbo.SeasonDrafts', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nâng cấp đến 13_admin_workspace.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.Articles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Articles (
        entry_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Articles PRIMARY KEY,
        slug VARCHAR(140) NOT NULL CONSTRAINT UQ_Articles_Slug UNIQUE,
        title NVARCHAR(160) NOT NULL,
        topic VARCHAR(16) NOT NULL,
        summary NVARCHAR(450) NOT NULL,
        body NVARCHAR(MAX) NOT NULL,
        image_key VARCHAR(48) NULL,
        static_image VARCHAR(64) NULL,
        image_alt NVARCHAR(200) NOT NULL,
        image_credit NVARCHAR(200) NOT NULL,
        featured BIT NOT NULL,
        sort_order INT NOT NULL,
        status VARCHAR(12) NOT NULL,
        draft_payload NVARCHAR(MAX) NULL,
        revision INT NOT NULL CONSTRAINT DF_Articles_Revision DEFAULT (0),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_Articles_Updated DEFAULT SYSUTCDATETIME(),
        published_at DATETIME2(3) NULL,
        CONSTRAINT CK_Articles_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
        CONSTRAINT CK_Articles_Topic CHECK (topic COLLATE Latin1_General_100_BIN2 IN ('SEASON', 'GUIDE', 'NEWS')),
        CONSTRAINT CK_Articles_Revision CHECK (revision >= 0 AND sort_order BETWEEN 0 AND 9999),
        CONSTRAINT CK_Articles_Draft CHECK (draft_payload IS NULL OR ISJSON(draft_payload) = 1),
        CONSTRAINT CK_Articles_PublishedAt CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL),
        CONSTRAINT CK_Articles_Image CHECK (
            (image_key IS NOT NULL AND static_image IS NULL) OR (image_key IS NULL AND static_image IS NOT NULL)
        )
    );

    CREATE INDEX IX_Articles_Publication ON dbo.Articles (status, published_at DESC, entry_id DESC);
END;

INSERT INTO dbo.Articles (slug, topic, title, summary, body, static_image, image_alt,
                         image_credit, featured, sort_order, status, published_at)
SELECT seed.slug, seed.topic, seed.title, seed.summary, seed.body,
       seed.static_image, seed.image_alt, N'Ảnh minh họa của dự án', seed.featured, seed.sort_order, 'PUBLISHED',
       SYSUTCDATETIME()
FROM (VALUES
    ('chuan-bi-chuyen-tham-vuon-vai', 'SEASON', N'Chuẩn bị cho chuyến thăm vườn vải',
        N'Những câu hỏi nên gửi nhà vườn trước khi chọn ngày đi và chuẩn bị cho cả nhóm.',
        N'Trước khi đi, hỏi nhà vườn về ngày có thể đón khách, tình trạng thu hoạch và hoạt động nào đang mở. Nếu đi cùng trẻ nhỏ hoặc người lớn tuổi, hỏi thêm về lối đi trong vườn và chỗ nghỉ.

Chuẩn bị giày dễ đi, mũ và nước uống. Khi tới vườn, nghe hướng dẫn trước khi hái quả hoặc chụp ảnh. Thống nhất với người phụ trách về nơi tập trung và thời gian ra về.

Xem trang Mùa vải chín để kiểm tra thông tin đang được công bố. Bạn có thể gửi thời gian dự kiến và số khách qua biểu mẫu đăng ký tham quan.',
        'thu-hoach-vai.webp', N'Người hái vải mang giỏ tre trong vườn', 1, 10),
    ('chuan-bi-cho-chuyen-di-trong-ngay', 'GUIDE', N'Gợi ý chuẩn bị cho chuyến đi trong ngày',
        N'Chọn điểm dừng, sắp xếp thời gian di chuyển và dành một khoảng nghỉ cho cả nhóm.',
        N'Chọn trước địa điểm chính rồi tính thời gian tới đó và quay về. Nếu kế hoạch có nhiều điểm dừng, dành một khoảng dự phòng để đổi thứ tự khi cần.

Hỏi nơi tiếp đón về chỗ đỗ xe và khoảng cách phải đi bộ. Mang theo nước, đồ chống nắng và túi đựng rác cá nhân. Nếu trời mưa, kiểm tra lại điều kiện đường vào trước khi khởi hành.

Danh sách Địa điểm và Tour trên website giúp bạn chọn phương án phù hợp với quỹ thời gian và số người.',
        'doi-ho.webp', N'Mặt hồ giữa các triền đồi xanh', 1, 20),
    ('chon-dac-san-lam-qua', 'GUIDE', N'Chọn đặc sản mang về làm quà',
        N'Cách chọn vải tươi và đọc thông tin bao bì khi mua mì gạo hoặc mật ong.',
        N'Với trái cây tươi, hỏi người bán về thời điểm thu hoạch và cách đóng gói phù hợp cho quãng đường về. Đặt giỏ ở vị trí thoáng và tránh để hành lý nặng đè lên quả.

Với mì gạo hoặc mật ong đóng gói, xem nơi sản xuất, hạn dùng và cách bảo quản ghi trên nhãn. Nếu mua để tặng, ghi lại cách dùng hoặc thông tin liên hệ của người bán để người nhận tiện tra cứu.

Xem danh mục Đặc sản để chọn những món bạn muốn tìm hiểu trong chuyến đi.',
        'mi-gao.webp', N'Mì gạo khô trên mẹt tre', 1, 30)
) AS seed (slug, topic, title, summary, body, static_image, image_alt, featured, sort_order)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK) WHERE target.slug = seed.slug
);

IF OBJECT_ID(N'dbo.GalleryImages', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.GalleryImages (
        entry_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_GalleryImages PRIMARY KEY,
        slug VARCHAR(140) NOT NULL CONSTRAINT UQ_GalleryImages_Slug UNIQUE,
        title NVARCHAR(160) NOT NULL,
        topic VARCHAR(16) NOT NULL,
        summary NVARCHAR(450) NOT NULL,
        body NVARCHAR(MAX) NOT NULL,
        image_key VARCHAR(48) NULL,
        static_image VARCHAR(64) NULL,
        image_alt NVARCHAR(200) NOT NULL,
        image_credit NVARCHAR(200) NOT NULL,
        featured BIT NOT NULL,
        sort_order INT NOT NULL,
        status VARCHAR(12) NOT NULL,
        draft_payload NVARCHAR(MAX) NULL,
        revision INT NOT NULL CONSTRAINT DF_GalleryImages_Revision DEFAULT (0),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_GalleryImages_Updated DEFAULT SYSUTCDATETIME(),
        published_at DATETIME2(3) NULL,
        CONSTRAINT CK_GalleryImages_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
        CONSTRAINT CK_GalleryImages_Topic CHECK (topic COLLATE Latin1_General_100_BIN2 IN ('SEASON', 'LANDSCAPE', 'SPECIALTY')),
        CONSTRAINT CK_GalleryImages_Revision CHECK (revision >= 0 AND sort_order BETWEEN 0 AND 9999),
        CONSTRAINT CK_GalleryImages_Draft CHECK (draft_payload IS NULL OR ISJSON(draft_payload) = 1),
        CONSTRAINT CK_GalleryImages_PublishedAt CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL),
        CONSTRAINT CK_GalleryImages_Image CHECK (
            (image_key IS NOT NULL AND static_image IS NULL) OR (image_key IS NULL AND static_image IS NOT NULL)
        )
    );

    CREATE INDEX IX_GalleryImages_Publication ON dbo.GalleryImages (status, published_at DESC, entry_id DESC);
END;

INSERT INTO dbo.GalleryImages (slug, topic, title, summary, body, static_image, image_alt,
                         image_credit, featured, sort_order, status, published_at)
SELECT seed.slug, seed.topic, seed.title, seed.summary, seed.body,
       seed.static_image, seed.image_alt, N'Ảnh minh họa của dự án', seed.featured, seed.sort_order, 'PUBLISHED',
       SYSUTCDATETIME()
FROM (VALUES
    ('vuon-vai-vao-mua', 'SEASON', N'Vườn vải vào mùa',
        N'Những chùm vải chín đỏ giữa tán lá xanh.',
        N'',
        'vuon-vai.webp', N'Chùm vải đỏ trên tán cây trong vườn', 1, 10),
    ('mat-ho-giua-doi', 'LANDSCAPE', N'Mặt hồ giữa đồi',
        N'Mặt hồ phẳng lặng, bao quanh là các triền đồi.',
        N'',
        'doi-ho.webp', N'Mặt hồ giữa các triền đồi xanh', 1, 20),
    ('mi-gao-tren-met-tre', 'SPECIALTY', N'Mì gạo trên mẹt tre',
        N'Mì gạo khô được xếp thành từng bó.',
        N'',
        'mi-gao.webp', N'Sợi mì gạo khô xếp thành bó trên mẹt tre', 1, 30),
    ('ro-vai-tuoi', 'SPECIALTY', N'Rổ vải tươi',
        N'Vải tươi được đặt trong một rổ tre.',
        N'',
        'ro-vai.webp', N'Quả vải đỏ tươi đựng trong rổ tre', 0, 40)
) AS seed (slug, topic, title, summary, body, static_image, image_alt, featured, sort_order)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.GalleryImages AS target WITH (UPDLOCK, HOLDLOCK) WHERE target.slug = seed.slug
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 15_season_guide.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
    OR OBJECT_ID(N'dbo.SeasonDrafts', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script khởi tạo đến 07_season_editor.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.title, seed.description, 'PUBLISHED'
FROM (VALUES
    ('SEASON_WINDOW_OVERVIEW', N'Khung thu hoạch thường từ tháng 5 đến tháng 7',
        N'Cổng thông tin du lịch Bắc Ninh giới thiệu khoảng tháng 5–7 dương lịch là mùa thu hoạch vải ở vùng Lục Ngạn. Trong khoảng này, từng giống và từng vườn có thể chín lệch nhau. Khi dự định ghé vườn, xem lịch công bố ở đầu trang và hỏi nhà vườn xem khu vực nào đang có quả chín.'),
    ('SEASON_EARLY_FRUIT', N'Nhận biết đợt vải chín sớm',
        N'Vải chín sớm được thu hái trước đợt vải thiều chính vụ. Vải U hồng là một giống được ghi nhận đang thu hoạch tại xã Lục Ngạn đầu tháng 6/2026. Nếu bạn muốn thử nhiều loại, hỏi tên giống, thời điểm cắt và xem nhà vườn có phục vụ nếm thử trong ngày hay không.'),
    ('SEASON_MAIN_CROP', N'Ghé vườn trong đợt chính vụ',
        N'Vải thiều chính vụ là đợt đến sau nhóm vải chín sớm. Để thấy chùm quả trên cây, hãy hỏi vườn còn khu đang thu hái hay đã chuyển sang phân loại và đóng hàng. Nếu muốn mua nhiều, trao đổi trước số lượng và cách đóng gói để nhà vườn chuẩn bị.'),
    ('SEASON_PLAN_BY_ORCHARD', N'Chốt ngày theo lịch đón khách của vườn',
        N'Lịch mùa vụ cho biết khoảng thời gian trái chín. Giờ đón khách, khu vực tham quan và hoạt động trải nghiệm do từng nhà vườn sắp xếp. Khi liên hệ, cho biết ngày dự định ghé và số người, rồi xin định vị cổng vào cùng số liên lạc dùng trong ngày đi.'),
    ('SEASON_LYCHEE_HISTORY', N'Cây vải bén rễ qua nhiều thế hệ',
        N'Tài liệu của Cục Sở hữu trí tuệ ghi nhận cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và phát triển mạnh từ đầu thập niên 1990. Ghé vườn là dịp hỏi gia đình đã trồng vải bao lâu, chăm cây thế nào sau vụ và vì sao các hàng cây được bố trí theo sườn đồi.'),
    ('SEASON_LYCHEE_TERRAIN', N'Điều kiện ở những vườn đồi',
        N'Hồ sơ chỉ dẫn địa lý tại Nhật Bản mô tả vải Lục Ngạn được trồng trên địa hình đồi với đất có nhiều sỏi. Điều kiện này giúp nhà vườn điều tiết lượng nước đưa vào cây. Khi đi theo các lối giữa hàng vải, bạn có thể quan sát cách nhà vườn bố trí đường nước và chăm từng khoảnh đồi.'),
    ('SEASON_LYCHEE_PROFILE', N'Hương vị của trái vải chín',
        N'Hồ sơ do Bộ Nông Lâm Ngư nghiệp Nhật Bản công bố nhấn mạnh độ ngọt và kích thước quả trong mô tả vải thiều Lục Ngạn. Nếu có trải nghiệm nếm tại vườn, hãy thử quả vừa cắt và hỏi người trồng về giống, độ chín và cách họ chọn chùm để thu hái.'),
    ('SEASON_GI_RECOGNITION', N'Tên gọi Vải thiều Lục Ngạn',
        N'Vải thiều Lục Ngạn được cấp chứng nhận chỉ dẫn địa lý tại Việt Nam năm 2008. Bộ Nông Lâm Ngư nghiệp Nhật Bản ghi nhận sản phẩm với số đăng ký 107 ngày 12/3/2021. Khi tìm hiểu xuất xứ, có thể xem thông tin nhà sản xuất, vùng trồng và lô hàng ghi trên bao bì nếu có.'),
    ('SEASON_ORCHARD_STANDARDS', N'Nhà vườn chuẩn bị cho thị trường',
        N'Một số nhà vườn và hợp tác xã ở vùng vải áp dụng VietGAP hoặc GlobalGAP. Trong kế hoạch niên vụ 2026, xã Lục Ngạn cũng đề cập việc kiểm tra mã số vùng trồng, cơ sở đóng gói và truy xuất nguồn gốc. Nếu quan tâm đến chứng nhận, hỏi trực tiếp cơ sở về phạm vi áp dụng của lô vải đang bán.'),
    ('SEASON_ADDRESS_NOTE', N'Tra địa chỉ theo tên hiện hành',
        N'Nhiều hồ sơ và bài du lịch trước đây dùng tên huyện Lục Ngạn, tỉnh Bắc Giang. Xã Lục Ngạn hiện thuộc tỉnh Bắc Ninh, được thành lập năm 2025 từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền. Khi lưu bản đồ, dùng địa chỉ hiện hành và ghim chính xác của nhà vườn hoặc điểm đến.'),
    ('SEASON_HARVEST_MORNING', N'Theo nhịp thu hái của nhà vườn',
        N'Ghi nhận đầu vụ 2026 của cơ quan khuyến nông Bắc Ninh cho thấy việc hái, chở và cân vải nhộn nhịp từ sáng sớm. Nếu vườn có lịch hướng dẫn, có thể dành thời gian quan sát cách cắt chùm, lựa quả và xếp vào giỏ. Hỏi giờ đón khách trước khi lên lịch đi sớm.'),
    ('SEASON_MARKET_ORCHARD', N'Từ tham quan đến chọn vải tại vườn',
        N'Cổng du lịch Bắc Ninh ghi nhận mô hình nhà vườn, hợp tác xã và đơn vị lữ hành cùng tổ chức thăm vườn mùa quả chín. Khi muốn mua tại chỗ, hỏi giá theo cân, cách tính phần cành, hình thức đóng gói và giờ nhận hàng. Các hoạt động, mức phí và cách mua được xác nhận trực tiếp với nơi đón khách.'),
    ('SEASON_VISIT_CHECKLIST', N'Thông tin nên hỏi trước khi đi',
        N'Xác nhận giờ đón, cổng vào, nơi đỗ xe, khoảng đi bộ và các khoản phí nếu có. Hỏi riêng việc hái thử, nếm quả, chụp ảnh và mua vải. Mang giày dễ đi, nước uống và đồ che nắng. Nếu trời mưa, liên hệ lại với vườn để chọn lối vào hoặc đổi buổi khi cần.'),
    ('SEASON_GROUP_ACCESS', N'Chọn vườn phù hợp với cả nhóm',
        N'Nếu đi cùng trẻ nhỏ hoặc người lớn tuổi, hỏi trước vườn có đường bằng, đoạn dốc, chỗ ngồi nghỉ và nhà vệ sinh hay không. Với đoàn lớn, xác nhận nơi đỗ xe và thời lượng tham quan. Dành thời gian di chuyển giữa các điểm và chọn một khu vực chính để cả nhóm dễ di chuyển cùng nhau.'),
    ('SEASON_ORCHARD_ETIQUETTE', N'Tham quan cùng nhịp làm việc của vườn',
        N'Đi theo lối nhà vườn hướng dẫn và dùng dụng cụ do người phụ trách cung cấp nếu có hoạt động hái vải. Xin phép trước khi chụp người làm vườn. Ưu tiên các lối đi bên cạnh khu cân và đóng hàng để người thu hoạch có chỗ làm việc, rồi mang rác cá nhân ra khỏi vườn.'),
    ('SEASON_STOP_BAU_TIEN', N'Bầu Tiên và không gian vườn quả',
        N'Điểm sinh thái Bầu Tiên từng được giới thiệu trong tuyến du lịch vùng cây ăn quả, với cảnh quan vườn và hồ. Bạn có thể tìm hiểu nơi này khi muốn ghép một buổi ghé vườn với thời gian dạo chơi. Hỏi điểm đón khách về loại quả đang vào mùa, khu tham quan và giờ mở cửa ngày dự định đến.'),
    ('SEASON_STOP_KHUON_THAN', N'Từ vườn vải đến hồ Khuôn Thần',
        N'Cổng du lịch giới thiệu tuyến kết hợp vườn vải với hồ Khuôn Thần và chùa Am Vãi. Sau buổi ghé vườn, có thể dành một điểm dừng để ngắm mặt nước và sườn đồi. Kiểm tra điểm vào, nơi đỗ xe và thời gian di chuyển để sắp xếp thứ tự ghé hợp lý.'),
    ('SEASON_STOP_CAM_SON', N'Dành thêm thời gian cho hồ Cấm Sơn',
        N'Hồ Cấm Sơn xuất hiện trong các tuyến được giới thiệu cùng trải nghiệm vườn cây. Nếu muốn ghé hồ, dành một phần riêng trong lịch trình và xem trước lối tiếp cận từ vườn đã chọn. Khi quan tâm đến dịch vụ trên mặt nước, hỏi đơn vị đón khách về hoạt động đang mở và điều kiện trong ngày.'),
    ('SEASON_STOP_MI_CHU', N'Kết hợp vùng vải với làng nghề mì Chũ',
        N'Làng nghề mì Chũ nằm trong tuyến khảo sát du lịch vùng cây ăn quả của tỉnh. Sau khi ghé vườn vải, khách có thể tìm hiểu cách làm mì gạo và chọn một món khô mang về. Nếu muốn xem làm mì tại chỗ, hẹn trước với cơ sở để chọn thời điểm phù hợp.'),
    ('SEASON_STOP_HERITAGE', N'Xen một điểm dừng văn hóa',
        N'Các tuyến được cổng du lịch giới thiệu từng kết hợp hái vải với Đền Hả và làng nghề mì Chũ, hoặc với Chùa Am Vãi trên tuyến ghé hồ Khuôn Thần. Chọn một điểm phù hợp với thời gian của đoàn và kiểm tra đường đi, giờ tiếp khách trước khi xuất phát.'),
    ('SEASON_FRESH_SELECTION', N'Nhìn vỏ quả và hỏi thời điểm cắt',
        N'Chọn quả còn nguyên vỏ, tránh quả nứt hoặc dập và hỏi thời điểm cắt chùm. Màu sắc có thể khác giữa các giống. Khi nhà vườn cho thử, nếm một quả sẽ giúp bạn chọn vị hợp khẩu vị. Rửa quả với nước sạch trước khi bóc vỏ và bỏ hạt khi ăn.'),
    ('SEASON_READ_LABEL', N'Đối chiếu thông tin trên bao bì',
        N'Với vải đóng hộp hoặc dán tem, xem tên cơ sở, địa chỉ sản xuất, ngày đóng gói và hướng dẫn bảo quản nếu có. Nếu bao bì có mã truy xuất, mở mã và đối chiếu thông tin lô hàng với nhãn đang cầm. Giữ nhãn hoặc thông tin liên hệ khi mua để biếu hoặc gửi đi xa.'),
    ('SEASON_CARRY_HOME', N'Giữ vải tươi trên đường về',
        N'Hỏi nhà vườn cách đóng gói theo thời gian di chuyển. Đặt hộp ở vị trí mát, tránh nắng trực tiếp và tránh để hành lý nặng đè lên quả. Khi về, giữ phần vải chưa dùng ở nơi mát hoặc trong ngăn mát và ưu tiên thưởng thức sớm để quả giữ được độ tươi.'),
    ('SEASON_LOCAL_GIFTS', N'Quà từ mùa quả và mùa hoa',
        N'Bên cạnh vải tươi, vùng Lục Ngạn có sản phẩm vải thiều sấy khô được giới thiệu từ Hợp tác xã Phì Điền. Cổng du lịch cũng ghi nhận nghề lấy mật trong mùa hoa vải. Khi chọn vải sấy, mật ong hoặc mì Chũ làm quà, xem tên cơ sở, thành phần và hạn dùng trên nhãn.'),
    ('SEASON_2026_WINDOW', N'Lịch thu hoạch dự kiến ở xã Lục Ngạn năm 2026',
        N'Trong kế hoạch vụ 2026, xã Lục Ngạn dự kiến bắt đầu thu vải sớm khoảng 25/5. Vải chính vụ dự kiến bắt đầu khoảng 10/6 và kéo dài đến cuối tháng 6. Đây là mốc của niên vụ 2026. Lịch cho chuyến đi sắp tới được xem ở phần Khi nào nên đi? trên trang này.'),
    ('SEASON_2026_SCALE', N'Quy mô niên vụ 2026 tại xã Lục Ngạn',
        N'Theo thông tin xã Lục Ngạn công bố ngày 11/6/2026, diện tích vải của xã là 3.320 ha, sản lượng ước khoảng 10.000 tấn. Vải chín sớm chiếm khoảng 1.000 ha với 500 tấn dự kiến. Vải chính vụ chiếm khoảng 2.320 ha với 9.500 tấn dự kiến. Phạm vi số liệu là xã Lục Ngạn.'),
    ('SEASON_2026_GARDENS', N'143 vườn vải đẹp được công nhận trong đợt đầu',
        N'Theo Quyết định 1165/QĐ-UBND được Cổng thông tin tỉnh Bắc Ninh đăng, đợt đầu năm 2026 có 143 vườn vải đẹp được công nhận tại 15 xã, phường của tỉnh. Danh sách năm 2026 giúp tìm hiểu các vùng trồng. Hãy liên hệ trực tiếp nơi muốn ghé để kiểm tra việc đón khách.'),
    ('SEASON_2026_TOURISM', N'Hoạt động quảng bá mùa vải tại Bầu Tiên',
        N'Ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh tổ chức hội nghị kết nối và quảng bá du lịch mùa vải thiều tại điểm sinh thái Bầu Tiên. Đây là một dấu mốc của mùa 2026 để tìm hiểu cách nhà vườn, điểm đến và đơn vị du lịch phối hợp giới thiệu trải nghiệm trong vùng.')
) AS seed (content_key, title, description)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SeasonDrafts AS draft WITH (UPDLOCK, HOLDLOCK)
    WHERE draft.content_key = seed.content_key
)
AND NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.content_key = seed.content_key
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 16_editorial_topics.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Articles', N'U') IS NULL
    OR OBJECT_ID(N'dbo.GalleryImages', N'U') IS NULL
BEGIN
    RAISERROR(N'Chạy 14_editorial_content.sql trên database DuLichLucNgan trước khi nạp cẩm nang và thư viện.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

INSERT INTO dbo.Articles (slug, topic, title, summary, body, static_image, image_alt,
                         image_credit, featured, sort_order, status, published_at)
SELECT seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
       N'Ảnh minh họa của dự án', seed.featured, seed.sort_order, 'PUBLISHED', SYSUTCDATETIME()
FROM (VALUES
    ('doc-lich-mua-vai-luc-ngan', 'SEASON', N'Đọc lịch mùa vải trước khi chọn ngày đi',
        N'Cách dùng khung mùa vụ, lịch công bố và thông tin riêng của nhà vườn để chọn buổi ghé phù hợp.',
        N'Cổng du lịch Bắc Ninh giới thiệu mùa thu hoạch ở vùng Lục Ngạn trong khoảng tháng 5 đến tháng 7. Vải chín sớm đến trước đợt chính vụ. Ngày chùm quả đạt độ chín có thể khác giữa các giống và các vườn, vì vậy hãy dùng khoảng tháng này để chọn thời gian dự kiến.

Khi đã có vài ngày phù hợp, mở phần lịch công bố trên trang Mùa vải chín. Liên hệ với vườn bạn muốn ghé và hỏi vườn nào đang có quả chín, giờ đón khách và hoạt động nào mở trong ngày. Hãy nói trước nếu cả nhóm muốn hái thử, chụp ảnh hoặc mua nhiều vải mang về.

Trước khi khởi hành, lưu ghim cổng vào và số liên lạc của nơi đón khách. Với nhóm có trẻ nhỏ hoặc người lớn tuổi, hỏi thêm về đoạn dốc, lối đi và chỗ nghỉ để chọn vườn phù hợp.',
        'vuon-vai.webp', N'Chùm vải chín nổi bật giữa những tán lá xanh', 1, 15),
    ('tu-vuon-vai-den-ho-khuon-than', 'GUIDE', N'Từ vườn vải đến hồ Khuôn Thần trong một ngày',
        N'Một gợi ý dành buổi đầu cho nhà vườn và phần còn lại cho cảnh quan ven hồ.',
        N'Các tuyến du lịch cộng đồng được giới thiệu ở vùng Lục Ngạn từng kết hợp trải nghiệm vườn vải với hồ Khuôn Thần. Khi tự lên lịch trong ngày, hãy chọn vườn làm điểm chính rồi dành thời gian cho một điểm dừng ven hồ.

Ở vườn, dành thời gian nghe giới thiệu, quan sát thu hoạch và hỏi cách chọn vải mang về. Sau buổi ghé, nghỉ ăn trưa trước khi tiếp tục. Nếu muốn mua vải ở cuối hành trình, hỏi nhà vườn về giờ nhận hàng trước khi rời vườn.

Chọn trước lối tiếp cận hồ và nơi đỗ xe phù hợp. Giữ thời gian dự phòng cho đường đi giữa hai điểm. Nếu thời tiết hoặc lối vào thay đổi, có thể rút chuyến đi về một buổi ở vườn và dời phần ngắm hồ sang dịp khác.',
        'doi-ho.webp', N'Ảnh minh họa mặt hồ giữa những triền đồi xanh', 0, 40),
    ('ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon', 'GUIDE', N'Ghé làng nghề mì Chũ sau buổi thăm vườn',
        N'Cách kết hợp một điểm dừng làng nghề với chuyến đi mùa vải và chọn mì gạo làm quà.',
        N'Trong các tuyến trải nghiệm được giới thiệu ở Lục Ngạn, có hành trình kết hợp hái vải với làng nghề mì Chũ. Đây là cách dành thêm thời gian tìm hiểu một sản vật địa phương sau khi thăm vườn.

Nếu muốn gặp người làm mì, liên hệ cơ sở trước để hỏi công đoạn có thể quan sát trong buổi ghé. Chuẩn bị vài câu hỏi về gạo làm mì, cách tạo sợi và cách dùng. Khi cơ sở đang làm việc, hãy đi theo khu vực được hướng dẫn và xin phép trước khi chụp ảnh.

Nếu mua mì khô mang về, xem tên cơ sở, trọng lượng, ngày sản xuất và hướng dẫn chế biến trên bao bì. Có thể chọn gói nhỏ nếu người nhận muốn thử nấu một bữa trước.',
        'mi-gao.webp', N'Những bó mì gạo khô đặt trên mẹt tre', 0, 50),
    ('mot-buoi-theo-nhip-thu-hoach-vai', 'SEASON', N'Một buổi theo nhịp thu hoạch vải',
        N'Gợi ý quan sát những công việc từ cắt chùm, gom giỏ đến cân quả trong chuyến ghé nhà vườn.',
        N'Trong các ghi chép về trải nghiệm mùa vải ở Lục Ngạn, hái quả tại vườn là một phần của hành trình. Khi đặt lịch, hỏi nhà vườn hôm đó có thu hái và sắp xếp cho khách quan sát ở khu nào.

Trong vườn, có thể bắt đầu bằng việc nghe giải thích cách nhận biết chùm đã chín. Sau đó xem người thu hoạch cắt chùm, gom quả và đem cân. Khi gặp khu đóng hàng, quan sát từ chỗ được hướng dẫn để người làm vườn có đủ lối di chuyển.

Nếu được tham gia hái thử, dùng dụng cụ và thao tác theo hướng dẫn của nhà vườn. Khi chụp ảnh, xin phép người có mặt trong khung hình. Dành vài phút cuối buổi để hỏi cách đóng gói theo quãng đường về.',
        'thu-hoach-vai.webp', N'Người làm vườn thu hái vải trên cành', 0, 60),
    ('nhin-lai-quang-ba-mua-vai-2026', 'NEWS', N'Nhìn lại hoạt động quảng bá mùa vải năm 2026',
        N'Một ghi chép về hoạt động kết nối nhà vườn, điểm đến và đơn vị lữ hành tại Bầu Tiên.',
        N'Ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh tổ chức hội nghị xúc tiến du lịch mùa vải tại điểm sinh thái Bầu Tiên. Đại diện các điểm du lịch, doanh nghiệp lữ hành và các đơn vị liên quan tham gia chương trình.

Sự kiện cho thấy một hướng xây dựng chuyến đi quanh mùa quả chín. Một buổi ở vườn có thể kết hợp với hoạt động tìm hiểu thu hoạch, xem cảnh quan hoặc ghé nơi làm đặc sản khi các điểm đón khách có lịch phù hợp.

Để đọc thêm các dữ liệu thuộc năm 2026, mở mục Niên vụ 2026 trong Cẩm nang mùa vải. Khi chọn ngày cho chuyến đi mới, xem lịch công bố và giờ đón của từng điểm.',
        'gioi-thieu-luc-ngan.webp', N'Ảnh minh họa thung lũng vườn cây nhìn từ trên cao', 0, 70)
) AS seed (slug, topic, title, summary, body, static_image, image_alt, featured, sort_order)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK) WHERE target.slug = seed.slug
);

INSERT INTO dbo.GalleryImages (slug, topic, title, summary, body, static_image, image_alt,
                         image_credit, featured, sort_order, status, published_at)
SELECT seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
       N'Ảnh minh họa của dự án', seed.featured, seed.sort_order, 'PUBLISHED', SYSUTCDATETIME()
FROM (VALUES
    ('thu-hoach-vai-tai-vuon', 'SEASON', N'Thu hoạch vải tại vườn',
        N'Một khoảnh khắc thu hái dưới tán cây, khi người làm vườn đưa tay tới chùm quả đã chín.',
        N'',
        'thu-hoach-vai.webp', N'Người làm vườn thu hái vải đỏ trên cành', 0, 15),
    ('thung-lung-vuon-qua', 'LANDSCAPE', N'Thung lũng vườn quả',
        N'Góc nhìn rộng trên các hàng cây ăn quả và triền đồi xanh.',
        N'',
        'gioi-thieu-luc-ngan.webp', N'Những hàng cây ăn quả trải qua thung lũng và sườn đồi', 0, 25),
    ('cam-trong-gio', 'SPECIALTY', N'Cam trong giỏ mây',
        N'Những quả cam chín đặt trong giỏ, gợi một món quà khác từ vùng cây ăn quả.',
        N'',
        'cam.webp', N'Cam chín xếp trong giỏ mây', 0, 50),
    ('mat-ong-ben-hoa', 'SPECIALTY', N'Mật ong bên cành hoa',
        N'Hũ mật màu hổ phách được đặt cạnh hoa trong khung ảnh giới thiệu đặc sản.',
        N'',
        'mat-ong.webp', N'Hũ mật ong màu vàng bên những bông hoa nhỏ', 0, 60)
) AS seed (slug, topic, title, summary, body, static_image, image_alt, featured, sort_order)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.GalleryImages AS target WITH (UPDLOCK, HOLDLOCK) WHERE target.slug = seed.slug
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 17_rich_specialties.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
    OR COL_LENGTH(N'dbo.Specialties', N'revision') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nâng cấp đến 08_specialty_admin.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.CK_Specialties_Category', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Specialties DROP CONSTRAINT CK_Specialties_Category;
END;

ALTER TABLE dbo.Specialties
    ADD CONSTRAINT CK_Specialties_Category CHECK (
        category COLLATE Latin1_General_100_BIN2 IN ('FRUIT', 'PROCESSED', 'NOODLES', 'HONEY', 'CUISINE')
    );

IF COL_LENGTH(N'dbo.Specialties', N'certification') IS NULL
    ALTER TABLE dbo.Specialties ADD certification NVARCHAR(240) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'season_window') IS NULL
    ALTER TABLE dbo.Specialties ADD season_window NVARCHAR(160) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'harvest_months') IS NULL
    ALTER TABLE dbo.Specialties ADD harvest_months VARCHAR(32) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'story') IS NULL
    ALTER TABLE dbo.Specialties ADD story NVARCHAR(2500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'characteristics') IS NULL
    ALTER TABLE dbo.Specialties ADD characteristics NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'process_steps') IS NULL
    ALTER TABLE dbo.Specialties ADD process_steps NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'culinary_uses') IS NULL
    ALTER TABLE dbo.Specialties ADD culinary_uses NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'storage_guide') IS NULL
    ALTER TABLE dbo.Specialties ADD storage_guide NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Specialties', N'related_destination_slug') IS NULL
    ALTER TABLE dbo.Specialties ADD related_destination_slug VARCHAR(100) NULL;

EXEC (N'
UPDATE dbo.Specialties
SET origin = N''Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn – Lục Ngạn'',
    summary = N''Đặc sản biểu tượng của vùng đồi Lục Ngạn: quả tròn đều, vỏ đỏ thẫm, cùi dày trắng ngần và vị ngọt thanh không gắt.'',
    certification = N''Chỉ dẫn địa lý Lục Ngạn · VietGAP / GlobalGAP'',
    season_window = N''Tháng 6 – Tháng 7 (Chính vụ)'',
    harvest_months = ''6,7'',
    story = N''Vải thiều Lục Ngạn phát triển trên nền đất đồi sỏi cơm giàu khoáng chất, đón gió mát và hơi ẩm điều hòa từ hai hồ lớn Cấm Sơn và Khuôn Thần. Nhờ sự chăm chút của người dân bản địa theo quy trình VietGAP, GlobalGAP, quả vải nơi đây nổi tiếng với cùi dày mọng nước, hạt nhỏ, vị ngọt dịu thanh tao và hương thơm đặc trưng hiếm vùng nào sánh kịp.'',
    characteristics = N''Quả chín có hình cầu tròn đều, vỏ chuyển sang đỏ tươi đến đỏ thẫm, gai vỏ phẳng mịn và thưa dần. Khi bóc lớp vỏ mỏng không bị dính cùi, lớp cùi trắng đục, khô ráo, giòn ngọt và rất ít hạt hoặc hạt lép nhỏ.'',
    process_steps = N''Thu hái lúc sáng sớm: Người trồng cắt chùm vải khi sương vừa tan để quả giữ độ tươi lâu nhất.'' + CHAR(10) +
                    N''Chọn lọc tại vườn: Phân loại những chùm quả chín đều, vỏ đỏ tự nhiên và không dập nát.'' + CHAR(10) +
                    N''Bó chùm hoặc đóng hộp: Bó thành từng chùm gọn, cắt bớt lá già để giảm thoát hơi nước khi vận chuyển.'' + CHAR(10) +
                    N''Thưởng thức tươi tại chỗ: Ngon nhất là thưởng thức ngay dưới tán cây hoặc ướp lạnh nhẹ trước khi ăn.'',
    culinary_uses = N''Ngoài ăn tươi trực tiếp, vải thiều Lục Ngạn rất hợp để pha trà vải hoa hồng, nấu chè vải hạt sen thanh mát ngày hè, làm gỏi tôm vải thiều hoặc ngâm rượu vang vải nhẹ.'',
    storage_guide = N''Nếu di chuyển quãng đường dài, nên giữ nguyên cành lá ngắn, xếp vào thùng xốp có lót giấy hút ẩm hoặc đá gel cách nhiệt (tránh để đá chạm trực tiếp vào vỏ làm thâm quả). Bảo quản ngăn mát tủ lạnh giúp giữ độ tươi ngon từ 5 đến 7 ngày.'',
    related_destination_slug = ''vuon-vai-luc-ngan''
WHERE slug = ''vai-thieu'' AND story IS NULL;

UPDATE dbo.Specialties
SET origin = N''Làng nghề Thủ Dương, xã Nam Dương – Lục Ngạn'',
    summary = N''Mì gạo truyền thống làm hoàn toàn từ gạo Bao Thai Hồng, sợi dẻo dai tự nhiên, không hàn the hay chất bảo quản.'',
    certification = N''Nhãn hiệu tập thể Mì Chũ · Sản phẩm OCOP'',
    season_window = N''Quanh năm (Đẹp nhất mùa nắng Thu – Đông)'',
    harvest_months = ''1,2,3,4,5,6,7,8,9,10,11,12'',
    story = N''Làng nghề mì gạo Thủ Dương (xã Nam Dương) đã giữ nghề làm mì thủ công hàng trăm năm bên dòng sông Lục Nam. Linh hồn của mì Chũ nằm ở hạt gạo Bao Thai Hồng trồng trên đất đồi – loại gạo dẻo vừa phải nhưng giàu tinh bột thơm, kết hợp với nguồn nước giếng đá ong trong mát và nắng gió vùng đồi.'',
    characteristics = N''Sợi mì khô màu trắng ngà tự nhiên của gạo (hoặc sắc nâu, tím, vàng từ gấc, lá dứa, gạo lứt ở các dòng mì rau củ), thẳng đều, bề mặt mịn và có mùi thơm thoang thoảng của gạo mới. Khi nấu chín, sợi mì nở đều, dai mượt, không bị bở nát dù để nguội.'',
    process_steps = N''Ngâm và vo gạo: Chọn gạo Bao Thai Hồng già vụ, vo sạch và ngâm đủ giờ để hạt gạo mềm đều.'' + CHAR(10) +
                    N''Xay bột nước: Xay nhuyễn thành dòng bột trắng sánh mịn cùng nước sạch vùng Thủ Dương.'' + CHAR(10) +
                    N''Tráng bánh thủ công: Tráng từng lá bánh mỏng trên nồi hơi rồi xếp lên phên nứa.'' + CHAR(10) +
                    N''Phơi nắng đồi: Phơi bánh dưới nắng nhẹ để bánh se dẻo mà không giòn gãy.'' + CHAR(10) +
                    N''Thái sợi & bó con: Cuộn tròn bánh và thái thành từng sợi nhỏ, buộc thành từng con mì gọn gàng.'',
    culinary_uses = N''Thích hợp nhất để nấu mì gà đồi Lục Ngạn, mì nấu sườn chua, mì cá hồ Cấm Sơn hoặc chần nhanh để làm mì xào hải sản, xào rau cải. Nhúng mì qua nước sôi khoảng 2–3 phút rồi vớt ra xả nhanh nước lọc là sợi mì đạt độ dai lý tưởng.'',
    storage_guide = N''Mì khô dễ bảo quản ở nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp và độ ẩm cao. Đóng gói hút chân không hoặc bọc kín sau khi mở túi có thể dùng tốt trong 6–12 tháng.'',
    related_destination_slug = ''lang-nghe-mi-chu''
WHERE slug = ''mi-chu'' AND story IS NULL;

UPDATE dbo.Specialties
SET title = N''Mật ong hoa vải Lục Ngạn'',
    origin = N''Các vùng rừng đồi vải thiều, nhãn tại Lục Ngạn'',
    summary = N''Mật ong tự nhiên khai thác vào mùa hoa vải tháng 3–4, màu vàng hổ phách óng ánh, vị ngọt thanh và hương thơm hoa rừng dịu nhẹ.'',
    certification = N''Nhãn hiệu tập thể Mật ong Lục Ngạn'',
    season_window = N''Tháng 3 – Tháng 5 (Mùa hoa vải & hoa nhãn)'',
    harvest_months = ''3,4,5'',
    story = N''Mỗi độ tháng 3 âm lịch, hàng chục nghìn hecta vải thiều và nhãn ở Lục Ngạn bung nở sắc hoa trắng vàng phủ kín triền đồi. Đó là mùa những đàn ong đi lấy mật tinh túy nhất trong năm, tạo nên thứ mật ong hoa vải có mùi thơm dịu dàng mà không bị gắt cổ.'',
    characteristics = N''Mật ong hoa vải chuẩn có màu vàng hổ phách sáng trong, độ sánh mịn đồng nhất, hương thơm hoa vải thoang thoảng. Khi nếm có vị ngọt dịu, thanh mát nơi đầu lưỡi và để rất lâu không bị kết tinh đường ở đáy chai.'',
    process_steps = N''Đặt thùng ong tại vườn hoa: Người nuôi di chuyển đàn ong vào các đồi vải đang nở rộ và không phun thuốc bảo vệ thực vật.'' + CHAR(10) +
                    N''Chờ vít nắp tự nhiên: Chỉ quay mật khi ong đã luyện mật đủ độ đặc và vít nắp sáp.'' + CHAR(10) +
                    N''Quay ly tâm & lọc sạch: Tách mật bằng thùng quay sạch, lọc qua lưới mịn giữ nguyên dưỡng chất.'',
    culinary_uses = N''Pha cùng nước ấm và chanh tươi vào buổi sáng, ngâm gừng tươi, làm trà cam mật ong hoặc dùng làm gia vị ướp món nướng (vịt quay, gà đồi nướng) để tạo màu vàng óng và hương vị hấp dẫn.'',
    storage_guide = N''Đựng trong chai thủy tinh sẫm màu hoặc chai sạch đậy kín nắp, đặt tại nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp. Không bảo quản mật ong trong tủ lạnh để tránh mật bị đông đặc tự nhiên.''
WHERE slug = ''mat-ong'' AND story IS NULL;

UPDATE dbo.Specialties
SET origin = N''Tân Mộc, Quý Sơn, Trù Hựu, Kiên Lao – Lục Ngạn'',
    summary = N''Bao gồm cam lòng vàng mọng nước và cam ngọt (cam đường Canh) vỏ mỏng, sắc cam rực rỡ trên các triền đồi mùa đông.'',
    certification = N''Nhãn hiệu chứng nhận Cam Lục Ngạn · VietGAP'',
    season_window = N''Tháng 10 – Tháng 1 (Thu – Đông)'',
    harvest_months = ''10,11,12,1'',
    story = N''Khi tiết trời chuyển sang thu đông cũng là lúc những sườn đồi Lục Ngạn đổi màu từ xanh thẫm sang vàng cam rực rỡ. Khí hậu hanh khô có biên độ nhiệt ngày – đêm lớn vào cuối năm giúp trái cam tích tụ lượng đường tự nhiên dồi dào, mang lại vị ngọt đậm hòa quyện hương thơm tinh dầu vỏ cam rất dễ chịu.'',
    characteristics = N''Cam lòng vàng có kích thước vừa phải, vỏ mỏng bóng, ruột vàng óng nhiều nước và vị ngọt thanh. Cam ngọt (cam đường Canh) quả nhỏ hơn, vỏ mỏng dính sát múi, dễ bóc, vị ngọt đậm đà và ít xơ.'',
    process_steps = N''Chăm sóc hữu cơ: Nhà vườn bón phân hữu cơ vi sinh và giữ cỏ tự nhiên bảo vệ độ ẩm đất đồi.'' + CHAR(10) +
                    N''Đợi quả ngả màu tự nhiên: Thu hoạch khi lượng đường đạt đỉnh vào cuối thu sang đông.'' + CHAR(10) +
                    N''Cắt cuống từng quả: Dùng kéo chuyên dụng cắt sát đài quả để tránh làm rách vỏ khi xếp giỏ.'',
    culinary_uses = N''Cam lòng vàng rất thích hợp ép nước tươi nguyên chất hoặc làm món tráng miệng. Cam ngọt thường được tách múi ăn tươi trực tiếp, rất được ưa chuộng làm quà biếu dịp lễ Tết.'',
    storage_guide = N''Chọn những quả còn nguyên cuống xanh, vỏ căng bóng không bị dập. Xếp thành từng lớp thưa vào thùng carton thoáng khí; có thể bảo quản ở nơi thoáng mát 7–10 ngày hoặc ngăn mát tủ lạnh tới 3 tuần.''
WHERE slug = ''cam-luc-ngan'' AND story IS NULL;

INSERT INTO dbo.Specialties (
    slug, title, category, origin, summary, description, image_file, source_url, status, sort_order, is_featured,
    certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide, related_destination_slug
)
SELECT seed.slug, seed.title, seed.category, seed.origin, seed.summary, seed.description, seed.image_file, seed.source_url,
       ''PUBLISHED'', seed.sort_order, 0,
       seed.certification, seed.season_window, seed.harvest_months, seed.story, seed.characteristics,
       seed.process_steps, seed.culinary_uses, seed.storage_guide, seed.related_destination_slug
FROM (VALUES
    (''vai-chin-som'', N''Vải chín sớm (U Hồng, Thanh Hà)'', ''FRUIT'',
        N''Phúc Hòa, Tân Quang, Phượng Sơn – vùng Lục Ngạn'',
        N''Những chùm vải mở màn mùa hè từ tháng 5, quả to tròn, vỏ đỏ hồng bắt mắt, cùi dày và vị ngọt dịu pha chút chua thanh.'',
        N''Vải chín sớm thường xuất hiện trước chính vụ khoảng 3 tuần, là lựa chọn lý tưởng cho những chuyến ghé vườn đầu mùa nắng.'',
        ''vuon-vai.webp'', N''https://txng.bacgiang.gov.vn/Portal/ChiTietSanPham?dn=2209&id=4042&loai=159'', 15,
        N''Vùng trồng VietGAP · Đạt chuẩn xuất khẩu'',
        N''Tháng 5 – Đầu tháng 6'', ''5,6'',
        N''Trước khi vải thiều chính vụ nhuộm đỏ khắp các sườn đồi vào tháng 6, giống vải U Hồng và Thanh Hà tại Lục Ngạn đã bắt đầu cho thu hoạch từ giữa tháng 5. Đây là giống vải sớm mang hương vị tươi mát đầu hè, giúp kéo dài mùa du lịch miệt vườn Lục Ngạn suốt hơn 2 tháng.'',
        N''Vải U Hồng có quả lớn hơn vải thiều chính vụ, vỏ hơi hồng ửng đỏ ở vai quả; cùi trắng dày và vị ngọt dịu mát. Vải Thanh Hà quả tròn vừa, cùi giòn thơm và dễ bảo quản.'',
        N''Chăm sóc đầu xuân: Khoanh vỏ, tỉa tán giữ nắng cho từng chùm quả đậu đều.'' + CHAR(10) +
        N''Thu hoạch đầu mùa: Hái tỉa những chùm quả đạt độ chín sinh lý trước.'' + CHAR(10) +
        N''Đóng gói giữ mát: Chuyển ngay về điểm tập kết râm mát sau khi hái.'',
        N''Ăn tươi ướp lạnh giải nhiệt ngày hè, làm sinh tố vải bạc hà hoặc dùng kèm đá bào sữa chua.'',
        N''Giữ nguyên bó cành nhỏ, tránh phơi nắng lâu sau khi hái. Nên bảo quản ở nhiệt độ 4–8°C trong túi thoáng khí.'',
        ''vuon-vai-luc-ngan''),
    (''buoi-ngot-luc-ngan'', N''Bưởi ngọt & Bưởi da xanh Lục Ngạn'', ''FRUIT'',
        N''Thanh Hải, Hồng Giang, Quý Sơn – Lục Ngạn'',
        N''Bưởi trồng trên đất đồi Lục Ngạn có tép giòn ráo, mọng nước, vị ngọt thanh và hương tinh dầu vỏ thơm mát kéo dài suốt mùa thu đông.'',
        N''Bên cạnh cam lòng vàng, bưởi ngọt là món quà cây ăn quả rất dễ mang đi xa nhờ lớp vỏ bảo vệ tự nhiên.'',
        ''gioi-thieu-luc-ngan.webp'', NULL, 45,
        N''Vùng cây ăn quả có múi VietGAP'',
        N''Tháng 9 – Tháng 12'', ''9,10,11,12'',
        N''Nhờ địa hình đồi bát úp thoát nước tốt cùng nguồn phân hữu cơ dồi dào, các giống bưởi ngọt và bưởi da xanh ở Thanh Hải, Hồng Giang phát triển ổn định, ít sâu bệnh. Cuối thu khi sương sớm giăng nhẹ trên vườn cây cũng là lúc từng trái bưởi vào độ chín ngọt nhất.'',
        N''Trái bưởi cầm nặng tay, vỏ mỏng vừa, tinh dầu thơm dịu. Múi bưởi ráo, tép giòn tan, dễ tách khỏi vách múi, vị ngọt đậm hậu và không bị he đắng.'',
        N''Bọc quả trên cây: Bảo vệ vỏ quả khỏi côn trùng từ khi quả còn non.'' + CHAR(10) +
        N''Thu hái đúng độ già: Cắt quả vào ngày nắng ráo để vỏ không bị úng nước.'' + CHAR(10) +
        N''Ủ xuống nước nhẹ: Để bưởi vài ngày ở nơi thoáng mát giúp quả thêm ngọt và róc vỏ.'',
        N''Tách múi ăn tươi trực tiếp, làm gỏi bưởi tôm thịt, ép nước bưởi thanh lọc cơ thể hoặc tận dụng cùi bưởi nấu chè bưởi truyền thống.'',
        N''Bưởi dễ bảo quản nhất trong các loại trái cây Lục Ngạn: chỉ cần đặt ở nơi khô ráo, thoáng gió có thể giữ được từ 3 đến 6 tuần, càng xuống vỏ múi càng ngọt đậm.'',
        NULL),
    (''vai-thieu-say-kho'', N''Vải thiều sấy khô & Long vải'', ''PROCESSED'',
        N''Các cơ sở chế biến nông sản vùng Chũ – Hồng Giang'',
        N''Những trái vải tươi chín mọng được sấy giữ nguyên vị ngọt mật cô đọng và hương thơm đặc trưng, tiện lợi thưởng thức quanh năm.'',
        N''Sản phẩm chế biến sâu giúp du khách dễ dàng mang hương vị mùa vải Lục Ngạn về làm quà dù đi vào bất cứ tháng nào trong năm.'',
        ''thu-hoach-vai.webp'', NULL, 55,
        N''Đặc sản chế biến truyền thống & sấy lạnh'',
        N''Quanh năm'', ''1,2,3,4,5,6,7,8,9,10,11,12'',
        N''Từ bao đời nay, người dân Lục Ngạn sáng tạo ra kỹ thuật sấy vải bằng lò than củi hay lò sấy tuần hoàn khí nóng để lưu giữ trọn vẹn vị ngọt của mùa vải thiều. Ngày nay, bên cạnh vải sấy cả vỏ truyền thống còn có long vải tách hạt sấy dẻo tiện lợi và vệ sinh.'',
        N''Vải sấy đạt chuẩn có lớp vỏ ngoài màu nâu cánh gián khô giòn nhưng không cháy sém; bên trong cùi vải co lại dẻo mềm màu nâu sẫm, vị ngọt sắc như mật nhưng vẫn giữ mùi thơm vải đặc trưng.'',
        N''Chọn vải tươi chín mọng: Loại bỏ hoàn toàn quả dập hoặc sâu cuống.'' + CHAR(10) +
        N''Sấy nhiều giai đoạn: Duy trì nhiệt độ ổn định qua nhiều ngày đêm để quả khô đều từ trong ra ngoài.'' + CHAR(10) +
        N''Ủ nguội & phân loại: Làm nguội tự nhiên rồi đóng túi kín chống ẩm.'',
        N''Dùng bóc vỏ ăn trực tiếp như món mứt ngọt tự nhiên khi uống trà nóng ngày đông, hãm trà long nhãn – long vải táo đỏ, hoặc nấu chè dưỡng nhan.'',
        N''Đựng trong hũ thủy tinh nắp kín hoặc túi zip hai lớp đặt nơi khô ráo; thời gian sử dụng từ 6 đến 12 tháng mà không cần phụ gia.'',
        NULL),
    (''ruou-men-la-kien-thanh'', N''Rượu men lá Kiên Thành'', ''PROCESSED'',
        N''Xã Kiên Thành – vùng cao Lục Ngạn'',
        N''Thức uống truyền thống của đồng bào vùng cao Kiên Thành, chưng cất từ gạo nếp và hơn hai mươi loại lá thuốc rừng tạo hương thơm êm dịu.'',
        N''Tìm hiểu nghề nấu rượu truyền thống và các sản phẩm OCOP vùng cao khi ghé thăm Lục Ngạn dịp lễ hội hoặc mùa đông.'',
        ''doi-ho.webp'', NULL, 65,
        N''Sản phẩm OCOP · Men lá rừng truyền thống'',
        N''Quanh năm (Đậm đà nhất dịp Lễ hội & Mùa Đông)'', ''1,2,3,4,5,6,7,8,9,10,11,12'',
        N''Ở vùng núi Kiên Thành phía đông bắc Lục Ngạn, bí quyết làm men từ hàng chục loại thảo mộc hái trên rừng được truyền qua nhiều thế hệ. Nguồn nước khe núi trong lành kết hợp thời gian ủ men tự nhiên tạo nên chất rượu trong vắt, thơm mùi lá rừng và uống rất êm.'',
        N''Rượu trong suốt, hương thơm dịu đặc trưng của thảo mộc vùng cao, vị ngọt hậu ở cổ họng và không gây cảm giác gắt hay nặng đầu khi dùng điều độ.'',
        N''Thu hái lá rừng & giã men: Trộn bột gạo với các loại lá rừng giã nhuyễn, vo viên ủ men.'' + CHAR(10) +
        N''Đồ xôi & ủ bỗng: Nấu cơm nếp dẻo, để nguội rồi rắc men lá ủ kín trong chum sành.'' + CHAR(10) +
        N''Chưng cất thủ công: Cất rượu bằng lửa nhỏ đều để giữ trọn hương thơm thảo mộc.'',
        N''Thường xuất hiện trong các mâm cơm tiếp khách quý của đồng bào vùng cao Lục Ngạn bên món lợn quay, khâu nhục hoặc gà đồi nướng.'',
        N''Bảo quản trong bình thủy tinh hoặc chum sành đậy kín ở nơi mát mẻ, tránh ánh nắng trực tiếp; rượu để càng lâu càng đằm vị.'',
        NULL),
    (''xoi-ngu-sac-banh-trung-kien'', N''Xôi ngũ sắc & Bánh trứng kiến vùng cao'', ''CUISINE'',
        N''Tân Sơn, Phong Vân, Cấm Sơn – vùng cao Lục Ngạn'',
        N''Nét tinh hoa ẩm thực của đồng bào Tày, Nùng, Sán Dìu với màu sắc hoàn toàn từ lá cây rừng tự nhiên và hương vị dẻo thơm khó quên.'',
        N''Khám phá ẩm thực bản địa tại các phiên chợ vùng cao hoặc đặt trước tại các homestay, nhà dân quanh khu vực hồ Cấm Sơn.'',
        ''gioi-thieu-luc-ngan.webp'', NULL, 75,
        N''Ẩm thực truyền thống các dân tộc Lục Ngạn'',
        N''Tháng 1 – Tháng 5 (Mùa lễ hội & tiết Thanh minh)'', ''1,2,3,4,5'',
        N''Vào những dịp lễ hội đầu xuân, chợ phiên Tân Sơn hay tiết Thanh minh (tháng 3 âm lịch), đồng bào Tày, Nùng ở các xã vùng cao quanh hồ Cấm Sơn lại làm món xôi ngũ sắc rực rỡ và bánh trứng kiến (pẻng rày). Mỗi màu xôi biểu trưng cho ngũ hành và ước vọng một năm mưa thuận gió hòa, mùa màng bội thu.'',
        N''Xôi ngũ sắc có 5 màu trắng, đỏ, tím, vàng, xanh tươi tắn hoàn toàn nhuộm từ lá cẩm, gấc, nghệ, hoa dành dành hay lá gừng. Bánh trứng kiến gói bằng lá vả non, nhân trứng kiến rừng xào hành phi thơm bùi ngậy.'',
        N''Tìm lá nhuộm & trứng kiến: Hái lá rừng nấu lấy nước màu và tìm tổ kiến đen trên cây vầu, cây xoan vào tiết Thanh minh.'' + CHAR(10) +
        N''Ngâm gạo nếp cái hoa vàng: Chia gạo làm 5 phần ngâm nước màu tự nhiên suốt nhiều giờ.'' + CHAR(10) +
        N''Đồ xôi & hấp bánh: Đồ xôi bằng chõ gỗ thơm mùi gỗ rừng; bánh trứng kiến hấp cách thủy chín mềm.'',
        N''Xôi ngũ sắc ăn nóng cùng muối vừng đen hoặc thịt gà đồi luộc; bánh trứng kiến ăn khi còn ấm để cảm nhận vị béo bùi của nhân hòa quyện mùi thơm lá vả.'',
        N''Các món ẩm thực truyền thống nên thưởng thức ngay trong ngày để giữ độ dẻo thơm tự nhiên nhất.'',
        ''ho-cam-son'')
) AS seed (
    slug, title, category, origin, summary, description, image_file, source_url, sort_order,
    certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide, related_destination_slug
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Specialties AS existing WITH (UPDLOCK, HOLDLOCK) WHERE existing.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 18_rich_destinations.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationImages', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 10_destinations.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.CK_Destinations_Category', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Destinations DROP CONSTRAINT CK_Destinations_Category;
END;

ALTER TABLE dbo.Destinations
    ADD CONSTRAINT CK_Destinations_Category CHECK (
        category COLLATE Latin1_General_100_BIN2 IN ('ORCHARD', 'LANDSCAPE', 'CRAFT', 'HERITAGE', 'CULTURE')
    );

IF COL_LENGTH(N'dbo.Destinations', N'best_season') IS NULL
    ALTER TABLE dbo.Destinations ADD best_season NVARCHAR(160) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'ideal_hours') IS NULL
    ALTER TABLE dbo.Destinations ADD ideal_hours NVARCHAR(120) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'suggested_duration') IS NULL
    ALTER TABLE dbo.Destinations ADD suggested_duration NVARCHAR(100) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'distance_from_center') IS NULL
    ALTER TABLE dbo.Destinations ADD distance_from_center NVARCHAR(180) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'landscape_story') IS NULL
    ALTER TABLE dbo.Destinations ADD landscape_story NVARCHAR(2500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'highlights') IS NULL
    ALTER TABLE dbo.Destinations ADD highlights NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'getting_there') IS NULL
    ALTER TABLE dbo.Destinations ADD getting_there NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'visitor_notes') IS NULL
    ALTER TABLE dbo.Destinations ADD visitor_notes NVARCHAR(1500) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'specialty_slugs') IS NULL
    ALTER TABLE dbo.Destinations ADD specialty_slugs VARCHAR(300) NULL;

EXEC (N'
UPDATE dbo.Destinations
SET area = N''Xã Kiên Lao – Lục Ngạn'',
    summary = N''Mặt hồ rộng 240 ha với năm đảo thông xanh soi bóng, là điểm dã ngoại và ngắm cảnh yên bình giữa vùng đồi cây ăn quả.'',
    best_season = N''Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)'',
    ideal_hours = N''06:00 – 09:00 & 15:30 – 17:30'',
    suggested_duration = N''Nửa ngày – 1 ngày'',
    distance_from_center = N''Cách trung tâm thị trấn Chũ ~11 km về phía Bắc'',
    landscape_story = N''Nằm gọn giữa vùng đồi xã Kiên Lao, hồ Khuôn Thần rộng khoảng 240 ha với năm hòn đảo nhỏ nổi lên giữa làn nước xanh biếc như những đồi thông thu nhỏ. Phía bờ hồ là cánh rừng thông nhựa và keo xanh mướt rì rào quanh năm, tạo nên bầu không khí mát lành giúp điều hòa tiểu khí hậu cho cả vùng vườn vải xung quanh.'' + CHAR(10) + CHAR(10) +
                      N''Vào sáng sớm, làn sương mỏng bảng lảng trên mặt hồ cùng bóng thông nghiêng soi mặt nước tạo nên khung cảnh tĩnh lặng rất hợp cho người muốn rời xa phố thị ồn ào.'',
    highlights = N''Đạp vịt hoặc đi thuyền ngắm 5 đảo thông: Thuê thuyền nhỏ dạo quanh các đảo và ngắm rừng thông xanh từ giữa lòng hồ.'' + CHAR(10) +
                 N''Đi bộ & chụp ảnh rừng thông ven bờ: Dạo dưới tán thông mát rượi, đặc biệt rực rỡ vào nắng sớm hoặc hoàng hôn.'' + CHAR(10) +
                 N''Cắm trại & dã ngoại cuối tuần: Bãi cỏ thoai thoải ven hồ thích hợp cho các nhóm gia đình chuẩn bị đồ ăn nhẹ.'' + CHAR(10) +
                 N''Kết hợp ghé vườn vải lân cận: Chỉ mất vài phút di chuyển sang các sườn đồi Kiên Lao, Hồng Giang.'',
    getting_there = N''Từ thị trấn Chũ theo đường đi xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy đều di chuyển thuận tiện. Có bãi gửi xe rộng tại khu vực đập hồ.'',
    visitor_notes = N''Giữ vệ sinh chung, thu gom toàn bộ rác sau khi dã ngoại hoặc cắm trại. Không tự ý đốt lửa trong khu vực rừng thông và mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ.'',
    specialty_slugs = ''vai-thieu,mat-ong,cam-luc-ngan''
WHERE slug = ''ho-khuon-than'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET area = N''Sơn Hải, Hộ Đáp, Cấm Sơn, Tân Sơn – Lục Ngạn'',
    summary = N''Hồ nước ngọt rộng hơn 2.600 ha được ví như Hạ Long trên núi, bao bọc bởi hàng chục hòn đảo và bản làng dân tộc vùng cao.'',
    best_season = N''Quanh năm (Rực rỡ nhất tháng 3–5 & 9–11)'',
    ideal_hours = N''05:30 – 08:30 & 15:00 – 17:30'',
    suggested_duration = N''Nửa ngày – 1 ngày'',
    distance_from_center = N''Cách thị trấn Chũ ~30 km về phía Đông Bắc'',
    landscape_story = N''Nằm ở vùng núi phía bắc Lục Ngạn giáp ranh Lạng Sơn, hồ Cấm Sơn có diện tích mặt nước trung bình 2.600 ha (mùa mưa lên tới 3.000 ha), len lỏi giữa dãy núi Kẹm trập trùng. Mặt hồ mênh mông với hàng chục đảo lớn nhỏ tạo nên khung cảnh sơn thủy hữu tình, từng đi vào bài hát nổi tiếng "Hồ trên núi".'' + CHAR(10) + CHAR(10) +
                      N''Ven lòng hồ là nơi sinh sống lâu đời của đồng bào Tày, Nùng với những nếp nhà sàn, bến thuyền mộc và nhịp sống chậm rãi gắn liền với nghề chài lưới, trồng rừng.'',
    highlights = N''Du thuyền ngắm núi Kẹm và các đảo nổi: Lên thuyền từ bến đập Cấm Sơn khám phá những eo hồ tĩnh lặng.'' + CHAR(10) +
                 N''Đón bình minh & sương sớm trên mặt hồ: Khoảnh khắc mây sà xuống mặt nước giữa bốn bề núi xanh.'' + CHAR(10) +
                 N''Thưởng thức cá lòng hồ & ẩm thực bản địa: Cá chép, cá lăng lòng hồ cùng xôi ngũ sắc của đồng bào vùng cao.'' + CHAR(10) +
                 N''Ghé thăm bản làng ven hồ: Tìm hiểu đời sống của người Tày, Nùng xã Sơn Hải, Cấm Sơn.'',
    getting_there = N''Từ ngã ba Kép hoặc thị trấn Chũ đi theo Quốc lộ 279 hoặc tuyến đường Sơn Hải qua vùng đồi cao. Đoạn cuối đường đèo uốn lượn cảnh đẹp nhưng nhiều khúc cua, nên đi tốc độ vừa phải.'',
    visitor_notes = N''Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc chiều muộn. Luôn mặc áo phao khi đi thuyền trên hồ rộng và xin phép trước khi chụp ảnh tại các hộ gia đình bản địa.'',
    specialty_slugs = ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh''
WHERE slug = ''ho-cam-son'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET area = N''Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn – Lục Ngạn'',
    summary = N''Những triền đồi bát úp phủ kín tán vải xanh mướt, chuyển sang sắc đỏ rực rỡ mỗi độ tháng 5 đến tháng 7.'',
    best_season = N''Tháng 5 – Tháng 7 (Đỉnh điểm tháng 6)'',
    ideal_hours = N''06:00 – 09:30 & 15:30 – 17:30'',
    suggested_duration = N''2 – 4 giờ'',
    distance_from_center = N''Cách thị trấn Chũ 3 – 10 km tùy nhà vườn'',
    landscape_story = N''Vùng trồng vải Lục Ngạn trải dài qua các xã Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn, Thanh Hải. Địa hình đồi thoải hình mâm xôi tạo nên cảnh tượng ngoạn mục vào mùa hè khi hàng vạn cây vải đồng loạt sai trĩu quả đỏ au từ chân đồi lên tới đỉnh.'' + CHAR(10) + CHAR(10) +
                      N''Ngoài mùa quả chín, vào tháng 3 âm lịch nơi đây còn có mùa hoa vải nở trắng xóa phủ khắp các triền đồi và tiếng ong đi lấy mật rộn ràng.'',
    highlights = N''Ngắm toàn cảnh đồi vải chín đỏ: Từ các điểm cao trên đồi có thể thu trọn khung cảnh thung lũng vải đỏ rực.'' + CHAR(10) +
                 N''Trải nghiệm tự tay cắt chùm vải: Nghe nhà vườn chia sẻ cách chọn chùm vải chín ngon và cắt cuống đúng kỹ thuật.'' + CHAR(10) +
                 N''Thưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát vừa hái khỏi cành.'' + CHAR(10) +
                 N''Tìm hiểu công việc đóng gói, cân vải: Theo dõi nhịp thu hoạch sôi động buổi sáng tại vườn.'',
    getting_there = N''Từ Quốc lộ 31 qua thị trấn Chũ rẽ vào đường liên xã Hồng Giang hoặc Quý Sơn. Các tuyến đường vào hợp tác xã và vườn mẫu đã được trải nhựa/bê tông thuận tiện.'',
    visitor_notes = N''Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ nón và nước uống. Khi chụp ảnh và hái thử, tuyệt đối không bẻ cành lớn hay giẫm lên rễ cây theo hướng dẫn của chủ vườn.'',
    specialty_slugs = ''vai-thieu,vai-chin-som,mat-ong''
WHERE slug = ''vuon-vai-luc-ngan'' AND landscape_story IS NULL;

UPDATE dbo.Destinations
SET title = N''Làng nghề mì Chũ Thủ Dương'',
    area = N''Thôn Thủ Dương, xã Nam Dương – Lục Ngạn'',
    summary = N''Làng nghề truyền thống hàng trăm năm với hình ảnh hàng nghìn phên mì gạo trắng muốt phơi dọc đường làng trong nắng.'',
    best_season = N''Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)'',
    ideal_hours = N''07:30 – 10:30 & 13:30 – 16:30'',
    suggested_duration = N''1 – 2 giờ'',
    distance_from_center = N''Cách thị trấn Chũ ~3 km về phía Nam'',
    landscape_story = N''Nằm ven dòng sông Lục Nam, thôn Thủ Dương (xã Nam Dương) là cái nôi của thương hiệu mì gạo Chũ nổi tiếng. Vào những ngày trời nắng đẹp, khắp sân nhà, dọc con đường làng và những bãi đất rộng đều rực sáng sắc trắng ngà của hàng nghìn phên bánh tráng phơi trên giàn nứa.'' + CHAR(10) + CHAR(10) +
                      N''Ghé thăm làng nghề, du khách dễ dàng cảm nhận mùi thơm dịu của bột gạo Bao Thai Hồng mới tráng hòa quyện cùng không khí lao động cần mẫn của các gia đình giữ nghề qua nhiều thế hệ.'',
    highlights = N''Tham quan khu tráng bánh thủ công: Quan sát đôi tay thoăn thoắt tráng từng lá bánh mỏng trên bếp hơi nóng.'' + CHAR(10) +
                 N''Chụp ảnh con đường phên mì phơi nắng: Khung cảnh đặc trưng chỉ có ở làng nghề Thủ Dương những ngày nắng ráo.'' + CHAR(10) +
                 N''Xem công đoạn cắt sợi & bó con: Tìm hiểu cách bó con mì đều tăm tắp không bị vụn gãy.'' + CHAR(10) +
                 N''Mua mì Chũ mới làm tại xưởng: Chọn trực tiếp các loại mì gạo truyền thống hoặc mì rau củ.'',
    getting_there = N''Từ trung tâm thị trấn Chũ đi qua cầu Chũ rẽ hướng xã Nam Dương chỉ khoảng 3 km. Đường làng rộng, xe máy và ô tô con vào tận đầu xóm nghề.'',
    visitor_notes = N''Liên hệ trước cơ sở sản xuất nếu đi theo đoàn. Giữ khoảng cách an toàn quanh khu vực nồi hơi, bếp tráng nóng và không chạm tay vào các phên bánh đang phơi.'',
    specialty_slugs = ''mi-chu''
WHERE slug = ''lang-nghe-mi-chu'' AND landscape_story IS NULL;

DECLARE @LandscapeSource NVARCHAR(1500) =
    N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html'';
DECLARE @OrchardSource NVARCHAR(1500) =
    N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html'';

DECLARE @NewDestinations TABLE (
    destination_id INT PRIMARY KEY,
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL
);

INSERT INTO dbo.Destinations (
    slug, title, category, area, summary, description, source_url, sort_order, is_featured, status,
    best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
    highlights, getting_there, visitor_notes, specialty_slugs
)
OUTPUT inserted.destination_id, inserted.slug INTO @NewDestinations
SELECT seed.slug, seed.title, seed.category, seed.area, seed.summary, seed.description,
       seed.source_url, seed.sort_order, 0, ''PUBLISHED'',
       seed.best_season, seed.ideal_hours, seed.suggested_duration, seed.distance_from_center, seed.landscape_story,
       seed.highlights, seed.getting_there, seed.visitor_notes, seed.specialty_slugs
FROM (VALUES
    (''sinh-thai-bau-tien'', N''Điểm sinh thái Bầu Tiên'', ''ORCHARD'',
        N''Thôn Đồng Giao, xã Quý Sơn – Lục Ngạn'',
        N''Không gian hồ nước sinh thái kết hợp vườn vải, cam, bưởi xanh mát, thường được chọn tổ chức các hoạt động quảng bá du lịch cộng đồng.'',
        N''Điểm sinh thái Bầu Tiên kết hợp hài hòa giữa mặt hồ yên ả và những triền đồi cây ăn quả đặc sản. Du khách có thể dạo vườn cây theo mùa, nghỉ ngơi bên hồ và tìm hiểu mô hình du lịch nông nghiệp của địa phương.'',
        @OrchardSource, 50,
        N''Tháng 5 – Tháng 7 (Mùa vải) & Tháng 10 – 12 (Mùa cam, bưởi)'',
        N''07:00 – 11:00 & 14:30 – 17:30'', N''Nửa ngày'', N''Cách thị trấn Chũ ~6 km theo hướng xã Quý Sơn'',
        N''Ẩn mình giữa thung lũng cây ăn quả xã Quý Sơn, Bầu Tiên sở hữu không gian xanh mát quanh năm với hồ nước trong lành nằm lọt giữa các đồi vải thiều, cam lòng vàng và bưởi ngọt. Đây cũng là địa điểm từng đăng cai các hội nghị xúc tiến du lịch mùa vải của tỉnh và địa phương.'' + CHAR(10) + CHAR(10) +
        N''Nhờ kết hợp nhiều loại cây ăn quả theo mùa, Bầu Tiên đón khách gần như quanh năm với mỗi thời điểm mang một sắc màu quả chín khác nhau.'',
        N''Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ mùa hạ tới đồi cam bưởi trĩu quả mùa đông.'' + CHAR(10) +
        N''Nghỉ ngơi & chụp ảnh bên hồ Bầu Tiên: Không gian thoáng đãng, có chòi nghỉ và lối đi dạo quanh bờ hồ.'' + CHAR(10) +
        N''Thưởng thức ẩm thực địa phương: Kết hợp bữa trưa nhẹ với gà đồi, mì Chũ và trái cây tươi tại vườn.'',
        N''Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về xã Quý Sơn khoảng 6 km, đường vào khu Đồng Giao rộng rãi và có biển chỉ dẫn.'',
        N''Hỏi trước lịch mở cửa đón khách trong ngày đối với các đoàn lớn hoặc nếu muốn đặt trước bữa ăn đặc sản tại điểm sinh thái.'',
        ''vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan''),
    (''doi-cam-buoi-tan-moc'', N''Thung lũng cam bưởi Tân Mộc – Quý Sơn'', ''ORCHARD'',
        N''Tân Mộc, Quý Sơn, Trù Hựu – Lục Ngạn'',
        N''Mỗi độ thu đông, những triền đồi cam lòng vàng, cam ngọt và bưởi da xanh tại đây lại khoác lên sắc vàng rực rỡ dưới nắng hanh.'',
        N''Nếu mùa hè Lục Ngạn nổi tiếng với sắc đỏ của vải thiều thì từ tháng 10 đến giáp Tết Nguyên đán, vùng Tân Mộc – Quý Sơn lại trở thành điểm hẹn của những vườn cam, vườn bưởi sai trĩu quả.'',
        @OrchardSource, 60,
        N''Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)'',
        N''07:30 – 10:30 & 14:00 – 16:30'', N''2 – 3 giờ'', N''Cách thị trấn Chũ 5 – 12 km'',
        N''Khi mùa vải khép lại, vùng đồi Tân Mộc, Quý Sơn và Trù Hựu lại bước vào vụ thu hoạch cây ăn quả có múi rực rỡ nhất trong năm. Những hàng cam lòng vàng, cam đường Canh và bưởi ngọt xếp tầng theo sườn đồi tạo nên bức tranh sắc vàng óng ánh dưới nắng thu đông.'' + CHAR(10) + CHAR(10) +
        N''Tiết trời hanh khô, mát mẻ cuối năm cực kỳ dễ chịu cho các chuyến dạo vườn cuối tuần và chọn trái cây tươi làm quà biếu.'',
        N''Tham quan & chụp ảnh vườn cam chín vàng: Những hàng cây trĩu quả sà xuống tận lối đi giữa sườn đồi.'' + CHAR(10) +
        N''Thưởng thức vị cam bưởi ngọt thanh tại gốc: Tìm hiểu sự khác biệt giữa cam lòng vàng, cam ngọt và bưởi Lục Ngạn.'' + CHAR(10) +
        N''Chọn mua quà Tết trực tiếp tại nhà vườn: Cắt tại cây với cuống lá xanh tươi.'',
        N''Đi từ Quốc lộ 31 rẽ vào trục đường đi Quý Sơn hoặc hướng xã Tân Mộc. Có thể di chuyển bằng xe máy hoặc ô tô gia đình.'',
        N''Xin phép chủ vườn trước khi vào hàng cây chụp ảnh và không chạm mạnh làm rụng quả chín trên cành.'',
        ''cam-luc-ngan,buoi-ngot-luc-ngan''),
    (''den-ha-hong-giang'', N''Đền Hả (Di tích lịch sử Quốc gia)'', ''HERITAGE'',
        N''Thôn Kép 1, xã Hồng Giang – Lục Ngạn'',
        N''Ngôi đền cổ linh thiêng thờ danh tướng Vũ Thành thời Lý, lưu giữ dấu ấn lịch sử chống giặc Tống và lễ hội truyền thống mùng 8 tháng Giêng.'',
        N''Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia tiêu biểu của Lục Ngạn, nằm giữa vùng vườn cây xanh mát xã Hồng Giang. Du khách tới đây vừa chiêm bái cảnh quan cổ kính vừa tìm hiểu truyền thống yêu nước của vùng đất.'',
        @LandscapeSource, 70,
        N''Tháng Giêng (Lễ hội mùng 8/1 âm lịch) & Quanh năm'',
        N''07:30 – 11:00 & 14:00 – 16:30'', N''1 – 2 giờ'', N''Cách trung tâm thị trấn Chũ ~5 km về phía Tây'',
        N''Tọa lạc trên gò đất cao rợp bóng cổ thụ tại xã Hồng Giang, Đền Hả thờ Thân Cảnh Phúc và danh tướng Vũ Thành – những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt.'' + CHAR(10) + CHAR(10) +
        N''Ngôi đền vẫn lưu giữ nhiều hiện vật cổ quý giá cùng không gian trầm mặc bên sông Lục Nam. Hàng năm vào mùng 8 tháng Giêng, lễ hội Đền Hả thu hút đông đảo người dân và du khách thập phương về dâng hương, xem rước kiệu và các trò chơi dân gian.'',
        N''Chiêm bái kiến trúc đền cổ & cổ thụ trăm năm: Không gian thanh tịnh tách biệt khỏi nhịp sống ồn ào.'' + CHAR(10) +
        N''Tìm hiểu lịch sử phòng tuyến chống Tống thế kỷ XI: Câu chuyện về tướng quân Vũ Thành vùng đất Lục Ngạn.'' + CHAR(10) +
        N''Trải nghiệm lễ hội Đền Hả đầu xuân: Nghi lễ rước kiệu truyền thống và sinh hoạt văn hóa cộng đồng.'' + CHAR(10) +
        N''Kết hợp ghé vườn vải Hồng Giang ngay lân cận: Đền nằm ngay trung tâm vùng vải thiều nổi tiếng.'',
        N''Từ thị trấn Chũ đi theo Quốc lộ 31 hướng về TP. Bắc Giang khoảng 4 km rồi rẽ vào xã Hồng Giang hơn 1 km. Đường lớn, xe du lịch vào tận cổng đền.'',
        N''Ăn mặc trang nghiêm, lịch sự khi vào khu vực thờ tự; giữ gìn trật tự và không xả rác trong khuôn viên di tích.'',
        ''vai-thieu,mi-chu''),
    (''chua-am-vai'', N''Chùa Am Vãi (Núi Am Vãi)'', ''HERITAGE'',
        N''Đỉnh núi Am Vãi, xã Nam Dương – Lục Ngạn'',
        N''Ngôi chùa cổ ẩn mình trên đỉnh núi Am Vãi gắn với truyền thuyết bàn cờ Tiên, dấu chân Phật và phiên chợ Âm Dương độc đáo đêm mùng 1 tháng 3 âm lịch.'',
        N''Chùa Am Vãi là điểm đến tâm linh và trekking nhẹ hấp dẫn của Lục Ngạn, nổi bật với cảnh mây núi bao la nhìn xuống thung lũng sông Lục Nam và những nét sinh hoạt văn hóa cổ truyền.'',
        @LandscapeSource, 80,
        N''Tháng 1 – Tháng 3 âm lịch (Đặc biệt đêm mùng 1/3 âm lịch)'',
        N''06:30 – 10:30 & 14:30 – 17:00'', N''Nửa ngày'', N''Cách thị trấn Chũ ~10 km về phía Nam'',
        N''Nằm trên đỉnh núi Am Vãi thuộc dãy Huyền Đinh (xã Nam Dương), chùa Am Vãi được xây dựng từ thời Lý – Trần và gắn với nhiều truyền thuyết dân gian như dấu chân Phật in trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên.'' + CHAR(10) + CHAR(10) +
        N''Từ sân chùa nhìn xuống là thung lũng Chũ xanh thẳm với dòng sông Lục Nam uốn lượn. Đặc biệt, vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch hàng năm, nơi đây diễn ra phiên chợ Âm Dương mang đậm màu sắc tín ngưỡng cầu may và giao lưu văn hóa bản địa.'',
        N''Leo núi & săn mây buổi sớm trên đỉnh Am Vãi: Ngắm toàn cảnh vùng đồi Lục Ngạn từ trên cao.'' + CHAR(10) +
        N''Khám phá các điểm tích cổ trên núi: Giếng Tiên, bàn cờ Tiên và phiến đá in dấu chân.'' + CHAR(10) +
        N''Tìm hiểu phiên chợ Âm Dương truyền thống: Nét văn hóa tâm linh đặc sắc vào tháng 3 âm lịch hàng năm.'' + CHAR(10) +
        N''Kết hợp ghé làng nghề mì Chũ Thủ Dương: Cùng nằm trên trục xã Nam Dương.'',
        N''Từ thị trấn Chũ đi qua cầu Chũ hướng xã Nam Dương, đi qua thôn Thủ Dương để lên chân núi Am Vãi. Du khách gửi xe dưới chân núi và đi bộ theo đường bậc lên chùa.'',
        N''Đi giày thể thao bám tốt và mang đủ nước uống khi leo bậc đá. Nếu đi vào dịp hội đêm tháng 3 âm lịch, mang theo đèn pin nhỏ và áo ấm mỏng.'',
        ''mi-chu,vai-thieu-say-kho''),
    (''cho-phien-tan-son'', N''Chợ phiên & Không gian văn hóa Tân Sơn'', ''CULTURE'',
        N''Xã Tân Sơn – vùng cao Lục Ngạn'',
        N''Điểm hẹn giao thương nông sản rừng và lưu giữ làn điệu dân ca hát Sli, hát Sloong hao truyền thống của đồng bào vùng cao Lục Ngạn.'',
        N''Ghé thăm xã vùng cao Tân Sơn để cảm nhận nhịp sống mộc mạc của đồng bào Tày, Nùng, thưởng thức ẩm thực chợ phiên và lắng nghe những làn điệu dân ca vang vọng qua các sườn đồi.'',
        @LandscapeSource, 90,
        N''Các ngày phiên chợ & Tháng Giêng – Tháng 3 (Mùa hội hát Sloong hao)'',
        N''06:00 – 10:30 sáng'', N''2 – 3 giờ'', N''Cách thị trấn Chũ ~35 km về phía Bắc'',
        N''Tân Sơn là xã vùng cao giàu bản sắc văn hóa dân tộc nhất của Lục Ngạn, nổi tiếng với Hội hát Sloong hao (hát Sli) mùa xuân của đồng bào Nùng, Tày thu hút hàng nghìn người từ khắp vùng Đông Bắc về giao duyên, kết bạn.'' + CHAR(10) + CHAR(10) +
        N''Vào mỗi buổi chợ phiên sáng sớm, người dân các bản mang xuống chợ đủ loại sản vật núi rừng như măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông sản địa phương, tạo nên bức tranh sinh hoạt vùng cao đầy sức sống.'',
        N''Hòa mình vào phiên chợ vùng cao sáng sớm: Khám phá sản vật địa phương, nông cụ và trang phục truyền thống.'' + CHAR(10) +
        N''Nghe làn điệu hát Sli, Sloong hao & Soọng Cô: Trải nghiệm di sản văn hóa phi vật thể độc đáo vào dịp lễ hội xuân.'' + CHAR(10) +
        N''Thưởng thức ẩm thực chợ phiên: Xôi ngũ sắc, bánh dày, phở chua và rượu men lá vùng cao.'',
        N''Từ thị trấn Chũ theo đường đi Sơn Hải – Tân Sơn hoặc từ Quốc lộ 279 hướng Lạng Sơn rẽ vào. Đường đồi núi uốn lượn, nên đi vào buổi sáng sớm khi chợ đông vui nhất.'',
        N''Chợ phiên vùng cao họp rất sớm và tan nhanh từ khoảng 10h30 trưa. Tôn trọng phong tục tập quán địa phương và hỏi ý kiến trước khi chụp ảnh chân dung người dân.'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh'')
) AS seed (
    slug, title, category, area, summary, description, source_url, sort_order,
    best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
    highlights, getting_there, visitor_notes, specialty_slugs
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.Destinations AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug = seed.slug COLLATE Latin1_General_100_BIN2
);

INSERT INTO dbo.DestinationImages
    (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
SELECT destination.destination_id, image.asset, 0, image.alt, image.caption, 1, image.sort_order, 1, 1
FROM @NewDestinations AS destination
JOIN (VALUES
    (''sinh-thai-bau-tien'', ''gioi-thieu-luc-ngan.webp'', N''Thung lũng vườn cây xanh giữa triền đồi'', N''Không gian sinh thái vùng Quý Sơn'', 10),
    (''doi-cam-buoi-tan-moc'', ''cam.webp'', N''Những trái cam chín vàng trong giỏ'', N''Mùa cam chín tại Lục Ngạn'', 10),
    (''den-ha-hong-giang'', ''gioi-thieu-luc-ngan.webp'', N''Cảnh quan vùng đồi cây xanh xã Hồng Giang'', N''Vùng di tích và đồi vườn Hồng Giang'', 10),
    (''chua-am-vai'', ''doi-ho.webp'', N''Khung cảnh núi đồi và mây trời Lục Ngạn'', N''Vùng núi đồi phía Nam Lục Ngạn'', 10),
    (''cho-phien-tan-son'', ''gioi-thieu-luc-ngan.webp'', N''Triền đồi xanh vùng cao Lục Ngạn'', N''Không gian vùng cao Tân Sơn'', 10)
) AS image (slug, asset, alt, caption, sort_order) ON image.slug COLLATE Latin1_General_100_BIN2 = destination.slug;
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 19_cross_linking.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Articles', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nâng cấp đến 14_editorial_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF COL_LENGTH(N'dbo.Articles', N'linked_destinations') IS NULL
    ALTER TABLE dbo.Articles ADD linked_destinations VARCHAR(300) NULL;

IF COL_LENGTH(N'dbo.Articles', N'linked_specialties') IS NULL
    ALTER TABLE dbo.Articles ADD linked_specialties VARCHAR(300) NULL;

IF COL_LENGTH(N'dbo.Articles', N'source_title') IS NULL
    ALTER TABLE dbo.Articles ADD source_title NVARCHAR(240) NULL;

IF COL_LENGTH(N'dbo.Articles', N'source_url') IS NULL
    ALTER TABLE dbo.Articles ADD source_url NVARCHAR(1500) NULL;

IF OBJECT_ID(N'dbo.CK_Articles_SourceUrl', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Articles DROP CONSTRAINT CK_Articles_SourceUrl;
END;

EXEC (N'
    ALTER TABLE dbo.Articles
        ADD CONSTRAINT CK_Articles_SourceUrl CHECK (source_url IS NULL OR source_url LIKE N''https://%'');
');

EXEC (N'
    UPDATE a
    SET
        a.linked_destinations = COALESCE(a.linked_destinations, v.linked_destinations),
        a.linked_specialties  = COALESCE(a.linked_specialties, v.linked_specialties),
        a.source_title        = COALESCE(a.source_title, v.source_title),
        a.source_url          = COALESCE(a.source_url, v.source_url)
    FROM dbo.Articles AS a
    INNER JOIN (VALUES
        (''chuan-bi-chuyen-tham-vuon-vai'', ''vuon-vai-luc-ngan'', ''vai-thieu,vai-chin-som'', CAST(NULL AS NVARCHAR(240)), CAST(NULL AS NVARCHAR(1500))),
        (''chuan-bi-cho-chuyen-di-trong-ngay'', ''ho-khuon-than,den-ha-hong-giang'', CAST(NULL AS VARCHAR(300)), CAST(NULL AS NVARCHAR(240)), CAST(NULL AS NVARCHAR(1500))),
        (''chon-dac-san-lam-qua'', ''lang-nghe-mi-chu'', ''vai-thieu,mi-chu,mat-ong,cam-luc-ngan'', CAST(NULL AS NVARCHAR(240)), CAST(NULL AS NVARCHAR(1500))),
        (''doc-lich-mua-vai-luc-ngan'', ''vuon-vai-luc-ngan'', ''vai-chin-som,vai-thieu'',
            N''Thông tin du lịch Bắc Ninh về mùa thu hoạch'',
            N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html''),
        (''tu-vuon-vai-den-ho-khuon-than'', ''vuon-vai-luc-ngan,ho-khuon-than'', ''vai-thieu,mat-ong'',
            N''Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm'',
            N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html''),
        (''ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'', ''lang-nghe-mi-chu,chua-am-vai'', ''mi-chu'',
            N''Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm'',
            N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html''),
        (''mot-buoi-theo-nhip-thu-hoach-vai'', ''vuon-vai-luc-ngan'', ''vai-thieu'',
            N''Thông tin du lịch Bắc Ninh về trải nghiệm hái vải'',
            N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html''),
        (''nhin-lai-quang-ba-mua-vai-2026'', ''sinh-thai-bau-tien,vuon-vai-luc-ngan'', ''vai-thieu,vai-thieu-say-kho'',
            N''Sở Văn hóa, Thể thao và Du lịch Bắc Ninh về hội nghị tại Bầu Tiên'',
            N''https://svhttdl.bacninh.gov.vn/news/-/details/188850/hiep-hoi-du-lich-tinh-bac-ninh-to-chuc-hoi-nghi-ket-noi-xuc-tien-quang-ba-du-lich-mua-vai-thieu-tinh-nam-2026-126210402'')
    ) AS v(slug, linked_destinations, linked_specialties, source_title, source_url)
        ON a.slug = v.slug;
');

IF OBJECT_ID(N'dbo.Specialties', N'U') IS NOT NULL
   AND COL_LENGTH(N'dbo.Specialties', N'related_destination_slug') IS NOT NULL
BEGIN
    EXEC (N'
        UPDATE s
        SET s.related_destination_slug = COALESCE(s.related_destination_slug, v.related_destination_slug)
        FROM dbo.Specialties AS s
        INNER JOIN (VALUES
            (''vai-thieu'', ''vuon-vai-luc-ngan''),
            (''mi-chu'', ''lang-nghe-mi-chu''),
            (''cam-luc-ngan'', ''doi-cam-buoi-tan-moc''),
            (''mat-ong'', ''vuon-vai-luc-ngan''),
            (''vai-chin-som'', ''vuon-vai-luc-ngan''),
            (''buoi-ngot-luc-ngan'', ''doi-cam-buoi-tan-moc''),
            (''vai-thieu-say-kho'', ''vuon-vai-luc-ngan''),
            (''ruou-men-la-kien-thanh'', ''cho-phien-tan-son''),
            (''xoi-ngu-sac-banh-trung-kien'', ''ho-cam-son'')
        ) AS v(slug, related_destination_slug)
            ON s.slug = v.slug;
    ');
END;

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 20_map_and_seasons.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR COL_LENGTH(N'dbo.Destinations', N'landscape_story') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script nâng cấp đến 18_rich_destinations.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF COL_LENGTH(N'dbo.Destinations', N'latitude') IS NULL
    ALTER TABLE dbo.Destinations ADD latitude DECIMAL(9,6) NULL;

IF COL_LENGTH(N'dbo.Destinations', N'longitude') IS NULL
    ALTER TABLE dbo.Destinations ADD longitude DECIMAL(9,6) NULL;

IF OBJECT_ID(N'dbo.CK_Destinations_Coordinates', N'C') IS NOT NULL
BEGIN
    ALTER TABLE dbo.Destinations DROP CONSTRAINT CK_Destinations_Coordinates;
END;

EXEC (N'
    ALTER TABLE dbo.Destinations
        ADD CONSTRAINT CK_Destinations_Coordinates CHECK (
            (latitude IS NULL AND longitude IS NULL)
            OR (latitude BETWEEN -90.0 AND 90.0 AND longitude BETWEEN -180.0 AND 180.0)
        );
');

EXEC (N'
    UPDATE d
    SET
        d.latitude  = COALESCE(d.latitude, v.latitude),
        d.longitude = COALESCE(d.longitude, v.longitude)
    FROM dbo.Destinations AS d
    INNER JOIN (VALUES
        (''ho-khuon-than'',       CAST(21.409200 AS DECIMAL(9,6)), CAST(106.561800 AS DECIMAL(9,6))),
        (''ho-cam-son'',         CAST(21.519800 AS DECIMAL(9,6)), CAST(106.526400 AS DECIMAL(9,6))),
        (''vuon-vai-luc-ngan'',  CAST(21.371800 AS DECIMAL(9,6)), CAST(106.544200 AS DECIMAL(9,6))),
        (''lang-nghe-mi-chu'',   CAST(21.351600 AS DECIMAL(9,6)), CAST(106.565500 AS DECIMAL(9,6))),
        (''sinh-thai-bau-tien'', CAST(21.384500 AS DECIMAL(9,6)), CAST(106.512200 AS DECIMAL(9,6))),
        (''doi-cam-buoi-tan-moc'', CAST(21.396500 AS DECIMAL(9,6)), CAST(106.486800 AS DECIMAL(9,6))),
        (''den-ha-hong-giang'',  CAST(21.376400 AS DECIMAL(9,6)), CAST(106.533800 AS DECIMAL(9,6))),
        (''chua-am-vai'',        CAST(21.326800 AS DECIMAL(9,6)), CAST(106.568500 AS DECIMAL(9,6))),
        (''cho-phien-tan-son'',  CAST(21.546200 AS DECIMAL(9,6)), CAST(106.608500 AS DECIMAL(9,6)))
    ) AS v(slug, latitude, longitude)
        ON d.slug = v.slug;
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 21_rich_season_content.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 07_season_editor.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

EXEC (N'
DECLARE @RichSeason TABLE (
    content_key VARCHAR(32) NOT NULL PRIMARY KEY,
    new_title NVARCHAR(160) NOT NULL,
    new_description NVARCHAR(800) NOT NULL,
    old_description NVARCHAR(800) NOT NULL
);

INSERT INTO @RichSeason (content_key, new_title, new_description, old_description)
VALUES
    (''SEASON'',
        N''Trải nghiệm mùa vải chín'',
        N''Mỗi độ tháng 5 đến tháng 7, những triền đồi sỏi cơm Lục Ngạn lại bừng sắc đỏ rực rỡ của hàng triệu chùm vải chín. Hãy tìm hiểu lịch mùa vụ, vùng trồng tiêu biểu, trải nghiệm hái quả tại vườn và các sản vật đặc trưng trước khi khởi hành.'',
        N''Một chuyến đi miệt vườn với những tán cây xanh, chùm vải chín và câu chuyện từ người trồng vải.''),
    (''SEASON_PLANT'',
        N''Chăm sóc cây trên nền đất đồi sỏi cơm'',
        N''Vải thiều được trồng men theo các triền đồi thoải hình mâm xôi để thoát nước tốt. Sau mỗi vụ thu hoạch, nhà vườn tiến hành đốn tỉa tạo tán thông thoáng, bón phân hữu cơ và giữ thảm cỏ tự nhiên giúp rễ cây bền sức suốt mùa khô.'',
        N''Nhà vườn chọn cây giống phù hợp, trồng và tạo tán. Cành được cắt tỉa để tán thông thoáng và thuận tiện chăm sóc.''),
    (''SEASON_FRUIT'',
        N''Mùa hoa vải tháng 3 và hành trình nuôi quả'',
        N''Khoảng tháng 3 dương lịch, hoa vải nở trắng vàng phủ khắp sườn đồi và thu hút hàng vạn đàn ong về lấy mật hoa vải. Nhà vườn thực hiện khoanh vỏ, tỉa chồi non đúng thời điểm và theo dõi độ ẩm để chùm quả đậu sai, cùi phát triển dày và ngọt thanh.'',
        N''Theo dõi quá trình ra hoa, đậu quả và chăm sóc cây để chùm vải phát triển qua từng giai đoạn.''),
    (''SEASON_HARVEST'',
        N''Thu hái lúc bình minh và đóng gói phân loại'',
        N''Khi vỏ quả chuyển đỏ thẫm, gai vải phẳng mịn là lúc thu hoạch bắt đầu từ 5–6 giờ sáng khi sương vừa tan để giữ quả tươi giòn. Chùm vải được cắt chọn lọc, tỉa gọn lá thừa, bó chùm theo trọng lượng và làm mát trước khi xuất vườn.'',
        N''Khi vải đạt độ chín phù hợp, nhà vườn cắt từng chùm, chọn quả và đóng gói.''),
    (''SEASON_PICK'',
        N''Tự tay cắt những chùm vải đỏ trên cành'',
        N''Hỏi trước chủ vườn khu cây đang vào độ chín đẹp và dụng cụ cắt chùm chuyên dụng. Đi theo lối bậc đồi được hướng dẫn, dùng kéo cắt phần cành nhỏ vừa đủ để không làm gãy cành cấp hai và bảo vệ tán cây cho mùa vụ năm sau.'',
        N''Hỏi nhà vườn khu vực được tham gia. Theo hướng dẫn của người làm vườn để cắt chùm vải.''),
    (''SEASON_PHOTO'',
        N''Ghi lại sắc đỏ mùa hạ giữa vườn đồi'',
        N''Ánh nắng xiên lúc 6:30–8:30 sáng hoặc 16:00–17:15 chiều giúp màu đỏ của chùm vải nổi bật trên nền lá xanh mà không gắt bóng. Luôn xin phép trước khi chụp ảnh bà con đang cân, bó vải và ưu tiên đứng nép gọn ở lối đi chính.'',
        N''Chọn lối đi giữa các hàng cây hoặc một tán vải nhiều quả. Xin phép nếu muốn chụp người làm vườn.''),
    (''SEASON_TASTE'',
        N''Nếm vải tươi tại gốc và chọn quà mang về'',
        N''Vị vải vừa hái vào buổi sớm có độ giòn nhẹ, ráo cùi và ngọt dịu đặc trưng nhờ hơi sương đêm đồi núi. Hãy hỏi nhà vườn phân biệt vải U Hồng chín sớm với vải thiều chính vụ, đồng thời nhờ đóng thùng xốp giữ mát nếu di chuyển đường dài.'',
        N''Thử vải tại vườn khi có phục vụ. Hỏi cách chọn và bảo quản vải nếu muốn mua mang về.''),
    (''SEASON_PREPARE'',
        N''Chuẩn bị kỹ trước khi khởi hành'',
        N''Kiểm tra khung mùa vụ thực tế và liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để hỏi giờ đón khách, tình trạng quả chín tại khu đón, lối đỗ xe và các chi phí trải nghiệm. Chuẩn bị giày đế bám tốt, mũ rộng vành và nước uống cá nhân.'',
        N''Xác nhận giờ mở cửa, lối vào, hoạt động đang tổ chức và các khoản phí nếu có.''),
    (''SEASON_VISIT'',
        N''Dành trọn buổi sáng khám phá nhịp sống nhà vườn'',
        N''Có mặt tại vườn trước 8 giờ sáng để tránh nắng trưa và kịp xem không khí bà con cắt quả, gánh giỏ, bó chùm. Dành thời gian nghe chủ vườn kể chuyện chăm vải VietGAP, tự tay hái thử ở khu quy định và chụp ảnh dưới tán cây.'',
        N''Đi theo lối được hướng dẫn. Dành thời gian nghe giới thiệu, hái vải và chụp ảnh khi vườn có tổ chức.''),
    (''SEASON_FINISH'',
        N''Chọn đặc sản địa phương và kết nối điểm lân cận'',
        N''Nhờ nhà vườn đóng gói vải cắt cuống gọn vào thùng thoáng khí hoặc túi giữ nhiệt trước khi ra về. Buổi chiều có thể nghỉ ăn trưa đặc sản gà đồi, mì Chũ rồi rẽ sang hồ Khuôn Thần hoặc Đền Hả để chuyến đi trọn vẹn mà không vội vã.'',
        N''Thưởng thức vải, chọn đặc sản địa phương và hỏi cách bảo quản để mang về.'');

UPDATE existing
SET existing.title = seed.new_title,
    existing.description = seed.new_description,
    existing.updated_at = SYSUTCDATETIME()
FROM dbo.SiteContents AS existing
INNER JOIN @RichSeason AS seed ON existing.content_key = seed.content_key
WHERE existing.description = seed.old_description
   OR NULLIF(LTRIM(RTRIM(existing.description)), N'''') IS NULL;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.new_title, seed.new_description, ''PUBLISHED''
FROM @RichSeason AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 22_rich_specialties_content.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script đến 17_rich_specialties.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

EXEC (N'
UPDATE dbo.SiteContents
SET title = N''Đặc sản Lục Ngạn'',
    description = N''Từ biểu tượng vải thiều chín đỏ, mì gạo Chũ Thủ Dương, mật ong hoa vải đến cam lòng vàng, rượu men lá và ẩm thực dân tộc — khám phá câu chuyện, mùa vụ, cách chọn mua và bảo quản trọn vị Lục Ngạn.'',
    updated_at = SYSUTCDATETIME()
WHERE content_key = ''SPECIALTIES''
  AND (
      description = N''Tìm hiểu vải thiều, mì Chũ và những hương vị bạn có thể khám phá trong chuyến đi.''
      OR NULLIF(LTRIM(RTRIM(description)), N'''') IS NULL
  );
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 23_season_info_pages.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 22_rich_specialties_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.SeasonTopicPages cho 6 trang thông tin chuyên đề Mùa vải chín */
IF OBJECT_ID(N'dbo.SeasonTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.SeasonTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_SeasonTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_SeasonTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_SeasonTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SeasonTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_SeasonTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_SeasonTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_SeasonTopicPages_Status
            ON dbo.SeasonTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Mùa vải chín (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.SeasonTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''TIMING'',
        ''nhip-mua-vai'',
        N''Chuyên đề 01 · Mùa vụ Lục Ngạn'',
        N''Từ vải chín sớm đến chính vụ vải thiều'',
        N''Hướng dẫn chi tiết cách đọc nhịp thu hoạch từng đợt tháng 5 đến tháng 7, phân biệt độ chín giữa các giống vải và chốt đúng tuần đẹp nhất cho chuyến đi.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên tán cây giữa đồi xanh'',
        N''Khung thu hoạch: Tháng 5 – Tháng 7 dương lịch'' + NCHAR(10)
            + N''Đợt vải chín sớm: Giữa tháng 5 – Đầu tháng 6 (U Hồng, Thanh Hà)'' + NCHAR(10)
            + N''Đợt chính vụ: Giữa tháng 6 – Đầu tháng 7 (Vải thiều Lục Ngạn)'' + NCHAR(10)
            + N''Độ lệch giữa các vườn: Chênh nhau 5 – 12 ngày tùy giống và thế đất đồi'',
        N''Hiểu đúng nhịp chín của từng giống và từng triền đồi'',
        N''Mùa vải Lục Ngạn không chín đồng loạt trong một tuần mà trải dài hơn hai tháng nhờ cơ cấu giống hợp lý. Vải chín sớm (như U Hồng, Thanh Hà) thường mở màn từ trung tuần tháng 5 với ưu thế quả to, vai quả ửng hồng và vị ngọt thanh pha chút chua nhẹ rất hợp giải nhiệt đầu hè.'' + NCHAR(10) + NCHAR(10)
            + N''Bước sang khoảng giữa tháng 6 đến đầu tháng 7 là đỉnh điểm của vải thiều chính vụ. Lúc này toàn bộ các sườn đồi bát úp ở Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn chuyển sang sắc đỏ thẫm rực rỡ. Quả vải chính vụ tròn đều, hạt nhỏ, cùi dày trắng đục và mang hương vị ngọt dịu đặc trưng.'' + NCHAR(10) + NCHAR(10)
            + N''Ngay trong cùng một xã, các khoảnh đồi đón nắng sớm thường chín trước vườn nằm trong thung lũng từ một đến hai tuần. Ngoài ra, nắng gắt hay mưa rào đầu hạ cũng làm ngày cắt chùm xê dịch vài ngày, vì vậy khung tháng chỉ đóng vai trò dự kiến còn ngày đi đẹp nhất luôn cần xác nhận trực tiếp với nhà vườn.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu mục tiêu chuyến đi là chụp ảnh tán cây sai quả đỏ rực và tự tay cắt chùm tại gốc, bạn nên ưu tiên 10 ngày đầu của mỗi đợt thu hoạch thay vì đợi tới sát cuối vụ khi nhà vườn đã chuyển sang thu tỉa hoặc sấy khô.'',
        N''5 bước chốt ngày đi vườn vải chuẩn xác'',
        N''Theo dõi lịch công bố mới nhất: Kiểm tra khung ngày ở đầu trang Mùa vải chín trước khi lên lịch 1–2 tuần.'' + NCHAR(10)
            + N''Hỏi rõ giống vải đang cắt: Phân biệt nhà vườn đang thu vải U Hồng chín sớm hay vải thiều chính vụ để chọn đúng hương vị mong muốn.'' + NCHAR(10)
            + N''Kiểm tra khu cây còn quả trên cành: Xác nhận với chủ vườn còn khoảnh đồi mở cho khách tham quan, tránh ngày vườn đã thu hoạch xong.'' + NCHAR(10)
            + N''Ưu tiên khung giờ 06:00 – 09:00 sáng: Không khí mát mẻ, ánh sáng đẹp và đúng lúc bà con cắt chùm, gom giỏ nhộn nhịp nhất.'' + NCHAR(10)
            + N''Chuẩn bị phương án dự phòng thời tiết: Nếu dự báo mưa lớn, cân nhắc dời lịch hoặc kết hợp thăm làng nghề mì Chũ, Đền Hả.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than'',
        ''vai-chin-som,vai-thieu,mat-ong'',
        ''doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai'',
        10
    ),
    (
        ''ORIGINS'',
        ''cau-chuyen-vai-thieu'',
        N''Chuyên đề 02 · Vùng đất & Chỉ dẫn địa lý'',
        N''Câu chuyện vải thiều Lục Ngạn và giá trị thổ nhưỡng'',
        N''Hành trình hơn nửa thế kỷ bén rễ trên nền đất đồi sỏi cơm, tiêu chuẩn VietGAP – GlobalGAP và dấu mốc Chỉ dẫn địa lý tại Việt Nam cùng Nhật Bản.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả giữa các triền đồi Lục Ngạn'',
        N''Lịch sử phát triển: Bén rễ từ thập niên 1960, mở rộng từ đầu thập niên 1990'' + NCHAR(10)
            + N''Chỉ dẫn địa lý Việt Nam: Được Cục Sở hữu trí tuệ cấp bảo hộ năm 2008'' + NCHAR(10)
            + N''Chỉ dẫn địa lý Nhật Bản: Đăng ký số 107 ngày 12/3/2021 (MAFF)'' + NCHAR(10)
            + N''Tiểu khí hậu đặc trưng: Đất đồi sỏi cơm kết hợp hơi ẩm từ hồ Cấm Sơn & Khuôn Thần'',
        N''Vì sao đất đồi Lục Ngạn tạo nên hương vị vải thiều khó nhầm lẫn?'',
        N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng tại vùng đất Lục Ngạn từ thập niên 1960 và bắt đầu phát triển thành vùng chuyên canh quy mô lớn từ đầu thập niên 1990. Qua nhiều thế hệ nông dân cần mẫn tuyển chọn và cải tiến kỹ thuật tỉa tán, khoanh vỏ, vùng đồi nơi đây đã hình thành nên thương hiệu nông sản nổi tiếng trong nước và quốc tế.'' + NCHAR(10) + NCHAR(10)
            + N''Yếu tố làm nên độ ngọt thanh và cùi dày của vải thiều Lục Ngạn nằm ở cấu trúc đất đồi sỏi cơm giàu khoáng chất và thoát nước nhanh. Kết hợp với biên độ nhiệt ngày – đêm thuận lợi cùng hơi nước điều hòa từ hai hồ lớn là hồ Cấm Sơn và hồ Khuôn Thần, cây vải dễ phân hóa mầm hoa và tích tụ lượng đường tự nhiên cao mà không bị nhạt vị.'' + NCHAR(10) + NCHAR(10)
            + N''Giá trị này được khẳng định bằng chứng nhận Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là dấu mốc Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) cấp bảo hộ Chỉ dẫn địa lý số 107 vào ngày 12/3/2021. Nhiều hợp tác xã và hộ trồng áp dụng chặt chẽ quy trình VietGAP, GlobalGAP, ghi chép nhật ký chăm sóc và quản lý mã số vùng trồng phục vụ truy xuất nguồn gốc.'' + NCHAR(10) + NCHAR(10)
            + N''Một lưu ý thực tế cho du khách tra bản đồ hiện nay: nhiều tư liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Hãy dùng địa chỉ hiện hành và ghim tọa độ cụ thể của điểm đến khi di chuyển.'',
        N''4 điều đáng khám phá khi tìm hiểu vùng trồng vải'',
        N''Quan sát địa hình đồi mâm xôi: Nhận thấy cách nhà vườn bố trí hàng cây theo đường đồng mức và hệ thống dẫn nước tưới trên đất sỏi.'' + NCHAR(10)
            + N''Tìm hiểu quy trình VietGAP & GlobalGAP: Trò chuyện cùng chủ vườn về cách tỉa cành sau thu hoạch, bón phân hữu cơ và giữ cỏ bảo vệ ẩm đất.'' + NCHAR(10)
            + N''Đọc thông tin truy xuất nguồn gốc: Đối chiếu mã số vùng trồng, tên hợp tác xã và lô đóng gói trên bao bì xuất xứ Lục Ngạn.'' + NCHAR(10)
            + N''Khám phá vòng đời 4 mùa của vườn vải: Ngoài mùa quả tháng 5–7, tháng 3 âm lịch còn là mùa hoa vải nở trắng đồi và mùa quay mật ong.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son'',
        ''vai-thieu,vai-chin-som,mat-ong'',
        ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan,nhin-lai-quang-ba-mua-vai-2026'',
        20
    ),
    (
        ''VISIT'',
        ''chuan-bi-ghe-vuon'',
        N''Chuyên đề 03 · Kinh nghiệm thực địa'',
        N''Chuẩn bị trọn vẹn cho một buổi ghé nhà vườn'',
        N''Toàn bộ kinh nghiệm thực tế về nhịp thu hái buổi sớm, trang phục, lối đi cho gia đình có trẻ nhỏ và quy tắc ứng xử văn minh giữa mùa thu hoạch.'',
        ''thu-hoach-vai.webp'',
        N''Người làm vườn thu hoạch chùm vải chín trong buổi sáng'',
        N''Khung giờ đẹp nhất: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều'' + NCHAR(10)
            + N''Thời lượng trải nghiệm: 2 – 4 giờ tại một nhà vườn'' + NCHAR(10)
            + N''Độ phù hợp: Cá nhân, gia đình có trẻ nhỏ, đoàn trường học & nhiếp ảnh'' + NCHAR(10)
            + N''Trang phục khuyên dùng: Giày đế bám chống trượt, mũ rộng vành, áo sáng màu thoáng khí'',
        N''Hòa vào nhịp lao động mùa vải một cách an toàn và trọn vẹn'',
        N''Khác với công viên giải trí nhân tạo, các vườn vải ở Lục Ngạn là không gian sản xuất nông nghiệp đang vào cao điểm bận rộn nhất trong năm. Từ khoảng 5 giờ sáng, bà con đã lên đồi cắt chùm, gom giỏ và chở về điểm cân hàng trước khi nắng trưa gay gắt. Đến vườn sớm trong khoảng 6:00–8:00 giúp bạn cảm nhận trọn bầu không khí mát lành và xem rõ công việc thật của nhà vườn.'' + NCHAR(10) + NCHAR(10)
            + N''Để chuyến đi diễn ra suôn sẻ, hãy liên hệ trước với chủ vườn hoặc hợp tác xã ít nhất 1–2 ngày để thống nhất rõ số lượng khách, thời điểm đến, các hoạt động được phép tham gia (hái thử, nếm quả, chụp ảnh) và mức phí nếu có. Nếu đi cùng trẻ nhỏ hoặc người cao tuổi, cần hỏi thêm về độ dốc lối đi, khu vực có bóng râm và chỗ nghỉ chân.'' + NCHAR(10) + NCHAR(10)
            + N''Khi trực tiếp cầm kéo cắt chùm vải, hãy làm theo đúng hướng dẫn của người làm vườn: chỉ cắt đoạn cành mang chùm quả vừa đủ, tuyệt đối không bẻ gãy cành cấp hai, không rung cành làm rụng quả xanh và không giẫm lên gốc cây non. Một cành vải khỏe được bảo vệ hôm nay chính là nguồn quả cho mùa vụ sang năm.'' + NCHAR(10) + NCHAR(10)
            + N''Trong trường hợp muốn mua vải mang về ngay tại vườn, hãy trao đổi rõ giá theo cân, quy cách cắt bớt cành lá và thời gian nhận hàng cuối buổi để chủ vườn tiện chọn những chùm chín đều tươi mới nhất cho cả đoàn.'',
        N''6 việc cần chuẩn bị trước khi vào vườn vải'',
        N''Xác nhận trước với nhà vườn: Chốt giờ mở cổng, tọa độ đỗ xe (nhất là với xe 16–29 chỗ) và tình trạng thu hái trong ngày.'' + NCHAR(10)
            + N''Mang giày đế thấp chống trượt: Lối đi giữa các tán vải có thể hơi dốc hoặc ẩm sương sớm, tránh đi giày cao gót hay đế trơn.'' + NCHAR(10)
            + N''Chuẩn bị đồ chống nắng & nước uống: Mũ rộng vành, khăn thấm mồ hôi, nước lọc và quạt tay nhỏ cho ngày nắng hè.'' + NCHAR(10)
            + N''Tuân thủ khu vực tham quan: Đi theo lối đã hướng dẫn, nhường lối tại khu vực bà con đang gánh giỏ, cân hàng và đóng thùng.'' + NCHAR(10)
            + N''Xin phép trước khi chụp chân dung: Hỏi ý kiến người làm vườn khi muốn ghi hình cận cảnh công việc thu hái của họ.'' + NCHAR(10)
            + N''Mang toàn bộ rác cá nhân ra khỏi vườn: Không để lại chai nhựa, khăn giấy hay vỏ quả bừa bãi dưới gốc cây.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien'',
        ''vai-thieu,vai-chin-som'',
        ''chuan-bi-chuyen-tham-vuon-vai,mot-buoi-theo-nhip-thu-hoach-vai,tu-vuon-vai-den-ho-khuon-than'',
        30
    ),
    (
        ''STOPS'',
        ''diem-dung-mua-vai'',
        N''Chuyên đề 04 · Tuyến kết hợp vùng Lục Ngạn'',
        N''Từ vườn vải đến hồ nước, di tích và làng nghề'',
        N''Gợi ý các cụm điểm dừng tự túc thuận đường quanh vùng vải thiều: từ Bầu Tiên, hồ Khuôn Thần, hồ Cấm Sơn đến Đền Hả, Chùa Am Vãi và làng nghề mì Chũ.'',
        ''doi-ho.webp'',
        N''Mặt hồ xanh biếc nép giữa những triền đồi Lục Ngạn'',
        N''Cụm Vườn vải ↔ Đền Hả: Cách 2 – 5 km ngay trên trục xã Hồng Giang'' + NCHAR(10)
            + N''Cụm Vườn vải ↔ Hồ Khuôn Thần: Cách ~11 km đường nhựa bằng phẳng'' + NCHAR(10)
            + N''Cụm Mì Chũ ↔ Chùa Am Vãi: Cùng trục xã Nam Dương phía Nam cầu Chũ'' + NCHAR(10)
            + N''Cụm Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn: Phù hợp chuyến đi trọn ngày hoặc 2 ngày 1 đêm'',
        N''Thiết kế cung đường mùa vải mát lành, không chạy vòng vèo'',
        N''Thế mạnh lớn của du lịch Lục Ngạn là các vườn vải chín nằm đan xen ngay cạnh hồ nước sinh thái, di tích lịch sử Quốc gia và làng nghề truyền thống. Thay vì chỉ ghé vườn trong 2 giờ rồi quay về, bạn có thể ghép thành chuyến đi nửa ngày hoặc trọn 1 ngày rất cân bằng giữa trải nghiệm nông nghiệp buổi sáng và nghỉ dưỡng mát mẻ buổi chiều.'' + NCHAR(10) + NCHAR(10)
            + N''Lựa chọn dễ đi nhất cho gia đình là cụm Hồng Giang – Quý Sơn – Khuôn Thần: sáng 06:30 tham quan vườn vải hoặc điểm sinh thái Bầu Tiên, sau đó rẽ qua chiêm bái Đền Hả cổ kính thờ danh tướng Vũ Thành, trưa thưởng thức gà đồi – mì Chũ và chiều thư giãn dưới tán rừng thông ven hồ Khuôn Thần rộng 240 ha.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu yêu thích nghề thủ công và cảnh núi non, hãy chọn tuyến phía Nam cầu Chũ: sáng ghé vườn vải, giữa trưa rẽ vào thôn Thủ Dương (xã Nam Dương) ngắm những phên mì gạo Chũ phơi nắng dọc ngõ làng và mua mì khô tại xưởng, rồi chiều leo bậc đá ngắm toàn cảnh thung lũng sông Lục Nam từ đỉnh Chùa Am Vãi.'' + NCHAR(10) + NCHAR(10)
            + N''Với nhóm thích thiên nhiên rộng lớn và văn hóa vùng cao Tày – Nùng, hồ Cấm Sơn (rộng hơn 2.600 ha) cùng chợ phiên Tân Sơn là hành trình riêng đáng dành ít nhất nửa ngày tới một ngày trọn vẹn vì cách trung tâm thị trấn Chũ khoảng 30–35 km đường đồi uốn lượn.'',
        N''4 gợi ý ghép tuyến tự túc quanh mùa vải'',
        N''Tuyến nửa ngày nhẹ nhàng: Vườn vải Hồng Giang → Chiêm bái Đền Hả → Thưởng thức đặc sản trưa rồi quay về.'' + NCHAR(10)
            + N''Tuyến 1 ngày Vườn & Hồ: Sáng hái vải tại Hồng Giang / Bầu Tiên → Trưa ăn gà đồi, mì Chũ → Chiều dạo rừng thông & đi thuyền hồ Khuôn Thần.'' + NCHAR(10)
            + N''Tuyến 1 ngày Vườn & Làng nghề: Sáng thăm vườn vải → Đầu chiều ghé Làng nghề mì Chũ Thủ Dương → Cuối chiều ngắm hoàng hôn từ núi Am Vãi.'' + NCHAR(10)
            + N''Tuyến cuối tuần 2 ngày 1 đêm: Ngày 1 vùng vườn vải & Khuôn Thần → Ngày 2 du thuyền hồ Cấm Sơn, thưởng thức cá lòng hồ và ghé chợ phiên vùng cao Tân Sơn.'',
        ''sinh-thai-bau-tien,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu,den-ha-hong-giang,chua-am-vai'',
        ''vai-thieu,mi-chu,mat-ong,xoi-ngu-sac-banh-trung-kien'',
        ''tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
        40
    ),
    (
        ''GIFTS'',
        ''mua-vai-mang-ve'',
        N''Chuyên đề 05 · Chọn quà & Bảo quản'',
        N''Bí quyết chọn vải tươi, đọc nhãn và bảo quản đi xa'',
        N''Hướng dẫn chi tiết cách chọn từng chùm vải chuẩn vị tại gốc, kỹ thuật đóng thùng giữ tươi nhiều giờ và gợi ý kết hợp đặc sản khô Lục Ngạn mang đi xa.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều Lục Ngạn tươi ngon vừa hái tại vườn'',
        N''Độ tươi sau thu hoạch: 5 – 7 ngày nếu giữ mát đúng cách (4 – 8°C)'' + NCHAR(10)
            + N''Quy cách cắt cành: Giữ cuống cành dài 10 – 15 cm, tỉa bớt lá già'' + NCHAR(10)
            + N''Quà giữ lâu 6 – 12 tháng: Vải thiều sấy khô, Long vải, Mì gạo Chũ, Mật ong hoa vải'' + NCHAR(10)
            + N''Lưu ý vận chuyển xa: Thùng xốp/carton lót giấy thấm ẩm + túi đá gel cách nhiệt'',
        N''Giữ trọn vị giòn ngọt của trái vải từ sườn đồi về tới nhà'',
        N''Trái vải chín rất nhạy cảm với nắng nóng và độ ẩm kín khí: chỉ cần phơi nắng trong cốp xe nóng hoặc buộc chặt trong túi nilon kín hơi vài giờ là vỏ quả sẽ nhanh chóng chuyển màu nâu sẫm và giảm độ giòn. Vì vậy, khâu chọn quả ngay tại vườn và đóng gói đúng kỹ thuật quyết định gần như toàn bộ chất lượng món quà khi bạn mang về.'' + NCHAR(10) + NCHAR(10)
            + N''Khi chọn mua vải tươi, hãy nhìn kỹ phần gai trên vỏ quả: quả đạt độ chín ngon có gai phẳng, thưa và mịn tay, sắc vỏ đỏ đều từ vai tới đáy quả, không nứt vỏ hay ướt ở đầu cuống. Hỏi chủ vườn cắt chùm mới trong buổi sáng, giữ đoạn cành ngắn khoảng 10–15 cm để hạn chế mất nước nhưng tỉa bỏ bớt lá già cho gọn thùng.'' + NCHAR(10) + NCHAR(10)
            + N''Với hành trình di chuyển trên 4 tiếng bằng ô tô hoặc gửi quà liên tỉnh, hãy nhờ cơ sở xếp thành lớp vừa phải trong thùng xốp hoặc hộp carton thoáng khí có lót giấy báo/giấy thấm ẩm. Nếu dùng đá gel làm mát, luôn bọc giấy cách nhiệt ở một khoang riêng để đá không chạm trực tiếp vào vỏ quả gây bỏng lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Bên cạnh vải tươi, Lục Ngạn còn có bộ quà bền vững dùng được quanh năm rất tiện mang đi xa: vải thiều sấy khô và long vải sấy dẻo (được nhiều cơ sở như Hợp tác xã Phì Điền sản xuất), mật ong hoa vải thu hoạch tháng 3–4 và mì gạo Chũ Thủ Dương. Đừng quên đối chiếu tên cơ sở, địa chỉ, hạn dùng và mã truy xuất nguồn gốc nếu có trên bao bì.'',
        N''5 bước chọn và bảo quản đặc sản mùa vải mang về'',
        N''Nếm thử trước khi mua số lượng lớn: Kiểm tra độ ráo cùi, kích thước hạt và vị ngọt dịu tự nhiên của đúng lô vải đang cắt.'' + NCHAR(10)
            + N''Kiểm tra bao bì & mã truy xuất: Đọc rõ tên hợp tác xã/cơ sở sản xuất, ngày đóng gói và hướng dẫn bảo quản trên tem hộp.'' + NCHAR(10)
            + N''Đóng thùng thoáng và tránh nắng: Đặt thùng vải ở khoang có điều hòa hoặc nơi râm mát, không xếp hành lý nặng đè lên trên.'' + NCHAR(10)
            + N''Cất giữ ngăn mát sau khi về nhà: Tỉa rời quả còn cuống ngắn khoảng 1 cm, cho vào hộp lót giấy khô đặt ngăn mát 4–8°C dùng ngon nhất trong 5–7 ngày.'' + NCHAR(10)
            + N''Kết hợp thêm đặc sản khô: Ghép thêm 1–2 bó mì Chũ, hũ mật ong hoa vải hoặc túi vải sấy khô nếu cần biếu tặng người ở xa.'',
        ''vuon-vai-luc-ngan,lang-nghe-mi-chu'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong,mi-chu'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        50
    ),
    (
        ''RECAP'',
        ''mua-vai-2026'',
        N''Chuyên đề 06 · Hồ sơ tư liệu niên vụ'',
        N''Nhìn lại niên vụ vải thiều Lục Ngạn năm 2026'',
        N''Tổng hợp đầy đủ các mốc thời gian, quy mô sản lượng tại xã Lục Ngạn, danh sách 143 vườn vải đẹp đợt đầu và hoạt động xúc tiến du lịch mùa vải 2026.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Toàn cảnh vùng đồi vải và cây ăn quả Lục Ngạn mùa xúc tiến 2026'',
        N''Khung kế hoạch 2026: Vải sớm dự kiến từ 25/5 · Chính vụ từ 10/6 đến cuối tháng 6'' + NCHAR(10)
            + N''Diện tích xã Lục Ngạn: 3.320 ha (1.000 ha chín sớm · 2.320 ha chính vụ)'' + NCHAR(10)
            + N''Sản lượng ước 2026: Khoảng 10.000 tấn (500 tấn sớm · 9.500 tấn chính vụ)'' + NCHAR(10)
            + N''Vườn vải đẹp & Sự kiện: 143 vườn đợt đầu (QĐ 1165) · Hội nghị Bầu Tiên ngày 4/6/2026'',
        N''Toàn cảnh các dấu mốc đáng chú ý của niên vụ 2026'',
        N''Niên vụ 2026 ghi nhận nhiều tư liệu công khai hữu ích cho cả du khách lần đầu tìm hiểu Lục Ngạn lẫn các đơn vị tổ chức hành trình trải nghiệm. Trong kế hoạch sản xuất và tiêu thụ vụ 2026, xã Lục Ngạn dự kiến mở màn thu hoạch vải chín sớm từ khoảng ngày 25/5, sau đó bước vào chính vụ vải thiều từ khoảng ngày 10/6 kéo dài tới cuối tháng 6.'' + NCHAR(10) + NCHAR(10)
            + N''Theo số liệu xã Lục Ngạn công bố ngày 11/6/2026, tổng diện tích trồng vải trong phạm vi xã đạt 3.320 ha với sản lượng ước tính khoảng 10.000 tấn. Trong đó, nhóm vải chín sớm chiếm khoảng 1.000 ha (ước đạt 500 tấn) và vải thiều chính vụ chiếm phần lớn với 2.320 ha (ước đạt 9.500 tấn). Việc theo dõi rõ phạm vi số liệu giúp du khách hiểu chính xác quy mô vùng sản xuất trọng điểm.'' + NCHAR(10) + NCHAR(10)
            + N''Song song với sản xuất và kiểm tra mã số vùng trồng, Quyết định 1165/QĐ-UBND (đăng trên Cổng thông tin tỉnh Bắc Ninh) đã công nhận 143 vườn vải đẹp trong đợt đầu năm 2026 trên địa bàn 15 xã, phường của tỉnh. Đây là bước định hướng quan trọng nhằm nâng chuẩn cảnh quan, lối đi và khả năng đón khách du lịch sinh thái nông nghiệp.'' + NCHAR(10) + NCHAR(10)
            + N''Đặc biệt vào ngày 4/6/2026, Hiệp hội Du lịch tỉnh Bắc Ninh đã tổ chức Hội nghị kết nối và xúc tiến quảng bá du lịch mùa vải thiều năm 2026 tại điểm sinh thái Bầu Tiên, quy tụ đại diện các nhà vườn, điểm đến và doanh nghiệp lữ hành. Sự kiện khẳng định hướng đi bền vững: kết hợp trải nghiệm hái vải với cảnh quan hồ nước, di tích và đặc sản địa phương.'',
        N''Cách tham khảo dữ liệu niên vụ 2026 cho chuyến đi mới'',
        N''Dùng các mốc ngày làm khung tham chiếu: Mốc 25/5 và 10/6 giúp ước lượng sớm kỳ nghỉ, nhưng vẫn cần kiểm tra lịch mới công bố hằng năm.'' + NCHAR(10)
            + N''Phân biệt số liệu lịch sử và lịch hiện tại: Mọi con số 3.320 ha hay 10.000 tấn là hồ sơ ghi nhận của niên vụ 2026 tại xã Lục Ngạn.'' + NCHAR(10)
            + N''Chọn cụm điểm đến theo mô hình Bầu Tiên: Ưu tiên các tuyến kết nối nhà vườn với hồ nước, làng nghề như định hướng hội nghị xúc tiến.'' + NCHAR(10)
            + N''Liên hệ trực tiếp trước khi khởi hành: Dù vườn thuộc danh sách vườn đẹp năm 2026, giờ đón khách của từng hộ có thể thay đổi theo từng vụ.'',
        ''sinh-thai-bau-tien,vuon-vai-luc-ngan'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho'',
        ''nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SeasonTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

/* 3. Bổ sung 3 bài viết chuyên sâu cho Cẩm nang & các trang chuyên đề mùa vải */
IF OBJECT_ID(N'dbo.Articles', N'U') IS NOT NULL
BEGIN
    IF COL_LENGTH(N'dbo.Articles', N'linked_destinations') IS NOT NULL
    BEGIN
        EXEC (N'
        INSERT INTO dbo.Articles (
            slug, topic, title, summary, body, static_image, image_alt,
            image_credit, featured, sort_order, status, published_at,
            linked_destinations, linked_specialties, source_title, source_url
        )
        SELECT
            seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
            N''Ảnh minh họa của dự án'', 0, seed.sort_order, ''PUBLISHED'', SYSUTCDATETIME(),
            seed.linked_destinations, seed.linked_specialties, seed.source_title, seed.source_url
        FROM (VALUES
            (
                ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
                ''SEASON'',
                N''Hành trình Chỉ dẫn địa lý của vải thiều Lục Ngạn'',
                N''Từ những gốc vải đầu tiên thập niên 1960 trên đất đồi sỏi cơm đến chứng nhận Chỉ dẫn địa lý tại Việt Nam và Nhật Bản.'',
                N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và mở rộng mạnh mẽ từ đầu thập niên 1990. Qua nhiều thế hệ nông dân bền bỉ chọn lọc kỹ thuật tỉa tán, khoanh vỏ và giữ ẩm đất đồi, trái vải nơi đây đã trở thành nông sản biểu tượng mỗi mùa hè.'' + NCHAR(10) + NCHAR(10)
                    + N''Điểm làm nên chất lượng khác biệt của vải thiều Lục Ngạn là nền đất đồi sỏi cơm thoát nước nhanh kết hợp cùng tiểu khí hậu điều hòa từ hồ Cấm Sơn và hồ Khuôn Thần. Nhờ đó, chùm vải chín có vỏ mỏng đỏ tươi, gai vỏ phẳng mịn, cùi trắng ráo nước, hạt nhỏ và vị ngọt thanh dịu không gắt.'' + NCHAR(10) + NCHAR(10)
                    + N''Năm 2008, vải thiều Lục Ngạn được bảo hộ Chỉ dẫn địa lý tại Việt Nam. Đến ngày 12/3/2021, Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) tiếp tục cấp bằng bảo hộ Chỉ dẫn địa lý theo hồ sơ đăng ký số 107. Khi ghé vườn hoặc chọn mua sản vật, du khách có thể tìm hiểu thêm quy trình VietGAP, GlobalGAP và mã số vùng trồng trên bao bì để yên tâm về xuất xứ.'',
                ''vuon-vai.webp'',
                N''Chùm vải thiều chín đỏ trên sườn đồi Lục Ngạn'',
                80,
                ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son'',
                ''vai-thieu,vai-chin-som,mat-ong'',
                N''Cục Sở hữu trí tuệ Việt Nam về Chỉ dẫn địa lý vải thiều Lục Ngạn'',
                N''https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam''
            ),
            (
                ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
                ''GUIDE'',
                N''Bí quyết chọn và bảo quản vải thiều tươi mang đi xa'',
                N''Cách nhìn gai vỏ, chọn cành cắt buổi sáng và kỹ thuật đóng thùng xốp giữ vải tươi giòn từ 5 đến 7 ngày.'',
                N''Để chọn được chùm vải ngon ngay tại vườn, hãy quan sát phần gai trên vỏ quả: quả chín đều đạt chuẩn có gai phẳng, thưa và mịn tay, sắc vỏ đỏ tươi hoặc đỏ thẫm tự nhiên, không bị nứt vỏ hay thâm ướt ở đầu cuống. Nên ưu tiên những bó vải vừa cắt trong buổi sáng sớm khi lá còn xanh và cuống cành còn dẻo.'' + NCHAR(10) + NCHAR(10)
                    + N''Khi cần vận chuyển đường dài trên 4 tiếng bằng ô tô hoặc gửi quà đi tỉnh xa, hãy nhờ nhà vườn cắt chừa đoạn cuống cành dài khoảng 10–15 cm và tỉa bớt lá già. Xếp vải gọn vào thùng xốp hoặc hộp carton thoáng có lót giấy thấm ẩm ở đáy và thành thùng. Nếu dùng túi đá gel giữ lạnh, luôn bọc giấy cách nhiệt ở ngăn riêng để tránh đá chạm trực tiếp làm thâm vỏ quả.'' + NCHAR(10) + NCHAR(10)
                    + N''Về tới nhà, bỏ vải ra khỏi túi kín hơi, cắt rời từng quả còn lại một đoạn cuống ngắn khoảng 1 cm rồi xếp vào hộp lót giấy ăn khô đặt trong ngăn mát tủ lạnh ở nhiệt độ 4–8°C. Cách này giúp giữ được độ giòn, ráo cùi và hương ngọt dịu từ 5 đến 7 ngày; nếu muốn gửi quà xa hơn, bạn có thể chọn thêm vải thiều sấy khô, mật ong hoa vải hoặc mì gạo Chũ.'',
                ''ro-vai.webp'',
                N''Rổ vải thiều tươi chín đỏ mới hái tại vườn'',
                90,
                ''vuon-vai-luc-ngan,lang-nghe-mi-chu'',
                ''vai-thieu,vai-chin-som,vai-thieu-say-kho'',
                N''Thông tin du lịch Bắc Ninh về trải nghiệm hái vải'',
                N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html''
            ),
            (
                ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
                ''GUIDE'',
                N''Kết hợp hái vải tại vườn với Đền Hả và hồ Cấm Sơn'',
                N''Gợi ý phân bổ thời gian hợp lý giữa vườn vải Hồng Giang, di tích Đền Hả và hành trình ngắm mặt hồ rộng lớn phía Bắc.'',
                N''Nếu muốn chuyến đi mùa vải có đủ trải nghiệm nông nghiệp, di tích lịch sử và cảnh quan sông nước, bạn nên chia lịch trình theo cụm không gian thay vì di chuyển dàn trải. Buổi sáng từ 06:00 đến 09:30 là khung giờ lý tưởng nhất để vào các nhà vườn ở Hồng Giang, Quý Sơn hoặc điểm sinh thái Bầu Tiên khi tiết trời mát và bà con đang thu hoạch.'' + NCHAR(10) + NCHAR(10)
                    + N''Ngay sau buổi thăm vườn, chỉ mất khoảng 10 phút di chuyển trong khu vực Hồng Giang để ghé chiêm bái Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc. Không gian cổ kính dưới tán cây xanh là điểm dừng nghỉ rất dễ chịu trước bữa trưa với gà đồi và mì gạo Chũ.'' + NCHAR(10) + NCHAR(10)
                    + N''Với hồ Cấm Sơn nằm cách trung tâm Chũ khoảng 30–35 km về phía Bắc, mặt nước rộng hơn 2.600 ha cùng những đảo nhỏ và bản làng ven hồ phù hợp nhất cho buổi chiều thư thả hoặc chuyến đi 2 ngày 1 đêm kết hợp chợ phiên Tân Sơn. Trước khi khởi hành, hãy kiểm tra thời tiết và xác nhận trước dịch vụ thuyền hồ để chủ động thời gian quay về.'',
                ''doi-ho.webp'',
                N''Mặt hồ xanh trong giữa các triền đồi cây ăn quả'',
                100,
                ''vuon-vai-luc-ngan,den-ha-hong-giang,ho-cam-son,ho-khuon-than'',
                ''vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien'',
                N''Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm'',
                N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html''
            )
        ) AS seed (
            slug, topic, title, summary, body, static_image, image_alt, sort_order,
            linked_destinations, linked_specialties, source_title, source_url
        )
        WHERE NOT EXISTS (
            SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK)
            WHERE target.slug = seed.slug
        );
        ');
    END
    ELSE
    BEGIN
        EXEC (N'
        INSERT INTO dbo.Articles (
            slug, topic, title, summary, body, static_image, image_alt,
            image_credit, featured, sort_order, status, published_at
        )
        SELECT
            seed.slug, seed.topic, seed.title, seed.summary, seed.body, seed.static_image, seed.image_alt,
            N''Ảnh minh họa của dự án'', 0, seed.sort_order, ''PUBLISHED'', SYSUTCDATETIME()
        FROM (VALUES
            (
                ''hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
                ''SEASON'',
                N''Hành trình Chỉ dẫn địa lý của vải thiều Lục Ngạn'',
                N''Từ những gốc vải đầu tiên thập niên 1960 trên đất đồi sỏi cơm đến chứng nhận Chỉ dẫn địa lý tại Việt Nam và Nhật Bản.'',
                N''Theo hồ sơ của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều được đưa về trồng ở Lục Ngạn từ thập niên 1960 và mở rộng mạnh mẽ từ đầu thập niên 1990. Qua nhiều thế hệ nông dân bền bỉ chọn lọc kỹ thuật tỉa tán, khoanh vỏ và giữ ẩm đất đồi, trái vải nơi đây đã trở thành nông sản biểu tượng mỗi mùa hè.'' + NCHAR(10) + NCHAR(10)
                    + N''Điểm làm nên chất lượng khác biệt của vải thiều Lục Ngạn là nền đất đồi sỏi cơm thoát nước nhanh kết hợp cùng tiểu khí hậu điều hòa từ hồ Cấm Sơn và hồ Khuôn Thần. Nhờ đó, chùm vải chín có vỏ mỏng đỏ tươi, gai vỏ phẳng mịn, cùi trắng ráo nước, hạt nhỏ và vị ngọt thanh dịu không gắt.'' + NCHAR(10) + NCHAR(10)
                    + N''Năm 2008, vải thiều Lục Ngạn được bảo hộ Chỉ dẫn địa lý tại Việt Nam. Đến ngày 12/3/2021, Bộ Nông Lâm Ngư nghiệp Nhật Bản (MAFF) tiếp tục cấp bằng bảo hộ Chỉ dẫn địa lý theo hồ sơ đăng ký số 107. Khi ghé vườn hoặc chọn mua sản vật, du khách có thể tìm hiểu thêm quy trình VietGAP, GlobalGAP và mã số vùng trồng trên bao bì để yên tâm về xuất xứ.'',
                ''vuon-vai.webp'',
                N''Chùm vải thiều chín đỏ trên sườn đồi Lục Ngạn'',
                80
            ),
            (
                ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
                ''GUIDE'',
                N''Bí quyết chọn và bảo quản vải thiều tươi mang đi xa'',
                N''Cách nhìn gai vỏ, chọn cành cắt buổi sáng và kỹ thuật đóng thùng xốp giữ vải tươi giòn từ 5 đến 7 ngày.'',
                N''Để chọn được chùm vải ngon ngay tại vườn, hãy quan sát phần gai trên vỏ quả: quả chín đều đạt chuẩn có gai phẳng, thưa và mịn tay, sắc vỏ đỏ tươi hoặc đỏ thẫm tự nhiên, không bị nứt vỏ hay thâm ướt ở đầu cuống. Nên ưu tiên những bó vải vừa cắt trong buổi sáng sớm khi lá còn xanh và cuống cành còn dẻo.'' + NCHAR(10) + NCHAR(10)
                    + N''Khi cần vận chuyển đường dài trên 4 tiếng bằng ô tô hoặc gửi quà đi tỉnh xa, hãy nhờ nhà vườn cắt chừa đoạn cuống cành dài khoảng 10–15 cm và tỉa bớt lá già. Xếp vải gọn vào thùng xốp hoặc hộp carton thoáng có lót giấy thấm ẩm ở đáy và thành thùng. Nếu dùng túi đá gel giữ lạnh, luôn bọc giấy cách nhiệt ở ngăn riêng để tránh đá chạm trực tiếp làm thâm vỏ quả.'' + NCHAR(10) + NCHAR(10)
                    + N''Về tới nhà, bỏ vải ra khỏi túi kín hơi, cắt rời từng quả còn lại một đoạn cuống ngắn khoảng 1 cm rồi xếp vào hộp lót giấy ăn khô đặt trong ngăn mát tủ lạnh ở nhiệt độ 4–8°C. Cách này giúp giữ được độ giòn, ráo cùi và hương ngọt dịu từ 5 đến 7 ngày; nếu muốn gửi quà xa hơn, bạn có thể chọn thêm vải thiều sấy khô, mật ong hoa vải hoặc mì gạo Chũ.'',
                ''ro-vai.webp'',
                N''Rổ vải thiều tươi chín đỏ mới hái tại vườn'',
                90
            ),
            (
                ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
                ''GUIDE'',
                N''Kết hợp hái vải tại vườn với Đền Hả và hồ Cấm Sơn'',
                N''Gợi ý phân bổ thời gian hợp lý giữa vườn vải Hồng Giang, di tích Đền Hả và hành trình ngắm mặt hồ rộng lớn phía Bắc.'',
                N''Nếu muốn chuyến đi mùa vải có đủ trải nghiệm nông nghiệp, di tích lịch sử và cảnh quan sông nước, bạn nên chia lịch trình theo cụm không gian thay vì di chuyển dàn trải. Buổi sáng từ 06:00 đến 09:30 là khung giờ lý tưởng nhất để vào các nhà vườn ở Hồng Giang, Quý Sơn hoặc điểm sinh thái Bầu Tiên khi tiết trời mát và bà con đang thu hoạch.'' + NCHAR(10) + NCHAR(10)
                    + N''Ngay sau buổi thăm vườn, chỉ mất khoảng 10 phút di chuyển trong khu vực Hồng Giang để ghé chiêm bái Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc. Không gian cổ kính dưới tán cây xanh là điểm dừng nghỉ rất dễ chịu trước bữa trưa với gà đồi và mì gạo Chũ.'' + NCHAR(10) + NCHAR(10)
                    + N''Với hồ Cấm Sơn nằm cách trung tâm Chũ khoảng 30–35 km về phía Bắc, mặt nước rộng hơn 2.600 ha cùng những đảo nhỏ và bản làng ven hồ phù hợp nhất cho buổi chiều thư thả hoặc chuyến đi 2 ngày 1 đêm kết hợp chợ phiên Tân Sơn. Trước khi khởi hành, hãy kiểm tra thời tiết và xác nhận trước dịch vụ thuyền hồ để chủ động thời gian quay về.'',
                ''doi-ho.webp'',
                N''Mặt hồ xanh trong giữa các triền đồi cây ăn quả'',
                100
            )
        ) AS seed (slug, topic, title, summary, body, static_image, image_alt, sort_order)
        WHERE NOT EXISTS (
            SELECT 1 FROM dbo.Articles AS target WITH (UPDLOCK, HOLDLOCK)
            WHERE target.slug = seed.slug
        );
        ');
    END;
END;

/* 4. Làm giàu mô tả trang Giới thiệu (ABOUT_LANDSCAPE, ABOUT_CULTURE, ABOUT_LYCHEE) nếu đang ở bản seed cũ */
EXEC (N'
DECLARE @RichAbout TABLE (
    content_key VARCHAR(32) NOT NULL PRIMARY KEY,
    new_title NVARCHAR(160) NOT NULL,
    new_description NVARCHAR(800) NOT NULL,
    old_description NVARCHAR(800) NOT NULL
);

INSERT INTO @RichAbout (content_key, new_title, new_description, old_description)
VALUES
    (''ABOUT_LANDSCAPE'',
        N''Giữa đồi vườn và mặt hồ'',
        N''Cảnh quan Lục Ngạn trải rộng từ những triền đồi cây ăn quả hình mâm xôi ở Hồng Giang, Quý Sơn, Tân Mộc đến hai mặt hồ sinh thái lớn là hồ Khuôn Thần (khoảng 240 ha) và hồ Cấm Sơn (hơn 2.600 ha). Sự giao hòa giữa đồi sỏi cơm và làn gió mát mặt nước tạo nên tiểu khí hậu đặc trưng, giúp du khách dễ dàng kết hợp ghé vườn quả buổi sáng với nghỉ mát ven hồ buổi chiều.'',
        N''Cảnh quan Lục Ngạn thay đổi từ những đồi cây ăn quả đến mặt nước rộng của hồ Khuôn Thần và hồ Cấm Sơn. Với người thích thiên nhiên, chuyến ghé vườn có thể kết hợp một điểm dừng ven hồ để nhìn vùng đất này từ một góc khác.''),
    (''ABOUT_CULTURE'',
        N''Từ câu hát đến nghề làm mì'',
        N''Đời sống văn hóa Lục Ngạn lưu giữ nét giao thoa mộc mạc của các dân tộc Kinh, Tày, Nùng, Sán Chí, Cao Lan qua làn điệu dân ca Sloong hao, lễ hội Đền Hả tưởng nhớ danh tướng Vũ Thành và phiên chợ vùng cao Tân Sơn. Dọc sông Lục Nam, làng nghề mì gạo Chũ Thủ Dương gìn giữ bí quyết tráng bánh, phơi nắng sợi mì từ gạo Bao Thai Hồng, tạo nên thức quà nức tiếng gần xa.'',
        N''Sloong hao là một trong những làn điệu dân ca được gìn giữ ở vùng Lục Ngạn. Nghề làm mì gạo Chũ cũng kể câu chuyện về đời sống địa phương, từ cách làm sợi mì đến những sản phẩm du khách có thể tìm hiểu khi ghé làng nghề.''),
    (''ABOUT_LYCHEE'',
        N''Cây vải và nhịp sống nhà vườn'',
        N''Bén rễ từ thập niên 1960 trên đất đồi sỏi cơm, cây vải thiều đã gắn bó trọn bốn mùa cùng người nông dân Lục Ngạn — từ mùa hoa trắng tháng 3 gọi ong về làm mật đến mùa thu hái đỏ rực tháng 5–7. Được bảo hộ Chỉ dẫn địa lý tại Việt Nam (2008) và Nhật Bản số 107 (2021), mỗi chùm vải chín là kết tinh của quy trình chăm tỉa VietGAP, GlobalGAP và bàn tay cần mẫn của nhà vườn.'',
        N''Mùa vải gắn với công việc của nhà vườn, từ chăm cây đến hái, phân loại và đưa quả ra thị trường. Khi vải chín, các hoạt động tham quan và thưởng thức tại vườn giúp du khách hiểu thêm về công việc phía sau từng chùm quả.'');

UPDATE existing
SET existing.title = seed.new_title,
    existing.description = seed.new_description,
    existing.updated_at = SYSUTCDATETIME()
FROM dbo.SiteContents AS existing
INNER JOIN @RichAbout AS seed ON existing.content_key = seed.content_key
WHERE existing.description = seed.old_description
   OR NULLIF(LTRIM(RTRIM(existing.description)), N'''') IS NULL;

INSERT INTO dbo.SiteContents (content_key, title, description, status)
SELECT seed.content_key, seed.new_title, seed.new_description, ''PUBLISHED''
FROM @RichAbout AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SiteContents AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.content_key = seed.content_key
);
');

/* 5. Nạp 1 lịch mùa vải mẫu ở trạng thái nháp (published = 0) nếu bảng SeasonSchedules còn trống */
IF OBJECT_ID(N'dbo.SeasonSchedules', N'U') IS NOT NULL
BEGIN
    EXEC (N'
    INSERT INTO dbo.SeasonSchedules (starts_on, ends_on, source_url, published)
    SELECT ''2026-05-25'', ''2026-07-05'',
           N''https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html'',
           0
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.SeasonSchedules WITH (UPDLOCK, HOLDLOCK)
    );
    ');
END;

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 24_specialty_info_pages.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 22_rich_specialties_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.SpecialtyTopicPages cho 6 trang thông tin chuyên đề Đặc sản */
IF OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.SpecialtyTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_SpecialtyTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_SpecialtyTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_SpecialtyTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_SpecialtyTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_SpecialtyTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_SpecialtyTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_SpecialtyTopicPages_Status
            ON dbo.SpecialtyTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Đặc sản (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.SpecialtyTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''SEASONAL_MAP'',
        ''lich-dac-san-bon-mua'',
        N''Chuyên đề 01 · Nhịp mùa sản vật'',
        N''Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn'',
        N''Theo dõi trọn vẹn 12 tháng thu hoạch sản vật Lục Ngạn: từ mật ong hoa vải tháng 3, vải chín sớm – vải thiều tháng 5–7 đến nắng thu phơi mì Chũ và mùa cam bưởi thu đông.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả xanh tươi giữa các triền đồi Lục Ngạn'',
        N''Mùa Xuân (Tháng 1 – Tháng 4): Mật ong hoa vải, hoa nhãn · Xôi ngũ sắc & bánh trứng kiến'' + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – Tháng 7): Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – Tháng 10): Mì Chũ phơi nắng hanh Thủ Dương · Bưởi ngọt đầu vụ'' + NCHAR(10)
            + N''Mùa Đông (Tháng 11 – Tháng 1): Cam lòng vàng, cam ngọt & Rượu men lá Kiên Thành'',
        N''Vì sao mỗi mùa Lục Ngạn lại có một thức quà riêng khó trộn lẫn?'',
        N''Nhờ địa hình đồi sỏi cơm thoát nước nhanh đan xen cùng lưu vực sông Lục Nam và hai hồ lớn là hồ Khuôn Thần, hồ Cấm Sơn, vùng Lục Ngạn sở hữu vòng tuần hoàn nông sản trải dài suốt bốn mùa chứ không chỉ dừng lại ở mùa vải tháng 6.'' + NCHAR(10) + NCHAR(10)
            + N''Đầu xuân từ tháng 1 đến tháng 4 âm – dương lịch giao hòa là thời điểm lễ hội Đền Hả, chợ phiên Tân Sơn và mùa hoa vải nở trắng các triền đồi tháng 3. Đây cũng là mùa đồng bào vùng cao làm xôi ngũ sắc, bánh trứng kiến và các hộ nuôi ong khai thác những mẻ mật ong hoa vải thơm dịu đầu năm.'' + NCHAR(10) + NCHAR(10)
            + N''Bước sang mùa hạ (tháng 5 đến tháng 7), cả vùng đất chuyển sang sắc đỏ của vải chín sớm U Hồng, Thanh Hà rồi bùng nổ vào chính vụ vải thiều Lục Ngạn. Ngay sau mùa quả tươi, những lò sấy lại đỏ lửa chế biến vải sấy khô và long vải dẻo để giữ vị ngọt quanh năm.'' + NCHAR(10) + NCHAR(10)
            + N''Từ tháng 8 trở đi, tiết trời thu hanh nắng tạo điều kiện lý tưởng cho hàng nghìn phên mì gạo Chũ phơi dọc thôn Thủ Dương, nối tiếp bằng mùa bưởi ngọt, bưởi da xanh tháng 9–12 và thung lũng cam lòng vàng, cam ngọt rực rỡ dịp cuối năm.'',
        N''5 gợi ý lên lịch thưởng thức đặc sản đúng mùa'',
        N''Ghé tháng 3 – tháng 5: Ngắm mùa hoa vải, tìm hiểu mật ong hoa vải và thưởng thức ẩm thực vùng cao dịp chợ phiên.'' + NCHAR(10)
            + N''Đi tháng 5 – tháng 7: Ưu tiên trải nghiệm vải chín sớm và vải thiều chính vụ ngay tại nhà vườn.'' + NCHAR(10)
            + N''Ghé tháng 8 – tháng 10: Chọn ngày nắng ráo thăm làng nghề mì Chũ Thủ Dương và thưởng thức bưởi ngọt đầu mùa.'' + NCHAR(10)
            + N''Đi tháng 10 – tháng 1: Khám phá đồi cam lòng vàng, cam đường Canh ở Tân Mộc – Quý Sơn và sắm quà cuối năm.'' + NCHAR(10)
            + N''Quà sẵn sàng quanh năm: Mì Chũ, vải thiều sấy khô, mật ong hoa vải và rượu men lá Kiên Thành luôn thuận tiện mang đi xa.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,ho-cam-son'',
        ''mat-ong,vai-chin-som,vai-thieu,mi-chu,buoi-ngot-luc-ngan,cam-luc-ngan'',
        ''chon-dac-san-lam-qua,doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than'',
        10
    ),
    (
        ''CITRUS_ORCHARDS'',
        ''cam-buoi-va-trai-cay-co-mui'',
        N''Chuyên đề 02 · Mùa quả ngọt Thu – Đông'',
        N''Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn'',
        N''Khám phá bộ ba cây ăn quả có múi tạo nên sắc vàng rực rỡ mỗi độ thu đông tại Tân Mộc, Quý Sơn, Thanh Hải: đặc điểm từng giống, cách thử tại vườn và bảo quản đón Tết.'',
        ''cam.webp'',
        N''Những trái cam chín vàng rực trong giỏ mây Lục Ngạn'',
        N''Vùng trồng trọng điểm: Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải, Kiên Lao'' + NCHAR(10)
            + N''Mùa bưởi ngọt & da xanh: Tháng 9 – Tháng 12 dương lịch'' + NCHAR(10)
            + N''Mùa cam lòng vàng & cam ngọt: Tháng 10 – Tháng 1 (gần giáp Tết Nguyên đán)'' + NCHAR(10)
            + N''Chứng nhận & canh tác: Nhãn hiệu chứng nhận Cam Lục Ngạn · Quy trình VietGAP'',
        N''Hiểu rõ sự khác biệt giữa cam lòng vàng, cam ngọt và bưởi đồi'',
        N''Nếu mùa hè Lục Ngạn mang sắc đỏ của vải thiều thì từ cuối thu sang đông, những sườn đồi Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải lại bừng lên sắc vàng cam của vùng cây ăn quả có múi. Biên độ nhiệt ngày – đêm rõ rệt cuối năm giúp trái cam, trái bưởi tích tụ vị ngọt đậm tự nhiên cùng hương tinh dầu vỏ rất thơm.'' + NCHAR(10) + NCHAR(10)
            + N''Cam lòng vàng là giống phổ biến sớm hơn trong vụ thu đông: quả vừa tay, vỏ mỏng bóng, ruột vàng óng nhiều nước và có vị ngọt thanh dễ chịu, hợp cả ăn tươi lẫn ép nước. Trong khi đó, cam ngọt (cam đường Canh) chín rộ gần dịp cuối năm có kích thước nhỏ hơn, vỏ mỏng dính sát múi, dễ bóc và vị ngọt đậm hậu.'' + NCHAR(10) + NCHAR(10)
            + N''Song hành với hai giống cam là bưởi ngọt và bưởi da xanh trồng trên nền đồi thoát nước tốt tại Thanh Hải, Hồng Giang, Quý Sơn. Trái bưởi cầm chắc tay, múi ráo, tép giòn tan không he đắng và có lợi thế để ráo tự nhiên nhiều tuần mà vẫn giữ độ ngọt.'' + NCHAR(10) + NCHAR(10)
            + N''Nhiều nhà vườn hiện áp dụng bón phân hữu cơ vi sinh, bọc quả trên cây và canh tác theo chuẩn VietGAP. Khi ghé thăm điểm sinh thái Bầu Tiên hay thung lũng cam bưởi Tân Mộc, du khách có thể vừa dạo vườn chụp ảnh vừa nếm thử từng giống trước khi nhờ chủ vườn cắt quả còn nguyên cuống lá đóng thùng mang về.'',
        N''4 kinh nghiệm chọn cam, bưởi ngon tại vườn đồi'',
        N''Hỏi đúng giống quả đang độ ngọt: Phân biệt cam lòng vàng, cam ngọt và bưởi thu hoạch trong tuần để chọn hợp khẩu vị.'' + NCHAR(10)
            + N''Quan sát vỏ và cuống quả: Chọn quả vỏ căng mịn đều màu, còn nguyên đài cuống xanh tươi và không có vết dập.'' + NCHAR(10)
            + N''Cầm thử độ nặng tay với bưởi: Quả bưởi chắc nặng, tinh dầu vỏ thơm mát thường có múi mọng nước và ít bị khô đầu.'' + NCHAR(10)
            + N''Đóng thùng carton nhiều lớp thưa: Không chất quá cao hoặc đè nặng lên nhau để tránh rách vỏ tinh dầu khi đi đường dài.'',
        ''doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than'',
        ''cam-luc-ngan,buoi-ngot-luc-ngan'',
        ''chon-dac-san-lam-qua,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''MI_CHU_CRAFT'',
        ''nghe-lam-mi-gao-chu'',
        N''Chuyên đề 03 · Làng nghề truyền thống'',
        N''Mì Chũ Thủ Dương: Từ hạt gạo Bao Thai Hồng đến sợi mì dai'',
        N''Hành trình trăm năm của làng nghề bên sông Lục Nam — bí quyết chọn gạo đồi, tráng bánh thủ công, phơi nắng trên giàn nứa và cách nhận biết, nấu mì chuẩn vị.'',
        ''mi-gao.webp'',
        N''Những bó mì gạo Chũ khô xếp gọn trên mẹt tre'',
        N''Cái nôi làng nghề: Thôn Thủ Dương, xã Nam Dương (cách Chũ ~3 km)'' + NCHAR(10)
            + N''Nguyên liệu cốt lõi: Gạo Bao Thai Hồng trồng đất đồi & nước giếng trong mát'' + NCHAR(10)
            + N''Bảo hộ & chuẩn hóa: Nhãn hiệu tập thể Mì Chũ · Sản phẩm OCOP'' + NCHAR(10)
            + N''Thời gian giữ & chế biến: Bảo quản khô 6 – 12 tháng · Trụng nước sôi 2 – 3 phút'',
        N''Điều gì tạo nên độ dai mượt tự nhiên không phụ gia của sợi mì Chũ?'',
        N''Nằm bên dòng sông Lục Nam, thôn Thủ Dương (xã Nam Dương) là cái nôi hàng trăm năm của thương hiệu Mì Chũ nổi tiếng khắp trong và ngoài nước. Mỗi ngày nắng đẹp, đặc biệt vào mùa nắng hanh thu – đông, dọc các ngõ làng lại trắng muốt hàng nghìn phên bánh tráng phơi trên giàn nứa.'' + NCHAR(10) + NCHAR(10)
            + N''Linh hồn tạo nên chất sợi khác biệt của mì Chũ nằm ở hạt gạo Bao Thai Hồng trồng trên vùng đất đồi – loại gạo dẻo vừa, giàu tinh bột thơm, không bị bở nát khi gặp nước nóng. Gạo được vo kỹ, ngâm đủ giờ rồi xay thành bột nước sánh mịn bằng nguồn nước sạch bản địa.'' + NCHAR(10) + NCHAR(10)
            + N''Trên bếp hơi nóng, người thợ tráng từng lá bánh mỏng đều tay, đặt lên phên nứa phơi dưới nắng nhẹ cho tới khi bánh đạt độ se dẻo vừa phải mà không giòn gãy. Sau đó bánh được cuộn tròn, thái thành từng sợi đều tăm tắp rồi bó thành từng con mì gọn gàng mà không dùng hàn the hay chất bảo quản.'' + NCHAR(10) + NCHAR(10)
            + N''Bên cạnh mì gạo trắng truyền thống, nhiều cơ sở tại Thủ Dương còn sáng tạo các dòng mì rau củ tạo màu tự nhiên từ gấc, lá dứa, gạo lứt hay chùm ngây. Du khách ghé thăm làng nghề chỉ cách thị trấn Chũ khoảng 3 km và rất thuận đường kết hợp leo núi vãn cảnh Chùa Am Vãi ngay phía Nam.'',
        N''5 bước chọn mua và nấu mì Chũ chuẩn sợi dai'',
        N''Quan sát màu và bề mặt sợi: Chọn bó mì thẳng đều, màu trắng ngà tự nhiên (hoặc sắc rau củ dịu), không lốm đốm ẩm mốc.'' + NCHAR(10)
            + N''Ngửi hương gạo mới: Mì chuẩn có mùi thơm dịu tự nhiên của bột gạo sạch, không có mùi chua hay hóa chất lạ.'' + NCHAR(10)
            + N''Kiểm tra bao bì tại cơ sở: Xem rõ tên hộ sản xuất/HTX tại Thủ Dương – Nam Dương, trọng lượng, ngày đóng gói và hạn dùng.'' + NCHAR(10)
            + N''Trụng nước sôi 2–3 phút: Đun sôi nước rồi thả mì vào trụng nhanh, vớt ra xả qua nước mát để sợi săn dai trước khi nấu hoặc xào.'' + NCHAR(10)
            + N''Cất giữ nơi khô thoáng: Đóng kín phần mì chưa dùng hết trong túi khô ráo, tránh ẩm ướt hoặc ánh nắng chiếu trực tiếp.'',
        ''lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang'',
        ''mi-chu'',
        ''ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua'',
        30
    ),
    (
        ''HONEY_AND_PROCESSED'',
        ''mat-ong-va-san-vat-che-bien'',
        N''Chuyên đề 04 · Quà bền vững quanh năm'',
        N''Mật ong hoa vải, vải sấy khô và rượu men lá Kiên Thành'',
        N''Bộ ba đặc sản bảo quản tự nhiên từ 6 đến 12 tháng giúp du khách mang trọn hương vị vùng đồi Lục Ngạn về làm quà bất kể thời điểm nào trong năm.'',
        ''mat-ong.webp'',
        N''Hũ mật ong hoa vải vàng hổ phách bên hoa thơm'',
        N''Mật ong hoa vải: Khai thác tháng 3 – 5 khi ong vít nắp sáp, màu vàng hổ phách'' + NCHAR(10)
            + N''Vải sấy khô & Long vải: Sấy nhiều giai đoạn giữ vị ngọt mật, bảo quản 6 – 12 tháng'' + NCHAR(10)
            + N''Rượu men lá Kiên Thành: Gạo nếp ủ hơn 20 loại lá thuốc rừng vùng cao'' + NCHAR(10)
            + N''Lợi thế mang đi xa: Không cần giữ lạnh, phù hợp gửi biếu liên tỉnh quanh năm'',
        N''Cách người Lục Ngạn lưu giữ hương hoa trái bốn mùa trong từng món quà'',
        N''Không phải du khách nào cũng có dịp đến Lục Ngạn đúng vài tuần vải chín rộ tháng 6. Chính vì vậy, người dân bản địa đã phát triển những dòng đặc sản khai thác theo mùa hoa và chế biến sâu để giữ trọn hương vị đất đồi suốt bốn mùa mà vẫn cực kỳ gọn nhẹ khi vận chuyển.'' + NCHAR(10) + NCHAR(10)
            + N''Vào tháng 3 âm lịch, khi hàng chục nghìn hecta vải thiều và nhãn bung nở sắc hoa trắng vàng, người nuôi ong đưa đàn ong đặt giữa các sườn đồi không phun thuốc. Mật ong hoa vải Lục Ngạn chuẩn chỉ được quay ly tâm khi ong đã luyện mật đủ độ sánh và tự vít nắp sáp, cho màu vàng hổ phách sáng trong, thơm nhẹ và vị ngọt thanh.'' + NCHAR(10) + NCHAR(10)
            + N''Sau mùa trái tươi tháng 6–7, những trái vải thiều chín mọng được tuyển chọn đưa vào lò sấy truyền thống hoặc lò sấy tuần hoàn khí nóng trong nhiều ngày đêm. Thành phẩm là vải thiều sấy khô nguyên vỏ nâu giòn cùng long vải tách hạt dẻo mềm, cô đọng vị ngọt như mật để ăn cùng trà nóng hoặc nấu chè.'' + NCHAR(10) + NCHAR(10)
            + N''Ở vùng núi phía đông bắc xã Kiên Thành, đồng bào còn lưu giữ bí quyết làm men rượu từ hơn hai mươi loại lá thuốc rừng giã nhuyễn, ủ cùng gạo nếp và nước khe núi rồi chưng cất chậm trong chum sành. Nhờ quy trình chuẩn hóa sản phẩm OCOP và nhãn hiệu tập thể, du khách có thể yên tâm lựa chọn bộ quà bền vững này bất cứ lúc nào.'',
        N''5 lưu ý chọn và bảo quản bộ quà quanh năm'',
        N''Kiểm tra độ sánh và màu mật ong: Chọn mật vàng hổ phách đồng nhất, thơm mùi hoa vải nhẹ và đọc kỹ thông tin nguồn hoa trên nhãn.'' + NCHAR(10)
            + N''Không cho mật ong vào tủ lạnh: Để chai thủy tinh nắp kín ở nhiệt độ phòng mát mẻ để tránh mật bị kết tinh tự nhiên.'' + NCHAR(10)
            + N''Chọn vải sấy khô đều tay: Vỏ nâu cánh gián giòn nhẹ không cháy khét, phần cùi dẻo thơm, không bị ẩm dính tay.'' + NCHAR(10)
            + N''Bảo quản kín khí cho đồ sấy: Đựng long vải, vải sấy trong hũ thủy tinh hoặc túi zip hai lớp nơi thoáng mát dùng tốt 6–12 tháng.'' + NCHAR(10)
            + N''Gói chống sốc khi mang chai thủy tinh: Bọc kỹ chai mật ong và rượu men lá bằng giấy/xốp mềm trước khi xếp vào cốp xe.'',
        ''vuon-vai-luc-ngan,cho-phien-tan-son,ho-cam-son'',
        ''mat-ong,vai-thieu-say-kho,ruou-men-la-kien-thanh'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,nhin-lai-quang-ba-mua-vai-2026'',
        40
    ),
    (
        ''HIGHLAND_CUISINE'',
        ''am-thuc-vung-cao-va-cho-phien'',
        N''Chuyên đề 05 · Văn hóa ẩm thực bản địa'',
        N''Ẩm thực dân tộc vùng cao: Xôi ngũ sắc, bánh trứng kiến & chợ phiên'',
        N''Khám phá nét tinh hoa ẩm thực của đồng bào Tày, Nùng, Sán Dìu quanh hồ Cấm Sơn – Tân Sơn, từ màu lá rừng tự nhiên đến thời điểm đặt món chuẩn vị tại bản.'',
        ''doi-ho.webp'',
        N''Mặt hồ Cấm Sơn và vùng núi cao nơi lưu giữ ẩm thực bản địa Lục Ngạn'',
        N''Không gian bản địa: Tân Sơn, Phong Vân, Cấm Sơn, Sơn Hải, Kiên Thành'' + NCHAR(10)
            + N''Mùa lễ hội & đặc sản: Tháng 1 – Tháng 5 (nổi bật tiết Thanh minh tháng 3 âm lịch)'' + NCHAR(10)
            + N''Món đặc trưng: Xôi ngũ sắc nhuộm lá rừng, bánh trứng kiến (pẻng rày), gà đồi'' + NCHAR(10)
            + N''Khung giờ chợ phiên: Họp sớm 06:00 – 10:30 sáng tại các xã vùng cao'',
        N''Hương vị rừng núi trong mâm cơm và phiên chợ vùng cao Lục Ngạn'',
        N''Rời các triền đồi vải và làng nghề ven sông Lục Nam để ngược lên phía Bắc về vùng hồ Cấm Sơn và xã Tân Sơn, du khách sẽ bắt gặp một bức tranh ẩm thực mang đậm dấu ấn văn hóa của đồng bào Tày, Nùng, Sán Dìu. Đây là những món ăn ít khi bày bán sẵn quanh năm mà gắn chặt với tiết trời và nếp sinh hoạt cộng đồng.'' + NCHAR(10) + NCHAR(10)
            + N''Nổi bật nhất vào các dịp lễ hội đầu xuân và chợ phiên là xôi ngũ sắc với năm màu trắng, đỏ, tím, vàng, xanh tươi tắn. Toàn bộ sắc màu đều lấy tự nhiên từ lá cẩm, gấc, nghệ, hoa dành dành hay lá gừng giã lấy nước ngâm gạo nếp cái hoa vàng trước khi đồ trong chõ gỗ, tạo nên hương thơm thoang thoảng rất riêng.'' + NCHAR(10) + NCHAR(10)
            + N''Đặc biệt vào khoảng tiết Thanh minh (tháng 3 âm lịch), người dân vùng cao còn chế biến món bánh trứng kiến (pẻng rày). Nhân trứng kiến rừng sạch xào cùng hành phi thơm ngậy được bọc trong lớp bột nếp dẻo và gói bằng lá vả non hấp chín, tạo vị béo bùi hòa quyện cùng mùi lá rừng.'' + NCHAR(10) + NCHAR(10)
            + N''Trong hành trình khám phá vùng cao, du khách thường kết hợp dạo chợ phiên Tân Sơn sáng sớm, lắng nghe làn điệu hát Sli, Sloong hao mùa xuân và thưởng thức thêm cá lòng hồ Cấm Sơn, gà đồi cùng một chén nhỏ rượu men lá Kiên Thành ấm nồng.'',
        N''4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn'',
        N''Đi chợ phiên Tân Sơn từ sáng sớm: Chợ vùng cao họp nhộn nhịp nhất từ 06:00 đến 09:30 và thường tan trước 10:30 trưa.'' + NCHAR(10)
            + N''Đặt món trước ít nhất 1 ngày: Với xôi ngũ sắc hoặc bánh trứng kiến cho nhóm đông, hãy liên hệ trước với homestay hoặc hộ dân bản địa.'' + NCHAR(10)
            + N''Thưởng thức khi món còn ấm: Các món bánh gói lá và xôi đồ chõ gỗ giữ trọn độ dẻo thơm nhất ngay trong ngày.'' + NCHAR(10)
            + N''Kết hợp tuyến Hồ Cấm Sơn – Tân Sơn: Dành nửa ngày đến 2 ngày 1 đêm để trải nghiệm trọn vẹn cả cảnh quan mặt hồ và văn hóa bản địa.'',
        ''cho-phien-tan-son,ho-cam-son,ho-khuon-than'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mi-chu'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay'',
        50
    ),
    (
        ''GIFT_AND_QUALITY_GUIDE'',
        ''cam-nang-chon-qua-va-truy-xuat'',
        N''Chuyên đề 06 · Chọn mua & Bảo quản'',
        N''Bí quyết đọc nhãn, chọn đặc sản làm quà và bảo quản đi xa'',
        N''Hướng dẫn thực tế cách đối chiếu Chỉ dẫn địa lý, tem OCOP – mã truy xuất nguồn gốc, phân loại quà tươi – quà khô và mẹo đóng gói an toàn cho từng chặng đường.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều chín đỏ và các sản vật Lục Ngạn sẵn sàng mang làm quà'',
        N''Chứng nhận địa phương: Chỉ dẫn địa lý Vải thiều (VN & Nhật Bản) · Nhãn hiệu Mì Chũ, Cam, Mật ong'' + NCHAR(10)
            + N''Quà giữ 6 – 12 tháng: Mì Chũ, Vải sấy khô, Long vải, Mật ong hoa vải, Rượu men lá'' + NCHAR(10)
            + N''Trái cây giữ tươi: Vải tươi 5–7 ngày (4–8°C) · Cam 2–3 tuần · Bưởi 3–6 tuần'' + NCHAR(10)
            + N''Kiểm tra trước khi mua: Tên cơ sở/HTX, ngày đóng gói, hạn dùng & mã truy xuất'',
        N''Chọn đúng món quà theo quãng đường di chuyển và thói quen người nhận'',
        N''Niềm vui sau mỗi chuyến đi Lục Ngạn thường là những giỏ quà mang đậm hương vị quê hương gửi tặng gia đình, đồng nghiệp. Tuy nhiên, mỗi nhóm đặc sản lại có yêu cầu bảo quản khác nhau hoàn toàn: trái cây tươi cần độ thoáng mát và tránh va đập, trong khi đặc sản khô lại ưu tiên kín ẩm.'' + NCHAR(10) + NCHAR(10)
            + N''Với hành trình về trong ngày hoặc di chuyển dưới 4 tiếng, bạn có thể thoải mái chọn vải thiều tươi cắt chùm giữ nguyên cuống lá, cam lòng vàng, cam ngọt hoặc bưởi Lục Ngạn. Nếu phải đi xe đường dài hơn 4–6 tiếng trong mùa hè, hãy nhờ nhà vườn xếp vải vào thùng xốp/carton lót giấy thấm ẩm và bọc riêng túi đá gel cách nhiệt để vỏ quả không bị bỏng lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Với nhu cầu gửi quà liên tỉnh hoặc biếu tặng người cao tuổi, trẻ nhỏ ưa dùng quanh năm, bộ quà kết hợp mì gạo Chũ Thủ Dương, mật ong hoa vải, vải thiều sấy khô và long vải là lựa chọn cực kỳ an toàn vì có thể bảo quản tự nhiên từ 6 đến 12 tháng không cần tủ lạnh.'' + NCHAR(10) + NCHAR(10)
            + N''Dù mua trực tiếp tại vườn, tại xưởng làng nghề hay điểm trưng bày OCOP, thói quen quan trọng nhất là đọc kỹ bao bì: đối chiếu tên hợp tác xã hoặc cơ sở sản xuất tại Lục Ngạn, ngày đóng gói, hạn sử dụng, tem truy xuất nguồn gốc (nếu có) và ghi chú lại cách chế biến hay bảo quản cho người được tặng.'',
        N''6 bước kiểm tra trước khi thanh toán và đóng thùng mang về'',
        N''Xác định quãng đường & thời gian về: Chốt nhóm quà tươi giữ lạnh hay đồ khô bền vững trước khi mua số lượng lớn.'' + NCHAR(10)
            + N''Nếm thử đúng lô hàng định mua: Kiểm tra độ ráo cùi của vải, độ ngọt thanh của cam bưởi hoặc mùi thơm gạo mới của mì khô.'' + NCHAR(10)
            + N''Đọc tên cơ sở & địa chỉ sản xuất: Ưu tiên sản phẩm ghi rõ nguồn gốc hợp tác xã, làng nghề hoặc vùng trồng tại Lục Ngạn.'' + NCHAR(10)
            + N''Kiểm tra tem OCOP & mã truy xuất: Quét thử mã QR (nếu có) để xem thông tin vùng trồng, tiêu chuẩn VietGAP và chứng nhận.'' + NCHAR(10)
            + N''Đóng gói tách biệt đồ tươi và đồ khô: Không đặt bó mì Chũ hay hộp vải sấy chung thùng có đá gel hoặc trái cây dễ chảy nước.'' + NCHAR(10)
            + N''Ghi hướng dẫn bảo quản cho người nhận: Nhắc bỏ vải vào ngăn mát 4–8°C, để mật ong ở nhiệt độ phòng và trụng mì 2–3 phút.'',
        ''lang-nghe-mi-chu,vuon-vai-luc-ngan,doi-cam-buoi-tan-moc'',
        ''vai-thieu,mi-chu,mat-ong,cam-luc-ngan,vai-thieu-say-kho'',
        ''chon-dac-san-lam-qua,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SpecialtyTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 25_destination_info_pages.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 20_map_and_seasons.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.DestinationTopicPages cho 6 trang thông tin chuyên đề Địa điểm */
IF OBJECT_ID(N'dbo.DestinationTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.DestinationTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_DestinationTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_DestinationTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_DestinationTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_DestinationTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_DestinationTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_DestinationTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_DestinationTopicPages_Status
            ON dbo.DestinationTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Địa điểm (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.DestinationTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''LAKES_AND_NATURE'',
        ''ho-nuoc-va-sinh-thai'',
        N''Chuyên đề 01 · Hồ nước & Rừng thông'',
        N''Hồ Khuôn Thần & Hồ Cấm Sơn: Hai mặt nước xanh giữa vùng đồi'',
        N''So sánh trọn vẹn hai hồ sinh thái tiêu biểu của Lục Ngạn — từ không gian rừng thông, 5 đảo nổi dễ đi ở Khuôn Thần đến mặt hồ 2.600 ha kỳ vĩ vùng núi Kẹm Cấm Sơn.'',
        ''doi-ho.webp'',
        N''Mặt hồ xanh biếc và triền đồi thông yên bình tại Lục Ngạn'',
        N''Hồ Khuôn Thần: Rộng ~240 ha · 5 đảo thông · Cách Chũ ~11 km (xã Kiên Lao)'' + NCHAR(10)
            + N''Hồ Cấm Sơn: Rộng >2.600 ha · Hàng chục đảo & núi Kẹm · Cách Chũ ~30 km'' + NCHAR(10)
            + N''Khung giờ đẹp: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều'' + NCHAR(10)
            + N''Hoạt động nổi bật: Đi thuyền lòng hồ, dạo rừng thông, cắm trại & ghé bản ven hồ'',
        N''Chọn hồ Khuôn Thần dịu êm hay hồ Cấm Sơn hùng vĩ cho hành trình của bạn?'',
        N''Bên cạnh những đồi vải và vườn cam trĩu quả, hệ thống hồ nước lớn chính là lá phổi xanh điều hòa tiểu khí hậu cho toàn vùng Lục Ngạn. Hai hồ lớn nhất là hồ Khuôn Thần và hồ Cấm Sơn, mỗi nơi mang một vẻ đẹp và nhịp trải nghiệm rất khác nhau.'' + NCHAR(10) + NCHAR(10)
            + N''Hồ Khuôn Thần (xã Kiên Lao) chỉ cách thị trấn Chũ khoảng 11 km đường nhựa bằng phẳng, rộng chừng 240 ha với năm đảo thông nổi giữa mặt nước. Nhờ lối tiếp cận thuận tiện và bãi cỏ ven bờ rợp bóng thông, Khuôn Thần cực kỳ phù hợp cho gia đình có trẻ nhỏ, dã ngoại cuối tuần hoặc ghé nghỉ mát buổi chiều sau buổi sáng hái vải tại Hồng Giang.'' + NCHAR(10) + NCHAR(10)
            + N''Trong khi đó, hồ Cấm Sơn nằm ở vùng núi phía bắc giáp ranh Lạng Sơn (cách thị trấn Chũ khoảng 30 km) sở hữu diện tích mặt nước rộng hơn 2.600 ha (mùa mưa lên tới 3.000 ha) uốn lượn quanh dãy núi Kẹm. Hàng chục đảo nhỏ cùng những bến thuyền mộc và nếp nhà sàn của đồng bào Tày, Nùng ven hồ mang đến không gian khoáng đạt cho hành trình nửa ngày đến 2 ngày 1 đêm.'' + NCHAR(10) + NCHAR(10)
            + N''Ngoài hai hồ lớn, thung lũng Quý Sơn còn có điểm sinh thái Bầu Tiên — nơi kết hợp mặt hồ yên ả ngay giữa các triền vườn vải, cam, bưởi, rất tiện cho những chuyến đi ngắn tìm không gian xanh.'',
        N''5 lưu ý an toàn và giữ cảnh quan khi tham quan vùng hồ'',
        N''Kiểm tra thời tiết trước khi đi thuyền: Tránh ra giữa lòng hồ rộng vào thời điểm có gió mạnh hoặc mưa giông mùa hạ.'' + NCHAR(10)
            + N''Mặc áo phao đầy đủ: Luôn tuân thủ quy định an toàn khi lên thuyền tham quan tại Khuôn Thần và Cấm Sơn.'' + NCHAR(10)
            + N''Không đốt lửa dưới tán rừng thông: Giữ gìn phòng cháy rừng, đặc biệt trong mùa thu – đông hanh khô.'' + NCHAR(10)
            + N''Chuẩn bị áo khoác nhẹ khi đi sớm: Sáng sớm trên mặt hồ Cấm Sơn thường có sương mù và gió mát lạnh.'' + NCHAR(10)
            + N''Mang toàn bộ rác cá nhân về điểm tập kết: Giữ mặt nước và bãi cỏ ven hồ luôn sạch đẹp.'',
        ''ho-khuon-than,ho-cam-son,sinh-thai-bau-tien'',
        ''vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien'',
        ''tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay'',
        10
    ),
    (
        ''FRUIT_ORCHARDS'',
        ''vuon-cay-an-qua-bon-mua'',
        N''Chuyên đề 02 · Vườn cây & Sinh thái nông nghiệp'',
        N''Từ vườn vải Hồng Giang – Bầu Tiên đến thung lũng cam bưởi Tân Mộc'',
        N''Bản đồ các vùng vườn cây ăn quả mở đón khách theo mùa: sắc đỏ vải thiều tháng 5–7, không gian hồ – vườn bốn mùa ở Bầu Tiên và sắc vàng cam bưởi thu đông.'',
        ''vuon-vai.webp'',
        N''Những chùm vải chín đỏ trên triền đồi vườn cây ăn quả Lục Ngạn'',
        N''Mùa vải chín: Tháng 5 – Tháng 7 tại Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn'' + NCHAR(10)
            + N''Mùa cam bưởi: Tháng 9 – Tháng 1 tại Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải'' + NCHAR(10)
            + N''Mô hình kết hợp: Điểm sinh thái Bầu Tiên (thôn Đồng Giao, xã Quý Sơn)'' + NCHAR(10)
            + N''Khoảng cách từ Chũ: 3 – 12 km theo Quốc lộ 31 và đường liên xã'',
        N''Nhịp bốn mùa thay sắc áo trên các triền đồi cây ăn quả Lục Ngạn'',
        N''Địa hình đồi bát úp thoát nước tốt giúp Lục Ngạn trở thành vùng cây ăn quả trọng điểm suốt bốn mùa. Nếu ghé thăm đúng nhịp thu hoạch, bạn sẽ thấy những sườn đồi liên tục thay màu từ sắc hoa trắng tháng 3 sang sắc đỏ mùa vải tháng 5–7 rồi chuyển sang vàng cam rực rỡ cuối năm.'' + NCHAR(10) + NCHAR(10)
            + N''Vào mùa hè, vùng trọng điểm vườn vải trải dài dọc Hồng Giang, Giáp Sơn, Quý Sơn và Phượng Sơn. Nhiều nhà vườn và hợp tác xã đã chỉnh trang lối đi bê tông, giữ tán cây vừa tầm và chuẩn bị khu vực đón khách trải nghiệm hái thử, chụp ảnh và thưởng thức vải tươi tại gốc.'' + NCHAR(10) + NCHAR(10)
            + N''Từ tháng 9 đến tháng 1 dương lịch, tâm điểm lại chuyển về vùng Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải với những đồi bưởi ngọt, cam lòng vàng và cam đường Canh trĩu quả sà sát lối đi. Tiết trời thu đông hanh nắng rất dễ chịu để dạo vườn cả buổi sáng hoặc đầu giờ chiều.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu đi cùng gia đình có trẻ nhỏ và muốn một điểm dừng tích hợp nhiều loại cây ăn quả kèm mặt hồ xanh, điểm sinh thái Bầu Tiên (thôn Đồng Giao, Quý Sơn) là lựa chọn thuận tiện quanh năm.'',
        N''5 việc cần làm trước khi ghé vườn cây ăn quả'',
        N''Hỏi tình trạng quả chín trước 1–2 ngày: Mỗi khoảnh đồi chín lệch nhau vài ngày nên cần xác nhận vườn đang mở đón khách.'' + NCHAR(10)
            + N''Hỏi rõ chỗ đỗ xe & độ dốc lối đi: Đặc biệt quan trọng nếu đoàn có người cao tuổi hoặc đi xe 16–29 chỗ.'' + NCHAR(10)
            + N''Đi giày đế bám chống trượt: Đất đồi có thể hơi dốc hoặc ẩm sương vào sáng sớm.'' + NCHAR(10)
            + N''Cắt quả theo hướng dẫn chủ vườn: Không tự ý bẻ cành cấp hai, không rung cành làm rụng quả xanh.'' + NCHAR(10)
            + N''Đóng thùng giữ tươi nếu mua mang về: Nhờ nhà vườn tỉa gọn lá và xếp thùng thoáng khí.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,doi-cam-buoi-tan-moc'',
        ''vai-thieu,vai-chin-som,cam-luc-ngan,buoi-ngot-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,nhin-lai-quang-ba-mua-vai-2026'',
        20
    ),
    (
        ''CRAFT_VILLAGES'',
        ''lang-nghe-thu-duong'',
        N''Chuyên đề 03 · Làng nghề bên sông Lục Nam'',
        N''Khám phá Làng nghề mì Chũ Thủ Dương và cung đường phía Nam cầu Chũ'',
        N''Trải nghiệm nhịp lao động thủ công trăm năm tại thôn Thủ Dương, ngắm con đường phên mì phơi nắng và kết hợp leo đỉnh Am Vãi trong cùng một buổi.'',
        ''mi-gao.webp'',
        N''Những bó mì gạo khô trên mẹt tre tại làng nghề Thủ Dương'',
        N''Vị trí làng nghề: Thôn Thủ Dương, xã Nam Dương (cách trung tâm Chũ ~3 km)'' + NCHAR(10)
            + N''Thời điểm đẹp nhất: Ngày nắng hanh ráo (đẹp nhất Thu – Đông, mở quanh năm)'' + NCHAR(10)
            + N''Khung giờ xem làm mì: 07:30 – 10:30 sáng & 13:30 – 16:30 chiều'' + NCHAR(10)
            + N''Điểm kết hợp sát cạnh: Chùa Am Vãi trên dãy Huyền Đinh (cùng trục xã Nam Dương)'',
        N''Dạo bước giữa sắc trắng phên mì phơi nắng dọc thôn Thủ Dương'',
        N''Chỉ cần qua cầu Chũ rẽ về hướng xã Nam Dương khoảng 3 km là du khách đã chạm tới thôn Thủ Dương — cái nôi trăm năm của thương hiệu mì gạo Chũ bên dòng sông Lục Nam. Khác với những điểm tham quan đóng khung, làng nghề là không gian sinh hoạt sống động của hàng trăm hộ gia đình giữ nghề qua nhiều thế hệ.'' + NCHAR(10) + NCHAR(10)
            + N''Vào những ngày trời nắng ráo, đặc biệt từ mùa thu sang đông, khắp các khoảng sân, ngõ xóm và bãi đất thoáng dọc làng đều rực sáng những giàn phên nứa trải đầy lá bánh tráng trắng muốt. Hương thơm dịu của bột gạo Bao Thai Hồng mới tráng lan nhẹ trong nắng gió tạo nên ấn tượng rất riêng.'' + NCHAR(10) + NCHAR(10)
            + N''Ghé thăm đúng nhịp sản xuất buổi sáng từ 07:30 đến 10:30, bạn có thể quan sát trọn vẹn công đoạn vo gạo, xay bột nước, tráng bánh trên nồi hơi, phơi phên rồi cuộn bánh thái thành từng sợi đều tăm tắp. Nhiều cơ sở cũng chia sẻ cách phân biệt mì trắng truyền thống với mì rau củ từ gấc, lá dứa, gạo lứt.'' + NCHAR(10) + NCHAR(10)
            + N''Sau khi tìm hiểu nghề và chọn mua mì mới tại xưởng, bạn có thể chạy thẳng tiếp trục xã Nam Dương lên chân núi Huyền Đinh để chinh phục bậc đá Chùa Am Vãi và ngắm toàn cảnh thung lũng sông Lục Nam từ trên cao.'',
        N''4 lưu ý thực tế khi tham quan cơ sở làm mì Chũ'',
        N''Chọn ngày nắng ráo để đi: Những ngày mưa ẩm hầu hết các hộ sẽ tạm nghỉ tráng bánh và không phơi phên ngoài ngõ.'' + NCHAR(10)
            + N''Liên hệ trước nếu đi theo đoàn: Giúp cơ sở sắp xếp khu vực quan sát gọn gàng, không cản trở lối vận chuyển phên bánh.'' + NCHAR(10)
            + N''Giữ an toàn quanh khu vực nồi hơi: Khu tráng bánh có hơi nước nóng, cần đặc biệt chú ý khi đi cùng trẻ nhỏ.'' + NCHAR(10)
            + N''Không chạm tay vào phên bánh đang phơi: Giữ vệ sinh an toàn thực phẩm và tránh làm rách lá bánh đang se nắng.'',
        ''lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang'',
        ''mi-chu,vai-thieu-say-kho'',
        ''ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua'',
        30
    ),
    (
        ''HERITAGE_AND_SPIRITUAL'',
        ''di-tich-den-ha-chua-am-vai'',
        N''Chuyên đề 04 · Di tích lịch sử & Tâm linh'',
        N''Hành trình di tích Lục Ngạn: Đền Hả linh thiêng & Chùa Am Vãi trên mây'',
        N''Tìm hiểu dấu ấn phòng tuyến chống Tống thế kỷ XI tại Đền Hả Hồng Giang và nét cổ kính thời Lý – Trần cùng phiên chợ Âm Dương kỳ bí trên đỉnh núi Am Vãi.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Cảnh quan vùng đồi cây xanh quanh các điểm di tích lịch sử Lục Ngạn'',
        N''Đền Hả (Hồng Giang): Di tích Quốc gia · Thờ danh tướng Vũ Thành & Thân Cảnh Phúc'' + NCHAR(10)
            + N''Lễ hội Đền Hả: Tổ chức vào mùng 8 tháng Giêng âm lịch hằng năm'' + NCHAR(10)
            + N''Chùa Am Vãi (Nam Dương): Xây từ thời Lý – Trần trên đỉnh núi thuộc dãy Huyền Đinh'' + NCHAR(10)
            + N''Hội Chợ Âm Dương: Đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch'',
        N''Những dấu tích lịch sử trầm mặc giữa vùng cây trái trù phú'',
        N''Không chỉ nổi tiếng với nông sản, Lục Ngạn còn lưu giữ chiều sâu lịch sử lâu đời gắn với công cuộc giữ nước và đời sống tâm linh vùng Đông Bắc. Hai điểm đến tiêu biểu nhất là Đền Hả ở xã Hồng Giang và Chùa Am Vãi trên đỉnh núi thuộc dãy Huyền Đinh.'' + NCHAR(10) + NCHAR(10)
            + N''Nằm cách thị trấn Chũ chỉ khoảng 5 km về phía Tây ngay giữa vùng vải thiều Hồng Giang, Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia thờ Thân Cảnh Phúc và danh tướng Vũ Thành — những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt. Ngôi đền nép dưới tán cổ thụ xanh mát, rất phù hợp ghé chiêm bái kết hợp cùng buổi thăm vườn vải.'' + NCHAR(10) + NCHAR(10)
            + N''Ở phía Nam cầu Chũ, Chùa Am Vãi tọa lạc trên đỉnh núi cao khoảng 10 km tính từ trung tâm thị trấn. Ngôi chùa được xây dựng từ thời Lý – Trần và gắn với nhiều tích cổ như dấu chân Phật trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên, mở ra tầm nhìn bao quát cả thung lũng sông Lục Nam.'' + NCHAR(10) + NCHAR(10)
            + N''Đặc biệt vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch, chùa Am Vãi diễn ra phiên chợ Âm Dương độc đáo, nối tiếp nhịp hội xuân sau lễ hội rước kiệu Đền Hả mùng 8 tháng Giêng.'',
        N''5 kinh nghiệm khi tham quan Đền Hả và leo núi Chùa Am Vãi'',
        N''Trang phục trang nghiêm, gọn gàng: Lựa chọn quần áo lịch sự khi bước vào không gian thờ tự tại đền và chùa.'' + NCHAR(10)
            + N''Chuẩn bị giày thể thao khi lên Am Vãi: Đường lên chùa có đoạn bậc đá dốc cần giày bám tốt và mang theo nước lọc.'' + NCHAR(10)
            + N''Đi vào sáng sớm để săn mây trên đỉnh Am Vãi: Khoảng 06:30–08:30 không khí mát và tầm nhìn xuống thung lũng rất thoáng.'' + NCHAR(10)
            + N''Mang đèn pin & áo ấm nếu đi hội đêm: Dịp chợ Âm Dương đêm mùng 1/3 âm lịch trên đỉnh núi khá se lạnh.'' + NCHAR(10)
            + N''Ghép tuyến thuận đường theo hai bờ sông: Đền Hả hợp ghép cùng Hồng Giang – Khuôn Thần; Am Vãi hợp ghép cùng làng nghề mì Chũ.'',
        ''den-ha-hong-giang,chua-am-vai,lang-nghe-mi-chu'',
        ''mi-chu,vai-thieu,mat-ong'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chuan-bi-cho-chuyen-di-trong-ngay'',
        40
    ),
    (
        ''HIGHLAND_CULTURE'',
        ''cho-phien-va-van-hoa-vung-cao'',
        N''Chuyên đề 05 · Văn hóa dân tộc & Chợ phiên'',
        N''Chợ phiên Tân Sơn, hát Sloong hao & bản làng đồng bào vùng cao'',
        N''Hành trình ngược lên vùng núi phía Bắc Lục Ngạn để hòa mình vào phiên chợ sáng Tày – Nùng, nghe dân ca giao duyên mùa xuân và nếp sống ven lòng hồ Cấm Sơn.'',
        ''thu-hoach-vai.webp'',
        N''Nhịp sống lao động và sắc màu bản địa tại vùng Lục Ngạn'',
        N''Không gian văn hóa: Xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp, Kiên Thành'' + NCHAR(10)
            + N''Mùa hội đặc sắc: Tháng Giêng – Tháng 3 (Hội hát Sloong hao, hát Sli, Soọng Cô)'' + NCHAR(10)
            + N''Giờ họp chợ phiên: Rất sớm từ 06:00 – 10:30 sáng tại Tân Sơn'' + NCHAR(10)
            + N''Khoảng cách di chuyển: Cách trung tâm thị trấn Chũ ~30 – 35 km'',
        N''Tìm về nhịp sống mộc mạc của đồng bào vùng cao phía Bắc Lục Ngạn'',
        N''Vượt qua vùng đồi vườn trung tâm để đi chừng 30–35 km về phía Bắc là không gian núi rừng và bản làng của đồng bào Tày, Nùng, Sán Chí, Cao Lan ở các xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp. Đây là nơi lưu giữ đậm nét nhất bản sắc văn hóa phi vật thể và tập quán giao thương miền núi.'' + NCHAR(10) + NCHAR(10)
            + N''Vào các buổi chợ phiên sáng sớm ở Tân Sơn, người dân từ các thôn bản gùi măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông cụ xuống chợ từ lúc sương núi còn giăng lối. Không khí mua bán mộc mạc xen lẫn tiếng trò chuyện râm ran bên những sạp hàng ẩm thực nóng hổi tạo nên bức tranh vùng cao đầy sức sống.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa xuân từ tháng Giêng đến tháng 3 là thời điểm rộn ràng nhất với Hội hát Sloong hao, hát Sli và Soọng Cô — nơi những làn điệu dân ca đối đáp giao duyên vang vọng qua các sườn đồi và thu hút đông đảo du khách phương xa.'' + NCHAR(10) + NCHAR(10)
            + N''Vì quãng đường di chuyển qua đèo dốc quanh co và chợ họp rất sớm, du khách thường kết hợp chuyến đi Tân Sơn cùng trải nghiệm du thuyền hồ Cấm Sơn, nghỉ đêm tại bản hoặc thưởng thức rượu men lá Kiên Thành trong hành trình 1–2 ngày.'',
        N''4 lưu ý văn hóa và thời gian khi ghé chợ phiên vùng cao'',
        N''Xuất phát sớm trước 07:00 nếu đi từ Chũ: Chợ phiên Tân Sơn đông vui nhất từ 06:00–09:00 và thường tan nhanh sau 10:30.'' + NCHAR(10)
            + N''Kiểm tra lịch ngày phiên & hội xuân: Hỏi trước người dân hoặc đơn vị đón tiếp để đi đúng ngày họp chợ.'' + NCHAR(10)
            + N''Xin phép trước khi chụp ảnh chân dung: Tôn trọng đời sống riêng tư và trang phục truyền thống của bà con bản địa.'' + NCHAR(10)
            + N''Chủ động đổ xăng và đi tốc độ vừa phải: Tuyến đường đồi núi hướng Sơn Hải – Tân Sơn có nhiều khúc cua đẹp nhưng dốc.'',
        ''cho-phien-tan-son,ho-cam-son'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay'',
        50
    ),
    (
        ''ROUTES_AND_LOGISTICS'',
        ''cung-duong-va-di-chuyen'',
        N''Chuyên đề 06 · Cung đường, bản đồ & Lưu ý di chuyển'',
        N''Cách ghép cụm điểm đến Lục Ngạn, xem tọa độ & kinh nghiệm di chuyển'',
        N''Hướng dẫn chi tiết ba cụm tuyến không chạy vòng vèo từ thị trấn Chũ, cách tra địa chỉ hành chính hiện hành, đỗ xe và chuẩn bị trang phục cho từng địa hình.'',
        ''cam.webp'',
        N''Sản vật vùng đồi dọc các cung đường trải nghiệm quanh Lục Ngạn'',
        N''Cụm Tây & Trung tâm (3–11 km): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần'' + NCHAR(10)
            + N''Cụm Nam cầu Chũ (3–10 km): Làng nghề mì Chũ Thủ Dương ↔ Núi Chùa Am Vãi'' + NCHAR(10)
            + N''Cụm Đông Bắc vùng cao (30–35 km): Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn'' + NCHAR(10)
            + N''Lưu ý tra bản đồ: Dùng tọa độ cụ thể & địa chỉ xã Lục Ngạn (tỉnh Bắc Ninh từ 2025)'',
        N''Thiết kế hành trình tự túc thông minh từ thị trấn Chũ theo 3 cụm không gian'',
        N''Các điểm đến của Lục Ngạn phân bố rất rõ theo ba hướng xuất phát từ trung tâm Chũ và trục Quốc lộ 31. Nếu nắm được cấu trúc ba cụm này, bạn sẽ tiết kiệm hàng chục kilomet chạy xe vòng vèo và tận hưởng trọn vẹn từng khung giờ đẹp trong ngày.'' + NCHAR(10) + NCHAR(10)
            + N''Cụm thứ nhất nằm ở phía Tây – Tây Bắc (chỉ cách Chũ 3–11 km đường nhựa bằng phẳng): buổi sáng ghé vườn vải Hồng Giang hoặc điểm sinh thái Bầu Tiên (Quý Sơn), rẽ vào chiêm bái Đền Hả ngay trên trục Hồng Giang, rồi chiều lên dạo rừng thông ven hồ Khuôn Thần ở Kiên Lao.'' + NCHAR(10) + NCHAR(10)
            + N''Cụm thứ hai nằm ngay phía Nam cầu Chũ (cách 3–10 km): buổi sáng thăm làng nghề mì Chũ tại thôn Thủ Dương (xã Nam Dương) rồi tiếp tục đi lên chân núi Huyền Đinh để vãn cảnh Chùa Am Vãi vào buổi chiều mát.'' + NCHAR(10) + NCHAR(10)
            + N''Cụm thứ ba là hành trình vùng cao phía Đông Bắc (30–35 km): hồ Cấm Sơn và chợ phiên Tân Sơn nên được tách thành chuyến đi riêng trọn ngày hoặc 2 ngày 1 đêm. Ngoài ra, khi tra cứu bản đồ điện tử hiện nay, lưu ý nhiều tài liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang) trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh — hãy dùng ghim tọa độ trên bản đồ khám phá của từng địa điểm để đi chính xác nhất.'',
        N''6 bước chuẩn bị đường đi và phương tiện trước khi khởi hành'',
        N''Mở bản đồ khám phá trên trang Địa điểm: Xem trước vị trí tương đối giữa các điểm và bấm mở tọa độ trên OpenStreetMap.'' + NCHAR(10)
            + N''Ưu tiên một cụm tuyến cho chuyến đi 1 ngày: Tránh gộp cả phía Nam (Am Vãi) với vùng cao phía Bắc (Cấm Sơn) trong cùng một buổi.'' + NCHAR(10)
            + N''Hỏi bãi đỗ xe với đoàn đi ô tô lớn: Xe 16–29 chỗ nên xác nhận trước điểm quay đầu với chủ vườn hoặc cơ sở làng nghề.'' + NCHAR(10)
            + N''Chuẩn bị 2 kiểu trang phục nếu ghép điểm: Giày bám tốt cho vườn đồi/Am Vãi và trang phục kín đáo khi vào Đền Hả, Chùa Am Vãi.'' + NCHAR(10)
            + N''Mang nước uống & phương án dự phòng thời tiết: Nếu gặp mưa mùa hạ, chuyển từ leo đồi sang thăm làng nghề mì Chũ hoặc nghỉ ven hồ.'' + NCHAR(10)
            + N''Lưu số điện thoại điểm đón trước khi vào vùng núi: Một số đoạn đường ven hồ Cấm Sơn sóng di động có thể chập chờn.'',
        ''ho-khuon-than,vuon-vai-luc-ngan,lang-nghe-mi-chu,den-ha-hong-giang,ho-cam-son,cho-phien-tan-son'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.DestinationTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 26_article_info_pages.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL OR OBJECT_ID(N'dbo.Articles', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 16_editorial_topics.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.ArticleTopicPages cho 6 trang thông tin chuyên đề Cẩm nang */
IF OBJECT_ID(N'dbo.ArticleTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.ArticleTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_ArticleTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_ArticleTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_ArticleTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_ArticleTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_ArticleTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_ArticleTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_ArticleTopicPages_Status
            ON dbo.ArticleTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Cẩm nang (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.ArticleTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''HALF_DAY_AND_ONE_DAY'',
        ''lich-trinh-tu-di-mot-ngay'',
        N''Chuyên đề 01 · Lịch trình mẫu tự túc'',
        N''Thiết kế chuyến đi Lục Ngạn nửa ngày và 1 ngày trọn vẹn'',
        N''Cách ghép khung giờ sáng – trưa – chiều hợp lý theo từng mùa: từ hái vải bình minh, thăm làng nghề mì Chũ đến nghỉ mát bên hồ Khuôn Thần.'',
        ''thu-hoach-vai.webp'',
        N''Người hái vải mang giỏ tre giữa vườn cây buổi sáng tại Lục Ngạn'',
        N''Nhịp buổi sáng (06:00 – 10:30): Vườn cây ăn quả, làng nghề mì Chũ hoặc chợ phiên'' + NCHAR(10)
            + N''Nhịp buổi trưa (11:00 – 13:30): Thưởng thức gà đồi, mì Chũ & nghỉ mát tránh nắng'' + NCHAR(10)
            + N''Nhịp buổi chiều (14:00 – 17:00): Rừng thông hồ Khuôn Thần, Đền Hả hoặc Chùa Am Vãi'' + NCHAR(10)
            + N''Quỹ thời gian khuyên dùng: Nửa ngày (4–5 giờ) hoặc trọn 1 ngày (06:30 – 17:00)'',
        N''Chia nhịp sáng – trưa – chiều để chuyến đi nhẹ nhàng, không chạy ngược đường'',
        N''Điểm hấp dẫn của Lục Ngạn là các vườn cây ăn quả, làng nghề truyền thống, di tích và hồ nước nằm đan xen chỉ cách trung tâm Chũ 3–12 km. Vì vậy, bạn không cần chạy xe quá nhiều giờ mà vẫn có một chuyến đi 1 ngày rất cân bằng nếu sắp xếp đúng khung giờ nắng mát.'' + NCHAR(10) + NCHAR(10)
            + N''Khoảng thời gian vàng của buổi sáng từ 06:00 đến 09:30 nên dành trọn cho các hoạt động ngoài trời hoặc nhịp lao động bản địa: vào vườn vải Hồng Giang – Quý Sơn cắt chùm buổi sớm, dạo đồi cam bưởi Tân Mộc mùa thu đông hoặc xem bà con Thủ Dương tráng bánh, phơi phên mì Chũ.'' + NCHAR(10) + NCHAR(10)
            + N''Từ 11:00 đến 13:30 là lúc nắng lên cao, rất hợp rẽ về nghỉ ngơi tại điểm sinh thái Bầu Tiên hoặc khu vực trung tâm Chũ để dùng bữa trưa với gà đồi, mì gạo Chũ và kiểm tra lại đóng gói quà tươi.'' + NCHAR(10) + NCHAR(10)
            + N''Buổi chiều mát từ 14:00 trở đi, hãy di chuyển sang khu vực có bóng mát tự nhiên như tán rừng thông ven hồ Khuôn Thần, không gian cổ thụ Đền Hả hoặc leo bậc đá ngắm hoàng hôn trên núi Chùa Am Vãi trước khi quay về.'',
        N''5 bước lập lịch trình tự đi 1 ngày không bị cập rập'',
        N''Chọn 1 điểm trọng tâm buổi sáng: Vườn vải (mùa hạ), đồi cam bưởi (thu đông) hoặc làng nghề mì Chũ (quanh năm).'' + NCHAR(10)
            + N''Ghép thêm 1 điểm phụ cùng hướng: Hồng Giang đi kèm Đền Hả – Khuôn Thần; Thủ Dương đi kèm Chùa Am Vãi.'' + NCHAR(10)
            + N''Liên hệ trước 1–2 ngày với điểm đến: Xác nhận giờ mở cổng, tình trạng quả chín hoặc lịch tráng mì trong ngày.'' + NCHAR(10)
            + N''Chừa khoảng nghỉ trưa 1,5 – 2 tiếng: Giúp trẻ nhỏ và người cao tuổi giữ sức cho chặng chiều.'' + NCHAR(10)
            + N''Hẹn giờ lấy quà tươi trước khi rời vùng: Nếu mua trái cây mang về, dặn nhà vườn cắt vào cuối buổi để giữ độ tươi.'',
        ''vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than,lang-nghe-mi-chu'',
        ''vai-thieu,mi-chu,mat-ong'',
        ''chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon'',
        10
    ),
    (
        ''WEEKEND_AND_HIGHLAND'',
        ''hanh-trinh-cuoi-tuan-cam-son'',
        N''Chuyên đề 02 · Chuyến đi 2 ngày 1 đêm'',
        N''Cẩm nang cuối tuần 2 ngày 1 đêm: Vùng đồi trung tâm & Hồ Cấm Sơn'',
        N''Hướng dẫn phân bổ sức và thời gian cho chuyến đi dài hơi kết hợp vườn cây – hồ Khuôn Thần ngày đầu và du thuyền hồ Cấm Sơn – chợ phiên Tân Sơn sáng hôm sau.'',
        ''doi-ho.webp'',
        N''Mặt hồ phẳng lặng giữa những triền đồi xanh tại Lục Ngạn'',
        N''Ngày 1 (Khu vực Chũ – 11 km): Vườn cây theo mùa ↔ Đền Hả ↔ Hồ Khuôn Thần'' + NCHAR(10)
            + N''Ngày 2 (Vùng cao – 35 km): Chợ phiên Tân Sơn sáng sớm ↔ Hồ Cấm Sơn'' + NCHAR(10)
            + N''Thời điểm lý tưởng: Mùa xuân hội Sloong hao (T1–3), mùa vải (T6) & thu mát (T9–11)'' + NCHAR(10)
            + N''Chuẩn bị đặc biệt: Đặt trước thuyền hồ, homestay/ẩm thực bản địa & kiểm tra thời tiết'',
        N''Kết hợp trọn vẹn nhịp vườn đồi trung tâm và vùng hồ núi phía Bắc'',
        N''Nếu bạn muốn vượt ra ngoài khung cảnh vườn quả quen thuộc để cảm nhận không gian sông núi vùng cao Đông Bắc, hành trình 2 ngày 1 đêm kết hợp vùng đồi Chũ với hồ Cấm Sơn và xã Tân Sơn là lựa chọn hợp lý nhất.'' + NCHAR(10) + NCHAR(10)
            + N''Ngày đầu tiên, bạn giữ nhịp di chuyển nhẹ quanh bán kính 3–11 km từ thị trấn Chũ: sáng tham quan vườn vải Hồng Giang, điểm sinh thái Bầu Tiên hoặc làng nghề mì Chũ, trưa chiêm bái Đền Hả và chiều dạo rừng thông ven hồ Khuôn Thần.'' + NCHAR(10) + NCHAR(10)
            + N''Ngày thứ hai dành trọn cho tuyến đường đồi hướng lên Sơn Hải – Tân Sơn – Cấm Sơn (cách Chũ khoảng 30–35 km). Xuất phát từ sáng sớm giúp bạn kịp hòa vào phiên chợ vùng cao Tân Sơn trước 09:00, thưởng thức xôi ngũ sắc, bánh trứng kiến rồi lên thuyền ngắm mặt hồ Cấm Sơn rộng hơn 2.600 ha.'' + NCHAR(10) + NCHAR(10)
            + N''Do đường lên hồ Cấm Sơn và Tân Sơn có nhiều đoạn đèo dốc uốn lượn và dịch vụ thuyền hoặc bữa ăn bản địa thường chuẩn bị theo đặt trước, việc liên hệ chốt lịch trước với điểm đón sẽ quyết định chất lượng toàn chuyến đi.'',
        N''5 việc cần chuẩn bị cho chuyến đi cuối tuần lên vùng cao'',
        N''Đặt trước chỗ nghỉ, thuyền hồ & bữa ăn bản địa: Đặc biệt khi muốn thưởng thức cá lòng hồ, xôi ngũ sắc hay bánh trứng kiến.'' + NCHAR(10)
            + N''Kiểm tra dự báo thời tiết vùng núi: Tránh đi thuyền hồ Cấm Sơn khi có cảnh báo mưa lớn hoặc gió mạnh.'' + NCHAR(10)
            + N''Đổ đầy nhiên liệu tại khu vực trung tâm Chũ: Chủ động lộ trình trên tuyến đèo hướng Sơn Hải – Tân Sơn.'' + NCHAR(10)
            + N''Mang áo khoác mỏng & giày bám tốt: Sáng sớm trên lòng hồ và đường bản có sương và gió mát.'' + NCHAR(10)
            + N''Lưu bản đồ ngoại tuyến & số điện thoại chủ đón: Một số khe núi sóng điện thoại có thể yếu hơn khu trung tâm.'',
        ''ho-cam-son,cho-phien-tan-son,ho-khuon-than,sinh-thai-bau-tien'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,vai-thieu'',
        ''ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,tu-vuon-vai-den-ho-khuon-than,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''FAMILY_AND_SCHOOL_TRIPS'',
        ''kinh-nghiem-di-cung-gia-dinh-tre-nho'',
        N''Chuyên đề 03 · Gia đình & Nhóm đoàn'',
        N''Kinh nghiệm đi Lục Ngạn cho gia đình có trẻ nhỏ, người cao tuổi và nhóm đoàn'',
        N''Tiêu chí chọn nhà vườn lối đi phẳng, điểm dừng có bóng râm, chuẩn bị đồ dùng y tế – chống nắng và cách liên hệ trước khi đi xe 16–29 chỗ.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả rộng thoáng giữa các triền đồi Lục Ngạn'',
        N''Điểm ưu tiên dễ đi: Điểm sinh thái Bầu Tiên, Đền Hả, bờ hồ Khuôn Thần, đầu làng Thủ Dương'' + NCHAR(10)
            + N''Khung giờ dễ chịu nhất: Trước 09:00 sáng và sau 15:30 chiều để tránh nắng gắt'' + NCHAR(10)
            + N''Lưu ý xe đoàn (16–29 chỗ): Xác nhận trước điểm đỗ & quay đầu xe với chủ vườn/cơ sở'' + NCHAR(10)
            + N''Vật dụng thiết yếu: Giày đế bám, mũ rộng vành, nước uống, khăn ướt & túi rác cá nhân'',
        N''Chọn đúng điểm đến dễ tiếp cận để cả trẻ nhỏ và người lớn tuổi đều thấy thoải mái'',
        N''Không gian du lịch Lục Ngạn gắn liền với vườn đồi sản xuất và núi hồ tự nhiên, nên độ dốc, bóng râm và chỗ nghỉ chân ở từng điểm sẽ khác nhau đáng kể. Với chuyến đi có trẻ em, ông bà hoặc đoàn trường học, việc chọn điểm đến lối đi bằng phẳng sẽ giúp mọi người tận hưởng trọn vẹn hơn.'' + NCHAR(10) + NCHAR(10)
            + N''Những điểm ưu tiên hàng đầu là điểm sinh thái Bầu Tiên (có hồ nước, lối đi thoáng và chòi nghỉ), khuôn viên Đền Hả rợp bóng cổ thụ, khu vực đập và bờ rừng thông hồ Khuôn Thần hay các xưởng mì Chũ nằm ngay đầu ngõ bê tông thôn Thủ Dương.'' + NCHAR(10) + NCHAR(10)
            + N''Nếu đưa các em nhỏ vào vườn vải hoặc vườn cam, hãy hỏi trước chủ vườn khu cây thấp gần đường lớn thay vì leo lên đỉnh đồi dốc. Nên bắt đầu từ 06:30–08:30 sáng và kết thúc hoạt động ngoài trời trước 10:00 vào mùa hè để tránh say nắng.'' + NCHAR(10) + NCHAR(10)
            + N''Đối với đoàn đi xe 16–29 chỗ, cần thống nhất trước tọa độ cổng vào, bãi đỗ xe và số lượng người tham gia để cơ sở cử người hướng dẫn, đảm bảo an toàn khi đi qua khu vực bà con đang cân hàng hoặc bếp tráng bánh nóng.'',
        N''5 nguyên tắc an toàn khi đưa gia đình và nhóm đông đi trải nghiệm'',
        N''Hỏi trước độ dốc & chỗ ngồi nghỉ: Ưu tiên nhà vườn có đường bê tông/nhựa phẳng và mái che râm mát.'' + NCHAR(10)
            + N''Thống nhất rõ quy tắc an toàn cho trẻ: Tránh xa bếp hơi nóng ở xưởng mì và luôn mặc áo phao khi xuống thuyền hồ.'' + NCHAR(10)
            + N''Chốt điểm đỗ xe 16–29 chỗ trước khi vào ngõ: Tránh kẹt xe tại đường liên thôn vào cao điểm sáng mùa vải.'' + NCHAR(10)
            + N''Mang nước lọc, mũ nón & đồ sơ cứu cơ bản: Chuẩn bị băng gạc nhỏ, thuốc chống côn trùng và quạt tay.'' + NCHAR(10)
            + N''Chỉ định người phụ trách tập hợp đoàn: Quy định giờ quay lại xe và điểm tập kết rõ ràng trước khi vào vườn.'',
        ''sinh-thai-bau-tien,ho-khuon-than,den-ha-hong-giang,lang-nghe-mi-chu'',
        ''vai-chin-som,cam-luc-ngan,mi-chu'',
        ''chuan-bi-chuyen-tham-vuon-vai,chuan-bi-cho-chuyen-di-trong-ngay,doc-lich-mua-vai-luc-ngan'',
        30
    ),
    (
        ''FOUR_SEASONS_GUIDE'',
        ''cam-nang-di-luc-ngan-bon-mua'',
        N''Chuyên đề 04 · Đọc thời tiết & Bốn mùa'',
        N''Đi Lục Ngạn mùa nào đẹp nhất? Cẩm nang thời tiết và trải nghiệm 12 tháng'',
        N''Tổng hợp bức tranh trọn năm từ lễ hội xuân – hoa vải tháng 3, mùa vải chín rộ tháng 5–7, nắng thu phơi mì tháng 8–10 đến mùa cam bưởi vàng rực tháng 11–1.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên cành xanh tại vùng đồi Lục Ngạn'',
        N''Xuân (Tháng 1 – 4): Hội Đền Hả (8/1 ÂL), Chợ Âm Dương (1/3 ÂL), hoa vải & mật ong'' + NCHAR(10)
            + N''Hạ (Tháng 5 – 7): Vải chín sớm (U Hồng, Thanh Hà) & Chính vụ vải thiều Lục Ngạn'' + NCHAR(10)
            + N''Thu (Tháng 8 – 10): Phơi mì gạo Chũ dưới nắng hanh, cắm trại Khuôn Thần, bưởi đầu vụ'' + NCHAR(10)
            + N''Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt Tân Mộc – Quý Sơn & mua quà cuối năm'',
        N''Mỗi mùa ở Lục Ngạn mang một sắc màu cảnh quan và trải nghiệm khác biệt'',
        N''Nhiều người nghĩ du lịch Lục Ngạn chỉ có vài tuần tháng 6, nhưng thực tế vùng đất này có sức hút rõ rệt suốt cả bốn mùa nhờ sự chuyển tiếp nhịp nhàng giữa lễ hội văn hóa, mùa hoa và các vụ cây ăn quả.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Xuân (Tháng 1 – Tháng 4) mở màn với không khí lễ hội Đền Hả (mùng 8 tháng Giêng), phiên chợ Âm Dương trên đỉnh Am Vãi (đêm mùng 1/3 âm lịch), hội hát Sloong hao Tân Sơn và sắc hoa vải trắng ngần tháng 3 gọi ong về làm mật.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – Tháng 7) là cao điểm rực rỡ nhất với vải chín sớm U Hồng, Thanh Hà rồi đến chính vụ vải thiều nhuộm đỏ các sườn đồi Hồng Giang, Quý Sơn, Giáp Sơn, đi kèm những buổi chiều dạo mát bên hồ Khuôn Thần và hồ Cấm Sơn.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – Tháng 10) mang đến nắng hanh dịu mát, cực kỳ lý tưởng để thăm làng nghề mì Chũ Thủ Dương ngập tràn phên mì phơi nắng và cắm trại rừng thông. Cuối cùng, Mùa Đông (Tháng 11 – Tháng 1) là mùa thung lũng Tân Mộc – Quý Sơn rực vàng cam lòng vàng, cam ngọt và bưởi Lục Ngạn phục vụ dịp lễ Tết.'',
        N''4 gợi ý chọn thời điểm đi Lục Ngạn đúng sở thích của bạn'',
        N''Yêu văn hóa lễ hội & hoa rừng: Chọn tháng Giêng – tháng 3 âm lịch cho Đền Hả, Am Vãi, Tân Sơn và mùa hoa vải.'' + NCHAR(10)
            + N''Thích không khí thu hoạch sôi động: Lên lịch giữa tháng 5 đến cuối tháng 6 cho mùa vải chín sớm và chính vụ.'' + NCHAR(10)
            + N''Muốn dã ngoại mát mẻ & chụp ảnh làng nghề: Đi vào những ngày nắng hanh tháng 8–10.'' + NCHAR(10)
            + N''Săn vườn cam vàng & sắm quà cuối năm: Ghé Tân Mộc – Quý Sơn từ tháng 11 đến tháng 1 dương lịch.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang'',
        ''mat-ong,vai-thieu,mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai'',
        40
    ),
    (
        ''PACKING_AND_PHOTO_TIPS'',
        ''meo-chup-anh-va-mang-qua-ve'',
        N''Chuyên đề 05 · Nhiếp ảnh & Đóng gói quà'',
        N''Mẹo săn ảnh đẹp giữa mùa thu hoạch và quy tắc ứng xử – mang quà đi xa'',
        N''Cách chọn khung giờ ánh sáng xiên 06:30–08:30 tại vườn vải – làng nghề, xin phép khi chụp người lao động và giữ trái cây, đặc sản khô nguyên vị về tới nhà.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều tươi vừa thu hoạch được sắp xếp gọn gàng'',
        N''Giờ vàng chụp ảnh: 06:30 – 08:30 sáng (sương tan, nắng xiên) & 16:00 – 17:15 chiều'' + NCHAR(10)
            + N''Điểm ghi hình đặc trưng: Đồi vải Hồng Giang, phên mì Thủ Dương, rừng thông Khuôn Thần'' + NCHAR(10)
            + N''Quy tắc tại điểm đến: Xin phép trước khi chụp chân dung, không giẫm gốc cây/phên mì'' + NCHAR(10)
            + N''Mang quà đường dài: Tách riêng hộp trái cây tươi giữ mát (4–8°C) và túi đồ khô'',
        N''Ghi lại khoảnh khắc đẹp mà vẫn tôn trọng không gian lao động của người dân'',
        N''Ảnh đẹp nhất ở Lục Ngạn không đến từ những tiểu cảnh dàn dựng mà từ nhịp lao động chân thật: người làm vườn cắt chùm vải trong sương sớm, con đường phên mì trắng tinh dưới nắng thu Thủ Dương hay mặt hồ Khuôn Thần phẳng lặng soi bóng thông.'' + NCHAR(10) + NCHAR(10)
            + N''Để bắt được ánh sáng trong và màu sắc tự nhiên nhất, hãy đến điểm chụp vào khung 06:30–08:30 sáng hoặc 16:00–17:15 chiều. Tránh chụp giữa trưa nắng gắt vì màu lá và mặt nước dễ bị lóa.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tác nghiệp giữa khu vực bà con đang cân vải, bó chùm hoặc khiêng phên mì, hãy đứng nép gọn ở lối đi chính, luôn hỏi ý kiến trước khi chụp cận mặt người lao động và tuyệt đối không kéo cành cây hay chạm tay vào thực phẩm đang phơi.'' + NCHAR(10) + NCHAR(10)
            + N''Lúc mua đặc sản mang về, hãy tách riêng trái cây tươi (xếp thùng thoáng, lót giấy thấm ẩm, dùng đá gel bọc cách nhiệt nếu đi trên 4 tiếng) với các gói mì Chũ, vải sấy khô hay chai mật ong hoa vải để quà không bị ẩm hay va đập.'',
        N''5 quy tắc vàng khi chụp ảnh và đóng gói đặc sản mang về'',
        N''Xin phép trước khi chụp chân dung & vào vườn: Luôn hỏi ý kiến chủ vườn, thợ làm mì và người dân bản địa.'' + NCHAR(10)
            + N''Giữ khoảng cách tại khu vực sản xuất: Nhường đường cho xe chở giỏ quả và khu vực nồi tráng bánh nóng.'' + NCHAR(10)
            + N''Chọn quả còn cuống lá khi mua tại gốc: Hỏi nhà vườn cắt mới trong buổi sáng để giữ tươi lâu hơn.'' + NCHAR(10)
            + N''Đọc kỹ nhãn mác & hạn sử dụng: Đối chiếu tên cơ sở/hợp tác xã, tem OCOP và cách bảo quản trên bao bì.'' + NCHAR(10)
            + N''Không cất mật ong trong tủ lạnh & tách riêng đồ khô: Giữ mì Chũ, vải sấy nơi khô thoáng; bảo quản vải tươi 4–8°C.'',
        ''vuon-vai-luc-ngan,lang-nghe-mi-chu,ho-khuon-than'',
        ''vai-thieu,mi-chu,vai-thieu-say-kho,mat-ong'',
        ''bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,mot-buoi-theo-nhip-thu-hoach-vai'',
        50
    ),
    (
        ''ADMIN_UPDATES_AND_SOURCES'',
        ''cap-nhat-thong-tin-va-nguon-chinh-thuc'',
        N''Chuyên đề 06 · Tra cứu & Xác minh'',
        N''Hướng dẫn tra cứu địa chỉ mới, lịch công bố và nguồn tin chính thức'',
        N''Lưu ý quan trọng về địa giới hành chính xã Lục Ngạn (tỉnh Bắc Ninh từ 2025), cách kiểm tra lịch mùa vải đang hiệu lực và các kênh tư liệu chính thức của tỉnh.'',
        ''cam.webp'',
        N''Những trái cam Lục Ngạn chín vàng đặt trong giỏ mây truyền thống'',
        N''Cập nhật hành chính (từ 2025): Xã Lục Ngạn trực thuộc tỉnh Bắc Ninh'' + NCHAR(10)
            + N''Tư liệu cũ tham khảo: Một số nguồn trước 2025 ghi huyện Lục Ngạn, tỉnh Bắc Giang'' + NCHAR(10)
            + N''Kiểm tra lịch mùa vải: Đối chiếu trạng thái lịch công bố mới nhất trên trang Mùa vải chín'' + NCHAR(10)
            + N''Nguồn xác minh chính thức: Cổng Du lịch Bắc Ninh, Cục SHTT, Cổng Xã Lục Ngạn & MAFF'',
        N''Cách kiểm tra thông tin chính xác trước mỗi chuyến đi mới'',
        N''Khi tìm kiếm thông tin du lịch Lục Ngạn trên mạng, du khách rất dễ gặp hai vướng mắc: các bài viết cũ còn giữ tên địa danh hành chính trước năm 2025, và các dự báo mùa quả chín thay đổi theo thời tiết từng năm.'' + NCHAR(10) + NCHAR(10)
            + N''Về địa giới hành chính, nhiều tư liệu trước đây ghi huyện Lục Ngạn (tỉnh Bắc Giang), trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành từ Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền). Vì vậy, khi tìm đường trên ứng dụng bản đồ, bạn nên đối chiếu theo địa danh hiện hành và sử dụng trực tiếp ghim tọa độ của từng điểm đến trên trang Địa điểm.'' + NCHAR(10) + NCHAR(10)
            + N''Về lịch thu hoạch mùa vải, mọi con số như mốc 25/5 hay 10/6 hoặc quy mô 3.320 ha – 10.000 tấn trong hồ sơ niên vụ 2026 chỉ mang tính tư liệu tham chiếu theo từng năm. Trước mỗi chuyến đi, hãy xem khung Lịch mùa vải công bố mới nhất trên trang Mùa vải chín.'' + NCHAR(10) + NCHAR(10)
            + N''Mọi thông tin về Chỉ dẫn địa lý, chứng nhận OCOP, giá tham khảo hay lễ hội trên website đều ưu tiên dẫn kèm nguồn xác minh từ cơ quan quản lý nhà nước để du khách thuận tiện đối chiếu.'',
        N''4 bước kiểm chứng thông tin trước khi chốt kế hoạch khởi hành'',
        N''Kiểm tra lịch công bố hiện hành: Xem mục Khi nào nên đi? ở đầu trang Mùa vải chín hoặc trạng thái mùa của từng đặc sản.'' + NCHAR(10)
            + N''Dùng ghim tọa độ thay vì chỉ gõ tên chung: Mở trực tiếp bản đồ tương tác hoặc liên kết OpenStreetMap ở trang Địa điểm.'' + NCHAR(10)
            + N''Phân biệt dữ liệu lịch sử với lịch năm mới: Đọc rõ ghi chú niên vụ trên các bài viết tổng hợp và hồ sơ tư liệu.'' + NCHAR(10)
            + N''Xác nhận trực tiếp với điểm đón khách: Gọi hoặc nhắn hỏi nhà vườn, cơ sở làng nghề về giờ mở cửa trong ngày đi thực tế.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,den-ha-hong-giang'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''nhin-lai-quang-ba-mua-vai-2026,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,doc-lich-mua-vai-luc-ngan'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.ArticleTopicPages AS target WITH (UPDLOCK, HOLDLOCK)
    WHERE target.topic_key = seed.topic_key OR target.slug = seed.slug
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 27_home_info_pages.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.SiteContents', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó đến 04_homepage_content.sql trước.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Tạo bảng dbo.HomeTopicPages cho 6 trang thông tin chuyên đề Trang chủ */
IF OBJECT_ID(N'dbo.HomeTopicPages', N'U') IS NULL
BEGIN
    EXEC (N'
        CREATE TABLE dbo.HomeTopicPages (
            topic_key VARCHAR(32) NOT NULL CONSTRAINT PK_HomeTopicPages PRIMARY KEY,
            slug VARCHAR(80) NOT NULL CONSTRAINT UQ_HomeTopicPages_Slug UNIQUE,
            eyebrow NVARCHAR(120) NOT NULL,
            title NVARCHAR(180) NOT NULL,
            subtitle NVARCHAR(500) NOT NULL,
            cover_image VARCHAR(64) NOT NULL,
            cover_alt NVARCHAR(200) NOT NULL,
            key_facts NVARCHAR(1200) NULL,
            deep_dive_title NVARCHAR(180) NOT NULL,
            deep_dive_body NVARCHAR(MAX) NOT NULL,
            checklist_title NVARCHAR(180) NOT NULL,
            checklist_items NVARCHAR(2000) NOT NULL,
            linked_destinations VARCHAR(300) NULL,
            linked_specialties VARCHAR(300) NULL,
            linked_articles VARCHAR(400) NULL,
            sort_order INT NOT NULL,
            status VARCHAR(12) NOT NULL CONSTRAINT DF_HomeTopicPages_Status DEFAULT (''PUBLISHED''),
            updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_HomeTopicPages_UpdatedAt DEFAULT SYSUTCDATETIME(),
            CONSTRAINT CK_HomeTopicPages_Status CHECK (status IN (''DRAFT'', ''PUBLISHED'', ''ARCHIVED'')),
            CONSTRAINT CK_HomeTopicPages_SortOrder CHECK (sort_order BETWEEN 0 AND 9999)
        );

        CREATE INDEX IX_HomeTopicPages_Status
            ON dbo.HomeTopicPages (status, sort_order, topic_key);
    ');
END;

/* 2. Nạp dữ liệu đầy đủ cho 6 trang thông tin chuyên đề Trang chủ (chỉ chèn nếu chưa tồn tại) */
EXEC (N'
INSERT INTO dbo.HomeTopicPages (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order, status
)
SELECT
    seed.topic_key, seed.slug, seed.eyebrow, seed.title, seed.subtitle, seed.cover_image, seed.cover_alt,
    seed.key_facts, seed.deep_dive_title, seed.deep_dive_body, seed.checklist_title, seed.checklist_items,
    seed.linked_destinations, seed.linked_specialties, seed.linked_articles, seed.sort_order, ''PUBLISHED''
FROM (VALUES
    (
        ''OVERVIEW_LAND_HERITAGE'',
        ''tong-quan-vung-dat-luc-ngan'',
        N''Chuyên đề 01 · Tổng quan vùng đất'',
        N''Bức tranh toàn cảnh Lục Ngạn: Địa hình đồi – hồ – thung lũng và cập nhật địa giới'',
        N''Nắm nhanh vị trí cửa ngõ Đông Bắc, cấu trúc 3 tầng địa hình đồi cây ăn quả – hồ lớn – núi rừng, và thông tin hành chính xã Lục Ngạn thuộc tỉnh Bắc Ninh từ năm 2025.'',
        ''gioi-thieu-luc-ngan.webp'',
        N''Thung lũng vườn cây ăn quả rộng mở giữa các triền đồi Lục Ngạn'',
        N''Vị trí cửa ngõ: Cách Hà Nội ~90 km về phía Đông Bắc theo trục Quốc lộ 31'' + NCHAR(10)
            + N''Cấu trúc địa hình: Đồi bát úp sỏi cơm · Hồ Khuôn Thần & Cấm Sơn · Núi Huyền Đinh'' + NCHAR(10)
            + N''Địa giới từ 2025: Xã Lục Ngạn (tỉnh Bắc Ninh), trước đây ghi huyện Lục Ngạn (Bắc Giang)'' + NCHAR(10)
            + N''Nền văn hóa giao thoa: Cộng đồng Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí, Hoa'',
        N''Vì sao vùng đồi và hai hồ nước lớn làm nên bản sắc riêng của Lục Ngạn?'',
        N''Nằm bên dòng sông Lục Nam trên sườn chuyển tiếp giữa vùng đồng bằng và núi rừng Đông Bắc, Lục Ngạn sở hữu địa hình đồi bát úp xen kẽ thung lũng màu mỡ. Nhờ hai mặt nước điều hòa khí hậu rộng lớn là hồ Khuôn Thần (~240 ha) và hồ Cấm Sơn (hơn 2.600 ha), khu vực này có tiểu khí hậu mát ẩm vào đêm và nắng ráo ban ngày — điều kiện vàng để hình thành vùng cây ăn quả chuyên canh lớn bậc nhất miền Bắc.'' + NCHAR(10) + NCHAR(10)
            + N''Đời sống văn hóa Lục Ngạn là sự gặp gỡ tự nhiên của nhiều cộng đồng dân tộc Kinh, Nùng, Tày, Sán Dìu, Cao Lan, Sán Chí... Từ tiếng hát Sloong hao giao duyên trong chợ phiên vùng cao Tân Sơn, nếp nhà sàn ven hồ Cấm Sơn đến nghề tráng mì gạo trăm năm bên sông Lục Nam ở Thủ Dương hay lễ hội Đền Hả đầu năm, mỗi nẻo đường đều lưu giữ một câu chuyện lao động và tín ngưỡng bản địa.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tra cứu bản đồ hoặc hồ sơ cũ trước năm 2025, du khách thường gặp tên hành chính cũ là huyện Lục Ngạn, tỉnh Bắc Giang. Hiện nay, theo sắp xếp hành chính từ năm 2025, xã Lục Ngạn trực thuộc tỉnh Bắc Ninh (hình thành trên cơ sở Tân Hoa, Tân Quang, Giáp Sơn, Đồng Cốc và Phì Điền); do đó cách chuẩn nhất khi tự lái xe là lưu thẳng ghim tọa độ và tên điểm đến cụ thể.'',
        N''4 điều cần biết ngay trong lần đầu tìm hiểu Lục Ngạn'',
        N''Lục Ngạn đẹp suốt cả bốn mùa: Không chỉ có mùa vải thiều tháng 5–7 mà còn rộn ràng hoa vải tháng 3, mì Chũ nắng thu và thung lũng cam bưởi thu đông.'' + NCHAR(10)
            + N''Khoảng cách giữa các điểm quanh Chũ rất gần: Vườn vải Hồng Giang, Đền Hả, Bầu Tiên, làng nghề Thủ Dương và Khuôn Thần chỉ cách trung tâm 3–12 km.'' + NCHAR(10)
            + N''Khu vực vùng cao phía Bắc giàu bản sắc: Hồ Cấm Sơn và chợ phiên Tân Sơn cách trung tâm 30–35 km, thích hợp cho lịch 1 ngày dài hoặc cuối tuần 2N1Đ.'' + NCHAR(10)
            + N''Đối chiếu địa danh trên bản đồ trước khi đi: Kết hợp tên xã/thôn và tọa độ GPS trên mục Địa điểm để dẫn đường chính xác.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,den-ha-hong-giang,sinh-thai-bau-tien'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan'',
        10
    ),
    (
        ''FOUR_SEASONS_CALENDAR'',
        ''hanh-trinh-bon-mua-luc-ngan'',
        N''Chuyên đề 02 · Nhịp điệu 4 mùa'',
        N''Đi Lục Ngạn cả bốn mùa: Từ hoa vải tháng 3 đến cam bưởi thu đông'',
        N''Không chỉ có vài tuần vải chín tháng 6, Lục Ngạn đón khách quanh năm với lễ hội xuân, cao điểm mùa hạ, phên mì Chũ nắng thu và thung lũng cam vàng mùa đông.'',
        ''vuon-vai.webp'',
        N''Chùm vải chín đỏ trên tán lá xanh giữa vùng đồi Lục Ngạn'',
        N''Mùa Xuân (Tháng 1 – 4): Lễ hội Đền Hả, Chợ Âm Dương, mùa hoa vải & mật ong tháng 3'' + NCHAR(10)
            + N''Mùa Hạ (Tháng 5 – 7): Vải chín sớm U Hồng – Thanh Hà (T5) & Vải thiều chính vụ (T6)'' + NCHAR(10)
            + N''Mùa Thu (Tháng 8 – 10): Mùa nắng đẹp phơi mì Chũ Thủ Dương, cắm trại hồ Khuôn Thần'' + NCHAR(10)
            + N''Mùa Đông (Tháng 11 – 1): Cam lòng vàng, cam ngọt, bưởi Tân Mộc & đặc sản Tết'',
        N''Khám phá vòng tuần hoàn lễ hội, mùa hoa và mùa quả suốt 12 tháng'',
        N''Nhiều du khách từng nghĩ Lục Ngạn chỉ nhộn nhịp trong khoảng ba tuần vải thiều chín rộ giữa tháng 6. Thực tế, vùng đất này vận hành như một bảo tàng nông nghiệp và lễ hội sống động suốt 12 tháng, mỗi quý mang một gam màu cảnh quan và hương vị đặc trưng.'' + NCHAR(10) + NCHAR(10)
            + N''Tháng Giêng đến tháng Ba âm lịch là mùa du xuân tâm linh và giao duyên vùng cao: trẩy hội Đền Hả mùng 8 tháng Giêng, phiên chợ Âm Dương Chùa Am Vãi đêm mùng 1/3 âm lịch, nghe hát Sloong hao Tân Sơn và ngắm các sườn đồi phủ sắc hoa vải trắng gọi đàn ong về làm mật tinh khiết.'' + NCHAR(10) + NCHAR(10)
            + N''Mùa Hạ (tháng 5–7) bước vào mùa quả ngọt biểu tượng với đợt vải chín sớm (U Hồng, Thanh Hà) từ giữa tháng 5 và cao điểm vải thiều chính vụ tháng 6, kết hợp giải nhiệt dưới rừng thông hồ Khuôn Thần hay lòng hồ Cấm Sơn. Sang Thu (tháng 8–10), tiết trời hanh khô mang đến con đường phên mì gạo Chũ trắng muốt ở Thủ Dương, rồi nhường chỗ cho Mùa Đông (tháng 11–1) rực sắc vàng cam bưởi vùng Tân Mộc – Quý Sơn.'',
        N''4 cách chọn mùa ghé thăm Lục Ngạn hợp gu trải nghiệm'',
        N''Yêu lễ hội văn hóa & mật ong mới quay: Chọn tháng 1–4 dương lịch (ghé Đền Hả, Chùa Am Vãi, Chợ phiên Tân Sơn).'' + NCHAR(10)
            + N''Mê chụp ảnh quả đỏ & tự tay cắt chùm tại gốc: Chọn giữa tháng 5 (vải chín sớm) hoặc giữa tháng 6 (chính vụ vải thiều).'' + NCHAR(10)
            + N''Thích thời tiết mát, nhiếp ảnh làng nghề & cắm trại: Chọn tháng 8–10 nắng hanh ghé Thủ Dương và hồ Khuôn Thần.'' + NCHAR(10)
            + N''Tìm cam bưởi ngọt & sắm quà cuối năm: Chọn tháng 11–1 tại các đồi cam Tân Mộc, Quý Sơn kết hợp mua mì Chũ, vải sấy.'',
        ''vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,den-ha-hong-giang'',
        ''mat-ong,vai-thieu,mi-chu,cam-luc-ngan'',
        ''doc-lich-mua-vai-luc-ngan,mot-buoi-theo-nhip-thu-hoach-vai,chuan-bi-cho-chuyen-di-trong-ngay'',
        20
    ),
    (
        ''LYCHEE_SEASON_HIGHLIGHT'',
        ''tam-diem-mua-vai-thieu'',
        N''Chuyên đề 03 · Mùa quả biểu tượng'',
        N''Vải thiều Lục Ngạn: Từ đất đồi sỏi cơm đến Chỉ dẫn địa lý Nhật Bản'',
        N''Giải mã sức hút của thức quả mùa hạ: khung thu hoạch tháng 5–7, hai nhóm vải sớm và chính vụ, tiêu chuẩn VietGAP – GlobalGAP và cách ghé vườn đúng nhịp.'',
        ''thu-hoach-vai.webp'',
        N''Người làm vườn thu hoạch chùm vải thiều đỏ mọng vào buổi sáng sớm'',
        N''Khung mùa vụ: Tháng 5 – Đầu tháng 7 (Chính vụ thường rộ nhất trong tháng 6)'' + NCHAR(10)
            + N''Bảo hộ chất lượng: Chỉ dẫn địa lý Việt Nam (2008) & Nhật Bản số 107 (12/3/2021)'' + NCHAR(10)
            + N''Hai nhóm giống chính: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Vùng vườn tiêu biểu: Hồng Giang, Giáp Sơn, Quý Sơn, Phượng Sơn & điểm Bầu Tiên'',
        N''Hành trình đưa trái vải thiều vùng đồi trở thành thương hiệu quốc tế'',
        N''Theo tư liệu của Cục Sở hữu trí tuệ Việt Nam, cây vải thiều bén rễ tại vùng đất đồi sỏi cơm Lục Ngạn từ thập niên 1960 và phát triển mạnh từ đầu thập niên 1990. Chính nền đất sỏi thoát nước nhanh kết hợp hơi ẩm từ hồ Khuôn Thần và hồ Cấm Sơn đã giúp trái vải nơi đây tích tụ vị ngọt thanh dịu, cùi trắng ráo nước và hạt nhỏ.'' + NCHAR(10) + NCHAR(10)
            + N''Quá trình canh tác chuẩn hóa theo VietGAP và GlobalGAP đã mang về cho vải thiều Lục Ngạn bằng bảo hộ Chỉ dẫn địa lý tại Việt Nam năm 2008 và đặc biệt là giấy chứng nhận bảo hộ Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF) ngày 12/3/2021 — đánh dấu cột mốc nông sản đặc sản Việt Nam chinh phục các thị trường khó tính.'' + NCHAR(10) + NCHAR(10)
            + N''Khi đến vườn vào mùa hạ, bạn có thể quan sát trọn vẹn không khí lao động từ 05:30 sáng: bà con lên đồi cắt chùm, bó sọt, cân hàng và chọn lọc quả theo tiêu chuẩn. Để chuyến đi trọn vẹn, hãy xem trạng thái lịch công bố mới nhất trên trang Mùa vải chín và liên hệ trước nhà vườn về khu vực đang cho quả chín trong ngày.'',
        N''5 nguyên tắc để một buổi tham quan mùa vải diễn ra suôn sẻ'',
        N''Hỏi nhà vườn trước 1–2 ngày: Xác nhận khu cây đang chín (U Hồng hay chính vụ), giờ mở cổng và điểm đỗ xe.'' + NCHAR(10)
            + N''Đi vào khung giờ vàng 06:00 – 09:00 sáng: Thời tiết còn mát mẻ, ánh sáng đẹp và thấy trọn nhịp thu hái đầu ngày.'' + NCHAR(10)
            + N''Chuẩn bị giày bám tốt & mũ rộng vành: Đường đồi có độ dốc tự nhiên, nắng hè lên nhanh sau 9 giờ.'' + NCHAR(10)
            + N''Tuân thủ hướng dẫn khi hái thử: Cắt đúng phần cuống nhỏ mang chùm, không rung hay bẻ cành lớn của cây.'' + NCHAR(10)
            + N''Bảo quản vải tươi đúng cách: Giữ cuống cành 10–15 cm, lót giấy hút ẩm và giữ mát ở 4–8°C nếu đi xa.'',
        ''vuon-vai-luc-ngan,sinh-thai-bau-tien,ho-khuon-than'',
        ''vai-thieu,vai-chin-som,vai-thieu-say-kho,mat-ong'',
        ''chuan-bi-chuyen-tham-vuon-vai,hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
        30
    ),
    (
        ''SPECIALTIES_GIFT_HUB'',
        ''he-sinh-thai-dac-san-va-qua-tang'',
        N''Chuyên đề 04 · Sản vật & Làng nghề'',
        N''Từ mì gạo Chũ Thủ Dương đến cam bưởi Tân Mộc, mật ong và vải sấy khô'',
        N''Tổng hợp 8 đặc sản chủ lực theo từng mùa và cách nhận biết hàng chuẩn làng nghề, đọc nhãn xuất xứ và đóng gói mang đi xa.'',
        ''mi-gao.webp'',
        N''Mì gạo Chũ phơi nắng trên mẹt tre tại làng nghề Thủ Dương Lục Ngạn'',
        N''Sản vật mùa hạ: Vải chín sớm (U Hồng, Thanh Hà) & Vải thiều chính vụ'' + NCHAR(10)
            + N''Sản vật thu đông: Cam lòng vàng, cam ngọt & bưởi ngọt vùng Tân Mộc – Quý Sơn'' + NCHAR(10)
            + N''Đặc sản quanh năm: Mì gạo Chũ Thủ Dương, mật ong hoa vải, vải sấy khô & men lá Kiên Thành'' + NCHAR(10)
            + N''Ẩm thực vùng cao: Xôi ngũ sắc & bánh trứng kiến theo mùa tại chợ phiên Tân Sơn'',
        N''Hệ sinh thái nông sản – làng nghề tạo nên món quà đậm chất Lục Ngạn'',
        N''Sức hấp dẫn của đặc sản Lục Ngạn nằm ở sự tiếp nối quanh năm giữa cây ăn quả tươi và sản vật thủ công chế biến. Mỗi thức quà đều gắn với một vùng nguyên liệu hoặc một cộng đồng làm nghề cụ thể: vải thiều ở Hồng Giang – Quý Sơn, mì gạo Chũ từ gạo Bao Thai Hồng ở làng nghề Thủ Dương (Nam Dương), cam bưởi ngọt tại Tân Mộc và rượu men lá hay ẩm thực nếp cẩm từ vùng núi Kiên Thành – Tân Sơn.'' + NCHAR(10) + NCHAR(10)
            + N''Với du khách ghé thăm ngoài mùa quả tươi, mì gạo Chũ dẻo dai không hàn the, mật ong hoa vải quay vào tháng 3 và vải thiều sấy khô nguyên cành hoặc tách long vẫn là bộ quà dễ mang đi xa với thời hạn bảo quản ổn định từ 6 đến 12 tháng.'' + NCHAR(10) + NCHAR(10)
            + N''Khi chọn mua đặc sản tại cơ sở sản xuất hoặc hợp tác xã, hãy dành ít phút kiểm tra tên đơn vị sản xuất, ngày đóng gói, chứng nhận chất lượng (OCOP, VietGAP nếu có trên nhãn) và hỏi rõ hướng dẫn sơ chế hoặc bảo quản nhiệt độ để giữ trọn hương vị khi về nhà.'',
        N''5 kinh nghiệm chọn mua và tách đóng gói quà mang về an toàn'',
        N''Phân nhóm hành lý tươi và khô: Tách riêng hộp trái cây tươi giữ mát với túi mì gạo khô, lọ mật ong thủy tinh hoặc chai men lá.'' + NCHAR(10)
            + N''Kiểm tra bao bì & thông tin nguồn gốc: Xem rõ tên cơ sở/hợp tác xã, ngày sản xuất, hạn dùng trên nhãn sản phẩm.'' + NCHAR(10)
            + N''Ưu tiên mua vào cuối buổi tham quan: Đặc biệt với vải tươi, cam bưởi mới cắt tại vườn để tránh phơi nắng lâu trong xe.'' + NCHAR(10)
            + N''Chống va đập cho đồ dễ vỡ & dễ nát: Bọc chống sốc cho hũ mật ong và không xếp đồ nặng đè lên giỏ mì gạo hay thùng trái cây.'' + NCHAR(10)
            + N''Tra cứu trước thông tin bảo quản: Xem hồ sơ từng đặc sản trong mục Đặc sản để chọn đúng khẩu vị và cách chế biến.'',
        ''lang-nghe-mi-chu,doi-cam-buoi-tan-moc,cho-phien-tan-son'',
        ''mi-chu,cam-luc-ngan,buoi-ngot-luc-ngan,mat-ong,vai-thieu-say-kho'',
        ''chon-dac-san-lam-qua,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa'',
        40
    ),
    (
        ''ECOTOURISM_AND_HERITAGE'',
        ''du-lich-sinh-thai-va-di-san'',
        N''Chuyên đề 05 · Thiên nhiên & Di sản'',
        N''Hồ Khuôn Thần, hồ Cấm Sơn, Đền Hả, Chùa Am Vãi và chợ phiên vùng cao'',
        N''Khám phá mặt hồ xanh rộng hàng nghìn hecta, rừng thông mát lành, các ngôi đền chùa gắn với hào khí Đông Bắc và phiên chợ vùng cao Tân Sơn.'',
        ''doi-ho.webp'',
        N''Mặt hồ sinh thái phẳng lặng giữa những triền đồi thông xanh tại Lục Ngạn'',
        N''Hồ gần trung tâm: Hồ Khuôn Thần (~240 ha, 5 đảo thông, cách Chũ ~11 km)'' + NCHAR(10)
            + N''Hồ vùng núi phía Bắc: Hồ Cấm Sơn (>2.600 ha, quanh dãy núi Kẹm, cách Chũ ~30 km)'' + NCHAR(10)
            + N''Di tích lịch sử: Đền Hả (Quốc gia, thờ Vũ Thành) & Chùa Am Vãi (núi Huyền Đinh)'' + NCHAR(10)
            + N''Không gian văn hóa: Chợ phiên vùng cao Tân Sơn & điểm sinh thái Bầu Tiên'',
        N''Kết nối mặt hồ xanh biếc với chiều sâu di tích và văn hóa vùng cao'',
        N''Không chỉ là thủ phủ cây ăn quả, Lục Ngạn còn sở hữu những điểm dừng cảnh quan và di sản văn hóa đặc sắc. Ở cự ly gần, hồ Khuôn Thần nổi bật với mặt nước tĩnh lặng được bao bọc bởi đồi thông xanh, rất lý tưởng cho buổi dạo chơi buổi chiều sau khi thăm vườn vải hoặc làng nghề.'' + NCHAR(10) + NCHAR(10)
            + N''Về phía Nam cầu Chũ là quần thể Chùa Am Vãi tọa lạc trên sườn núi Huyền Đinh nhìn ra thung lũng sông Lục Nam, còn ngay trung tâm Hồng Giang có Đền Hả — di tích lịch sử cấp Quốc gia thờ danh tướng Vũ Thành có công đánh giặc phương Bắc thời Trần. Cả hai di tích đều giữ được vẻ trang nghiêm cổ kính dưới bóng cây lâu năm.'' + NCHAR(10) + NCHAR(10)
            + N''Hướng lên phía Bắc qua Sơn Hải là hồ Cấm Sơn rộng hơn 2.600 ha uốn quanh hàng chục hòn đảo lớn nhỏ và chợ phiên vùng cao Tân Sơn. Đây là nơi du khách có thể đi thuyền ngắm cảnh núi non trùng điệp, gặp gỡ đồng bào Tày, Nùng và thưởng thức nét sinh hoạt văn hóa truyền thống khó tìm ở vùng đồng bằng.'',
        N''5 lưu ý khi tham quan vùng hồ, di tích và chợ phiên bản địa'',
        N''Mặc áo phao đầy đủ khi đi thuyền hồ: Luôn kiểm tra áo phao và theo dõi dự báo thời tiết trước khi xuống bến tại Khuôn Thần, Cấm Sơn.'' + NCHAR(10)
            + N''Ăn mặc lịch sự tại nơi thờ tự: Giữ trang phục kín đáo, bước nhẹ nói khẽ khi chiêm bái Đền Hả và Chùa Am Vãi.'' + NCHAR(10)
            + N''Đến chợ phiên Tân Sơn vào sáng sớm: Phiên chợ thường họp nhộn nhịp nhất từ 06:00 đến 09:00 sáng.'' + NCHAR(10)
            + N''Không đốt lửa dưới rừng thông: Bảo vệ cảnh quan tự nhiên và an toàn phòng cháy rừng quanh hồ Khuôn Thần.'' + NCHAR(10)
            + N''Xin phép trước khi chụp ảnh chân dung: Tôn trọng không gian sinh hoạt và giao tiếp văn minh với bà con vùng cao.'',
        ''ho-khuon-than,ho-cam-son,den-ha-hong-giang,chua-am-vai,cho-phien-tan-son'',
        ''xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong'',
        ''tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,nhin-lai-quang-ba-mua-vai-2026'',
        50
    ),
    (
        ''TRIP_PLANNER_AND_ROUTES'',
        ''len-ke-hoach-va-cung-duong-tu-di'',
        N''Chuyên đề 06 · Lập kế hoạch tự túc'',
        N''Từ Hà Nội đi Lục Ngạn: Khoảng cách, cung đường QL31 và 3 tuyến ghép thuận đường'',
        N''Hướng dẫn chọn phương tiện qua cao tốc Hà Nội – Bắc Giang sang QL31, cách ghép cụm điểm đến nửa ngày – 1 ngày – 2N1Đ và danh sách kiểm tra trước giờ xuất phát.'',
        ''ro-vai.webp'',
        N''Rổ vải thiều chín đỏ sẵn sàng cho chuyến đi trải nghiệm Lục Ngạn trong ngày'',
        N''Xuất phát từ Hà Nội: ~90 km (khoảng 1,5 – 2 giờ qua cao tốc + Quốc lộ 31)'' + NCHAR(10)
            + N''Tuyến 1 (Cụm Tây · Nửa/1 ngày): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần'' + NCHAR(10)
            + N''Tuyến 2 (Cụm Nam · Nửa/1 ngày): Làng nghề mì Chũ Thủ Dương ↔ Chùa Am Vãi ↔ Đồi cam Tân Mộc'' + NCHAR(10)
            + N''Tuyến 3 (Vùng cao · 2 ngày 1 đêm): Cụm trung tâm Chũ ↔ Chợ phiên Tân Sơn ↔ Hồ Cấm Sơn'',
        N''Sắp xếp cung đường hợp lý để đi nhẹ nhàng và có nhiều thời gian trải nghiệm'',
        N''Từ Hà Nội hoặc các tỉnh lân cận, trục di chuyển thuận tiện nhất tới Lục Ngạn là theo tuyến cao tốc Hà Nội – Bắc Giang (qua khu vực thành phố Bắc Giang cũ), sau đó rẽ sang Quốc lộ 31 hướng về khu vực trung tâm Chũ. Mặt đường QL31 rộng và thuận tiện cho xe máy, ô tô gia đình lẫn xe khách hợp đồng.'' + NCHAR(10) + NCHAR(10)
            + N''Khi tới vùng Chũ, bí quyết để không mất sức chạy xe ngược chiều là ghép điểm đến theo cụm không gian. Nếu chọn hướng Tây Bắc cho một buổi hoặc trọn 1 ngày, bạn đi liền mạch qua vườn vải Hồng Giang – Bầu Tiên (3–6 km), rẽ vào Đền Hả rồi chạy thẳng lên rừng thông hồ Khuôn Thần (11 km). Nếu đi hướng Nam qua cầu Chũ, làng nghề mì Chũ Thủ Dương (3 km), Chùa Am Vãi và thung lũng cam bưởi Tân Mộc nằm gọn trên một trục rất thuận đường.'' + NCHAR(10) + NCHAR(10)
            + N''Riêng tuyến lên hồ Cấm Sơn và chợ phiên Tân Sơn dài khoảng 30–35 km về phía Bắc với nhiều đoạn đèo dốc quanh co, phù hợp nhất khi đi sớm trong ngày hoặc dành trọn 2 ngày 1 đêm để có thêm thời gian nghỉ ngơi ven hồ.'',
        N''5 bước hoàn thiện kế hoạch tự túc trước ngày lên đường'',
        N''Chốt mùa & chọn 1 trong 3 cụm tuyến: Không cố ghép cả vùng cao Cấm Sơn lẫn vườn đồi phía Nam trong nửa ngày.'' + NCHAR(10)
            + N''Mở bản đồ trên trang Địa điểm: Xem ghim tọa độ cụ thể của từng điểm và lưu bản đồ ngoại tuyến nếu lên hồ Cấm Sơn.'' + NCHAR(10)
            + N''Gọi điện hoặc hỏi trước nơi đón tiếp: Xác nhận giờ mở cửa, tình trạng quả chín, lịch tráng mì hoặc thuyền hồ trước 1–2 ngày.'' + NCHAR(10)
            + N''Chủ động đổ xăng & chuẩn bị đồ dùng tại trung tâm Chũ: Đặc biệt trước khi rẽ vào các tuyến đèo dốc phía Bắc.'' + NCHAR(10)
            + N''Tham khảo thêm khung giờ trong Tour & Cẩm nang: Dùng trang Tour và Cẩm nang như bộ gợi ý thời lượng linh hoạt cho nhóm bạn hoặc gia đình.'',
        ''vuon-vai-luc-ngan,ho-khuon-than,ho-cam-son,lang-nghe-mi-chu'',
        ''vai-thieu,mi-chu,cam-luc-ngan'',
        ''chuan-bi-cho-chuyen-di-trong-ngay,chuan-bi-chuyen-tham-vuon-vai,tu-vuon-vai-den-ho-khuon-than'',
        60
    )
) AS seed (
    topic_key, slug, eyebrow, title, subtitle, cover_image, cover_alt,
    key_facts, deep_dive_title, deep_dive_body, checklist_title, checklist_items,
    linked_destinations, linked_specialties, linked_articles, sort_order
)
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.HomeTopicPages AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.topic_key = seed.topic_key
);
');

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 28_specialty_reading.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR COL_LENGTH(N'dbo.Specialties', N'story') IS NULL
    OR COL_LENGTH(N'dbo.Specialties', N'revision') IS NULL
    THROW 50028, N'Chọn DuLichLucNgan và chạy 17_rich_specialties.sql cùng các script phụ thuộc trước.', 1;

-- Chỉ bổ sung vào câu chuyện mẫu còn nguyên văn, giữ lại đoạn gốc ở giữa bài đọc.
-- Mỗi nội dung đã được biên tập, kể cả thay đổi dấu hoặc khoảng trắng, đều được bỏ qua.
DECLARE @reading TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY,
    original_story NVARCHAR(2500) NOT NULL,
    opening NVARCHAR(1000) NOT NULL,
    closing NVARCHAR(1000) NOT NULL
);

INSERT INTO @reading (slug, original_story, opening, closing)
VALUES
    ('vai-thieu',
        N'Vải thiều Lục Ngạn phát triển trên nền đất đồi sỏi cơm giàu khoáng chất, đón gió mát và hơi ẩm điều hòa từ hai hồ lớn Cấm Sơn và Khuôn Thần. Nhờ sự chăm chút của người dân bản địa theo quy trình VietGAP, GlobalGAP, quả vải nơi đây nổi tiếng với cùi dày mọng nước, hạt nhỏ, vị ngọt dịu thanh tao và hương thơm đặc trưng hiếm vùng nào sánh kịp.',
        N'Ở một vườn vải Lục Ngạn, hãy thử bóc một quả ngay từ phía cuống. Dưới vỏ đỏ là lớp cùi trắng ôm lấy hạt. Lúc nếm, để ý cả mùi thơm, độ ráo của cùi và phần thịt còn lại quanh hạt. Những chi tiết ấy cho bạn biết về chùm vải đang cầm nhiều hơn việc chỉ nhìn màu vỏ.',
        N'Vải vừa hái có thể ăn nguyên cùi. Nếu thích làm chè hạt sen, hãy khéo tách hạt để giữ cùi nguyên hình rồi lồng hạt sen vào giữa. Khi mua ở vườn, bạn có thể nhờ chủ vườn bóc thử một quả để xem cùi có đủ dày cho món mình định làm hay không.'),
    ('mi-chu',
        N'Làng nghề mì gạo Thủ Dương (xã Nam Dương) đã giữ nghề làm mì thủ công hàng trăm năm bên dòng sông Lục Nam. Linh hồn của mì Chũ nằm ở hạt gạo Bao Thai Hồng trồng trên đất đồi – loại gạo dẻo vừa phải nhưng giàu tinh bột thơm, kết hợp với nguồn nước giếng đá ong trong mát và nắng gió vùng đồi.',
        N'Trên phên phơi ở làng Thủ Dương, mì Chũ ban đầu là một tấm bánh gạo mỏng. Người thợ xay gạo thành bột nước, tráng bánh rồi trải lên phên. Khi bánh vừa se, họ cuộn lại, thái thành sợi và bó thành từng con mì. Tấm bánh trên phên và bó mì trong tay khách là hai công đoạn của cùng một nghề.',
        N'Đem mì về nhà, hãy chọn cách nấu theo món bạn thích. Với mì gà đồi, sợi mì mềm dần trong nước dùng nóng. Với mì xào, sợi còn được đảo thêm trong chảo, nên hãy hỏi người làm mì lúc nào cần vớt sợi khỏi nước chần. Độ dày của sợi trong từng bó là lý do lời dặn này đáng ghi lại.'),
    ('cam-luc-ngan',
        N'Khi tiết trời chuyển sang thu đông cũng là lúc những sườn đồi Lục Ngạn đổi màu từ xanh thẫm sang vàng cam rực rỡ. Khí hậu hanh khô có biên độ nhiệt ngày – đêm lớn vào cuối năm giúp trái cam tích tụ lượng đường tự nhiên dồi dào, mang lại vị ngọt đậm hòa quyện hương thơm tinh dầu vỏ cam rất dễ chịu.',
        N'Một giỏ cam thu đông ở Lục Ngạn có thể gồm hai giống rất khác nhau. Bổ ngang quả cam lòng vàng sẽ thấy các múi vàng mọng nước. Với cam đường Canh, thử bóc vỏ và tách từng múi để cảm nhận vị ngọt. Gọi đúng tên giống giúp bạn chọn được loại cam hợp với cách mình muốn ăn.',
        N'Nếu định ép một bình nước cho cả nhà, hãy xin nếm cam lòng vàng của lứa đang hái. Nếu làm quà cho người thích ăn từng múi, có thể thử thêm cam đường Canh. Hai quả đặt cạnh nhau trên bàn nếm ở vườn sẽ cho thấy sự khác biệt rõ hơn ảnh chụp cả giỏ.'),
    ('mat-ong',
        N'Mỗi độ tháng 3 âm lịch, hàng chục nghìn hecta vải thiều và nhãn ở Lục Ngạn bung nở sắc hoa trắng vàng phủ kín triền đồi. Đó là mùa những đàn ong đi lấy mật tinh túy nhất trong năm, tạo nên thứ mật ong hoa vải có mùi thơm dịu dàng mà không bị gắt cổ.',
        N'Mùa của một chai mật ong hoa vải bắt đầu trước mùa quả chín. Khi những chùm hoa nở trên đồi, người nuôi đặt thùng ong gần vườn để đàn ong tìm hoa. Vì thế, ngoài tên nơi nuôi, điều thú vị để hỏi ở một chai mật Lục Ngạn là đàn ong đã theo mùa hoa nào.',
        N'Rót một ít mật ra thìa để cảm nhận mùi hoa trước khi pha vào đồ uống. Nếu mang hai chai từ hai cơ sở về làm quà, hãy giữ nguyên nhãn từng chai để người nhận còn biết nơi nuôi và nguồn hoa người bán ghi nhận. Màu mật và độ sánh là những điều có thể quan sát, còn xuất xứ cần đối chiếu với thông tin của cơ sở.'),
    ('vai-chin-som',
        N'Trước khi vải thiều chính vụ nhuộm đỏ khắp các sườn đồi vào tháng 6, giống vải U Hồng và Thanh Hà tại Lục Ngạn đã bắt đầu cho thu hoạch từ giữa tháng 5. Đây là giống vải sớm mang hương vị tươi mát đầu hè, giúp kéo dài mùa du lịch miệt vườn Lục Ngạn suốt hơn 2 tháng.',
        N'Trên đồi vải đầu hè, từng chùm có thể chín cách nhau dù ở cùng một vườn. Người trồng hái những chùm đã tới độ trước. Vì thế, khi nghe nhắc đến vải chín sớm ở Lục Ngạn, bạn có thể hỏi hai điều cụ thể là vườn đang hái giống U Hồng hay Thanh Hà và còn chùm nào để khách xem trên cây.',
        N'Hãy thử nếm từng giống riêng. Ở U Hồng, quan sát phần vai quả ửng hồng, sau đó bóc để xem độ dày của cùi. Với vải Thanh Hà, để ý độ giòn khi cắn. Nếu hẹn tới vào tuần sau, nên hỏi nhà vườn về lứa kế tiếp vì ngay trong một chuyến đi, mỗi vườn có thể đang ở một đợt hái khác nhau.'),
    ('buoi-ngot-luc-ngan',
        N'Nhờ địa hình đồi bát úp thoát nước tốt cùng nguồn phân hữu cơ dồi dào, các giống bưởi ngọt và bưởi da xanh ở Thanh Hải, Hồng Giang phát triển ổn định, ít sâu bệnh. Cuối thu khi sương sớm giăng nhẹ trên vườn cây cũng là lúc từng trái bưởi vào độ chín ngọt nhất.',
        N'Để hiểu một quả bưởi vùng đồi, hãy nhìn cả quả đã bổ lẫn quả còn nguyên. Vỏ cho thấy mùi tinh dầu khi gọt, còn một múi tách ra mới bộc lộ những tép giòn, ráo và vị ngọt. Ở các vườn trồng bưởi ngọt và bưởi da xanh, đây cũng là cách dễ nhất để chọn giống hợp khẩu vị.',
        N'Ở nhà, giữ những múi đẹp để ăn tươi, phần tép tách rời có thể trộn gỏi. Nếu mua mang về sau chuyến đi, hãy hỏi người trồng quả nào có thể bổ ngay và quả nào nên để thêm. Câu trả lời gắn với giống bưởi và lứa hái cụ thể trong giỏ của bạn.'),
    ('vai-thieu-say-kho',
        N'Từ bao đời nay, người dân Lục Ngạn sáng tạo ra kỹ thuật sấy vải bằng lò than củi hay lò sấy tuần hoàn khí nóng để lưu giữ trọn vẹn vị ngọt của mùa vải thiều. Ngày nay, bên cạnh vải sấy cả vỏ truyền thống còn có long vải tách hạt sấy dẻo tiện lợi và vệ sinh.',
        N'Cùng từ quả vải, ở Lục Ngạn có hai món quà dễ nhầm. Vải sấy nguyên quả giữ lớp vỏ nâu giòn, người ăn bóc vỏ rồi tách cùi khỏi hạt. Long vải là phần cùi đã bỏ hạt và làm khô. Nhìn vào phần còn lại của quả giúp bạn chọn đúng loại để ăn bên chén trà hay cho vào nồi chè.',
        N'Muốn người nhận có dịp tự tay bóc một quả vải sấy, hãy chọn loại nguyên vỏ và xếp túi vào hộp để vỏ khỏi vỡ khi đi đường. Với long vải, vài miếng cùi dẻo đã đủ tạo vị ngọt cho một ấm trà. Hãy nếm trước khi thêm đường và gói kín phần còn lại theo chỉ dẫn trên nhãn.'),
    ('ruou-men-la-kien-thanh',
        N'Ở vùng núi Kiên Thành phía đông bắc Lục Ngạn, bí quyết làm men từ hàng chục loại thảo mộc hái trên rừng được truyền qua nhiều thế hệ. Nguồn nước khe núi trong lành kết hợp thời gian ủ men tự nhiên tạo nên chất rượu trong vắt, thơm mùi lá rừng và uống rất êm.',
        N'Ở Kiên Thành, câu chuyện về nghề nấu rượu của người Nùng bắt đầu từ viên men lá. Lá dùng làm men được giã, trộn cùng bột gạo rồi nặn thành viên. Trong một buổi ghé nhà làm nghề, nhìn viên men cạnh mẻ cơm đang ủ giúp khách hình dung vai trò của nó trước khi nhìn tới nồi chưng cất.',
        N'Trên mâm cơm tiếp khách, người làm nghề có thể kể ai đã truyền cách làm men cho gia đình, mẻ men được chuẩn bị ra sao và họ nhận biết lúc kết thúc mẻ ủ bằng cách nào. Đó là những câu chuyện có thể tìm hiểu ngay cả trong một chuyến thăm chỉ để xem nghề. Nếu mang về làm quà, hãy đọc tên cơ sở và độ cồn trên chai.'),
    ('xoi-ngu-sac-banh-trung-kien',
        N'Vào những dịp lễ hội đầu xuân, chợ phiên Tân Sơn hay tiết Thanh minh (tháng 3 âm lịch), đồng bào Tày, Nùng ở các xã vùng cao quanh hồ Cấm Sơn lại làm món xôi ngũ sắc rực rỡ và bánh trứng kiến (pẻng rày). Mỗi màu xôi biểu trưng cho ngũ hành và ước vọng một năm mưa thuận gió hòa, mùa màng bội thu.',
        N'Trong phiên chợ vùng cao Lục Ngạn, xôi ngũ sắc và bánh trứng kiến kể hai câu chuyện khác nhau về gạo nếp. Với xôi, người nấu chia gạo thành từng phần, ngâm màu từ cây lá rồi đồ chín. Với bánh, lớp bột nếp bọc quanh phần nhân, bên ngoài còn một lớp lá vả non.',
        N'Mở gói xôi khi còn ấm, bạn có thể thử từng màu cùng chút muối vừng và hỏi người nấu loại lá nào tạo ra màu tím. Chiếc bánh trứng kiến lại đáng chú ý ở lớp nhân bùi khi bẻ đôi. Món bánh gắn với tiết Thanh minh, nên nếu muốn tìm đúng món trong buổi chợ, hãy hỏi người bán trước khi lên đường.');

DECLARE @paragraph_break NVARCHAR(2) = NCHAR(10) + NCHAR(10);

BEGIN TRANSACTION;

UPDATE product
SET story = reading.opening + @paragraph_break + product.story + @paragraph_break + reading.closing,
    revision = product.revision + 1,
    updated_at = SYSUTCDATETIME()
FROM dbo.Specialties AS product
JOIN @reading AS reading ON reading.slug COLLATE Latin1_General_100_BIN2 = product.slug COLLATE Latin1_General_100_BIN2
WHERE DATALENGTH(product.story) = DATALENGTH(reading.original_story)
  AND CONVERT(VARBINARY(MAX), product.story) = CONVERT(VARBINARY(MAX), reading.original_story);

DECLARE @updated INT = @@ROWCOUNT;
COMMIT TRANSACTION;
SELECT @updated AS so_ho_so_da_bo_sung;
GO

GO

/* ========================================================================= */
/* FILE: 29_verified_specialty_readings.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'DuLichLucNgan' OR COL_LENGTH(N'dbo.Specialties', N'story') IS NULL
   OR OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
    THROW 51029, N'Chọn DuLichLucNgan và chạy lần lượt các script đến 28 trước khi nâng cấp bài đọc.', 1;

/* Mỗi dấu SHA-256 đối chiếu nguyên cụm văn bản của bản mẫu 17/28 hoặc 24.
   Mỗi giá trị được nối từ độ dài UTF-16 theo byte, dấu hai chấm và nội dung.
   NULL có tiền tố riêng. Cách này giữ nguyên cả bản sửa dấu tiếng Việt hoặc khoảng trắng.
   Chỉ cập nhật câu chữ. Slug, ảnh, giá, liên kết, thứ tự và trạng thái công bố do quản trị giữ. */
DECLARE @changed TABLE (module VARCHAR(10), slug VARCHAR(100) COLLATE Latin1_General_100_BIN2, PRIMARY KEY (module, slug));
BEGIN TRANSACTION;

DECLARE @products TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY,
    release_a BINARY(32), release_b BINARY(32), reviewed BINARY(32),
    origin NVARCHAR(MAX) NULL,
    summary NVARCHAR(MAX) NULL,
    description NVARCHAR(MAX) NULL,
    certification NVARCHAR(MAX) NULL,
    season_window NVARCHAR(MAX) NULL,
    harvest_months NVARCHAR(MAX) NULL,
    story NVARCHAR(MAX) NULL,
    characteristics NVARCHAR(MAX) NULL,
    process_steps NVARCHAR(MAX) NULL,
    culinary_uses NVARCHAR(MAX) NULL,
    storage_guide NVARCHAR(MAX) NULL
);

INSERT INTO @products (slug, release_a, release_b, reviewed, origin, summary, description, certification, season_window, harvest_months, story, characteristics, process_steps, culinary_uses, storage_guide)
VALUES
    ('vai-thieu',
        0x1F38AA5EBB242BFCB32908FA97FB194AACA904EC85738528B6E1D55C18AA3A3E, 0x762F3884DDC1295B56B5653A3DCA06FB580F0632BCB8AA7B57A793200CD03607, 0xCC1327F0EE85101F5587C2A554B1FD3D6A1616B8289B38BE26189EFE7C73BE50,
        N'Vùng sản xuất vải thiều mang chỉ dẫn địa lý Lục Ngạn',
        N'Vỏ, cùi và hạt kể ba chi tiết về quả vải vùng đồi. Hồ sơ chỉ dẫn địa lý còn cho biết tên Lục Ngạn gắn với vùng sản xuất như thế nào.',
        N'Xin phép người trồng trước khi hái hoặc chụp ảnh trong vườn.',
        N'Chỉ dẫn địa lý Lục Ngạn',
        N'Tháng 5 đến tháng 7 dương lịch theo hồ sơ chỉ dẫn địa lý',
        N'5,6,7',
        N'Cầm quả chín trong tay, hãy nhìn dáng tròn và lớp vỏ đỏ trước khi bóc. Tài liệu của Cục Sở hữu trí tuệ mô tả vải thiều Lục Ngạn có vỏ mỏng, cùi dày, hạt nhỏ và vị ngọt đậm. Tách đôi một quả là cách dễ nhất để hình dung phần cùi chiếm bao nhiêu chỗ quanh hạt.' + NCHAR(10) + N'' + NCHAR(10) + N'Tên vùng trồng đi cùng quả vải ra nước ngoài. Trong sổ đăng ký của Nhật Bản, vải thiều Lục Ngạn có hồ sơ số 107. Mở hồ sơ, người đọc có thể xem tên sản phẩm và vùng sản xuất được ghi nhận. Khi chọn một hộp quả ở cửa hàng, nơi trồng của lô hàng vẫn là thông tin cần xem riêng trên nhãn.' + NCHAR(10) + N'' + NCHAR(10) + N'Tài liệu chỉ dẫn địa lý ghi mùa thu hoạch từ tháng 5 đến tháng 7 dương lịch. Đó là khoảng thời gian của vùng. Nếu muốn đứng dưới một cây đang chín quả, hãy xem lịch mùa vải đã công bố trên website rồi hỏi vườn mình định ghé về lứa quả đang hái.',
        N'Quan sát dáng quả và lớp cùi khi được mời nếm. Muốn biết nguồn gốc của chùm đang mua, hỏi tên nhà vườn hoặc xem thông tin lô hàng.',
        NULL,
        N'Bóc vỏ, tách hạt rồi nếm cùi tươi. Nếu có cả vải đầu vụ và chính vụ, thử riêng từng loại để nhớ hương vị mình thích.',
        N'Nếu mua mang đi, cho người bán biết thời gian di chuyển để chọn quy cách đóng gói phù hợp. Không đặt đồ nặng lên chùm quả.'),
    ('mi-chu',
        0x08DFB1E0DF5688ECF0B87E47741EC7A600B668F0228496BE4EDF0ED2D04F0FBF, 0x938A7AA8B748F46278043164CCE7ADD3B8E1ACEB5C8523E4A4A3743FD2A8CAF3, 0xD1D1D23973F6AA3AEF53573C40D40EEC65803F430C6EBD2D1D52A4CED8C034DE,
        N'Làng nghề Thủ Dương, vùng Chũ',
        N'Trước khi thành sợi, mì Chũ là một tấm bánh gạo mỏng. Theo dấu tấm bánh từ lúc tráng đến lúc phơi để hiểu nghề làm mì ở Thủ Dương.',
        N'Nếu ghé làng nghề để xem phơi hoặc tráng bánh, nên hỏi trước công đoạn nào diễn ra vào buổi bạn đến.',
        NULL,
        N'Có thể tìm hiểu nghề làm mì quanh năm',
        NULL,
        N'Ở Thủ Dương, người thợ bắt đầu một mẻ mì từ gạo. Bài viết của Báo Nhân Dân ghi lại cách họ ngâm gạo Bao Thai Hồng, xay bột rồi tráng thành những tấm bánh mỏng. Khi nhìn một bó mì khô, thử hình dung các sợi từng nằm cạnh nhau trong cùng một tấm bánh.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong phóng sự ảnh tại Hợp tác xã Trại Lâm ở Nam Dương, có thể thấy cả máy tráng, máy thái lẫn người thợ đưa mì ra phơi trong nhà màng. Lật qua các bức ảnh, bạn sẽ thấy hình dáng của mì thay đổi qua từng công đoạn. Đây là tư liệu về một xưởng cụ thể trong vùng làm mì Chũ.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu muốn mang chút hương gạo về nhà, hãy chọn món trước khi chọn gói mì. Với mì nước, hỏi người làm lúc nào nên thả sợi vào nồi. Với mì xào, hỏi sợi cần làm mềm đến mức nào. Hướng dẫn trên đúng gói mì là điểm bắt đầu để thử mẻ đầu tiên.',
        N'Gạo là điểm bắt đầu của mì Chũ. Để biết một gói mì sử dụng loại gạo nào, đọc mục thành phần và tên cơ sở trên nhãn.',
        N'Ngâm và xay gạo: Gạo đã ngâm được xay thành bột để tráng.' + NCHAR(10) + N'Tráng bánh: Bột được dàn thành tấm mỏng.' + NCHAR(10) + N'Phơi và thái sợi: Tấm bánh qua công đoạn phơi rồi thái. Phóng sự tại Trại Lâm còn ghi lại lúc mì đã thái được đem phơi.',
        N'Có thể dùng mì để nấu nước hoặc xào. Hãy thử một phần nhỏ trước để điều chỉnh độ mềm theo món.',
        N'Khi làm quà, giữ lại nhãn có tên cơ sở, hướng dẫn nấu, cách bảo quản và hạn sử dụng của gói mì.'),
    ('cam-luc-ngan',
        0xB81C86CF1CC9A6F720A4BCFE2394B3FB37D5055837AACE781D9BB2B4FA1265A3, 0xBD8D04B28D29E10CC352DCE53577FA23A07466ECA57399324D4B569E1C4DDF6F, 0x27D40E861393A1C9444E711915C062DEF2F9323387FBE0933D115646FC977099,
        N'Xẻ Cũ và vùng cây có múi Lục Ngạn',
        N'Ở Xẻ Cũ, cam lòng vàng và cam ngọt cùng xuất hiện trong vườn cây có múi. Tên giống là điểm bắt đầu để tìm hiểu giỏ cam mình mang về.',
        N'Nếu muốn thăm vườn có nhiều giống, hỏi chủ vườn loại nào đang đến kỳ hái.',
        NULL,
        N'Vụ cam cuối năm, tùy giống và nhà vườn',
        NULL,
        N'Trong phóng sự về vườn ông Nguyễn Văn Hữu tại Xẻ Cũ, bên cạnh những cây bưởi còn có cam lòng vàng và cam ngọt. Gọi chung là cam Lục Ngạn có thể khiến người mua bỏ qua điều đáng hỏi nhất ở quầy quả hôm ấy, đó là cam trong từng rổ thuộc giống nào.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu được chủ vườn mời thử, hãy giữ tên giống bên cạnh từng quả đã bổ. Nếm từng múi, để ý mùi lúc bóc vỏ và lượng nước trong múi. Đó là cách chọn một giỏ cam theo khẩu vị của người nhận quà.',
        N'Hỏi tên giống, nơi trồng và ngày hái. Màu vỏ chỉ là một chi tiết để quan sát khi chọn quả.',
        NULL,
        N'Có thể bổ múi để nếm tại chỗ hoặc giữ một phần ép nước sau chuyến đi.',
        N'Xếp quả nguyên vẹn vào hộp, tránh chèn vật nặng và hỏi nhà vườn cách giữ lô quả đang mua.'),
    ('mat-ong',
        0x7BDC846DB606F2CDFD520287D737BE01F5AEF64F3954DFDA63D452FA34BF23C1, 0xB28D7E707435ADBD49597E57CC7D65147EEA7CB82F4EE4671B9FCB31E4A549E4, 0xA0592B15EA33AC108BC9892AE45D5EDD4B2D3C9C9BB83DE1E6B5C88F802DF41C,
        N'Tân Sơn và Biên Sơn trong các ghi chép về vùng Lục Ngạn',
        N'Khi vải ra hoa, trong vườn có một vụ thu hoạch khác. Theo người nuôi ong ở Tân Sơn và Biên Sơn để hiểu một chai mật hoa vải đến từ đâu.',
        N'Nếu muốn xem ong làm việc, hỏi người nuôi vị trí có thể đứng quan sát và làm theo chỉ dẫn tại vườn.',
        NULL,
        N'Dịp vải ra hoa, trước vụ thu hoạch quả',
        NULL,
        N'Ở Tân Sơn, khi trên cây còn là những chùm hoa, người nuôi đã theo dõi đàn ong để thu mật. VOV ghi nhận công việc của gia đình anh Hứa Văn Thao ở thôn Thác Lười trong một vụ hoa vải. Cũng khu vườn ấy, người nuôi ong và người hái quả chờ hai thời điểm khác nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Phóng sự ảnh của VOV ở Biên Sơn cho người đọc nhìn gần hơn công việc chăm đàn và lấy mật. Nếu muốn tìm dấu vết của mùa hoa trong một chai mật làm quà, hãy bắt đầu từ nơi đặt đàn và đợt thu mà người nuôi ghi lại.',
        N'Tên người nuôi hoặc cơ sở đóng chai, địa điểm đặt đàn và nguồn hoa là những thông tin hữu ích khi chọn.',
        NULL,
        N'Thử một lượng nhỏ để cảm nhận hương trước khi pha vào đồ uống.',
        N'Đóng kín chai và làm theo hướng dẫn của cơ sở đóng gói.'),
    ('vai-chin-som',
        0x135FD7E8A315D0B879C9DA6F821BB67FCAB12C935A49D99C8A062ABF31A10AAF, 0x11E849D46EF66B7C6602AF70984B5D1C8F9514E179061E68D1E31DDC2A75CC0D, 0x8FCE601F96B6907DEF273D368B039D9F3EA45A4AEA250C2B0CD69DC03CC82A93,
        N'Tân Lập, vùng trồng vải Lục Ngạn',
        N'Cuối tháng 5 năm 2023, những chùm U Hồng ở Tân Lập đã được hái. Theo một vườn cụ thể để hiểu chữ “sớm” trên biển bán vải.',
        N'Ngày thu hoạch năm 2023 trong tư liệu là một mốc tham khảo. Hãy dùng lịch đã công bố của vụ hiện tại để lên kế hoạch.',
        NULL,
        N'Đầu vụ, tùy giống và năm thu hoạch',
        NULL,
        N'Ghi chép cuối tháng 5 năm 2023 đưa người đọc đến thôn Trại Thập, xã Tân Lập. Trong vườn của gia đình anh Hoàng Tuấn Huynh, người nhà đã thu hoạch vải U Hồng khi nhiều người còn đang chờ chính vụ. Tên giống và thời điểm trong ghi chép giúp hình dung một lứa vải sớm cụ thể.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi hỏi thăm vườn, thử hỏi “Tuần này gia đình đang hái giống nào?” rồi mới chốt ngày đi. Nếu được nếm tại chỗ, ghi lại tên giống bên cạnh cảm nhận về vị và độ mọng. Lần sau trở lại, bạn sẽ có một hương vị cụ thể để tìm.',
        N'U Hồng là giống được nêu trong ghi chép tại Tân Lập. Hỏi tên giống của chùm đang bán để so sánh giữa các lứa.',
        NULL,
        N'Ăn thử một quả khi được nhà vườn mời, rồi chọn theo vị mình thích.',
        N'Báo trước quãng đường cần đi và nhờ người bán xếp chùm quả tránh bị đè.'),
    ('buoi-ngot-luc-ngan',
        0xE54B49D9554E154A41AE979C8A8B92072B46A2245799AA7DE7DB99F1F1C3170D, 0x26E8EE6E8FECDF190E147112E4A76A554FF6DD7F5A90EDF23FF88FF58D6E4CD6, 0x5881331D50DBFBB6F6BF142A5490CE06B2BC3E01268BA7ED755068EAD34B7E96,
        N'Tân Trường và Xẻ Cũ, vùng Thanh Hải trước đây',
        N'Từ Tân Trường đến Xẻ Cũ, những vườn bưởi cho thấy một mặt khác của vùng đất thường được nhớ đến qua quả vải.',
        N'Địa danh trong từng bài được ghi theo thời điểm tác giả đến vườn.',
        NULL,
        N'Vụ cây có múi, tùy giống và vườn',
        NULL,
        N'Năm 2022, trang thông tin của ngành du lịch ghi nhận tại vườn bà Vũ Thị Phượng ở Tân Trường có cả bưởi ngọt và bưởi da xanh. Đọc đến đây, một giỏ bưởi Lục Ngạn đã có thêm một câu hỏi để trò chuyện với người trồng: gia đình giữ những giống nào trong cùng vườn?' + NCHAR(10) + N'' + NCHAR(10) + N'Một ghi chép năm 2026 của Trung tâm Khuyến nông Quốc gia trở lại vùng Xẻ Cũ với vườn bưởi da xanh của ông Nguyễn Văn Hữu. Bài viết cho biết nơi này trước thuộc xã Thanh Hải, huyện Lục Ngạn. Chi tiết ấy giúp nối tên địa danh trong tư liệu cũ với câu chuyện làm vườn hôm nay.',
        N'Hỏi tên giống và xem một quả bổ mẫu nếu có. Quan sát tép, nếm từng múi và ghi lại tên vườn nếu muốn tìm mua lần sau.',
        NULL,
        N'Tách múi ăn tươi để cảm nhận khác biệt giữa hai giống mà người bán giới thiệu.',
        N'Giữ quả nguyên vẹn khi di chuyển. Hỏi vườn nên bổ ngay hay để thêm đối với chính lứa quả bạn mang về.'),
    ('vai-thieu-say-kho',
        0xDDE1723346B184155B4FDE0B8E75513E1BBC93DFCB362DD739C24B5FDF5AF14E, 0x93F728670D5382DEB2224F173AA0BE13EE0BF4F24CFA7FFDA675E2E354B51C87, 0x1518936E0A5F38A433D293E49CD6900FDBBFEE8F1527A93F6542B84692999371,
        N'Vùng Chũ và Tân Quang, Lục Ngạn',
        N'Rời mùa quả tươi, vải Lục Ngạn còn có một đời sống khác trong những mẻ sấy. Hai câu chuyện ở Chũ và Tân Quang cho thấy bàn tay của người chế biến.',
        N'Khi đọc thông tin OCOP trên bao bì, đối chiếu đúng tên sản phẩm và đơn vị được ghi nhận.',
        NULL,
        N'Chế biến từ vải thu hoạch trong vụ',
        NULL,
        N'Ở Hợp tác xã Dịch vụ nông nghiệp Hằng Hiếu, vải tươi được chọn rồi đưa vào hệ thống sấy nhiệt dùng điện. Hồ sơ sản phẩm trên Báo Nhân Dân mô tả phần long vải có độ dẻo. Nếu quen với cùi vải tươi mọng nước, đây là chi tiết đáng để ý khi nếm quả đã sấy.' + NCHAR(10) + N'' + NCHAR(10) + N'Báo Bắc Giang ghi lại một mắt xích khác của nghề chế biến. Tại thôn Sàng Bến, cơ sở của ông Nguyễn Văn Điệp sấy vải cho Hợp tác xã Phì Điền. Một túi quà vì thế có thể kể cả chuyện nhà vườn lẫn chuyện những người vận hành lò trong mùa thu hoạch.' + NCHAR(10) + N'' + NCHAR(10) + N'Đứng trước hai gói quà, hãy đọc phần mô tả quy cách. Với loại nguyên quả, người ăn còn một lần bóc vỏ và tách hạt. Nếu muốn dùng ngay phần cùi, hãy tìm gói ghi rõ đã bóc vỏ, bỏ hạt. Bạn cũng có thể hỏi người bán cho xem một quả đã mở để chọn đúng thứ mình muốn mang về.',
        N'Đọc tên và dạng sản phẩm trên bao bì. Chữ “vải sấy” cho biết cách chế biến, còn việc giữ vỏ hay đã tách hạt cần xem ở chính gói đang chọn.',
        N'Chọn nguyên liệu: Hồ sơ Hằng Hiếu ghi nhận cơ sở tuyển chọn quả vải địa phương.' + NCHAR(10) + N'Sấy nhiệt: Cơ sở này dùng thiết bị chạy điện.' + NCHAR(10) + N'Đóng gói: Kiểm tra tên đơn vị chịu trách nhiệm và hướng dẫn của gói thành phẩm.',
        N'Có thể nhâm nhi phần cùi cùng một chén trà. Nếu dùng trong món tráng miệng, kiểm tra kỹ phần hạt trước khi thêm vải.',
        N'Giữ thông tin lô, hạn sử dụng và hướng dẫn sau khi mở gói. Chọn hộp đỡ bên ngoài nếu cần mang vải nguyên vỏ đi xa.'),
    ('ruou-men-la-kien-thanh',
        0xBBF419B764393914EA6FE6433ACDFD196F449F8E978306DB4D598FFB8CCF5DB1, 0x05116EB1A06F639947F47885CDBB07E65F6927304FFB6031815F356C1BB8310A, 0x1DCBAA060197F8E60B899A82E81FF9462733D7ED583D6360275494BB9130E903,
        N'Kiên Thành, vùng Lục Ngạn trong tư liệu về nghề',
        N'Trong nghề làm rượu ở Kiên Thành, câu chuyện bắt đầu từ cách làm men. Tư liệu địa phương gắn nghề này với người Nùng và nguyên liệu làm men từ cây lá.',
        N'Khi chọn quà, tìm thông tin về người sản xuất và địa điểm làm nghề trên chai.',
        NULL,
        N'Nghề chế biến gắn với đời sống địa phương',
        NULL,
        N'Bài viết của VnExpress ghi lại nghề làm rượu của người Nùng ở Kiên Thành. Lá cây địa phương là nguyên liệu để làm men, còn gạo là nguyên liệu cho mẻ rượu. Khi nghe tên món quà này, có thể bắt đầu câu chuyện từ chính sự phân biệt ấy.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu có dịp gặp người làm nghề, hãy hỏi ai trong nhà dạy họ làm men và công đoạn nào cần người có kinh nghiệm chăm nom. Câu trả lời của từng gia đình là một cách tìm hiểu nghề qua người đang thực hành nó.',
        N'Đọc tên cơ sở, tên sản phẩm và nồng độ ghi trên chai. Tên gọi men lá gợi về nghề làm men của người Nùng.',
        NULL,
        N'Có thể tìm hiểu văn hóa tiếp khách và câu chuyện người làm men qua tư liệu hoặc khi đến thăm cơ sở.',
        N'Giữ nguyên nhãn, đóng kín chai và làm theo hướng dẫn bảo quản trên bao bì.'),
    ('xoi-ngu-sac-banh-trung-kien',
        0xB31344A98594F5ECCC2947F5FFD94798713C895A487FA5B3685E600915A07035, 0xCA5280D6282872C1A4CBB29B192B0CD2562CCED63B6E4B46D842211019D07951, 0x5A41EF4940A833574CE13C37170910E8BB1691674C11D7EF2B42ED46D6D21943,
        N'Cộng đồng người Nùng ở Lục Ngạn và vùng lễ hội Tây Yên Tử',
        N'Một món gắn với mâm lễ của người Nùng, một món gặp trong ghi chép hội cuối xuân. Hai tư liệu cho thấy gạo nếp đi vào đời sống Lục Ngạn theo những cách khác nhau.',
        N'Thực đơn tùy dịp lễ và người nấu. Nên hỏi trước nếu chuyến đi của bạn dành riêng cho một món.',
        NULL,
        N'Xôi theo dịp lễ, bánh trứng kiến gắn với cuối xuân trong tư liệu',
        NULL,
        N'Trong bài viết về người Nùng ở Lục Ngạn, Báo Bắc Giang ghi nhận xôi ngũ sắc có mặt ở dịp lễ Tết, cưới hỏi và cúng giỗ. Phần trắng giữ màu của nếp, còn những phần gạo khác được tạo màu bằng nguyên liệu thực vật. Cách xếp các phần xôi trên mâm cũng là một phần của việc chuẩn bị lễ.' + NCHAR(10) + N'' + NCHAR(10) + N'Tư liệu du lịch về miền Tây Yên Tử ghi một cách làm bánh khác với hình dung về chiếc bánh có nhân ở giữa. Trứng kiến được trộn với bột gạo rồi hấp. Khi dọn, người làm cắt bánh thành miếng vuông nhỏ. Tác giả còn nhắc đến món ăn từ trứng kiến trong dịp hội cuối xuân ở vùng Lục Ngạn.',
        N'Xôi gồm các phần gạo nếp có màu khác nhau. Với bánh, hỏi người làm về cách phối bột và trứng kiến của gia đình.',
        NULL,
        N'Nếu được mời dùng xôi, thử từng phần trên cùng một đĩa. Với bánh trứng kiến, hỏi thành phần trước khi nếm.',
        N'Nếu định mang về, hỏi người chế biến món nào phù hợp với quãng đường và thời điểm bạn sẽ dùng.');

DECLARE @state_products TABLE (slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY, signature BINARY(32));
INSERT INTO @state_products (slug, signature)
SELECT live.slug, HASHBYTES('SHA2_256', CONCAT(CAST(N'' AS NVARCHAR(MAX)),
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.title))), N'-'), N':', live.title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.category))), N'-'), N':', live.category,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.origin))), N'-'), N':', live.origin,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.summary))), N'-'), N':', live.summary,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.description))), N'-'), N':', live.description,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.certification))), N'-'), N':', live.certification,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.season_window))), N'-'), N':', live.season_window,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.harvest_months))), N'-'), N':', live.harvest_months,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.story))), N'-'), N':', live.story,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.characteristics))), N'-'), N':', live.characteristics,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.process_steps))), N'-'), N':', live.process_steps,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.culinary_uses))), N'-'), N':', live.culinary_uses,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.storage_guide))), N'-'), N':', live.storage_guide))
FROM dbo.Specialties AS live WITH (UPDLOCK, HOLDLOCK)
JOIN @products AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2;

UPDATE live
SET origin = seed.origin,
    summary = seed.summary,
    description = seed.description,
    certification = seed.certification,
    season_window = seed.season_window,
    harvest_months = seed.harvest_months,
    story = seed.story,
    characteristics = seed.characteristics,
    process_steps = seed.process_steps,
    culinary_uses = seed.culinary_uses,
    storage_guide = seed.storage_guide,
    revision = live.revision + 1,
    updated_at = SYSUTCDATETIME()
OUTPUT 'products', inserted.slug INTO @changed (module, slug)
FROM dbo.Specialties AS live
JOIN @products AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2
JOIN @state_products AS state ON state.slug = live.slug COLLATE Latin1_General_100_BIN2
WHERE state.signature IN (seed.release_a, seed.release_b) AND state.signature <> seed.reviewed;

DECLARE @topics TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY,
    release_a BINARY(32), release_b BINARY(32), reviewed BINARY(32),
    subtitle NVARCHAR(MAX) NULL,
    key_facts NVARCHAR(MAX) NULL,
    deep_dive_title NVARCHAR(MAX) NULL,
    deep_dive_body NVARCHAR(MAX) NULL,
    checklist_items NVARCHAR(MAX) NULL
);

INSERT INTO @topics (slug, release_a, release_b, reviewed, subtitle, key_facts, deep_dive_title, deep_dive_body, checklist_items)
VALUES
    ('lich-dac-san-bon-mua',
        0xB06331C0577526B31C09B3CADE7AEF48D5C87C93DA9B03719DE7D6B14B921C6C, 0xB06331C0577526B31C09B3CADE7AEF48D5C87C93DA9B03719DE7D6B14B921C6C, 0x9DD8D69172CC2358C5F3F01E3E2C8608EFE46485D3C185E48E54D0E70A48B2D9,
        N'Một vòng qua mùa hoa, mùa vải tươi và vụ cây có múi. Mỗi chặng bắt đầu bằng một dấu hiệu có thể hỏi người trồng ngay tại vườn.',
        N'Mùa hoa: Tìm hiểu nghề nuôi ong trước khi vải kết quả.' + NCHAR(10) + N'Vụ vải: Tài liệu chỉ dẫn địa lý ghi khoảng tháng 5 đến tháng 7 dương lịch.' + NCHAR(10) + N'Cuối năm: Hỏi từng vườn cam, bưởi về giống đang đến độ hái.' + NCHAR(10) + N'Sau vụ tươi: Theo quả vải vào lò sấy hoặc ghé làng làm mì.',
        N'Theo lịch của cây, của người nuôi ong và người làm nghề',
        N'Một vườn vải có hai câu chuyện nối nhau. Ở Tân Sơn, người nuôi ong đã thu mật khi nhà vườn còn chờ lứa quả. Sang đầu vụ hái, tư liệu tháng 5 năm 2023 tại Tân Lập ghi nhận gia đình ở thôn Trại Thập đang thu hoạch giống U Hồng.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi vải tươi qua vụ, có thể tìm hiểu nghề sấy ở vùng Chũ. Cuối năm, những tên giống như cam lòng vàng, bưởi ngọt hay bưởi da xanh mở ra một chuyến đi khác. Hãy chọn thứ mình muốn xem rồi liên hệ đúng vườn.',
        N'Xem hoa: Hỏi trước vườn còn hoa và có cho khách quan sát không.' + NCHAR(10) + N'Đi đầu vụ: Hỏi tên giống vừa chín.' + NCHAR(10) + N'Đi chính vụ: Xem lịch mùa vải đã công bố.' + NCHAR(10) + N'Đổi sang cây có múi: Chọn vườn theo giống cam hoặc bưởi.' + NCHAR(10) + N'Chọn quà sau vụ: Đọc tên cơ sở và dạng sản phẩm trên bao bì.'),
    ('cam-buoi-va-trai-cay-co-mui',
        0x4647EBA42E4EA2E8290A7CC2E16B7507AC03BB9D5A4C034E851346083CEC38CA, 0x4647EBA42E4EA2E8290A7CC2E16B7507AC03BB9D5A4C034E851346083CEC38CA, 0x77F680C1C703C6D464BBFE22390A02EF8CA083ACA8BB1B565D89783CFD0ADED6,
        N'Hai ghi chép từ Tân Trường và Xẻ Cũ giúp nhận ra các giống cây có múi trong vườn Lục Ngạn.',
        N'Xẻ Cũ: Có tư liệu về cam lòng vàng, cam ngọt và bưởi.' + NCHAR(10) + N'Tân Trường: Một nhà vườn được ghi nhận trồng cả bưởi ngọt và bưởi da xanh.',
        N'Bắt đầu từ tên giống trên từng rổ quả',
        N'Trong một vườn ở Xẻ Cũ, Báo Bắc Giang ghi nhận ông Nguyễn Văn Hữu trồng cả cam và bưởi. Người ghé vườn có thể dành thời gian nhìn từng cây rồi hỏi quả vừa nếm đến từ cây nào.' + NCHAR(10) + N'' + NCHAR(10) + N'Một ghi chép năm 2022 ở Tân Trường nhắc tới vườn bưởi của bà Vũ Thị Phượng. Gần đây hơn, bài của Trung tâm Khuyến nông Quốc gia nói riêng về nghề trồng bưởi da xanh ở Xẻ Cũ. Hai tư liệu là những lát cắt có địa điểm cụ thể của vùng cây có múi.',
        N'Hỏi tên giống: Ghi riêng cam và bưởi trong mỗi giỏ.' + NCHAR(10) + N'Xin nếm: Hỏi chủ vườn trước khi hái hoặc bổ quả.' + NCHAR(10) + N'Chọn theo chuyến đi: Báo quãng đường để được tư vấn đóng gói.' + NCHAR(10) + N'Lưu địa chỉ: Giữ tên vườn nếu muốn mua lại đúng giống.'),
    ('nghe-lam-mi-gao-chu',
        0xFE16568427A99672B8658270286C4BCE01CEC192E148AD22A3A42FB219C5D3CF, 0xFE16568427A99672B8658270286C4BCE01CEC192E148AD22A3A42FB219C5D3CF, 0x4EA4794B19FF534D398E9C6FFBC2868150F95750316F74FF3B8638B70631E7FE,
        N'Từ gạo Bao Thai Hồng đến phên phơi, câu chuyện của Thủ Dương có thể đọc bằng chữ và nhìn qua phóng sự ảnh về người thợ ở Nam Dương.',
        N'Nguyên liệu: Gạo Bao Thai Hồng trong ghi chép về nghề ở Thủ Dương.' + NCHAR(10) + N'Công đoạn: Ngâm, xay, tráng bánh, phơi và thái sợi.' + NCHAR(10) + N'Tư liệu ảnh: Phóng sự chụp tại Hợp tác xã Trại Lâm, Nam Dương.',
        N'Lúc nào tấm bánh trở thành sợi mì?',
        N'Từ gạo đã ngâm, người thợ xay bột để tráng thành tấm bánh. Nhìn một tấm vừa tráng rồi nhìn một phên mì đã thái, người xem có thể lần ngược từ bát mì tới nghề làm bánh gạo ở Thủ Dương.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở Trại Lâm, phóng sự của Báo Nhân Dân ghi lại cả máy thái bánh lẫn cảnh phơi trong nhà màng. Trước một chuyến thăm, những hình ảnh đó giúp dễ hình dung mình muốn xem lúc tráng, lúc thái hay lúc đem mì ra phơi.',
        N'Đọc tên: Xem cơ sở làm mì trên nhãn.' + NCHAR(10) + N'Xem thành phần: Đối chiếu loại gạo và nguyên liệu nếu có.' + NCHAR(10) + N'Chọn món: Hỏi cách nấu mì nước hoặc làm mì xào.' + NCHAR(10) + N'Thử một phần: Điều chỉnh độ mềm theo gợi ý trên chính bao bì.' + NCHAR(10) + N'Giữ nhãn: Lưu cách bảo quản sau khi mở gói.'),
    ('mat-ong-va-san-vat-che-bien',
        0x9AEDEB06158E4DA150025B6AEF5DD8672A697AE59E272E8BA3F8F330AA003C75, 0x9AEDEB06158E4DA150025B6AEF5DD8672A697AE59E272E8BA3F8F330AA003C75, 0x615573D3E88C59106835667E1B8A37A73940900D5D718468DEBEC52B0C008BBD,
        N'Một chai mật, một gói vải sấy và một chai rượu men lá kể chuyện của ba người làm nghề khác nhau.',
        N'Mật hoa vải: Theo nghề nuôi ong ở Tân Sơn.' + NCHAR(10) + N'Vải sấy: Tìm hiểu một mẻ vải sấy điện của Hợp tác xã Hằng Hiếu.' + NCHAR(10) + N'Men lá: Tìm hiểu người Nùng làm men ở vùng Kiên Thành.',
        N'Từ khu vườn, lò sấy và người giữ men',
        N'Mật đã được thu khi cây còn hoa. Vải đưa vào lò lại là quả của vụ hái sau đó. Đặt hai món quà cạnh nhau giúp người nhận hình dung hai thời điểm của cùng một vườn cây.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở vùng Kiên Thành, phần đáng tìm hiểu trước tiên là men. Tư liệu về nghề của người Nùng giải thích vai trò của cây lá trong việc làm men dùng với gạo. Tên cơ sở trên chai giúp câu chuyện đó gắn với một người làm cụ thể.',
        N'Đọc nơi sản xuất: Ghi tên cơ sở để có thể tìm lại.' + NCHAR(10) + N'Hỏi nguồn hoa: Hỏi địa điểm và đợt lấy mật.' + NCHAR(10) + N'Xem quy cách vải: Chọn quả nguyên hay phần cùi theo mục đích dùng.' + NCHAR(10) + N'Xem nhãn chai: Kiểm tra nắp và thông tin đơn vị đóng chai.' + NCHAR(10) + N'Đọc hạn dùng: Theo hướng dẫn của từng sản phẩm sau khi mở.'),
    ('am-thuc-vung-cao-va-cho-phien',
        0xA89DCE27F4C4385FA220AF1673C3F3D828FF7894F6F66C6653CBB1086E91F4A4, 0xA89DCE27F4C4385FA220AF1673C3F3D828FF7894F6F66C6653CBB1086E91F4A4, 0x2FB426BBE0C26DA3004CBDB386B64564B31510E27BD8E5F2C6D8C14BD6AA72A9,
        N'Bắt đầu từ hai món trong tư liệu vùng Lục Ngạn, rồi tìm hiểu ai nấu chúng, cho dịp gì và dọn lên mâm như thế nào.',
        N'Xôi ngũ sắc: Món nếp trên mâm lễ của người Nùng ở Lục Ngạn.' + NCHAR(10) + N'Bánh trứng kiến: Tư liệu vùng Tây Yên Tử mô tả cách trộn bột gạo với trứng kiến rồi hấp.' + NCHAR(10) + N'Đi hội: Hỏi trước món nào thực sự có trong dịp mình đến.',
        N'Từ mâm xôi ngày lễ đến miếng bánh cuối xuân',
        N'Với xôi ngũ sắc, từng phần gạo mang một màu rồi được xếp trên mâm. Bài viết của Báo Bắc Giang đặt món xôi trong những dịp gia đình tụ họp như cúng giỗ hoặc cưới hỏi. Biết hoàn cảnh dọn món giúp người xem hiểu vì sao cách bày cũng được chăm chút.' + NCHAR(10) + N'' + NCHAR(10) + N'Tư liệu về trứng kiến ở miền Tây Yên Tử kể riêng một cách làm bánh hấp và cắt thành miếng nhỏ. Tác giả ghi nhận sự hiện diện của món ăn từ trứng kiến ở hội cuối xuân. Khi ghé chợ, hỏi người nấu về cách làm ở nhà họ là cách để thấy những khác biệt giữa từng mâm.',
        N'Chọn dịp: Hỏi nơi tổ chức về những món có trong ngày.' + NCHAR(10) + N'Hỏi người nấu: Tìm hiểu nguyên liệu tạo màu cho xôi.' + NCHAR(10) + N'Xem thành phần: Hỏi món bánh dùng những nguyên liệu nào.' + NCHAR(10) + N'Xin phép: Hỏi trước khi chụp ảnh mâm lễ hoặc người làm món.'),
    ('cam-nang-chon-qua-va-truy-xuat',
        0x020A138C2A3D8BAF4F2A69BC39C1D334D0FCC61D8BAE9A41F2DB32BE803B6291, 0x020A138C2A3D8BAF4F2A69BC39C1D334D0FCC61D8BAE9A41F2DB32BE803B6291, 0x07302B43943DAEC85FE1AC392F34E7FC00B228E260CD46AADC75BFB7F92111E4,
        N'Đọc nhãn qua hai ví dụ cụ thể là tên vùng trồng trên quả vải và tên hợp tác xã trên một gói vải sấy.',
        N'Nguồn gốc vùng: Hồ sơ chỉ dẫn địa lý nêu tên sản phẩm và khu vực sản xuất.' + NCHAR(10) + N'Sản phẩm đóng gói: Tìm tên cơ sở và quy cách của chính gói hàng.' + NCHAR(10) + N'Thông tin để giữ lại: Mã lô, ngày đóng gói, hướng dẫn dùng và bảo quản nếu có.',
        N'Từ tên vùng trồng đến tên của một sản phẩm',
        N'Hồ sơ số 107 của Nhật Bản là tư liệu về tên vải thiều Lục Ngạn. Còn trong chuyên trang OCOP của Báo Nhân Dân, trang vải thiều sấy khô Hằng Hiếu nói về sản phẩm của một hợp tác xã cụ thể. Hai loại tài liệu trả lời hai câu hỏi khác nhau khi chọn quà.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu được người bán giới thiệu một chứng nhận, hãy đối chiếu tên sản phẩm và cơ sở ghi trên nhãn với thông tin của chứng nhận. Giữ nhãn cùng món quà để người nhận có thể đọc lại cách dùng và hạn sử dụng.',
        N'Xem tên sản phẩm: Đọc cả tên cơ sở được ghi.' + NCHAR(10) + N'Xác định loại: Phân biệt quả tươi, nguyên quả sấy và phần cùi.' + NCHAR(10) + N'Đối chiếu chứng nhận: Tìm đúng tên và đơn vị khi có thông tin này.' + NCHAR(10) + N'Đọc nhãn: Xem quy cách và ngày sử dụng.' + NCHAR(10) + N'Đóng gói: Cho biết quãng đường để chọn hộp phù hợp.' + NCHAR(10) + N'Giữ thông tin: Gửi kèm hướng dẫn cho người nhận.');

DECLARE @state_topics TABLE (slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 PRIMARY KEY, signature BINARY(32));
INSERT INTO @state_topics (slug, signature)
SELECT live.slug, HASHBYTES('SHA2_256', CONCAT(CAST(N'' AS NVARCHAR(MAX)),
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.topic_key))), N'-'), N':', live.topic_key,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.title))), N'-'), N':', live.title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.subtitle))), N'-'), N':', live.subtitle,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.key_facts))), N'-'), N':', live.key_facts,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.deep_dive_title))), N'-'), N':', live.deep_dive_title,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.deep_dive_body))), N'-'), N':', live.deep_dive_body,
        COALESCE(CONVERT(NVARCHAR(12), DATALENGTH(CONVERT(NVARCHAR(MAX), live.checklist_items))), N'-'), N':', live.checklist_items))
FROM dbo.SpecialtyTopicPages AS live WITH (UPDLOCK, HOLDLOCK)
JOIN @topics AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2;

UPDATE live
SET subtitle = seed.subtitle,
    key_facts = seed.key_facts,
    deep_dive_title = seed.deep_dive_title,
    deep_dive_body = seed.deep_dive_body,
    checklist_items = seed.checklist_items,
    updated_at = SYSUTCDATETIME()
OUTPUT 'topics', inserted.slug INTO @changed (module, slug)
FROM dbo.SpecialtyTopicPages AS live
JOIN @topics AS seed ON seed.slug = live.slug COLLATE Latin1_General_100_BIN2
JOIN @state_topics AS state ON state.slug = live.slug COLLATE Latin1_General_100_BIN2
WHERE state.signature IN (seed.release_a, seed.release_b) AND state.signature <> seed.reviewed;

COMMIT TRANSACTION;

SELECT N'Sản vật' AS nhom, seed.slug,
    CASE WHEN changed.slug IS NOT NULL THEN N'Đã cập nhật'
         WHEN state.slug IS NULL THEN N'Không có bản ghi'
         WHEN state.signature = seed.reviewed THEN N'Đã có bản nội dung này'
         ELSE N'Giữ bài đã biên tập' END AS ket_qua
FROM @products AS seed
LEFT JOIN @state_products AS state ON state.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
LEFT JOIN @changed AS changed ON changed.module = 'products' AND changed.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
UNION ALL
SELECT N'Chuyên đề' AS nhom, seed.slug,
    CASE WHEN changed.slug IS NOT NULL THEN N'Đã cập nhật'
         WHEN state.slug IS NULL THEN N'Không có bản ghi'
         WHEN state.signature = seed.reviewed THEN N'Đã có bản nội dung này'
         ELSE N'Giữ bài đã biên tập' END AS ket_qua
FROM @topics AS seed
LEFT JOIN @state_topics AS state ON state.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
LEFT JOIN @changed AS changed ON changed.module = 'topics' AND changed.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
ORDER BY nhom, slug;
GO

GO

/* ========================================================================= */
/* FILE: 30_field_hubs_and_cooperatives.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.FieldHubs', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.FieldHubs (
        hub_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_FieldHubs PRIMARY KEY,
        slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT UQ_FieldHubs_Slug UNIQUE,
        name NVARCHAR(200) NOT NULL,
        role_badge NVARCHAR(100) NOT NULL,
        location NVARCHAR(220) NOT NULL,
        highlight NVARCHAR(1000) NOT NULL,
        visitor_guide NVARCHAR(1000) NOT NULL,
        destination_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
        specialty_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
        source_label NVARCHAR(240) NULL,
        source_url NVARCHAR(1500) NULL,
        sort_order INT NOT NULL CONSTRAINT DF_FieldHubs_SortOrder DEFAULT (10),
        status VARCHAR(16) COLLATE Latin1_General_100_BIN2 NOT NULL CONSTRAINT DF_FieldHubs_Status DEFAULT ('PUBLISHED'),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT DF_FieldHubs_UpdatedAt DEFAULT SYSUTCDATETIME(),
        CONSTRAINT CK_FieldHubs_Status CHECK (status COLLATE Latin1_General_100_BIN2 IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
        CONSTRAINT CK_FieldHubs_SourceUrl CHECK (source_url IS NULL OR source_url LIKE N'https://%')
    );
END;

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = N'IX_FieldHubs_Status_SortOrder' AND object_id = OBJECT_ID(N'dbo.FieldHubs', N'U')
)
BEGIN
    CREATE INDEX IX_FieldHubs_Status_SortOrder ON dbo.FieldHubs (status, sort_order, hub_id);
END;

DECLARE @SeedHubs TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    role_badge NVARCHAR(100) NOT NULL,
    location NVARCHAR(220) NOT NULL,
    highlight NVARCHAR(1000) NOT NULL,
    visitor_guide NVARCHAR(1000) NOT NULL,
    destination_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    specialty_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    source_label NVARCHAR(240) NULL,
    source_url NVARCHAR(1500) NULL,
    sort_order INT NOT NULL
);

INSERT INTO @SeedHubs (
    slug, name, role_badge, location, highlight, visitor_guide,
    destination_slugs, specialty_slugs, source_label, source_url, sort_order
)
VALUES
    ('htx-mi-chu-trai-lam-thu-duong',
     N'Hợp tác xã Mì gạo Chũ Trại Lâm & Xóm nghề Thủ Dương',
     N'HTX Làng nghề & OCOP',
     N'Thôn Trại Lâm & thôn Thủ Dương, xã Nam Dương',
     N'Tráng bánh từ gạo Bao Thai Hồng, phơi phên nứa dọc ngõ làng những ngày nắng ráo và thái sợi, bó con thủ công.',
     N'Nên ghé vào buổi sáng ngày nắng (07:30 – 10:30) để xem phơi bánh; khi mua tại xưởng hãy đối chiếu tên cơ sở, ngày đóng gói và hướng dẫn chần mì trên bao bì.',
     'lang-nghe-mi-chu,chua-am-vai',
     'mi-chu',
     N'VnExpress · Phóng sự ảnh tại HTX Trại Lâm, Nam Dương',
     N'https://vnexpress.net/nghe-lam-mi-chu-o-bac-giang-4691042.html',
     10),
    ('vung-vai-chinh-vu-hong-giang-quy-son',
     N'Vùng vải thiều chính vụ Hồng Giang – Quý Sơn – Giáp Sơn',
     N'Vùng Chỉ dẫn địa lý & GlobalGAP',
     N'Các xã Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn',
     N'Tâm điểm vùng vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam) và đăng ký số 107 tại Nhật Bản với địa hình đồi sỏi cơm thoát nước tốt.',
     N'Liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để xác nhận khoảnh đồi đang vào độ chín đỏ và khung giờ cắt quả sáng sớm (05:30 – 09:00).',
     'vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than',
     'vai-thieu,vai-thieu-say-kho',
     N'Cục Sở hữu trí tuệ · Hồ sơ Chỉ dẫn địa lý Lục Ngạn',
     N'https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan',
     20),
    ('vuon-vai-chin-som-trai-thap-tan-lap',
     N'Vùng vải chín sớm U Hồng & Thanh Hà thôn Trại Thập',
     N'Vùng vải đầu vụ tháng 5',
     N'Thôn Trại Thập, xã Tân Lập & vùng đồi Phượng Sơn',
     N'Nơi mở màn mùa thu hoạch vải Lục Ngạn từ trung tuần tháng 5 với giống vải U Hồng quả lớn, vai ửng hồng và vải Thanh Hà cùi giòn ráo.',
     N'Khi thăm vườn đầu vụ, hãy hỏi chủ vườn phân biệt cây đang hái giống U Hồng hay Thanh Hà để chọn đúng khẩu vị ngọt thanh hoặc chua dịu nhẹ.',
     'vuon-vai-luc-ngan',
     'vai-chin-som,vai-thieu',
     N'Thông tấn xã Việt Nam · Thu hoạch vải sớm tại Tân Lập',
     N'https://vnanet.vn/vi/anh/anh-thoi-su-trong-nuoc-1014/bac-giang-nong-dan-luc-ngan-thu-hoach-vai-chin-som-6726251.html',
     30),
    ('nha-vuon-cam-buoi-xe-cu-tan-truong',
     N'Nhà vườn cây có múi thôn Xẻ Cũ & thôn Tân Trường',
     N'Nhà vườn Cam – Bưởi Thu Đông',
     N'Thôn Xẻ Cũ, thôn Tân Trường & vùng đồi Tân Mộc – Quý Sơn',
     N'Trồng xen canh cam lòng vàng, cam ngọt (cam đường Canh), bưởi ngọt và bưởi da xanh trên các triền đồi thoải đón nắng hanh cuối năm.',
     N'Mùa thu hoạch kéo dài từ tháng 10 đến giáp Tết Nguyên đán. Hãy xin nếm thử từng giống tại cây trước khi nhờ nhà vườn cắt cuống tươi đóng thùng.',
     'doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than',
     'cam-luc-ngan,buoi-ngot-luc-ngan',
     N'Trung tâm Khuyến nông Quốc gia · Vùng cây có múi Xẻ Cũ',
     N'https://khuyennongvn.gov.vn/ky-thuat-trong-trot/bac-giang-hieu-qua-kinh-te-cao-tu-trong-buoi-da-xanh-o-luc-ngan-20653.html',
     40),
    ('khu-sinh-thai-bau-tien-dong-giao',
     N'Điểm du lịch sinh thái & Hợp tác xã Bầu Tiên – Đồng Giao',
     N'Điểm du lịch sinh thái cộng đồng',
     N'Thôn Đồng Giao, xã Quý Sơn',
     N'Không gian mặt hồ sinh thái nằm lọt giữa các triền đồi vải thiều, cam lòng vàng và bưởi ngọt, thuận tiện cho đoàn gia đình kết hợp nghỉ trưa và dạo vườn.',
     N'Đường nhựa vào thôn Đồng Giao cách thị trấn Chũ khoảng 6 km; nên liên hệ trước nếu đi đoàn đông hoặc muốn đặt bữa trưa gà đồi – mì Chũ bên hồ.',
     'sinh-thai-bau-tien,doi-cam-buoi-tan-moc,vuon-vai-luc-ngan',
     'vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan',
     N'Cổng thông tin Du lịch Bắc Ninh · Điểm đến vùng cây ăn quả',
     N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html',
     50),
    ('trai-ong-mua-hoa-vai-tan-son',
     N'Đàn ong mùa hoa vải xã Tân Sơn & Vùng đồi Lục Ngạn',
     N'Nghề nuôi ong lấy mật mùa xuân',
     N'Xã Tân Sơn, Quý Sơn & các triền đồi vải tháng 3',
     N'Mỗi độ tháng 3 dương lịch khi hoa vải nở trắng đồi, hàng nghìn đàn ong được đặt dưới tán cây để khai thác mật hoa vải vàng sáng, thơm dịu.',
     N'Khi chọn mua mật ong hoa vải, hãy hỏi rõ cơ sở về địa điểm đặt đàn ong, đợt quay mật tháng 3–4 và giữ nguyên nhãn cơ sở trên chai.',
     'vuon-vai-luc-ngan,ho-khuon-than,cho-phien-tan-son',
     'mat-ong',
     N'Báo Nhân Dân · Mùa ong lấy mật hoa vải Lục Ngạn',
     N'https://nhandan.vn/anh-mua-ong-lay-mat-hoa-vai-o-luc-ngan-post745203.html',
     60),
    ('lo-say-vai-va-long-vai-vung-chu',
     N'Cơ sở sấy vải & Chế biến long vải vùng Chũ',
     N'Chế biến sau thu hoạch',
     N'Vùng Chũ, Hồng Giang & Nam Dương',
     N'Chế biến vải thiều tươi thành vải sấy nguyên vỏ truyền thống và long vải tách hạt sấy dẻo giúp bảo quản hương vị mùa vải quanh năm.',
     N'Phân biệt rõ vải sấy nguyên quả (vỏ nâu giòn, còn hạt) và long vải (đã tách vỏ, bỏ hạt); kiểm tra kỹ độ khô ráo, ngày sấy và túi hút chân không.',
     'vuon-vai-luc-ngan,chua-am-vai',
     'vai-thieu-say-kho,vai-thieu',
     N'Báo Bắc Giang · Chế biến vải thiều sấy khô Lục Ngạn',
     N'https://baobacgiang.vn/kinh-te/luc-ngan-day-manh-che-bien-vai-thieu-say-kho-109128.bbg',
     70),
    ('ho-nau-ruou-men-la-kien-thanh',
     N'Làng nghề Rượu men lá người Nùng xã Kiên Thành',
     N'Nghề truyền thống đồng bào Nùng',
     N'Xã Kiên Thành – vùng đồi phía Đông Bắc Lục Ngạn',
     N'Ủ rượu từ gạo kết hợp viên men làm từ thảo mộc rừng theo bí quyết gia truyền của người Nùng, chưng cất bằng nguồn nước địa phương.',
     N'Khi tìm hiểu hoặc mua làm quà, hãy chọn chai có nhãn ghi rõ tên cơ sở/hợp tác xã tại Kiên Thành, nồng độ cồn và ngày đóng chai.',
     'cho-phien-tan-son,ho-cam-son',
     'ruou-men-la-kien-thanh',
     N'VOV · Nghề làm rượu men lá của người Nùng ở Kiên Thành',
     N'https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov',
     80),
    ('ben-thuyen-dao-thong-khuon-than',
     N'Đập chính, 5 Đảo thông & Bến thuyền Hồ Khuôn Thần',
     N'Cụm cảnh quan hồ & rừng thông',
     N'Xã Kiên Lao – cách thị trấn Chũ ~11 km',
     N'Mặt hồ 240 ha với 5 đảo thông nổi xanh mát, bãi cỏ ven bờ đập bằng phẳng thích hợp dã ngoại gia đình và đi thuyền ngắm lòng hồ.',
     N'Mặc áo phao đầy đủ khi đi thuyền lòng hồ; tuyệt đối không đốt lửa dưới tán thông khô và thu gom toàn bộ rác sau buổi dã ngoại.',
     'ho-khuon-than',
     'vai-thieu,mat-ong,cam-luc-ngan',
     N'Cổng thông tin Du lịch Bắc Ninh · Khu du lịch Khuôn Thần',
     N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html',
     90),
    ('ben-dap-cam-son-va-cho-phien-tan-son',
     N'Bến thuyền đập Cấm Sơn, Bản làng Sơn Hải & Chợ phiên Tân Sơn',
     N'Không gian vùng cao & Lòng hồ',
     N'Các xã Sơn Hải, Cấm Sơn & Tân Sơn (cách Chũ 30 – 35 km)',
     N'Kết nối hành trình đi thuyền giữa lòng hồ Cấm Sơn rộng hơn 2.600 ha quanh dãy núi Kẹm với chợ phiên sáng sớm và hội hát Sloong hao Tân Sơn.',
     N'Chợ phiên Tân Sơn họp từ 06:00 – 10:30 sáng; món bánh trứng kiến (pẻng rày) thường có vào dịp cuối xuân (tháng 3 âm lịch), còn xôi ngũ sắc có tại các phiên chợ.',
     'ho-cam-son,cho-phien-tan-son',
     'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh',
     N'Cổng thông tin Du lịch Bắc Ninh · Du lịch cộng đồng Lục Ngạn',
     N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html',
     100),
    ('cum-di-tich-den-ha-chua-am-vai',
     N'Quần thể Di tích Quốc gia Đền Hả & Đỉnh núi Chùa Am Vãi',
     N'Di tích lịch sử & Tâm linh',
     N'Thôn Kép 1 (xã Hồng Giang) & Đỉnh núi Am Vãi (xã Nam Dương)',
     N'Đền Hả thờ danh tướng Vũ Thành thời Lý bên phòng tuyến sông Như Nguyệt; Chùa Am Vãi trên dãy Huyền Đinh gắn với lễ hội chợ Âm Dương đầu tháng 3 âm lịch.',
     N'Trang phục lịch sự khi vào nội tự; khi leo bậc đá lên đỉnh núi Am Vãi nên mang giày thể thao bám tốt và khởi hành buổi sáng sớm.',
     'den-ha-hong-giang,chua-am-vai',
     'vai-thieu,mi-chu,vai-thieu-say-kho',
     N'Cổng thông tin Du lịch Bắc Ninh · Di tích & Điểm đến Lục Ngạn',
     N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html',
     110);

UPDATE target
SET target.name = seed.name,
    target.role_badge = seed.role_badge,
    target.location = seed.location,
    target.highlight = seed.highlight,
    target.visitor_guide = seed.visitor_guide,
    target.destination_slugs = seed.destination_slugs,
    target.specialty_slugs = seed.specialty_slugs,
    target.source_label = seed.source_label,
    target.source_url = seed.source_url,
    target.sort_order = seed.sort_order,
    target.updated_at = SYSUTCDATETIME()
FROM dbo.FieldHubs AS target
INNER JOIN @SeedHubs AS seed
    ON target.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2;

INSERT INTO dbo.FieldHubs (
    slug, name, role_badge, location, highlight, visitor_guide,
    destination_slugs, specialty_slugs, source_label, source_url, sort_order, status
)
SELECT
    seed.slug, seed.name, seed.role_badge, seed.location, seed.highlight, seed.visitor_guide,
    seed.destination_slugs, seed.specialty_slugs, seed.source_label, seed.source_url, seed.sort_order, 'PUBLISHED'
FROM @SeedHubs AS seed
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.FieldHubs AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
);

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 31_real_promotional_photos.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan' OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script trước đó trước khi nạp bộ ảnh thật.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Cập nhật ảnh thật cho 9 Địa điểm (giữ nguyên các ảnh is_uploaded = 1 do admin tự tải lên) */
IF OBJECT_ID(N'dbo.DestinationImages', N'U') IS NOT NULL
BEGIN
    UPDATE img
    SET img.is_illustration = 0
    FROM dbo.DestinationImages AS img
    WHERE img.is_uploaded = 0 AND img.is_illustration = 1;

    DECLARE @DestPhotos TABLE (
        slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL,
        asset_name VARCHAR(80) COLLATE Latin1_General_100_BIN2 NOT NULL,
        alt NVARCHAR(180) NOT NULL,
        caption NVARCHAR(260) NOT NULL,
        sort_order INT NOT NULL,
        PRIMARY KEY (slug, asset_name)
    );

    INSERT INTO @DestPhotos (slug, asset_name, alt, caption, sort_order) VALUES
        ('ho-khuon-than', 'doi-ho.webp', N'Toàn cảnh mặt nước hồ Khuôn Thần nhìn từ đồi thông xã Kiên Lao', N'Toàn cảnh hồ Khuôn Thần · Cổng Du lịch Bắc Ninh', 10),
        ('ho-khuon-than', 'ho-khuon-than-ben-thuyen.webp', N'Những chiếc thuyền gỗ neo dọc bờ hồ Khuôn Thần xanh mát', N'Bến thuyền ven hồ Khuôn Thần · Cổng Du lịch Bắc Ninh', 20),

        ('ho-cam-son', 'ho-cam-son.webp', N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn', N'Hồ Cấm Sơn · Nguyễn Thành Sơn (Cổng Du lịch Bắc Ninh)', 10),
        ('ho-cam-son', 'ho-cam-son-dao-noi.webp', N'Các đảo nổi giữa sương sớm mặt hồ Cấm Sơn', N'Đảo nổi lòng hồ Cấm Sơn · Cổng Du lịch Bắc Ninh', 20),
        ('ho-cam-son', 'ho-cam-son-cam-trai.webp', N'Hoàng hôn cắm trại và chèo kayak ven hồ Cấm Sơn', N'Hoạt động ven hồ Cấm Sơn · Cổng Du lịch Bắc Ninh', 30),

        ('vuon-vai-luc-ngan', 'vuon-vai.webp', N'Người trồng thu hái giữa đồi vải thiều chín đỏ Lục Ngạn', N'Mùa vải thiều Lục Ngạn · Nguyễn Hữu Thông (Cổng Du lịch Bắc Ninh)', 10),
        ('vuon-vai-luc-ngan', 'thu-hoach-vai.webp', N'Du khách trải nghiệm hái vải tại nhà vườn Lục Ngạn', N'Trải nghiệm hái vải tại vườn · Báo Bắc Giang', 20),
        ('vuon-vai-luc-ngan', 'vai-tuoi-vuon.webp', N'Du khách chụp ảnh cùng chùm vải chín đỏ trĩu cành', N'Du khách tại vườn vải Lục Ngạn · Báo Bắc Giang', 30),
        ('vuon-vai-luc-ngan', 'du-khach-vuon-vai.webp', N'Đoàn du khách tham quan vườn vải tại vùng Chũ – Lục Ngạn', N'Khách quốc tế thăm vườn vải · Cổng Du lịch Bắc Ninh', 40),

        ('lang-nghe-mi-chu', 'mi-gao.webp', N'Người dân phơi những phên mì gạo Chũ trắng tinh dưới nắng tại thôn Thủ Dương', N'Phơi mì tại làng nghề Thủ Dương · Báo Bắc Ninh', 10),
        ('lang-nghe-mi-chu', 'mi-chu-bo.webp', N'Những bó mì gạo Chũ trắng ngà đóng gói chuẩn đặc sản', N'Mì gạo Chũ đóng bó truyền thống · Cổng Du lịch Bắc Ninh', 20),
        ('lang-nghe-mi-chu', 'mi-chu-ngu-sac.webp', N'Những cuộn mì Chũ ngũ sắc tạo màu từ rau củ tự nhiên', N'Mì Chũ ngũ sắc làng nghề · Cổng Du lịch Bắc Ninh', 30),

        ('sinh-thai-bau-tien', 'bau-tien-glamping.webp', N'Dãy lều nghỉ dưỡng ven hồ sinh thái Bầu Tiên tại xã Quý Sơn', N'Khu glamping ven hồ Bầu Tiên · Hồ Bầu Tiên', 10),
        ('sinh-thai-bau-tien', 'bau-tien.webp', N'Bungalow trên đồi xanh nhìn ra mặt hồ Bầu Tiên', N'Không gian nghỉ dưỡng Hồ Bầu Tiên · Hồ Bầu Tiên', 20),

        ('doi-cam-buoi-tan-moc', 'vuon-cam-tan-moc.webp', N'Nhà vườn cắt cam chín vàng trên sườn đồi Lục Ngạn', N'Thu hoạch cam tại vườn · Báo Bắc Ninh', 10),
        ('doi-cam-buoi-tan-moc', 'cam.webp', N'Những sọt cam Lục Ngạn chín vàng thu hái trong ngày', N'Phân loại cam chín vàng · Báo Bắc Ninh', 20),
        ('doi-cam-buoi-tan-moc', 'buoi-ngot-vuon.webp', N'Vườn bưởi ngọt sai trĩu quả tại vùng cây ăn quả Lục Ngạn', N'Vườn bưởi Lục Ngạn mùa thu đông · Báo Bắc Ninh', 30),

        ('den-ha-hong-giang', 'den-ha.webp', N'Kiến trúc mái ngói cổ kính và sân Đền Từ Hả dưới bóng cây xanh', N'Đền Từ Hả Hồng Giang · Khanhngujen / Wikimedia Commons (Public Domain)', 10),
        ('den-ha-hong-giang', 'den-ha-le-hoi.webp', N'Lễ hội rước kiệu truyền thống đầu xuân tại Đền Hả', N'Lễ hội Đền Hả · Cổng Du lịch Bắc Ninh', 20),

        ('chua-am-vai', 'chua-am-vai.webp', N'Chánh điện mái đỏ và tượng Quan Âm Chùa Am Vãi trên sườn núi Am Ni', N'Chùa Am Vãi · Cổng Du lịch Bắc Ninh', 10),
        ('chua-am-vai', 'chua-am-vai-thap-co.webp', N'Tháp cổ thời Trần nằm giữa rừng núi Am Vãi xã Nam Dương', N'Tháp đá cổ Chùa Am Vãi · Cổng Du lịch Bắc Ninh', 20),

        ('cho-phien-tan-son', 'cho-phien-tan-son.webp', N'Giao lưu hát đối đáp dân ca Sloong hao tại chợ xuân Tân Sơn', N'Hội hát Sloong hao Tân Sơn · Báo Bắc Giang', 10),
        ('cho-phien-tan-son', 'van-hoa-tan-son.webp', N'Phụ nữ dân tộc Nùng trong trang phục áo chàm truyền thống ngày hội xuân', N'Trang phục truyền thống Tân Sơn · Báo Bắc Giang', 20),
        ('cho-phien-tan-son', 'ban-bac-hoa-tan-son.webp', N'Du khách tham quan bản nhà trình tường Bắc Hoa tại xã Tân Sơn', N'Bản Bắc Hoa Tân Sơn · Báo Bắc Giang', 30);

    /* Xóa ảnh placeholder cũ dùng chung file minh họa cho những điểm nay đã có bộ ảnh riêng */
    DELETE img
    FROM dbo.DestinationImages AS img
    INNER JOIN dbo.Destinations AS d ON d.destination_id = img.destination_id
    WHERE img.is_uploaded = 0
      AND d.slug IN ('ho-cam-son', 'sinh-thai-bau-tien', 'doi-cam-buoi-tan-moc', 'den-ha-hong-giang', 'chua-am-vai', 'cho-phien-tan-son')
      AND img.asset_name IN ('doi-ho.webp', 'gioi-thieu-luc-ngan.webp')
      AND (d.cover_photo_id IS NULL OR d.cover_photo_id <> img.photo_id)
      AND (d.draft_cover_id IS NULL OR d.draft_cover_id <> img.photo_id);

    UPDATE img
    SET img.alt = p.alt,
        img.caption = p.caption,
        img.sort_order = p.sort_order,
        img.is_illustration = 0
    FROM dbo.DestinationImages AS img
    INNER JOIN dbo.Destinations AS d ON d.destination_id = img.destination_id
    INNER JOIN @DestPhotos AS p
        ON p.slug = d.slug COLLATE Latin1_General_100_BIN2
       AND p.asset_name = img.asset_name COLLATE Latin1_General_100_BIN2
    WHERE img.is_uploaded = 0;

    INSERT INTO dbo.DestinationImages
        (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
    SELECT d.destination_id, p.asset_name, 0, p.alt, p.caption, 0, p.sort_order, 1, 1
    FROM @DestPhotos AS p
    INNER JOIN dbo.Destinations AS d ON d.slug = p.slug COLLATE Latin1_General_100_BIN2
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.DestinationImages AS existing
        WHERE existing.destination_id = d.destination_id
          AND existing.asset_name = p.asset_name COLLATE Latin1_General_100_BIN2
    );
END;

/* 2. Cập nhật ảnh thật cho 9 Đặc sản (chỉ cập nhật khi chưa có image_key tự tải lên) */
IF OBJECT_ID(N'dbo.Specialties', N'U') IS NOT NULL
BEGIN
    UPDATE s
    SET s.image_file = v.image_file,
        s.updated_at = SYSUTCDATETIME()
    FROM dbo.Specialties AS s
    INNER JOIN (VALUES
        ('vai-thieu', 'ro-vai.webp'),
        ('mi-chu', 'mi-chu-bo.webp'),
        ('cam-luc-ngan', 'cam.webp'),
        ('mat-ong', 'mat-ong.webp'),
        ('vai-chin-som', 'vai-chin-som.webp'),
        ('buoi-ngot-luc-ngan', 'buoi-luc-ngan.webp'),
        ('vai-thieu-say-kho', 'vai-say-kho.webp'),
        ('ruou-men-la-kien-thanh', 'ruou-men-la.webp'),
        ('xoi-ngu-sac-banh-trung-kien', 'xoi-ngu-sac.webp')
    ) AS v(slug, image_file)
        ON s.slug = v.slug COLLATE Latin1_General_100_BIN2
    WHERE s.image_key IS NULL;
END;

/* 3. Cập nhật ảnh thật trang Mùa vải chín (chỉ cập nhật ảnh tĩnh uploaded = 0) */
IF OBJECT_ID(N'dbo.SeasonImages', N'U') IS NOT NULL
BEGIN
    UPDATE si
    SET si.caption = v.caption,
        si.alt_text = v.alt_text,
        si.source_url = v.source_url,
        si.illustration = 0
    FROM dbo.SeasonImages AS si
    INNER JOIN (VALUES
        ('vuon-vai.webp',
            N'Mùa thu hoạch vải thiều Lục Ngạn · Nguyễn Hữu Thông',
            N'Người trồng hái vải giữa đồi vải thiều chín đỏ Lục Ngạn',
            N'https://dulichbacninh.gov.vn/thu-vien-anh/dac-san-bac-ninh/&page=2'),
        ('thu-hoach-vai.webp',
            N'Du khách trải nghiệm hái vải tại vườn · Báo Bắc Giang',
            N'Du khách tươi cười hái thử vải chín đỏ dưới tán cây ở Lục Ngạn',
            N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/luc-ngan-du-khach-trai-nghiem-ben-vuon-vai-triu-canh-922.html'),
        ('ro-vai.webp',
            N'Chùm vải chín đỏ trên cành · Wikimedia Commons (CC-BY-SA-3.0)',
            N'Chùm vải thiều đỏ mọng xen giữa tán lá xanh',
            N'https://commons.wikimedia.org/wiki/File:Litchi_chinensis_fruits.JPG')
    ) AS v(asset_name, caption, alt_text, source_url)
        ON si.asset_name = v.asset_name
    WHERE si.uploaded = 0;
END;

/* 4. Cập nhật ảnh thật cho Tour (giữ nguyên các ảnh is_uploaded = 1) */
IF OBJECT_ID(N'dbo.TourImages', N'U') IS NOT NULL
BEGIN
    UPDATE ti
    SET ti.asset_name = v.new_asset,
        ti.alt = v.alt,
        ti.caption = v.caption,
        ti.is_illustration = 0
    FROM dbo.TourImages AS ti
    INNER JOIN dbo.Tours AS t ON t.tour_id = ti.tour_id
    INNER JOIN (VALUES
        ('mot-buoi-ghe-vuon-vai', 'vuon-vai.webp', 'tour-vuon-vai.webp',
            N'Đoàn khách tham quan tại vườn vải Lục Ngạn', N'Tour trải nghiệm vườn vải · Cổng Du lịch Bắc Ninh'),
        ('mot-buoi-ghe-vuon-vai', 'thu-hoach-vai.webp', 'vai-tuoi-vuon.webp',
            N'Du khách hái chùm vải chín đỏ trên cành', N'Hái vải tươi tại nhà vườn · Báo Bắc Giang'),
        ('mot-ngay-qua-ho-va-lang-nghe', 'doi-ho.webp', 'doi-ho.webp',
            N'Toàn cảnh mặt hồ Khuôn Thần và rừng thông xanh', N'Hồ Khuôn Thần · Cổng Du lịch Bắc Ninh'),
        ('mot-ngay-qua-ho-va-lang-nghe', 'mi-gao.webp', 'mi-gao.webp',
            N'Phơi phên mì gạo Chũ dưới nắng tại làng nghề Thủ Dương', N'Làng nghề mì Chũ Thủ Dương · Báo Bắc Ninh')
    ) AS v(slug, old_asset, new_asset, alt, caption)
        ON t.slug = v.slug COLLATE Latin1_General_100_BIN2
       AND ti.asset_name = v.old_asset COLLATE Latin1_General_100_BIN2
    WHERE ti.is_uploaded = 0;
END;

/* 5. Cập nhật ảnh thật và nguồn tác giả cho Bài viết và Thư viện ảnh (khi image_key IS NULL) */
IF OBJECT_ID(N'dbo.Articles', N'U') IS NOT NULL
BEGIN
    UPDATE a
    SET a.static_image = v.static_image,
        a.image_alt = v.image_alt,
        a.image_credit = v.image_credit,
        a.updated_at = SYSUTCDATETIME()
    FROM dbo.Articles AS a
    INNER JOIN (VALUES
        ('chuan-bi-chuyen-tham-vuon-vai', 'thu-hoach-vai.webp', N'Du khách trải nghiệm hái vải chín đỏ tại vườn Lục Ngạn', N'Báo Bắc Giang · Cổng Du lịch Bắc Ninh'),
        ('chuan-bi-cho-chuyen-di-trong-ngay', 'doi-ho.webp', N'Toàn cảnh mặt nước hồ Khuôn Thần nhìn từ đồi thông xanh', N'Cổng Thông tin Du lịch Bắc Ninh'),
        ('chon-dac-san-lam-qua', 'mi-chu-bo.webp', N'Những bó mì gạo Chũ đóng gói chuẩn đặc sản làng nghề', N'Cổng Thông tin Du lịch Bắc Ninh'),
        ('doc-lich-mua-vai-luc-ngan', 'vuon-vai.webp', N'Thu hoạch vải thiều chín đỏ phủ khắp triền đồi Lục Ngạn', N'Nguyễn Hữu Thông · Cổng Thông tin Du lịch Bắc Ninh'),
        ('tu-vuon-vai-den-ho-khuon-than', 'ho-khuon-than-ben-thuyen.webp', N'Thuyền gỗ neo ven bờ hồ Khuôn Thần xanh mát', N'Cổng Thông tin Du lịch Bắc Ninh'),
        ('ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon', 'mi-gao.webp', N'Phơi những phên mì gạo Chũ trắng tinh tại làng nghề Thủ Dương', N'Thế Đại · Báo Bắc Ninh'),
        ('mot-buoi-theo-nhip-thu-hoach-vai', 'vai-tuoi-vuon.webp', N'Du khách hái chùm vải chín đỏ trên cành tại vườn Lục Ngạn', N'Báo Bắc Giang · Cổng Du lịch Bắc Ninh'),
        ('nhin-lai-quang-ba-mua-vai-2026', 'bau-tien-glamping.webp', N'Không gian sinh thái bên mặt hồ Bầu Tiên tại xã Quý Sơn', N'Khu du lịch sinh thái Hồ Bầu Tiên')
    ) AS v(slug, static_image, image_alt, image_credit)
        ON a.slug = v.slug
    WHERE a.image_key IS NULL;
END;

IF OBJECT_ID(N'dbo.GalleryImages', N'U') IS NOT NULL
BEGIN
    UPDATE g
    SET g.static_image = v.static_image,
        g.summary = v.summary,
        g.image_alt = v.image_alt,
        g.image_credit = v.image_credit,
        g.updated_at = SYSUTCDATETIME()
    FROM dbo.GalleryImages AS g
    INNER JOIN (VALUES
        ('vuon-vai-vao-mua', 'vuon-vai.webp', N'Những chùm vải chín đỏ rực phủ khắp triền đồi Lục Ngạn vào chính vụ.', N'Người trồng thu hái giữa đồi vải thiều chín đỏ Lục Ngạn', N'Nguyễn Hữu Thông · Cổng Thông tin Du lịch Bắc Ninh'),
        ('mat-ho-giua-doi', 'ho-cam-son.webp', N'Toàn cảnh hồ Cấm Sơn và vùng đồi xanh Lục Ngạn trong nắng sớm.', N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn', N'Nguyễn Thành Sơn · Cổng Thông tin Du lịch Bắc Ninh'),
        ('mi-gao-tren-met-tre', 'mi-gao.webp', N'Hàng trăm phên mì gạo Chũ trắng tinh phơi nắng tại làng nghề Thủ Dương.', N'Người dân phơi những phên mì gạo Chũ dưới nắng tại thôn Thủ Dương', N'Thế Đại · Báo Bắc Ninh'),
        ('ro-vai-tuoi', 'ro-vai.webp', N'Những chùm vải chín đỏ căng mọng xen giữa tán lá xanh.', N'Chùm vải chín đỏ tươi trên cành lá xanh', N'B.navez · Wikimedia Commons (CC-BY-SA-3.0)'),
        ('thu-hoach-vai-tai-vuon', 'thu-hoach-vai.webp', N'Du khách trực tiếp tham quan và tự tay hái vải chín tại nhà vườn Lục Ngạn.', N'Du khách hái vải chín đỏ tại vườn Lục Ngạn', N'Báo Bắc Giang · Cổng Du lịch Bắc Ninh'),
        ('thung-lung-vuon-qua', 'gioi-thieu-luc-ngan.webp', N'Toàn cảnh khu lưu trú và những hàng cây ăn quả xanh mướt giữa đồi Lục Ngạn.', N'Homestay giữa thung lũng vườn vải xanh mướt tại Lục Ngạn', N'Báo Bắc Giang · Cổng Du lịch Bắc Ninh'),
        ('cam-trong-gio', 'cam.webp', N'Cam Lục Ngạn chín vàng thu hái và xếp sọt ngay tại vườn mùa thu đông.', N'Bà con thu hoạch và phân loại cam Lục Ngạn chín vàng', N'Báo Bắc Ninh'),
        ('mat-ong-ben-hoa', 'mat-ong.webp', N'Đàn ong mật được đặt dưới tán hoa vải trắng nở rộ tháng 3 tại Lục Ngạn.', N'Thùng ong mật đặt dưới tán hoa vải Lục Ngạn', N'Hương Giang · Trung tâm Khuyến nông Quốc gia')
    ) AS v(slug, static_image, summary, image_alt, image_credit)
        ON g.slug = v.slug
    WHERE g.image_key IS NULL;
END;

/* 6. Cập nhật ảnh bìa thật cho 30 trang chuyên đề (5 bảng *TopicPages) */
IF OBJECT_ID(N'dbo.HomeTopicPages', N'U') IS NOT NULL
BEGIN
    UPDATE t
    SET t.cover_image = v.cover_image,
        t.cover_alt = v.cover_alt,
        t.updated_at = SYSUTCDATETIME()
    FROM dbo.HomeTopicPages AS t
    INNER JOIN (VALUES
        ('FOUR_SEASONS_CALENDAR', 'vuon-hoa-vai-du-khach.webp', N'Toàn cảnh thung lũng hoa vải tháng 3 nở rộ dọc dòng suối Lục Ngạn'),
        ('LYCHEE_SEASON_HIGHLIGHT', 'du-khach-vuon-vai.webp', N'Du khách Nhật Bản tham quan và nếm vải thiều tại vùng Chũ – Lục Ngạn'),
        ('SPECIALTIES_GIFT_HUB', 'mi-chu-trung-bay.webp', N'Trưng bày Mì gạo Chũ cùng cam, bưởi đặc sản vùng Lục Ngạn'),
        ('ECOTOURISM_AND_HERITAGE', 'ho-cam-son.webp', N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn'),
        ('TRIP_PLANNER_AND_ROUTES', 'doan-khach-vuon-vai.webp', N'Đoàn du khách trải nghiệm vườn vải chín đỏ tại xã Nam Dương, Lục Ngạn')
    ) AS v(topic_key, cover_image, cover_alt)
        ON t.topic_key = v.topic_key;
END;

IF OBJECT_ID(N'dbo.SeasonTopicPages', N'U') IS NOT NULL
BEGIN
    UPDATE t
    SET t.cover_image = v.cover_image,
        t.cover_alt = v.cover_alt,
        t.updated_at = SYSUTCDATETIME()
    FROM dbo.SeasonTopicPages AS t
    INNER JOIN (VALUES
        ('TIMING', 'vai-chin-som.webp', N'Nhà vườn Lục Ngạn thu hoạch những chùm vải chín sớm đầu vụ'),
        ('ORIGINS', 'vuon-vai.webp', N'Người nông dân thu hoạch giữa đồi vải thiều chín đỏ Lục Ngạn'),
        ('VISIT', 'vai-tuoi-vuon.webp', N'Du khách hái chùm vải chín đỏ trên cành tại vườn Lục Ngạn'),
        ('GIFTS', 'vai-boc-cui.webp', N'Quả vải bóc vỏ cùi trắng dày bên chùm vải tươi Lục Ngạn'),
        ('RECAP', 'tour-vuon-vai.webp', N'Đoàn du khách tham quan vườn vải Lục Ngạn mùa xúc tiến du lịch')
    ) AS v(topic_key, cover_image, cover_alt)
        ON t.topic_key = v.topic_key;
END;

IF OBJECT_ID(N'dbo.DestinationTopicPages', N'U') IS NOT NULL
BEGIN
    UPDATE t
    SET t.cover_image = v.cover_image,
        t.cover_alt = v.cover_alt,
        t.updated_at = SYSUTCDATETIME()
    FROM dbo.DestinationTopicPages AS t
    INNER JOIN (VALUES
        ('LAKES_AND_NATURE', 'ho-cam-son.webp', N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn'),
        ('FRUIT_ORCHARDS', 'bau-tien-glamping.webp', N'Không gian hồ sinh thái Bầu Tiên giữa vùng cây ăn quả xã Quý Sơn'),
        ('HERITAGE_AND_SPIRITUAL', 'den-ha.webp', N'Kiến trúc mái ngói cổ kính và sân Đền Từ Hả tại xã Hồng Giang, Lục Ngạn'),
        ('HIGHLAND_CULTURE', 'cho-phien-tan-son.webp', N'Hội hát đối đáp dân ca Sloong hao tại chợ xuân vùng cao Tân Sơn'),
        ('ROUTES_AND_LOGISTICS', 'ho-khuon-than-ben-thuyen.webp', N'Bến thuyền gỗ ven hồ Khuôn Thần giữa vùng đồi xanh Lục Ngạn')
    ) AS v(topic_key, cover_image, cover_alt)
        ON t.topic_key = v.topic_key;
END;

IF OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NOT NULL
BEGIN
    UPDATE t
    SET t.cover_image = v.cover_image,
        t.cover_alt = v.cover_alt,
        t.updated_at = SYSUTCDATETIME()
    FROM dbo.SpecialtyTopicPages AS t
    INNER JOIN (VALUES
        ('SEASONAL_MAP', 'vuon-hoa-vai-du-khach.webp', N'Toàn cảnh thung lũng vườn cây ăn quả Lục Ngạn mùa hoa vải nở rộ'),
        ('MI_CHU_CRAFT', 'mi-chu-ngu-sac.webp', N'Những cuộn mì Chũ ngũ sắc truyền thống tại làng nghề Thủ Dương'),
        ('HIGHLAND_CUISINE', 'xoi-ngu-sac.webp', N'Mâm xôi ngũ sắc năm màu từ lá rừng tự nhiên của đồng bào vùng cao'),
        ('GIFT_AND_QUALITY_GUIDE', 'mi-chu-bo.webp', N'Những bó Mì gạo Chũ đóng gói có tem nhãn cơ sở sản xuất')
    ) AS v(topic_key, cover_image, cover_alt)
        ON t.topic_key = v.topic_key;
END;

IF OBJECT_ID(N'dbo.ArticleTopicPages', N'U') IS NOT NULL
BEGIN
    UPDATE t
    SET t.cover_image = v.cover_image,
        t.cover_alt = v.cover_alt,
        t.updated_at = SYSUTCDATETIME()
    FROM dbo.ArticleTopicPages AS t
    INNER JOIN (VALUES
        ('WEEKEND_AND_HIGHLAND', 'ho-cam-son-cam-trai.webp', N'Hoàng hôn cắm trại và chèo thuyền kayak ven bờ hồ Cấm Sơn'),
        ('FAMILY_AND_SCHOOL_TRIPS', 'doan-khach-vuon-vai.webp', N'Đoàn du khách tham quan vườn vải tại xã Nam Dương, Lục Ngạn'),
        ('FOUR_SEASONS_GUIDE', 'hoa-vai-thang-3.webp', N'Những chùm hoa vải nở trắng trên cành tại Lục Ngạn vào tháng 3'),
        ('ADMIN_UPDATES_AND_SOURCES', 'den-ha.webp', N'Di tích lịch sử Quốc gia Đền Từ Hả tại xã Hồng Giang, Lục Ngạn')
    ) AS v(topic_key, cover_image, cover_alt)
        ON t.topic_key = v.topic_key;
END;

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 32_upgrade_specialties_and_destinations.sql */
/* ========================================================================= */

USE [DuLichLucNgan];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'DuLichLucNgan'
    OR OBJECT_ID(N'dbo.Specialties', N'U') IS NULL
    OR OBJECT_ID(N'dbo.Destinations', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationImages', N'U') IS NULL
    OR OBJECT_ID(N'dbo.FieldHubs', N'U') IS NULL
    OR OBJECT_ID(N'dbo.DestinationTopicPages', N'U') IS NULL
    OR OBJECT_ID(N'dbo.SpecialtyTopicPages', N'U') IS NULL
BEGIN
    RAISERROR(N'Chọn database DuLichLucNgan và chạy các script 01 đến 31 trước khi nâng cấp dữ liệu sản vật và địa điểm.', 16, 1);
    RETURN;
END;

BEGIN TRANSACTION;

/* 1. Nâng cấp hồ sơ chính thống cho 9 Đặc sản (đồng bộ hoàn toàn với specialty-readings.json) */
UPDATE dbo.Specialties
SET title = N'Vải thiều Lục Ngạn',
    origin = N'Vùng Chỉ dẫn địa lý 00015 (P. Chũ, P. Phượng Sơn, xã Lục Ngạn, Kiên Lao, Nam Dương)',
    summary = N'Bảo hộ Chỉ dẫn địa lý số 00015 (2008), hồ sơ số 107 tại Nhật Bản (2021) và đạt OCOP 5 sao cấp Quốc gia (Hồng Xuân, 2024). Vỏ đỏ mỏng, cùi dày, hạt nhỏ, ngọt đậm.',
    description = N'Xin phép nhà vườn hoặc hợp tác xã trước khi hái thử, tuân thủ quy trình VietGAP/GlobalGAP và bảo vệ cành khi tham quan vườn.',
    source_url = N'https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan',
    certification = N'Chỉ dẫn địa lý Lục Ngạn số 00015 · MAFF Nhật Bản 107 · OCOP 5 sao Quốc gia (Hồng Xuân)',
    season_window = N'Tháng 5 – tháng 7 dương lịch (cao điểm chính vụ tháng 6)',
    harvest_months = '5,6,7',
    story = N'Cầm quả chín trong tay, hãy nhìn dáng tròn và lớp vỏ đỏ trước khi bóc. Theo Cục Sở hữu trí tuệ, vải thiều Lục Ngạn được cấp Chỉ dẫn địa lý số 00015 từ ngày 25/06/2008 với đặc trưng vỏ mỏng, cùi dày, hạt nhỏ và vị ngọt đậm. Nhờ vùng đồi sỏi cơm thoát nước và kỹ thuật khoanh cành truyền thống, tỷ lệ phần cùi ăn được rất cao.' + NCHAR(10) + N'' + NCHAR(10) + N'Tên Lục Ngạn gắn liền với hành trình đưa nông sản Việt ra thế giới. Năm 2021, vải thiều Lục Ngạn trở thành nông sản đầu tiên của Việt Nam được bảo hộ Chỉ dẫn địa lý tại Nhật Bản theo hồ sơ số 107 của Bộ Nông Lâm Ngư nghiệp (MAFF), đồng thời được bảo hộ tại EU theo EVFTA. Đến tháng 07/2024, sản phẩm vải thiều của HTX Hồng Xuân (phường Chũ mới) tiếp tục được công nhận đạt chuẩn OCOP 5 sao cấp Quốc gia theo Quyết định 2171/QĐ-BNN-VPĐP.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo hồ sơ vùng trồng, niên vụ thu hoạch kéo dài từ tháng 5 đến tháng 7 dương lịch và thường rộ nhất vào tháng 6. Du khách muốn trực tiếp xuống vườn trải nghiệm nên xem lịch mùa vải cập nhật theo từng năm trên cổng thông tin địa phương (với hơn 140 vườn đạt tiêu chuẩn đón khách năm 2026) để chọn đúng khoảnh đồi đang chín đỏ.',
    characteristics = N'Quả tròn cân đối, gai nhẵn thưa khi chín đỏ, vỏ mỏng dễ bóc, cùi trắng trong dày giòn và ráo nước, hạt nhỏ màu nâu sẫm. Khi mua hộp quà hoặc đi siêu thị, đối chiếu tem truy xuất nguồn gốc, mã vùng trồng xuất khẩu và tên HTX trên nhãn.',
    process_steps = N'Canh tác chuẩn hóa: Khoanh vỏ cành, tỉa tán đón sáng và quản lý dịch hại theo quy trình VietGAP, GlobalGAP và vùng mã số xuất khẩu.' + NCHAR(10) + N'Thu hái sáng sớm: Cắt chùm quả từ 05:30 – 09:00 khi trời còn mát để giữ độ giòn ngọt và hạn chế mất nước.' + NCHAR(10) + N'Sơ chế – đóng gói: Cắt tỉa gọn lá cành, phân loại theo đường kính quả và xếp thùng thoáng khí hoặc làm mát giữ tươi.' + NCHAR(10) + N'Truy xuất nguồn gốc: Dán tem chỉ dẫn địa lý 00015, mã QR lô vườn hoặc nhãn chuẩn OCOP 5 sao trước khi xuất vườn.',
    culinary_uses = N'Bóc vỏ thưởng thức tươi tại gốc để cảm nhận trọn vị giòn ngọt thanh; có thể làm trà vải, chè khúc bạch, ngâm đường phèn hoặc đối chiếu hương vị giữa vải chín sớm và vải thiều chính vụ.',
    storage_guide = N'Giữ nguyên chùm có cuống lá ngắn để hạn chế thâm vỏ; tránh đặt vật nặng đè lên giỏ quả. Nếu vận chuyển đường xa, bảo quản mát ở 4–8°C trong thùng xốp lót giấy ẩm hoặc đá gel cách nhiệt.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-thieu';

UPDATE dbo.Specialties
SET title = N'Mì Chũ',
    origin = N'Làng nghề Thủ Dương & Trại Lâm, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Đặc sản làng nghề trăm năm làm từ gạo Bao Thai Hồng, nước giếng làng và phên phơi nắng tự nhiên. Bảo hộ Nhãn hiệu tập thể Mì Chũ với nhiều dòng sản phẩm OCOP 3–4 sao.',
    description = N'Các hộ sản xuất và HTX tại Thủ Dương thường tráng, phơi bánh vào sáng ngày nắng ráo; nên liên hệ trước nếu đi theo đoàn đông.',
    source_url = N'https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301',
    certification = N'Nhãn hiệu tập thể Mì Chũ · OCOP 3–4 sao (Hiền Phước, Hằng Hiếu)',
    season_window = N'Sản xuất quanh năm (phơi nắng ráo đẹp nhất Thu – Đông)',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Ở Thủ Dương, người thợ bắt đầu một mẻ mì từ gạo. Theo tư liệu Báo Nhân Dân và Sở Công Thương, hạt gạo Bao Thai Hồng trồng trên đất đồi được vo sạch, ngâm kỹ rồi xay bằng cối đá xanh truyền thống thành bột nước mịn, lọc ủ qua đêm trước khi tráng thành những lá bánh mỏng không dùng hàn the hay phụ gia.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong phóng sự ảnh tại Hợp tác xã Trại Lâm ở Nam Dương, có thể thấy nhịp phối hợp giữa truyền thống và cơ giới hóa: máy tráng, máy thái sợi đều tăm tắp kết hợp cùng phên nứa phơi nắng tự nhiên hoặc nhà màng phơi sạch. Bên cạnh sợi mì gạo trắng truyền thống, các HTX tiêu biểu như Hiền Phước hay Hằng Hiếu còn phát triển các dòng mì gạo lứt, mì ngũ sắc (tạo màu từ gấc, lá dứa, củ dền, nghệ) đạt chứng nhận OCOP 3–4 sao vươn ra siêu thị toàn quốc và xuất khẩu.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu muốn mang hương gạo quê về làm quà, hãy chọn đúng dòng mì phù hợp món ăn gia đình: mì chần nấu nước dùng xương, gà đồi hoặc mì ngâm nước nguội để xào săn. Luôn kiểm tra tên hợp tác xã, ngày sản xuất và hướng dẫn chần mì trên từng gói.',
    characteristics = N'Sợi mì dẻo dai tự nhiên, màu trắng ngà đặc trưng của gạo Bao Thai Hồng (hoặc màu rau củ đối với dòng ngũ sắc), có vị bùi thơm gạo mới và khi nấu không bị nát vụn hay đục nước.',
    process_steps = N'Chọn & ngâm gạo: Dùng gạo Bao Thai Hồng đãi sạch, ngâm nước giếng làng từ 6–8 giờ cho hạt gạo ngậm nước đều.' + NCHAR(10) + N'Xay cối đá & ủ bột: Nghiền gạo thành bột nước sánh mịn, lọc lắng và ủ qua đêm để tăng độ dẻo dai tự nhiên.' + NCHAR(10) + N'Tráng bánh & phơi se: Tráng từng lá bánh mỏng trên nồi hơi, trải lên phên nứa phơi nắng hanh đến độ dẻo vừa phải.' + NCHAR(10) + N'Thái sợi & bó con: Cuộn lá bánh đưa qua máy thái thành sợi mảnh đều, hong khô hoàn toàn và bó con, đóng gói dán tem OCOP.',
    culinary_uses = N'Mì nấu nước dùng gà đồi hoặc sườn non (đun sôi nước dùng rồi thả mì chần khoảng 1–2 phút tùy khẩu vị); làm mì xào thập cẩm (ngâm nước nguội 3–5 phút cho sợi mềm rồi vớt ráo trước khi xào nhanh lửa lớn).',
    storage_guide = N'Bảo quản nơi khô ráo, thoáng mát, tránh ẩm mốc và ánh nắng gắt trực tiếp; buộc kín túi sau khi mở và dùng trong thời hạn ghi trên nhãn bao bì HTX.',
    related_destination_slug = 'lang-nghe-mi-chu',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mi-chu';

UPDATE dbo.Specialties
SET title = N'Cam Lục Ngạn',
    origin = N'Xẻ Cũ (P. Chũ), Đèo Gia, P. Phượng Sơn & xã Nam Dương (Tân Mộc cũ)',
    summary = N'Được Cục Sở hữu trí tuệ cấp Chỉ dẫn địa lý số 00144 ngày 02/04/2025 (QĐ 252/QĐ-SHTT) cho ba giống chủ lực: cam lòng vàng (CS1), cam đường Canh và cam V2.',
    description = N'Mỗi giống cam chín lệch nhịp từ tháng 10 đến giáp Tết; du khách nên hỏi nhà vườn giống đang rộ trước khi tới cắt quả.',
    source_url = N'https://ipvietnam.gov.vn/chi-dan-dia-ly-da-duoc-bao-ho-tai-viet-nam',
    certification = N'Chỉ dẫn địa lý Cam Lục Ngạn số 00144 (QĐ 252/QĐ-SHTT, 02/04/2025) · VietGAP',
    season_window = N'Tháng 10 – tháng 1 dương lịch (đậm ngọt từ tháng 11 – giáp Tết)',
    harvest_months = '10,11,12,1',
    story = N'Ngày 02/04/2025, Cục Sở hữu trí tuệ ban hành Quyết định số 252/QĐ-SHTT cấp Giấy chứng nhận đăng ký Chỉ dẫn địa lý số 00144 cho sản phẩm cam “Lục Ngạn”. Ba giống cam được bảo hộ chính thức gồm cam CS1 (cam lòng vàng), cam đường Canh (cam ngọt) và cam V2 — những giống cây trồng từ thập niên 1990 đã thích nghi sâu sắc với khí hậu chênh lệch ngày đêm vùng đồi.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại những vùng trồng trọng điểm như thôn Xẻ Cũ (nay thuộc phường Chũ), Tân Mộc (nay thuộc xã Nam Dương) hay vùng đồi phường Phượng Sơn, nhiều nhà vườn áp dụng quy trình hữu cơ, VietGAP và đón khách tham quan mùa quả chín. Cùng một vườn thường xen canh cam lòng vàng vỏ dày mọng nước với cam ngọt tép giòn tan, giúp du khách nếm đối chiếu ngay dưới gốc cây.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ thời tiết hanh khô mùa thu đông, lượng đường tích tụ cao dần về cuối vụ: cam lòng vàng thường rộ từ tháng 10–11, tiếp nối bằng cam đường Canh và cam V2 chín muộn kéo dài qua tháng 12 đến cận Tết Nguyên đán.',
    characteristics = N'Cam lòng vàng quả tròn lớn, ruột vàng đậm nhiều nước, vị ngọt thanh hơi dịu chua nhẹ; cam đường Canh quả nhỏ hơn, vỏ mỏng chín đỏ cam, mùi tinh dầu thơm đậm và vị ngọt sắc; cam V2 chín muộn, mọng nước và ít hạt.',
    process_steps = N'Chọn giống & đất đồi: Trồng cam CS1, cam đường Canh và cam V2 trên đất đồi thoải thoát nước tốt, giàu khoáng.' + NCHAR(10) + N'Canh tác VietGAP & hữu cơ: Bón phân hữu cơ ủ hoai, dùng bẫy sinh học hạn chế thuốc hóa học để giữ an toàn thực phẩm.' + NCHAR(10) + N'Kiểm tra độ đường trước hái: Chờ nắng hanh thu đông giúp trái đạt độ ngọt chuẩn mới mở vườn cho cắt hái.' + NCHAR(10) + N'Cắt cuống – đóng hộp: Cắt còn cuống lá xanh để quả tươi lâu, phân loại kích cỡ và xếp thùng thoáng khí.',
    culinary_uses = N'Cam đường Canh thích hợp bóc múi thưởng thức tươi nhờ vỏ mỏng và tép giòn; cam lòng vàng và cam V2 rất hợp vắt nước nguyên chất hoặc làm món tráng miệng sau bữa ăn.',
    storage_guide = N'Giữ nguyên cuống lá, đặt nơi thoáng mát khô ráo và tránh xếp chồng nặng gây dập vỏ; nếu muốn để lâu trên 1 tuần nên tách riêng các quả hơi trầy vỏ dùng trước.',
    related_destination_slug = 'doi-cam-buoi-tan-moc',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'cam-luc-ngan';

UPDATE dbo.Specialties
SET title = N'Mật ong hoa vải Lục Ngạn',
    origin = N'Vùng hoa vải Tân Sơn, Biên Sơn, Kiên Lao & P. Phượng Sơn – Bắc Ninh',
    summary = N'Khai thác hoàn toàn vào mùa hoa vải nở trắng đồi tháng 3–4 dương lịch. Nhiều sản phẩm đạt Nhãn hiệu chứng nhận và phân hạng OCOP 3–4 sao.',
    description = N'Nên giữ khoảng cách an toàn khi đứng quan sát thùng ong theo đúng hướng dẫn của chủ trại ong.',
    source_url = N'https://khuyennongvn.gov.vn/chuong-trinh-nganh-nong-nghiep/tai-co-cau-nganh-nong-nghiep/bac-giang-hoa-vai-trang-doi-mua-con-ong-lam-mat-31087.html',
    certification = N'Nhãn hiệu chứng nhận Mật ong Lục Ngạn · OCOP 3–4 sao',
    season_window = N'Tháng 3 – tháng 5 dương lịch (rộ nhất lúc hoa vải nở tháng 3–4)',
    harvest_months = '3,4,5',
    story = N'Ở Tân Sơn và Biên Sơn, khi những sườn đồi vải còn phủ kín hoa trắng, người nuôi ong đã bắt đầu vụ thu hoạch đầu tiên trong năm. VOV và Trung tâm Khuyến nông Quốc gia ghi nhận hàng nghìn đàn ong được đặt trực tiếp dưới tán hoa vải (như tại thôn Thác Lười, xã Tân Sơn), biến chính những vườn vải thành vùng nguyên liệu tự nhiên cho mật hoa đơn nguồn.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ hoa vải nở đồng loạt trong thời gian ngắn vào tháng 3–4 dương lịch và vùng trồng hạn chế thuốc bảo vệ thực vật giai đoạn thụ phấn, mật ong thu được có màu vàng sáng hổ phách, sánh mịn và hương hoa vải thoang thoảng dễ chịu. Nhiều hợp tác xã hiện nay còn áp dụng máy hạ thủy phần hiện đại giúp tách bớt độ ẩm tự nhiên, giữ mật lâu mà không lên men.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên thị trường, nhiều dòng mật ong hoa vải địa phương đã được gắn tem Nhãn hiệu chứng nhận và đạt chuẩn OCOP 3–4 sao. Khi chọn mua làm quà, hãy xem kỹ tên trại ong hoặc hợp tác xã, tháng quay mật trong năm và mã truy xuất trên nhãn chai.',
    characteristics = N'Màu vàng nhạt đến vàng hổ phách trong sáng, vị ngọt thanh dịu không gắt cổ, mùi thơm thoang thoảng của phấn hoa vải; mật đã xử lý hạ thủy phần có độ đặc sánh cao.',
    process_steps = N'Đặt đàn dưới tán hoa: Di chuyển thùng ong vào giữa đồi vải đúng kỳ hoa cái, hoa đực nở rộ tháng 3.' + NCHAR(10) + N'Chờ ong vít nắp cầu mật: Chỉ thu các cầu mật đã chín được ong vít nắp sáp để đảm bảo chất lượng mật tự nhiên.' + NCHAR(10) + N'Quay ly tâm & lọc sạch: Quay tách mật trong ngày bằng thùng inox sạch và lọc qua màng lưới mịn loại bỏ sáp.' + NCHAR(10) + N'Hạ thủy phần & đóng chai: Tách ẩm chân không đạt chuẩn OCOP rồi đóng chai thủy tinh dán tem truy xuất nguồn gốc.',
    culinary_uses = N'Pha 1–2 thìa mật với nước ấm uống buổi sáng, ngâm chanh đào – quất, pha trà hoa quả hoặc dùng ướp nướng thay đường tinh luyện.',
    storage_guide = N'Đựng trong chai thủy tinh đậy nắp kín, đặt nơi thoáng mát tránh ánh nắng trực tiếp và tránh để gần bếp nóng; không cần bảo quản trong ngăn mát tủ lạnh.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'mat-ong';

UPDATE dbo.Specialties
SET title = N'Vải chín sớm (U Hồng, Thanh Hà)',
    origin = N'Thôn Trại Thập (xã Đèo Gia mới / Tân Lập cũ) & P. Phượng Sơn',
    summary = N'Lứa vải mở màn từ trung tuần tháng 5 đến đầu tháng 6, sớm hơn chính vụ 2–3 tuần, nổi bật với giống U Hồng quả to và vải Thanh Hà cùi giòn ráo.',
    description = N'Thời gian chín sớm chênh lệch từng năm theo thời tiết; cần đối chiếu lịch mùa vải công bố hàng năm trước khi đặt lịch ghé vườn.',
    source_url = N'https://mybacgiang.vn/vi/detailnews/?id=news_2486&t=bac-giang-vai-som-ma-dep-hut-khach',
    certification = N'VietGAP · GlobalGAP · Vùng vải sớm đầu vụ Bắc Ninh',
    season_window = N'Trung tuần tháng 5 – giữa tháng 6 dương lịch',
    harvest_months = '5,6',
    story = N'Tại thôn Trại Thập (trước thuộc xã Tân Lập, từ 01/07/2025 hợp nhất thành xã Đèo Gia) cùng một số vùng đồi phường Phượng Sơn, người trồng đã có thể cắt những chùm vải chín đầu tiên từ cuối tháng 5 khi nhiều khu vực khác vẫn đang chờ chính vụ. Cổng du lịch Bắc Giang và Thông tấn xã Việt Nam ghi nhận những vườn vải U Hồng quả lớn, mã đẹp luôn là tín hiệu mở màn nhộn nhịp cho mùa du lịch vải.' + NCHAR(10) + N'' + NCHAR(10) + N'Hai giống sớm phổ biến nhất tại đây mang sắc thái khác nhau rõ rệt: vải U Hồng có kích thước quả lớn, phần vai quả ửng hồng bắt mắt và vị ngọt thanh pha chút chua nhẹ rất dễ ăn; trong khi vải Thanh Hà quả vừa tay, cùi dày ráo nước và giòn sần sật.' + NCHAR(10) + N'' + NCHAR(10) + N'Khi ghé vườn đầu vụ, du khách nên hỏi chủ vườn xem khoảnh cây nào đang cắt giống U Hồng hay Thanh Hà để nếm đối chiếu và đặt chọn đúng khẩu vị của gia đình.',
    characteristics = N'U Hồng: quả to hình tim hơi lệch, vỏ chuyển sắc hồng cam đến đỏ thẫm, vị ngọt mát thanh. Thanh Hà: vỏ đỏ sẫm đều, hạt nhỏ trung bình, cùi dày ráo nước và độ giòn cao.',
    process_steps = N'Canh tác sớm chuẩn VietGAP: Xử lý ra hoa đồng đều để đón nắng đầu hạ giúp quả chín sớm hơn chính vụ 2–3 tuần.' + NCHAR(10) + N'Cắt tỉa chọn lứa chín: Kiểm tra màu vỏ ửng hồng đều ở từng chùm trên tán cây trước khi mở vườn.' + NCHAR(10) + N'Thu hái & đóng thùng sớm: Cắt chùm vào sáng sớm, loại quả nứt và xếp thùng giữ ẩm khi chuyển đi xa.',
    culinary_uses = N'Thưởng thức tươi ngay trong tiết trời đầu hè; vải U Hồng có vị chua thanh nhẹ nên rất hợp làm nước ép giải nhiệt hoặc ăn kèm salad trái cây.',
    storage_guide = N'Vải đầu vụ vỏ dày hơn chính vụ nhưng vẫn cần tránh nắng nóng trực tiếp sau khi hái; giữ mát và tiêu thụ trong 2–3 ngày ở nhiệt độ thường hoặc lâu hơn trong ngăn mát.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-chin-som';

UPDATE dbo.Specialties
SET title = N'Bưởi ngọt & Bưởi da xanh Lục Ngạn',
    origin = N'Xẻ Cũ, Tân Trường (P. Chũ), P. Phượng Sơn & xã Nam Dương',
    summary = N'Canh tác theo hướng VietGAP và hữu cơ tại vùng Xẻ Cũ (P. Chũ), Tân Trường (Thanh Hải cũ) và Tân Mộc, cho tép mọng ngọt đậm suốt mùa thu đông.',
    description = N'Sau sắp xếp hành chính 2025, các vườn bưởi Thanh Hải (cũ) thuộc phường Chũ và khu vực Tân Mộc thuộc xã Nam Dương.',
    source_url = N'https://khuyennongvn.gov.vn/guong-san-xuat-gioi/vuon-buoi-da-xanh-tren-vung-dat-vai-thieu-32068.html',
    certification = N'VietGAP · Canh tác hữu cơ vùng cây ăn quả Lục Ngạn',
    season_window = N'Tháng 9 – tháng 1 dương lịch (tùy giống da xanh hay bưởi ngọt)',
    harvest_months = '9,10,11,12,1',
    story = N'Từ năm 2022, Cục Du lịch Quốc gia đã giới thiệu các vườn bưởi ngọt và bưởi da xanh xen canh tại thôn Tân Trường, xã Thanh Hải cũ (nay thuộc phường Chũ). Bên cạnh thế mạnh vải thiều, cây bưởi giúp các sườn đồi giữ nhịp đón khách quanh mùa thu đông.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo ghi nhận mới của Trung tâm Khuyến nông Quốc gia, các vườn bưởi da xanh và bưởi ngọt tại thôn Xẻ Cũ (cùng thuộc không gian Điểm du lịch sinh thái Hoa Quả Sơn) áp dụng kỹ thuật tưới tiết kiệm, bón phân hữu cơ vi sinh và bao quả chống ruồi vàng, giúp trái đồng đều, sạch bóng.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ kết hợp giữa giống bưởi da xanh ruột hồng thanh mát thu từ tháng 9 và bưởi ngọt vàng ươm để được lâu dịp Tết, du khách đi tham quan mùa quả chín có thể chọn mua trực tiếp từng giống tại gốc.',
    characteristics = N'Bưởi da xanh: vỏ xanh hơi ngả vàng nhẹ khi chín, cùi trắng mỏng, múi ruột hồng ánh, dễ bóc ráo nước và vị ngọt pha chua nhẹ. Bưởi ngọt: quả tròn vừa tay, vỏ vàng hanh, tép vàng giòn ngọt đậm.',
    process_steps = N'Bao quả phòng sâu bệnh: Dùng túi bọc chuyên dụng từ khi quả non để vỏ sáng sạch, hạn chế tối đa thuốc bảo vệ thực vật.' + NCHAR(10) + N'Bón hữu cơ dưỡng ngọt: Tăng cường phân chuồng ủ hoai và kali hữu cơ giai đoạn trước thu hoạch 1–2 tháng.' + NCHAR(10) + N'Thu hái & xuống nước: Cắt quả vào ngày nắng ráo; riêng bưởi ngọt có thể để nơi thoáng 5–7 ngày để vỏ hơi se, vị càng ngọt đậm.',
    culinary_uses = N'Tách múi ăn tươi giải khát, làm gỏi bưởi tôm thịt hoặc chế biến chè bưởi; phần vỏ xanh bưởi da xanh còn có thể xào, nấu chè hoặc cất tinh dầu thơm.',
    storage_guide = N'Xếp bưởi thành lớp mỏng ở nơi khô ráo, thoáng gió; tránh đè nặng làm dập túi tinh dầu vỏ. Bưởi ngọt giữ tươi tự nhiên tốt từ 2–4 tuần nếu vỏ còn nguyên vẹn.',
    related_destination_slug = 'doi-cam-buoi-tan-moc',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'buoi-ngot-luc-ngan';

UPDATE dbo.Specialties
SET title = N'Vải thiều sấy khô & Long vải',
    origin = N'Phường Chũ & xã Lục Ngạn (thôn Sàng Bến, Tân Quang cũ) – Bắc Ninh',
    summary = N'Giữ trọn vị ngọt sắc mùa vải quanh năm bằng công nghệ sấy nhiệt điện khép kín. Tiêu biểu là Vải thiều sấy khô Hằng Hiếu đạt chuẩn OCOP 4 sao.',
    description = N'Kiểm tra rõ quy cách (nguyên vỏ còn hạt hay long vải đã tách hạt), tên hợp tác xã và tem OCOP trước khi mua.',
    source_url = N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html',
    certification = N'OCOP 4 sao (Vải thiều sấy khô Hằng Hiếu) · Nguyên liệu VietGAP',
    season_window = N'Chế biến tháng 6–7 · Bảo quản & làm quà quanh năm',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Rời mùa quả tươi ngắn ngủi, vải thiều Lục Ngạn được chế biến để đồng hành cùng du khách suốt bốn mùa. Theo hồ sơ chuyên trang OCOP của Báo Nhân Dân, sản phẩm Vải thiều sấy khô của HTX Dịch vụ nông nghiệp Hằng Hiếu (tại vùng Chũ) đã đạt chứng nhận OCOP 4 sao nhờ nguồn nguyên liệu VietGAP, GlobalGAP và dây chuyền sấy nhiệt điện năng không khói than.' + NCHAR(10) + N'' + NCHAR(10) + N'Song song với các hợp tác xã chế biến quy mô tại phường Chũ, nhiều cơ sở tại vùng Tân Quang cũ (nay thuộc xã Lục Ngạn) như thôn Sàng Bến cũng chuyển sang lò sấy điện để sấy vải cho HTX Phì Điền. Quy trình điều chỉnh nhiệt độ ổn định giúp vỏ khô giòn màu nâu cánh gián tự nhiên mà phần thịt cùi bên trong vẫn giữ được sắc nâu hổ phách dẻo thơm.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên kệ đặc sản có hai quy cách phổ biến: vải sấy nguyên vỏ (giữ nguyên quả, khi ăn tự bóc) và long vải (đã bóc vỏ, rút hạt sẵn rồi sấy dẻo, đóng túi hút chân không tiện pha trà hoặc làm nguyên liệu món ăn).',
    characteristics = N'Vải sấy nguyên vỏ lắc nhẹ nghe tiếng lách tách ráo khô, cùi bên trong dẻo dai thơm mật, không ám mùi khói; long vải rời từng múi cùi khô ráo, không dính tay và không tẩm đường.',
    process_steps = N'Tuyển chọn nguyên liệu: Chọn vải thiều chính vụ chín đều đạt chuẩn VietGAP/GlobalGAP, loại quả sâu cuống hoặc dập vỏ.' + NCHAR(10) + N'Rửa sạch & xếp khay: Cắt cuống ngắn, làm sạch bề mặt vỏ và rải đều một lớp trên khay lưới inox.' + NCHAR(10) + N'Sấy nhiệt điện khép kín: Sấy theo dải nhiệt kiểm soát nhiều giờ để nước thoát đều từ cùi ra ngoài mà không cháy vỏ.' + NCHAR(10) + N'Tách long hoặc đóng gói: Giữ nguyên vỏ hoặc tách vỏ rút hạt (làm long vải), đóng túi hút chân không dán tem OCOP.',
    culinary_uses = N'Ăn trực tiếp nhâm nhi cùng trà xanh nóng; dùng long vải hầm canh gà thuốc bắc, nấu chè dưỡng nhan, chè hạt sen long vải hoặc ngâm rượu nếp.',
    storage_guide = N'Đóng kín miệng túi zip hoặc để nguyên túi hút chân không nơi khô mát; tránh nơi ẩm dễ làm mềm vỏ hoặc chảy mật. Đọc kỹ hạn sử dụng in trên bao bì cơ sở.',
    related_destination_slug = 'vuon-vai-luc-ngan',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vai-thieu-say-kho';

UPDATE dbo.Specialties
SET title = N'Rượu men lá Kiên Thành',
    origin = N'Vùng Kiên Thành (nay thuộc xã Kiên Lao – tỉnh Bắc Ninh)',
    summary = N'Sản phẩm OCOP 3 sao tiêu biểu của đồng bào dân tộc Nùng, chưng cất từ gạo nếp ngon, nguồn nước suối mát và men lá thảo mộc rừng gia truyền.',
    description = N'Sản phẩm chỉ dành cho người đủ tuổi theo quy định pháp luật; chọn mua chai có tem nhãn đầy đủ của hợp tác xã hoặc hộ nấu uy tín.',
    source_url = N'https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov',
    certification = N'OCOP 3 sao · Nghề truyền thống đồng bào dân tộc Nùng',
    season_window = N'Ủ nấu quanh năm (thịnh hành dịp lễ Tết & hội xuân vùng cao)',
    harvest_months = '1,2,3,4,5,6,7,8,9,10,11,12',
    story = N'Rượu men lá là thức uống truyền thống gắn liền với đời sống tiếp khách và lễ tết của đồng bào dân tộc Nùng ở Kiên Thành (từ 01/07/2025 hợp nhất cùng Kiên Lao thành xã Kiên Lao, tỉnh Bắc Ninh). Điểm làm nên bản sắc riêng không nằm ở công cụ chưng cất mà ở viên men lá được nặn thủ công từ cây thuốc rừng.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo ghi nhận của VOV và VnExpress, để làm một mẻ men chuẩn, người Nùng phải vào rừng hái từ 7 đến hơn 20 loại lá, rễ cây thuốc nam bí truyền (như cây trăm rễ, lá puông cai, vạt dính...) đem băm nhỏ, giã hoặc sắc lấy nước trộn cùng bột gạo tẻ, ủ cùng vỏ trấu để gây men tự nhiên. Gạo nấu cơm để nguội sau đó được trộn men hai lượt — ủ khô cho dậy hương rồi mới ủ nước bằng nước suối trong lành.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ liên kết thành hợp tác xã, kiểm soát an toàn thực phẩm và chuẩn hóa đóng chai, dán nhãn truy xuất nguồn gốc, Rượu men lá Kiên Thành đã trở thành sản phẩm OCOP tiêu biểu đầu tiên gắn với đồng bào dân tộc Nùng của vùng, được du khách mua làm quà khi ghé Khuôn Thần hoặc chợ phiên vùng cao.',
    characteristics = N'Rượu trong vắt, thơm dịu mùi thảo mộc rừng và gạo nếp, vị êm nhẹ đầu lưỡi, hậu ngọt thanh và hạn chế cảm giác khát nước sau khi dùng điều độ.',
    process_steps = N'Hái & phối thảo mộc rừng: Chọn các loại lá, rễ cây thuốc truyền thống phơi héo vừa rồi băm giã, sắc lấy nước.' + NCHAR(10) + N'Nặn viên men & ủ trấu: Trộn nước lá thuốc với bột gạo nếp/tẻ nặn viên tròn, xếp lên phên lót trấu ủ lên men tự nhiên.' + NCHAR(10) + N'Nấu cơm – ủ hai giai đoạn: Trộn men vào cơm gạo đồ chín để nguội, ủ khô vài ngày cho thơm rồi chan nước suối ủ ướt trong chum.' + NCHAR(10) + N'Chưng cất lửa nhỏ: Nấu cách thủy hoặc chưng cất truyền thống với lửa đều rồi hạ thổ cho rượu dịu trước khi đóng chai.',
    culinary_uses = N'Dùng tiếp khách với liều lượng vừa phải trong các dịp sum họp hoặc kết hợp ẩm thực vùng cao (thịt quay lá mắc mật, gà đồi, lạp sườn).',
    storage_guide = N'Đậy kín nắp chai, giữ nguyên tem nhãn của hợp tác xã, đặt nơi râm mát tránh nắng nóng; có thể bảo quản trong bình sành sứ để rượu thêm êm.',
    related_destination_slug = 'cho-phien-tan-son',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ruou-men-la-kien-thanh';

UPDATE dbo.Specialties
SET title = N'Xôi ngũ sắc & Bánh trứng kiến vùng cao',
    origin = N'Cộng đồng Tày – Nùng tại Tân Sơn, Sơn Hải, Biên Sơn & Kiên Lao',
    summary = N'Hai món nếp đậm bản sắc Tày – Nùng: xôi ngũ sắc tạo màu 100% từ lá rừng trên mâm lễ và bánh trứng kiến (pẻng rày) chỉ có vào cuối xuân tháng 3 âm lịch.',
    description = N'Xôi ngũ sắc thường bán tại chợ phiên sáng sớm vùng cao; riêng bánh trứng kiến phụ thuộc nguồn trứng kiến non tự nhiên theo mùa cuối xuân.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/trung-kien-thoi-tran-mien-tay-yen-tu-190.html',
    certification = N'Ẩm thực truyền thống đồng bào Tày – Nùng vùng cao Lục Ngạn',
    season_window = N'Xôi có tại các dịp lễ & chợ phiên · Bánh trứng kiến cuối xuân (tháng 3–4)',
    harvest_months = '1,2,3,4,9,10,11,12',
    story = N'Trong sinh hoạt văn hóa của đồng bào Nùng, Tày ở vùng cao Lục Ngạn (như Tân Sơn, Sơn Hải, Biên Sơn, Kiên Lao), mâm xôi ba màu hay năm màu gần như không thể thiếu vào dịp lễ Tết, ngày hội Sloong hao, cưới hỏi và chợ phiên sáng. Báo Bắc Ninh ghi nhận ngũ sắc tượng trưng cho ngũ hành hài hòa, được tạo màu hoàn toàn từ thảo mộc: màu trắng giữ nguyên sắc gạo nếp, màu tím từ lá cẩm, đỏ từ gấc hoặc lá cơm đỏ, vàng từ nghệ hoặc hoa dành dành và xanh từ lá giềng.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào cuối mùa xuân — khoảng tháng 3 âm lịch — vùng núi rừng Tây Yên Tử và Cấm Sơn lại có thêm món bánh trứng kiến (còn gọi là pẻng rày) rất hiếm gặp. Người dân vào rừng tìm những tổ kiến đen làm tổ trên cành cây cao, chọn phần trứng non trắng mẩy rồi sơ chế sạch.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo tư liệu cổng du lịch Bắc Ninh, trứng kiến sau khi phi thơm cùng hành khô và thịt băm (hoặc gia vị riêng từng nhà) được hòa quyện cùng lớp bột gạo nếp dẻo, gói trong lá vả non rồi đem đồ chín. Bánh dọn ra được cắt miếng vuông nhỏ, béo bùi hương rừng rất đặc trưng.',
    characteristics = N'Xôi ngũ sắc hạt nếp dẻo bóng, tách màu rành mạch không phai sang nhau và thoảng mùi lá rừng; bánh trứng kiến có vỏ bột nếp mềm mịn, nhân trứng kiến béo ngậy thơm mùi hành phi và lá vả.',
    process_steps = N'Tạo 5 màu lá rừng: Giã hoặc đun lá cẩm, gấc, hoa dành dành, lá giềng để ngâm riêng từng mẻ gạo nếp thơm trước khi đồ chõ gỗ.' + NCHAR(10) + N'Khai thác trứng kiến non: Cuối xuân tìm tổ kiến rừng lấy trứng non, đãi sạch trong nước ấm cho hết tạp chất rồi phi hành thơm.' + NCHAR(10) + N'Gói hấp bánh trứng kiến: Nhào bột nếp với nước ấm dàn mỏng lên lá vả, đặt nhân trứng kiến ở giữa, gập gọn rồi hấp cách thủy đến chín.',
    culinary_uses = N'Xôi ngũ sắc thưởng thức khi còn ấm cùng muối vừng lạc hoặc thịt gà đồi luộc; bánh trứng kiến dùng nóng vừa mới vớt chõ để cảm nhận vị béo ngậy mà không ngấy.',
    storage_guide = N'Cả hai món đều ngon nhất khi dùng trong ngày; nếu mang xa cần để nguội hẳn trước khi bọc lá chuối giữ ẩm, tránh ủ kín lúc đang nóng khiến xôi nhanh thiu.',
    related_destination_slug = 'ho-cam-son',
    updated_at = SYSUTCDATETIME()
WHERE slug = 'xoi-ngu-sac-banh-trung-kien';

/* 2. Nâng cấp thông tin chính thống 2025-2026 và tọa độ cho 9 Địa điểm + bổ sung Bản Bắc Hoa */
UPDATE dbo.Destinations
SET title = N'Hồ Khuôn Thần',
    category = 'LANDSCAPE',
    area = N'Xã Kiên Lao – tỉnh Bắc Ninh (hợp nhất Kiên Lao & Kiên Thành)',
    summary = N'Mặt hồ rộng ~240 ha với năm đảo thông xanh soi bóng, thuộc quy hoạch Khu du lịch sinh thái – thể thao Khuôn Thần (~873 ha) gần vùng rừng Kiên Thành.',
    description = N'Hồ Khuôn Thần là điểm du lịch sinh thái trọng điểm ở phía Bắc vùng Chũ – Lục Ngạn. Mặt nước phẳng lặng bao bọc bởi rừng thông nhựa tạo tiểu khí hậu mát mẻ quanh năm, thuận tiện kết hợp dạo rừng thông, đi thuyền thăm năm đảo và ghé các vườn vải, vườn cam lân cận.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html',
    best_season = N'Quanh năm (Đẹp nhất mùa Thu & mùa Vải chín)',
    ideal_hours = N'06:00 – 09:00 & 15:30 – 17:30',
    suggested_duration = N'Nửa ngày – 1 ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~11 km về phía Bắc',
    landscape_story = N'Nằm gọn giữa vùng đồi xã Kiên Lao (từ 01/07/2025 hợp nhất từ Kiên Lao và Kiên Thành, tỉnh Bắc Ninh), hồ Khuôn Thần sở hữu ~240 ha mặt nước trong xanh cùng năm hòn đảo nhỏ phủ thông đứng soi bóng. Xung quanh lòng hồ là các cánh rừng thông nhựa và keo xanh mướt giúp điều hòa tiểu khí hậu cho cả vùng cây ăn quả xung quanh.' + NCHAR(10) + N'' + NCHAR(10) + N'Theo Quyết định 1496/QĐ-UBND ngày 22/12/2021, khu vực này được quy hoạch thành Khu đô thị, du lịch sinh thái thể thao Khuôn Thần quy mô gần 873 ha. Sáng sớm, làn sương mỏng trên mặt hồ cùng tiếng thông reo mang lại không gian yên tĩnh tách biệt hẳn nhịp sống đô thị.',
    highlights = N'Đi thuyền khám phá 5 đảo thông: Lên thuyền tại khu vực bến đập ngắm thảm thông xanh phủ kín năm hòn đảo giữa lòng hồ.' + NCHAR(10) + N'Đi bộ & chụp ảnh rừng thông ven bờ: Men theo các triền đồi thông rợp bóng, đặc biệt đẹp lúc nắng sớm xuyên tán lá.' + NCHAR(10) + N'Dã ngoại gia đình cuối tuần: Bãi cỏ bằng phẳng gần đập chính rất phù hợp nghỉ trưa cùng giỏ trái cây địa phương.' + NCHAR(10) + N'Kết hợp tuyến Kiên Lao – Kiên Thành: Tham quan vùng vải thiều và tìm hiểu nghề nấu rượu men lá cổ truyền của người Nùng.',
    getting_there = N'Từ trung tâm phường Chũ di chuyển theo hướng Bắc vào xã Kiên Lao khoảng 11 km đường nhựa bằng phẳng, ô tô con và xe máy vào tận khu vực đập chính hồ Khuôn Thần.',
    visitor_notes = N'Mặc áo phao đầy đủ khi lên thuyền tham quan lòng hồ; tuyệt đối không đốt lửa dưới tán rừng thông khô và mang toàn bộ rác cá nhân về điểm tập kết.',
    specialty_slugs = 'vai-thieu,mat-ong,cam-luc-ngan',
    latitude = 21.4092,
    longitude = 106.5618,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ho-khuon-than';

UPDATE dbo.Destinations
SET title = N'Hồ Cấm Sơn',
    category = 'LANDSCAPE',
    area = N'Xã Sơn Hải & xã Tân Sơn – tỉnh Bắc Ninh (vùng Cấm Sơn, Hộ Đáp cũ)',
    summary = N'Công trình đại thủy nông dài gần 30 km, rộng 2.600 – 3.000 ha mặt nước với hàng chục đảo xanh quanh dãy núi Kẹm — nguồn cảm hứng của ca khúc “Hồ trên núi”.',
    description = N'Được ví như “Hạ Long trên núi”, hồ Cấm Sơn mang vẻ đẹp non nước hùng vĩ gắn liền với bản làng Tày, Nùng ven hồ. Du khách có thể thuê thuyền dạo lòng hồ, đón sương sớm giữa dãy núi Kẹm và thưởng thức ẩm thực bản địa.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/cam-son-ha-long-tren-can-dia-diem-du-lich-sinh-thai-thu-vi-o-tinh-bac-giang-802.html',
    best_season = N'Quanh năm (Đẹp nhất tháng 3–5 & 9–11)',
    ideal_hours = N'05:30 – 08:30 & 15:00 – 17:30',
    suggested_duration = N'Nửa ngày – 2 ngày 1 đêm',
    distance_from_center = N'Cách phường Chũ ~30 km về phía Đông Bắc (QL 279 / Sơn Hải)',
    landscape_story = N'Trải dài gần 30 km qua địa bàn xã Sơn Hải (hợp nhất Sơn Hải & Hộ Đáp) và xã Tân Sơn (hợp nhất Tân Sơn & Cấm Sơn) thuộc tỉnh Bắc Ninh, hồ Cấm Sơn có mặt nước bình quân 2.600 ha và mở rộng tới khoảng 3.000 ha vào mùa mưa lũ. Bao quanh lòng hồ là dãy núi Kẹm trùng điệp và hàng chục đảo nổi phủ xanh rợp bóng.' + NCHAR(10) + N'' + NCHAR(10) + N'Vẻ đẹp sơn thủy hữu tình và cuộc sống chài lưới thanh bình của đồng bào Tày, Nùng bên những nếp nhà sàn ven hồ chính là nguồn cảm hứng để nhạc sĩ Phó Đức Phương sáng tác nhạc phẩm nổi tiếng “Hồ trên núi”.',
    highlights = N'Du thuyền giữa dãy núi Kẹm & các đảo nổi: Xuất phát từ bến đập Cấm Sơn len lỏi qua những eo nước xanh thẳm yên bình.' + NCHAR(10) + N'Đón bình minh và sương mù lòng hồ: Khung cảnh mây sà sát mặt nước vào sáng sớm tạo nên bức tranh thủy mặc giữa núi rừng.' + NCHAR(10) + N'Thưởng thức cá lòng hồ & ẩm thực vùng cao: Cá lăng, cá chép lòng hồ ăn cùng xôi ngũ sắc hoặc bánh trứng kiến dịp cuối xuân.' + NCHAR(10) + N'Kết nối bản làng Tày – Nùng Sơn Hải & Tân Sơn: Thăm bến thuyền mộc và trải nghiệm nhịp sống chậm ven hồ.',
    getting_there = N'Từ phường Chũ đi theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 và Quốc lộ 279 lên khu vực Sơn Hải – đập Cấm Sơn khoảng 30 km. Đường vùng núi có nhiều khúc cua dốc, nên đi ban ngày và kiểm tra phanh xe trước khi đi.',
    visitor_notes = N'Chuẩn bị áo khoác nhẹ nếu đi thuyền sáng sớm hoặc nghỉ qua đêm; luôn mặc áo phao đúng quy định khi xuống thuyền và hỏi phép trước khi chụp ảnh đời sống gia đình người dân ven hồ.',
    specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    latitude = 21.5198,
    longitude = 106.5264,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'ho-cam-son';

UPDATE dbo.Destinations
SET title = N'Vườn vải Lục Ngạn',
    category = 'ORCHARD',
    area = N'Phường Chũ, P. Phượng Sơn, xã Lục Ngạn & xã Đèo Gia – Bắc Ninh',
    summary = N'Thủ phủ vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam), hồ sơ số 107 tại Nhật Bản và sản phẩm đạt OCOP 5 sao cấp Quốc gia (Hồng Xuân), mở đón khách mùa vải chín.',
    description = N'Các triền đồi bát úp phủ kín tán vải xanh chuyển sắc đỏ rực từ cuối tháng 5 đến tháng 7. Trong vùng có hơn 140 vườn vải đẹp được địa phương giới thiệu đón khách trải nghiệm hái quả, từ vùng vải sớm Đèo Gia (Tân Lập cũ) đến vùng chính vụ phường Chũ và xã Lục Ngạn.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/luc-ngan-du-khach-trai-nghiem-ben-vuon-vai-triu-canh-922.html',
    best_season = N'Tháng 5 – Tháng 7 (Sớm Đèo Gia, chính vụ rộ tháng 6)',
    ideal_hours = N'05:30 – 09:00 & 15:30 – 17:30',
    suggested_duration = N'2 – 4 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ 3 – 12 km tùy khoảnh vườn',
    landscape_story = N'Theo Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), vùng lõi trồng vải thiều Lục Ngạn nằm trên địa bàn phường Chũ (gồm Hồng Giang, Thanh Hải, Trù Hựu cũ), phường Phượng Sơn (gồm Quý Sơn cũ), xã Lục Ngạn (gồm Giáp Sơn, Tân Quang, Phì Điền cũ) và xã Đèo Gia (gồm thôn Trại Thập – Tân Lập cũ chuyên vải chín sớm U Hồng, Thanh Hà).' + NCHAR(10) + N'' + NCHAR(10) + N'Vải thiều vùng này được Cục Sở hữu trí tuệ cấp Chỉ dẫn địa lý số 00015 từ năm 2008, bảo hộ tại Nhật Bản theo hồ sơ số 107 (năm 2021) và đạt OCOP 5 sao cấp Quốc gia với sản phẩm của HTX Hồng Xuân (Quyết định 2171/QĐ-BNN-VPĐP). Mỗi độ tháng 3 âm lịch, các triền đồi còn phủ hoa trắng thu hút hàng nghìn đàn ong về làm mật.',
    highlights = N'Chiêm ngưỡng đồi vải chín đỏ mâm xôi: Thu trọn khung cảnh bạt ngàn chùm quả đỏ au từ những điểm cao ven trục đường vườn.' + NCHAR(10) + N'Trải nghiệm hái vải sớm U Hồng & chính vụ: Tham quan vườn chín sớm tại Trại Thập (Đèo Gia) tháng 5–6 hoặc vườn chính vụ chuẩn VietGAP/GlobalGAP tại Chũ – Phượng Sơn.' + NCHAR(10) + N'Thưởng thức vải tươi tại gốc: Cảm nhận vị giòn ngọt thanh mát của quả vải vừa cắt cuống lúc sớm mai.' + NCHAR(10) + N'Tìm hiểu khâu tuyển chọn – xuất khẩu: Quan sát quy trình đóng gói, dán tem truy xuất nguồn gốc tại các HTX đón khách.',
    getting_there = N'Từ trung tâm phường Chũ theo Quốc lộ 31 rẽ vào các tuyến đường liên thôn khu vực Hồng Giang, Trù Hựu (P. Chũ), Quý Sơn (P. Phượng Sơn) hoặc hướng Giáp Sơn (xã Lục Ngạn) và Tân Lập cũ (xã Đèo Gia).',
    visitor_notes = N'Đi giày đế thấp chống trượt khi leo dốc đồi, mang mũ rộng vành và nước uống. Khi chụp ảnh và cắt quả thử, tuyệt đối không bẻ cành cấp hai hay giẫm lên gốc theo đúng hướng dẫn chủ vườn.',
    specialty_slugs = 'vai-thieu,vai-chin-som,mat-ong',
    latitude = 21.3718,
    longitude = 106.5442,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'vuon-vai-luc-ngan';

UPDATE dbo.Destinations
SET title = N'Làng nghề mì Chũ Thủ Dương',
    category = 'CRAFT',
    area = N'Thôn Thủ Dương & Trại Lâm, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Làng nghề truyền thống trăm năm với hàng trăm hộ sản xuất từ gạo Bao Thai Hồng, nổi tiếng cùng những con đường phên mì trắng muốt phơi nắng và sản phẩm OCOP 3–4 sao.',
    description = N'Nằm bên dòng sông Lục Nam, thôn Thủ Dương và xóm nghề Trại Lâm là cái nôi của thương hiệu mì gạo Chũ bảo hộ Nhãn hiệu tập thể. Du khách có thể xem trọn quy trình xay bột cối đá, tráng bánh, phơi phên và chọn mua mì mới tại hợp tác xã.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/lang-nghe-va-dac-san/bac-ninh-khai-thac-gia-tri-lang-nghe-truyen-thong-de-phat-trien-du-lich-1226.html',
    best_season = N'Quanh năm (Đẹp nhất ngày nắng hanh Thu – Đông)',
    ideal_hours = N'07:30 – 10:30 & 13:30 – 16:30',
    suggested_duration = N'1 – 2 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ ~3 km về phía Nam',
    landscape_story = N'Ven sông Lục Nam, thôn Thủ Dương và HTX Trại Lâm thuộc xã Nam Dương (tỉnh Bắc Ninh) lưu giữ nghề làm mì gạo truyền thống từ gạo Bao Thai Hồng trồng trên đất đồi kết hợp nước giếng làng trong lành. Hàng trăm hộ dân vẫn giữ nhịp sống nghề cần mẫn suốt bốn mùa.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào những ngày nắng hanh, khắp khoảng sân, bờ rào và bãi thoáng dọc đường làng rực sáng hàng nghìn phên nứa trải bánh tráng trắng ngà. Nhiều hợp tác xã như Hiền Phước, Hằng Hiếu hay Trại Lâm còn phát triển mì gạo lứt, mì ngũ sắc đạt chuẩn OCOP 3–4 sao phục vụ cả siêu thị lẫn xuất khẩu.',
    highlights = N'Tham quan khu xay cối đá & tráng bánh: Quan sát công đoạn nghiền bột nước mịn, ủ qua đêm và tráng lá bánh trên nồi hơi nóng.' + NCHAR(10) + N'Chụp ảnh con đường phên mì phơi nắng: Khung cảnh làng nghề đặc trưng nhất vào sáng nắng hanh ráo từ tháng 9 đến tháng 4.' + NCHAR(10) + N'Xem cắt sợi, bó con đều tăm tắp: Tìm hiểu kỹ thuật gấp cuộn lá bánh để sợi mì dai dẻo, không vụn gãy.' + NCHAR(10) + N'Mua mì OCOP tại cơ sở gốc: Lựa chọn mì gạo truyền thống, mì gạo lứt hoặc mì ngũ sắc rau củ từ Hiền Phước, Trại Lâm.',
    getting_there = N'Từ trung tâm phường Chũ qua cầu Chũ rẽ vào trục đường xã Nam Dương khoảng 3 km. Đường làng đã trải nhựa/bê tông thoáng rộng, xe máy và ô tô con vào thuận tiện.',
    visitor_notes = N'Nên chọn ngày trời nắng ráo (ngày mưa ẩm nhiều hộ nghỉ tráng bánh); liên hệ trước nếu đi theo đoàn và không chạm tay vào phên bánh đang phơi.',
    specialty_slugs = 'mi-chu',
    latitude = 21.3516,
    longitude = 106.5655,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'lang-nghe-mi-chu';

UPDATE dbo.Destinations
SET title = N'Điểm du lịch sinh thái Bầu Tiên',
    category = 'ORCHARD',
    area = N'Tổ dân phố Đồng Dao, P. Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)',
    summary = N'Được Sở VHTTDL công nhận Điểm du lịch cấp tỉnh từ tháng 6/2022, quy mô hơn 140 ha (120 ha mặt nước) do HTX Du lịch Đồng Dao đầu tư giữa thung lũng vải, cam, bưởi.',
    description = N'Điểm du lịch sinh thái cộng đồng Bầu Tiên kết hợp hài hòa giữa mặt hồ Bầu Tiên – Bầu Lầy rộng lớn và những triền đồi cây ăn quả bốn mùa. Đây là một trong 7 điểm du lịch cộng đồng trọng điểm được tỉnh phê duyệt hỗ trợ giai đoạn 2023–2030.',
    source_url = N'https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html',
    best_season = N'Tháng 5 – 7 (Mùa vải) & Tháng 10 – 1 (Mùa cam, bưởi)',
    ideal_hours = N'07:00 – 11:00 & 14:30 – 17:30',
    suggested_duration = N'Nửa ngày – 1 ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~6 km theo hướng P. Phượng Sơn',
    landscape_story = N'Tọa lạc tại tổ dân phố Đồng Dao, phường Phượng Sơn (xã Quý Sơn cũ, tỉnh Bắc Ninh), Điểm du lịch sinh thái Bầu Tiên được Sở VHTTDL công nhận là Điểm du lịch cấp tỉnh vào tháng 6/2022 và thu hút khoảng 20.000 lượt khách mỗi năm. Khuôn viên do HTX Du lịch Đồng Dao vận hành trải rộng hơn 140 ha, trong đó có khoảng 120 ha mặt nước hồ Bầu Tiên – Bầu Lầy.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ kết hợp mô hình sinh thái hồ nước – cắm trại glamping – nhà vườn đa giống cây ăn quả (vải thiều, cam lòng vàng, bưởi da xanh, ổi), Bầu Tiên có cảnh quan đón khách gần như quanh năm và nằm trong 7 điểm du lịch cộng đồng được tỉnh ưu tiên đầu tư đến năm 2030.',
    highlights = N'Dạo bước giữa vườn cây ăn quả bốn mùa: Từ chùm vải đỏ tháng 6 đến đồi cam lòng vàng, bưởi ngọt trĩu quả mùa thu đông.' + NCHAR(10) + N'Trải nghiệm hồ nước & glamping: Nghỉ ngơi tại lều nghỉ ven hồ, chèo SUP, câu cá thư giãn giữa thung lũng xanh.' + NCHAR(10) + N'Tổ chức teambuilding & gia đình: Mặt bằng sân bãi rộng và đường nội bộ thuận tiện cho nhóm đông lẫn trẻ nhỏ.' + NCHAR(10) + N'Thưởng thức ẩm thực đồng quê bên hồ: Kết hợp gà đồi, mì Chũ và trái cây tươi hái tại vườn.',
    getting_there = N'Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phường Phượng Sơn (khu vực Quý Sơn cũ) khoảng 6 km là tới biển chỉ dẫn vào tổ dân phố Đồng Dao, đường nhựa rộng dễ đi.',
    visitor_notes = N'Liên hệ trước HTX Du lịch Đồng Dao nếu đi đoàn đông, đặt lều glamping nghỉ trưa hoặc đặt trước thực đơn ẩm thực địa phương.',
    specialty_slugs = 'vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan',
    latitude = 21.3845,
    longitude = 106.5122,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'sinh-thai-bau-tien';

UPDATE dbo.Destinations
SET title = N'Thung lũng cam bưởi & Điểm sinh thái Hoa Quả Sơn',
    category = 'ORCHARD',
    area = N'Xẻ Cũ (P. Chũ), Tân Mộc (xã Nam Dương) & P. Phượng Sơn – Bắc Ninh',
    summary = N'Vùng trồng cây có múi trọng điểm mang Chỉ dẫn địa lý Cam Lục Ngạn số 00144 (02/04/2025), nổi bật với Điểm du lịch sinh thái Hoa Quả Sơn tại thôn Xẻ Cũ (công nhận 2023).',
    description = N'Từ tháng 10 đến giáp Tết Nguyên đán, các triền đồi Xẻ Cũ, Tân Trường (phường Chũ), Tân Mộc (xã Nam Dương) và phường Phượng Sơn bước vào mùa cam lòng vàng CS1, cam đường Canh, cam V2 và bưởi da xanh trĩu cành.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/bac-ninh-nhon-nhip-mua-cam-buoi-1103.html',
    best_season = N'Tháng 10 – Tháng 1 (Mùa thu đông & giáp Tết)',
    ideal_hours = N'07:30 – 10:30 & 14:00 – 16:30',
    suggested_duration = N'2 – 3 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ 5 – 12 km',
    landscape_story = N'Vùng cây có múi tập trung dọc phường Chũ (thôn Xẻ Cũ, Tân Trường – Thanh Hải cũ), xã Nam Dương (vùng Tân Mộc cũ) và phường Phượng Sơn. Ngày 02/04/2025, Cục Sở hữu trí tuệ ban hành Quyết định số 252/QĐ-SHTT cấp Chỉ dẫn địa lý số 00144 cho cam “Lục Ngạn” với 3 giống chủ lực: cam CS1 (lòng vàng), cam đường Canh (cam ngọt) và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Nổi bật trong cụm trải nghiệm là Điểm du lịch sinh thái Hoa Quả Sơn (tại thôn Xẻ Cũ, P. Chũ, rộng khoảng 10 ha do HTX Thanh Hải vận hành, công nhận năm 2023) — nơi du khách dễ dàng kết hợp tham quan vườn cam bưởi VietGAP/hữu cơ, chụp ảnh mùa quả chín vàng và ghé chùa Sẻ cổ lân cận.',
    highlights = N'Tham quan Điểm sinh thái Hoa Quả Sơn (Xẻ Cũ): Vườn mẫu ~10 ha trồng đủ cam lòng vàng, cam ngọt, bưởi da xanh, đào đường.' + NCHAR(10) + N'Nếm đối chiếu 3 giống cam Chỉ dẫn địa lý 00144: Thử vị thanh của cam CS1, ngọt sắc của cam Canh và mọng nước của cam V2.' + NCHAR(10) + N'Tìm hiểu vườn bưởi da xanh & bưởi ngọt Tân Mộc – Tân Trường: Quan sát kỹ thuật bao trái chống ruồi vàng chuẩn hữu cơ.' + NCHAR(10) + N'Chọn quà Tết cắt tại cây: Tự tay chọn những cặp cam bưởi còn cuống lá xanh tươi mang về.',
    getting_there = N'Đi từ Quốc lộ 31 rẽ vào đường liên phường hướng Xẻ Cũ – Thanh Hải cũ (cách trung tâm Chũ ~6 km) hoặc rẽ cầu Chũ sang trục Nam Dương – Tân Mộc.',
    visitor_notes = N'Hỏi nhà vườn trước loại giống đang đúng độ chín hái trong tuần; xin phép trước khi đi sâu vào hàng cây và không bẻ gãy cành mang quả.',
    specialty_slugs = 'cam-luc-ngan,buoi-ngot-luc-ngan',
    latitude = 21.3965,
    longitude = 106.4868,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'doi-cam-buoi-tan-moc';

UPDATE dbo.Destinations
SET title = N'Đền Hả (Di tích lịch sử Quốc gia)',
    category = 'HERITAGE',
    area = N'Thôn Kép 1, phường Chũ – tỉnh Bắc Ninh (xã Hồng Giang cũ)',
    summary = N'Tọa lạc trên gò Kỳ Lân (Rừng Từ), được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo QĐ 154/QĐ ngày 25/01/1991, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần).',
    description = N'Ngôi đền cổ kiến trúc chữ Tam nằm dưới tán cổ thụ xanh mát ngay giữa vùng vải thiều phường Chũ (Hồng Giang cũ). Hàng năm vào mùng 8 tháng Giêng âm lịch, lễ hội Đền Hả diễn ra trang trọng thu hút đông đảo người dân và du khách thập phương.',
    source_url = N'https://dulichbacninh.gov.vn/rMjQwMHY.html',
    best_season = N'Lễ hội mùng 8 tháng Giêng âm lịch & Quanh năm',
    ideal_hours = N'07:30 – 11:00 & 14:00 – 16:30',
    suggested_duration = N'1 – 2 giờ',
    distance_from_center = N'Cách trung tâm phường Chũ ~5 km về phía Tây',
    landscape_story = N'Tọa lạc trên núi/gò Kỳ Lân (Rừng Từ) thuộc thôn Kép 1, phường Chũ (trước đây là xã Hồng Giang, huyện Lục Ngạn), Đền Hả được công nhận Di tích lịch sử – văn hóa cấp Quốc gia theo Quyết định số 154/QĐ ngày 25/01/1991 của Bộ Văn hóa – Thông tin.' + NCHAR(10) + N'' + NCHAR(10) + N'Ngôi đền có kiến trúc kiểu chữ Tam truyền thống, thờ Thượng tướng quân Thân Cảnh Phúc (tức Vũ Thành tôn thần) – vị phò mã nhà Lý và thủ lĩnh người Tày vùng Động Giáp có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI (1075–1077) bên phòng tuyến sông Như Nguyệt. Vào mùng 8 tháng Giêng hàng năm, lễ hội Đền Hả tái hiện nghi lễ rước kiệu cổ truyền cùng nhiều sinh hoạt văn hóa cộng đồng đặc sắc.',
    highlights = N'Chiêm bái kiến trúc chữ Tam dưới tán cổ thụ: Không gian linh thiêng, rợp bóng cây cổ thụ ngay cạnh triền đồi vải thiều.' + NCHAR(10) + N'Tìm hiểu lịch sử phòng tuyến chống Tống 1075–1077: Dấu ấn hào khí của tướng quân Thân Cảnh Phúc (Vũ Thành tôn thần).' + NCHAR(10) + N'Hòa mình vào Lễ hội Đền Hả (mùng 8 tháng Giêng): Nghi thức rước kiệu truyền thống và các trò chơi dân gian vùng Chũ.' + NCHAR(10) + N'Ghép tuyến thuận đường cùng vườn vải Hồng Giang & Hồ Khuôn Thần: Cách vườn vải chỉ vài phút chạy xe.',
    getting_there = N'Từ trung tâm phường Chũ đi theo Quốc lộ 31 hướng về phía Tây khoảng 4 km tới khu vực ngã ba Kép – Hồng Giang, rẽ vào hơn 1 km là tới cổng Đền Hả (đường lớn cho ô tô du lịch).',
    visitor_notes = N'Ăn mặc trang nghiêm, lịch sự khi bước vào nội tự; giữ gìn vệ sinh và không tự ý chạm vào đồ thờ, sắc phong cổ trong khuôn viên di tích.',
    specialty_slugs = 'vai-thieu,mi-chu',
    latitude = 21.3764,
    longitude = 106.5338,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'den-ha-hong-giang';

UPDATE dbo.Destinations
SET title = N'Chùa Am Vãi (Am Ni Tự)',
    category = 'HERITAGE',
    area = N'Đỉnh núi Am Vãi, xã Nam Dương – tỉnh Bắc Ninh',
    summary = N'Ngôi cổ tự hơn 700 năm gắn với Thiền phái Trúc Lâm Yên Tử thời Lý – Trần, xếp hạng Di tích cấp Quốc gia năm 2017; nổi tiếng với hai tháp đá cổ, dấu chân Phật và Chợ Âm Dương tháng 3 âm lịch.',
    description = N'Nằm trên sườn Tây dãy Yên Tử (dãy Huyền Đinh), Chùa Am Vãi thu hút du khách hành hương và leo núi săn mây ngắm trọn thung lũng sông Lục Nam, kết hợp trải nghiệm phiên chợ Âm Dương đặc sắc đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch.',
    source_url = N'https://dulichbacninh.gov.vn/rMjM4OXY.html',
    best_season = N'Tháng 1 – 3 âm lịch (Chợ Âm Dương 1/3 âm lịch; Hội 23/3 âm lịch)',
    ideal_hours = N'06:30 – 10:30 & 14:30 – 17:00',
    suggested_duration = N'Nửa ngày',
    distance_from_center = N'Cách trung tâm phường Chũ ~10 km về phía Nam',
    landscape_story = N'Chùa Am Vãi (tên chữ là Am Ni Tự) tọa lạc trên núi Am Ni thuộc dãy Huyền Đinh — sườn Tây dãy Yên Tử, địa bàn xã Nam Dương, tỉnh Bắc Ninh. Được xếp hạng Di tích cấp tỉnh năm 2002 và chính thức công nhận Di tích lịch sử – văn hóa cấp Quốc gia năm 2017, ngôi cổ tự hình thành từ thời Lý – Trần với hơn 700 năm lịch sử gắn cùng Thiền phái Trúc Lâm Yên Tử.' + NCHAR(10) + N'' + NCHAR(10) + N'Hiện chùa còn lưu giữ hai ngôi tháp đá cổ, dấu tích Hang Tiền, Hang Gạo, Giếng Tiên quanh năm không cạn, Bàn cờ Tiên và phiến đá dấu chân Phật. Đặc biệt, đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch diễn ra phiên chợ Âm Dương độc đáo, nối tiếp bởi ngày hội chùa vào 23 tháng 3 âm lịch.',
    highlights = N'Chiêm bái Am Ni Tự & hai ngôi tháp đá cổ: Cảm nhận dấu ấn Thiền phái Trúc Lâm Yên Tử trên đỉnh núi thiêng.' + NCHAR(10) + N'Khám phá hệ thống tích cổ trên núi: Giếng Tiên, Bàn cờ Tiên, Hang Tiền, Hang Gạo và tảng đá in dấu chân Phật.' + NCHAR(10) + N'Săn mây & ngắm sông Lục Nam uốn lượn: Mở rộng tầm mắt bao quát vùng đồi vải và cánh đồng Nam Dương bên dưới.' + NCHAR(10) + N'Tìm hiểu Chợ Âm Dương (đêm mùng 1/3 âm lịch) & hội 23/3 âm lịch: Kết hợp ghé làng nghề mì Chũ Thủ Dương ngay dưới chân tuyến đường.',
    getting_there = N'Từ trung tâm phường Chũ qua cầu Chũ vào xã Nam Dương, đi qua thôn Thủ Dương hướng về chân núi Am Vãi (~10 km). Du khách gửi xe dưới chân núi rồi đi bộ theo đường bậc đá lên chùa.',
    visitor_notes = N'Đi giày thể thao bám tốt, mang nước uống và trang phục gọn lịch sự khi hành hương leo bậc núi; nếu dự hội Chợ Âm Dương ban đêm cần chuẩn bị đèn pin và áo khoác ấm.',
    specialty_slugs = 'mi-chu,vai-thieu-say-kho',
    latitude = 21.3268,
    longitude = 106.5685,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'chua-am-vai';

UPDATE dbo.Destinations
SET title = N'Chợ phiên & Hội hát Sloong hao Tân Sơn',
    category = 'CULTURE',
    area = N'Xã Tân Sơn – tỉnh Bắc Ninh (hợp nhất Tân Sơn & Cấm Sơn)',
    summary = N'Không gian giao thương vùng cao nổi tiếng với Chợ tình Thác Lười – Phiên chợ Xuân Tân Sơn (11–14 tháng Giêng) và những làn điệu hát đối đáp Sloong hao, hát Sli của đồng bào Nùng, Tày.',
    description = N'Ghé xã vùng cao Tân Sơn để hòa mình vào phiên chợ sáng sớm còn vương sương núi, thưởng thức xôi ngũ sắc, bánh trứng kiến mùa xuân và lắng nghe làn điệu dân ca giao duyên vang vọng giữa đồi núi Đông Bắc.',
    source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
    best_season = N'Phiên chợ sáng quanh năm · Hội Xuân 11–14 tháng Giêng',
    ideal_hours = N'06:00 – 10:30 sáng',
    suggested_duration = N'2 – 3 giờ',
    distance_from_center = N'Cách phường Chũ ~30 – 35 km về phía Bắc (qua ĐT 290 – QL 279)',
    landscape_story = N'Sau Nghị quyết 1658/NQ-UBTVQH15 (từ 01/07/2025), xã Tân Sơn mới được hợp nhất từ xã Tân Sơn và xã Cấm Sơn (tỉnh Bắc Ninh). Đây là vùng cư trú lâu đời và đậm đặc bản sắc của đồng bào Nùng, Tày gắn liền với Phiên chợ Xuân vùng cao Tân Sơn (còn gọi là Chợ tình Thác Lười), diễn ra tưng bừng từ ngày 11 đến 14 tháng Giêng âm lịch.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại phiên chợ sáng thường nhật cũng như ngày hội xuân, bà con diện áo chàm truyền thống mang nông sản rừng, mật ong hoa vải, xôi ngũ sắc, măng đắng ra trao đổi và cất tiếng hát Sloong hao đối đáp giao duyên đầy trữ tình.',
    highlights = N'Hòa nhịp Phiên chợ Xuân & Hội hát Sloong hao (11–14 tháng Giêng): Lắng nghe những làn điệu dân ca giao duyên lâu đời của người Nùng.' + NCHAR(10) + N'Khám phá sạp hàng chợ phiên sáng sớm: Tìm mua mật ong vùng hoa vải, nông sản rừng, dụng cụ mây tre và thổ cẩm thủ công.' + NCHAR(10) + N'Thưởng thức ẩm thực vùng cao nóng hổi: Xôi ngũ sắc, bánh dày, phở chua, bánh trứng kiến cuối xuân và rượu men lá.' + NCHAR(10) + N'Ghép tuyến thăm Bản Bắc Hoa & Hồ Cấm Sơn: Chỉ mất vài phút di chuyển sang các điểm du lịch sinh thái – cộng đồng cùng địa bàn xã.',
    getting_there = N'Từ phường Chũ đi Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 qua Phong Vân vào Quốc lộ 279 hướng Lạng Sơn tới trung tâm xã Tân Sơn.',
    visitor_notes = N'Chợ phiên họp rất sớm từ 06:00 và vãn khách sau 10:30 trưa; tôn trọng phong tục văn hóa và xin phép trước khi chụp ảnh chân dung bà con dân tộc.',
    specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    latitude = 21.5462,
    longitude = 106.6085,
    updated_at = SYSUTCDATETIME()
WHERE slug = 'cho-phien-tan-son';

IF NOT EXISTS (SELECT 1 FROM dbo.Destinations WHERE slug = 'ban-bac-hoa')
BEGIN
    INSERT INTO dbo.Destinations (
        slug, title, category, area, summary, description, source_url, sort_order, is_featured, status,
        best_season, ideal_hours, suggested_duration, distance_from_center, landscape_story,
        highlights, getting_there, visitor_notes, specialty_slugs, latitude, longitude
    )
    VALUES (
        'ban-bac-hoa', N'Bản Bắc Hoa (Làng cổ nhà trình tường)', 'CULTURE', N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh',
        N'Điểm du lịch cộng đồng tiêu biểu trong 7 điểm cộng đồng được tỉnh đầu tư giai đoạn 2023–2030, lưu giữ nguyên vẹn cụm nhà trình tường đất nện dày 40–50 cm lợp ngói âm dương của người Nùng.', N'Nằm yên bình giữa thung lũng núi rừng Tân Sơn gần hồ Cấm Sơn, Bản Bắc Hoa gây ấn tượng bởi kiến trúc nhà trình tường cổ “mùa đông ấm, mùa hè mát”, không hàng rào chia cắt, rực rỡ hoa mận, hoa cải mùa xuân và sinh hoạt văn hóa Sloong hao đặc sắc.', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
        100, 0, 'PUBLISHED',
        N'Đẹp nhất Mùa Xuân (hoa cải – hoa mận) & Quanh năm', N'07:00 – 11:00 & 14:30 – 17:00', N'2 – 4 giờ',
        N'Cách phường Chũ ~24 – 25 km (cách trung tâm xã Tân Sơn ~2 km)', N'Thôn Bắc Hoa (xã Tân Sơn, tỉnh Bắc Ninh) là ngôi làng cổ của đồng bào dân tộc Nùng còn bảo tồn được cụm kiến trúc nhà trình tường truyền thống hiếm có ở vùng Đông Bắc. Những bức tường đất sét nện thủ công trong khuôn gỗ dày 40–50 cm kết hợp mái ngói âm dương rêu phong mang lại đặc tính “mùa đông ấm, mùa hè mát”, quần tụ thành khu lõi không rào chắn kiên cố mà kết nối bằng lối đi chung và bờ đá mộc mạc.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ giá trị nguyên sơ đó, Bản Bắc Hoa là một trong 7 điểm du lịch cộng đồng tiêu biểu được UBND tỉnh phê duyệt danh sách hỗ trợ quy hoạch 1/500 và đầu tư hạ tầng giai đoạn 2023–2030.',
        N'Chiêm ngưỡng cụm nhà trình tường mái ngói âm dương: Khám phá kỹ thuật dựng tường đất nện không cột kèo độc đáo tồn tại qua nhiều thế hệ.' + NCHAR(10) + N'Ngắm thung lũng hoa mùa xuân: Tháng 1–3 âm lịch bản làng rực sắc hoa đào, hoa mận và thảm hoa cải vàng quanh nhà.' + NCHAR(10) + N'Giao lưu văn hóa Nùng & dệt thổ cẩm: Nghe câu hát Sloong hao của câu lạc bộ văn nghệ bản và thưởng thức xôi ngũ sắc nóng.' + NCHAR(10) + N'Kết hợp tham quan Hồ Cấm Sơn & Chợ phiên Tân Sơn: Ba điểm nằm cùng trục không gian du lịch vùng cao Tân Sơn – Sơn Hải.', N'Từ trung tâm phường Chũ theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 khoảng 15 km rồi rẽ Quốc lộ 279 chừng 7 km hướng Lạng Sơn tới trung tâm xã Tân Sơn, đi tiếp đường nhựa ~2 km vào thôn Bắc Hoa.', N'Giữ yên tĩnh cho không gian sinh hoạt của hộ dân vùng lõi; không tự ý bước vào hiên nhà riêng khi chưa được gia chủ đồng ý và mang giày đế bằng dễ di chuyển trên lối đất đá.',
        'xoi-ngu-sac-banh-trung-kien,mat-ong,ruou-men-la-kien-thanh', 21.5711, 106.6389
    );
END
ELSE
BEGIN
    UPDATE dbo.Destinations
    SET title = N'Bản Bắc Hoa (Làng cổ nhà trình tường)',
        category = 'CULTURE',
        area = N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh',
        summary = N'Điểm du lịch cộng đồng tiêu biểu trong 7 điểm cộng đồng được tỉnh đầu tư giai đoạn 2023–2030, lưu giữ nguyên vẹn cụm nhà trình tường đất nện dày 40–50 cm lợp ngói âm dương của người Nùng.',
        description = N'Nằm yên bình giữa thung lũng núi rừng Tân Sơn gần hồ Cấm Sơn, Bản Bắc Hoa gây ấn tượng bởi kiến trúc nhà trình tường cổ “mùa đông ấm, mùa hè mát”, không hàng rào chia cắt, rực rỡ hoa mận, hoa cải mùa xuân và sinh hoạt văn hóa Sloong hao đặc sắc.',
        source_url = N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html',
        best_season = N'Đẹp nhất Mùa Xuân (hoa cải – hoa mận) & Quanh năm',
        ideal_hours = N'07:00 – 11:00 & 14:30 – 17:00',
        suggested_duration = N'2 – 4 giờ',
        distance_from_center = N'Cách phường Chũ ~24 – 25 km (cách trung tâm xã Tân Sơn ~2 km)',
        landscape_story = N'Thôn Bắc Hoa (xã Tân Sơn, tỉnh Bắc Ninh) là ngôi làng cổ của đồng bào dân tộc Nùng còn bảo tồn được cụm kiến trúc nhà trình tường truyền thống hiếm có ở vùng Đông Bắc. Những bức tường đất sét nện thủ công trong khuôn gỗ dày 40–50 cm kết hợp mái ngói âm dương rêu phong mang lại đặc tính “mùa đông ấm, mùa hè mát”, quần tụ thành khu lõi không rào chắn kiên cố mà kết nối bằng lối đi chung và bờ đá mộc mạc.' + NCHAR(10) + N'' + NCHAR(10) + N'Nhờ giá trị nguyên sơ đó, Bản Bắc Hoa là một trong 7 điểm du lịch cộng đồng tiêu biểu được UBND tỉnh phê duyệt danh sách hỗ trợ quy hoạch 1/500 và đầu tư hạ tầng giai đoạn 2023–2030.',
        highlights = N'Chiêm ngưỡng cụm nhà trình tường mái ngói âm dương: Khám phá kỹ thuật dựng tường đất nện không cột kèo độc đáo tồn tại qua nhiều thế hệ.' + NCHAR(10) + N'Ngắm thung lũng hoa mùa xuân: Tháng 1–3 âm lịch bản làng rực sắc hoa đào, hoa mận và thảm hoa cải vàng quanh nhà.' + NCHAR(10) + N'Giao lưu văn hóa Nùng & dệt thổ cẩm: Nghe câu hát Sloong hao của câu lạc bộ văn nghệ bản và thưởng thức xôi ngũ sắc nóng.' + NCHAR(10) + N'Kết hợp tham quan Hồ Cấm Sơn & Chợ phiên Tân Sơn: Ba điểm nằm cùng trục không gian du lịch vùng cao Tân Sơn – Sơn Hải.',
        getting_there = N'Từ trung tâm phường Chũ theo Quốc lộ 31 tới ngã ba Kép, rẽ ĐT 290 khoảng 15 km rồi rẽ Quốc lộ 279 chừng 7 km hướng Lạng Sơn tới trung tâm xã Tân Sơn, đi tiếp đường nhựa ~2 km vào thôn Bắc Hoa.',
        visitor_notes = N'Giữ yên tĩnh cho không gian sinh hoạt của hộ dân vùng lõi; không tự ý bước vào hiên nhà riêng khi chưa được gia chủ đồng ý và mang giày đế bằng dễ di chuyển trên lối đất đá.',
        specialty_slugs = 'xoi-ngu-sac-banh-trung-kien,mat-ong,ruou-men-la-kien-thanh',
        latitude = 21.5711,
        longitude = 106.6389,
        updated_at = SYSUTCDATETIME()
    WHERE slug = 'ban-bac-hoa';
END;

DECLARE @BacHoaId INT = (SELECT destination_id FROM dbo.Destinations WHERE slug = 'ban-bac-hoa');
IF @BacHoaId IS NOT NULL
BEGIN

    IF NOT EXISTS (
        SELECT 1 FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND asset_name = 'ban-bac-hoa-tan-son.webp'
    )
    BEGIN
        INSERT INTO dbo.DestinationImages (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
        VALUES (@BacHoaId, 'ban-bac-hoa-tan-son.webp', 0, N'Du khách tham quan cụm nhà trình tường lợp ngói âm dương tại Bản Bắc Hoa, xã Tân Sơn', N'Bản Bắc Hoa Tân Sơn · Báo Bắc Giang', 0, 10, 1, 1);
    END;

    IF NOT EXISTS (
        SELECT 1 FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND asset_name = 'van-hoa-tan-son.webp'
    )
    BEGIN
        INSERT INTO dbo.DestinationImages (destination_id, asset_name, is_uploaded, alt, caption, is_illustration, sort_order, selected, published)
        VALUES (@BacHoaId, 'van-hoa-tan-son.webp', 0, N'Người dân bản địa trong trang phục chàm truyền thống tại vùng cao Tân Sơn', N'Văn hóa người Nùng Tân Sơn · Báo Bắc Giang', 0, 20, 1, 1);
    END;

    UPDATE d
    SET d.cover_photo_id = COALESCE(d.cover_photo_id, (
        SELECT TOP 1 photo_id FROM dbo.DestinationImages
        WHERE destination_id = @BacHoaId AND published = 1
        ORDER BY sort_order, photo_id
    ))
    FROM dbo.Destinations AS d
    WHERE d.destination_id = @BacHoaId;
END;

/* 3. Nâng cấp và bổ sung 15 Đầu mối thực địa, HTX OCOP & Điểm du lịch */
DECLARE @Hubs TABLE (
    slug VARCHAR(100) COLLATE Latin1_General_100_BIN2 NOT NULL PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    role_badge NVARCHAR(100) NOT NULL,
    location NVARCHAR(220) NOT NULL,
    highlight NVARCHAR(1000) NOT NULL,
    visitor_guide NVARCHAR(1000) NOT NULL,
    destination_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    specialty_slugs VARCHAR(300) COLLATE Latin1_General_100_BIN2 NULL,
    source_label NVARCHAR(240) NULL,
    source_url NVARCHAR(1500) NULL,
    sort_order INT NOT NULL
);

INSERT INTO @Hubs (slug, name, role_badge, location, highlight, visitor_guide, destination_slugs, specialty_slugs, source_label, source_url, sort_order)
VALUES

    ('htx-mi-chu-trai-lam-thu-duong', N'Hợp tác xã Mì gạo Chũ Trại Lâm & Xóm nghề Thủ Dương', N'HTX Làng nghề & OCOP', N'Thôn Trại Lâm & thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh', N'Tráng bánh từ gạo Bao Thai Hồng xay cối đá, phơi phên nứa dọc ngõ làng những ngày nắng ráo và thái sợi, bó con thủ công.', N'Nên ghé vào buổi sáng ngày nắng (07:30 – 10:30) để xem phơi bánh; khi mua tại xưởng hãy đối chiếu tên cơ sở, ngày đóng gói và hướng dẫn chần mì trên bao bì.', 'lang-nghe-mi-chu,chua-am-vai', 'mi-chu', N'VnExpress · Phóng sự ảnh tại HTX Trại Lâm, Nam Dương', N'https://vnexpress.net/nghe-lam-mi-chu-o-bac-giang-4691042.html', 10),
    ('htx-mi-chu-hien-phuoc-thu-duong', N'HTX Sản xuất Kinh doanh & Tiêu thụ Mỳ gạo Chũ Hiền Phước', N'OCOP 3–4 sao · Làng nghề Thủ Dương', N'Thôn Thủ Dương, xã Nam Dương – tỉnh Bắc Ninh', N'Đơn vị tiêu biểu phát triển các dòng mì Chũ truyền thống, mì gạo lứt và mì ngũ sắc rau củ đạt chuẩn OCOP 3–4 sao từ gạo Bao Thai Hồng.', N'Liên hệ trước khi tham quan theo đoàn để xem quy trình ủ bột qua đêm, phơi phên sạch và chọn mua hộp quà mì Chũ OCOP dán tem truy xuất nguồn gốc.', 'lang-nghe-mi-chu', 'mi-chu', N'Báo Nhân Dân · Đưa hương vị mì Chũ Thủ Dương ra thế giới', N'https://nhandan.vn/dua-huong-vi-viet-nam-den-the-gioi-post891771.html', 20),
    ('htx-nong-nghiep-hong-xuan-ocop-5-sao', N'HTX Nông nghiệp & DV tổng hợp Hồng Xuân (Vải thiều OCOP 5 sao)', N'OCOP 5 sao cấp Quốc gia · GlobalGAP', N'Khu vực Hồng Giang cũ, phường Chũ – tỉnh Bắc Ninh', N'Chủ thể sản phẩm “Vải thiều Lục Ngạn Hồng Xuân” được công nhận OCOP 5 sao cấp Quốc gia theo QĐ 2171/QĐ-BNN-VPĐP (04/07/2024), xuất khẩu Nhật Bản, EU, Mỹ.', N'Đặt lịch trước với hợp tác xã để tham quan vùng nguyên liệu VietGAP/GlobalGAP trong mùa thu hoạch tháng 6 và tìm hiểu quy chuẩn đóng gói xuất khẩu.', 'vuon-vai-luc-ngan,den-ha-hong-giang', 'vai-thieu,vai-thieu-say-kho', N'Báo Nhân Dân · Chuẩn hóa vùng trồng vải thiều xuất khẩu', N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html', 30),
    ('vung-vai-chinh-vu-hong-giang-quy-son', N'Vùng vải thiều chính vụ phường Chũ – Phượng Sơn – xã Lục Ngạn', N'Vùng Chỉ dẫn địa lý 00015 & MAFF 107', N'Phường Chũ, P. Phượng Sơn & xã Lục Ngạn (Giáp Sơn cũ) – Bắc Ninh', N'Tâm điểm vùng vải thiều bảo hộ Chỉ dẫn địa lý số 00015 (Việt Nam) và hồ sơ số 107 tại Nhật Bản với địa hình đồi sỏi cơm thoát nước tốt.', N'Liên hệ nhà vườn hoặc hợp tác xã trước 1–2 ngày để xác nhận khoảnh đồi đang vào độ chín đỏ và khung giờ cắt quả sáng sớm (05:30 – 09:00).', 'vuon-vai-luc-ngan,den-ha-hong-giang,ho-khuon-than', 'vai-thieu,vai-thieu-say-kho', N'Cục Sở hữu trí tuệ · Hồ sơ Chỉ dẫn địa lý Lục Ngạn', N'https://ipvietnam.gov.vn/chi-dan-dia-ly/-/asset_publisher/7PhkbI9346c4/content/chi-dan-ia-ly-00015-cho-san-pham-vai-thieu-luc-ngan', 40),
    ('vuon-vai-chin-som-trai-thap-tan-lap', N'Vùng vải chín sớm U Hồng & Thanh Hà thôn Trại Thập (xã Đèo Gia)', N'Vùng vải đầu vụ tháng 5', N'Thôn Trại Thập, xã Đèo Gia (Tân Lập cũ) & P. Phượng Sơn – Bắc Ninh', N'Nơi mở màn mùa thu hoạch vải từ trung tuần tháng 5 với giống vải U Hồng quả lớn, vai ửng hồng và vải Thanh Hà cùi giòn ráo.', N'Khi thăm vườn đầu vụ, hãy hỏi chủ vườn phân biệt cây đang hái giống U Hồng hay Thanh Hà để chọn đúng khẩu vị ngọt thanh hoặc chua dịu nhẹ.', 'vuon-vai-luc-ngan', 'vai-chin-som,vai-thieu', N'Thông tấn xã Việt Nam · Thu hoạch vải sớm tại Tân Lập', N'https://vnanet.vn/vi/anh/anh-thoi-su-trong-nuoc-1014/bac-giang-nong-dan-luc-ngan-thu-hoach-vai-chin-som-6726251.html', 50),
    ('nha-vuon-cam-buoi-xe-cu-tan-truong', N'Nhà vườn cây có múi thôn Xẻ Cũ, Tân Trường & Tân Mộc', N'Chỉ dẫn địa lý 00144 · Cam – Bưởi Thu Đông', N'P. Chũ (Xẻ Cũ, Tân Trường), xã Nam Dương (Tân Mộc) & P. Phượng Sơn', N'Vùng bảo hộ Chỉ dẫn địa lý số 00144 cho cam Lục Ngạn (CS1 lòng vàng, cam đường Canh, cam V2) kết hợp bưởi da xanh, bưởi ngọt theo quy trình VietGAP/hữu cơ.', N'Mùa thu hoạch kéo dài từ tháng 10 đến giáp Tết Nguyên đán. Hãy xin nếm thử từng giống tại cây trước khi nhờ nhà vườn cắt cuống tươi đóng thùng.', 'doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than', 'cam-luc-ngan,buoi-ngot-luc-ngan', N'Trung tâm Khuyến nông Quốc gia · Vùng cây có múi Xẻ Cũ', N'https://khuyennongvn.gov.vn/ky-thuat-trong-trot/bac-giang-hieu-qua-kinh-te-cao-tu-trong-buoi-da-xanh-o-luc-ngan-20653.html', 60),
    ('diem-du-lich-sinh-thai-hoa-qua-son', N'Điểm du lịch sinh thái Hoa Quả Sơn (HTX SXNN & TMDV Thanh Hải)', N'Điểm du lịch sinh thái công nhận 2023', N'Thôn Xẻ Cũ (Thanh Hải cũ), phường Chũ – tỉnh Bắc Ninh', N'Khuôn viên sinh thái rộng ~10 ha công nhận từ năm 2023, trồng tập trung bưởi da xanh, bưởi ngọt, cam lòng vàng, cam ngọt và đào đường kết hợp đón khách trải nghiệm.', N'Thuận tiện ghé cùng chùa Sẻ cổ và các vườn cây phường Chũ trong nửa ngày; hỏi trước HTX các giống quả đang vào kỳ cắt hái trong tuần.', 'doi-cam-buoi-tan-moc', 'cam-luc-ngan,buoi-ngot-luc-ngan', N'Cục Du lịch Quốc gia Việt Nam · Những vườn cây có múi ở Lục Ngạn', N'https://vietnamtourism.gov.vn/post/44118', 70),
    ('khu-sinh-thai-bau-tien-dong-giao', N'Điểm du lịch sinh thái Bầu Tiên & HTX Du lịch Đồng Dao', N'Điểm du lịch cấp tỉnh (2022) · Cộng đồng 2023–2030', N'Tổ dân phố Đồng Dao, phường Phượng Sơn – tỉnh Bắc Ninh (Quý Sơn cũ)', N'Diện tích hơn 140 ha (120 ha mặt nước hồ Bầu Tiên – Bầu Lầy) giữa đồi vải, cam, bưởi; được công nhận Điểm du lịch từ 6/2022 và thu hút ~20.000 lượt khách/năm.', N'Đường nhựa vào khu Đồng Dao cách trung tâm phường Chũ ~6 km; nên đặt trước lều glamping hoặc bữa trưa gà đồi – mì Chũ khi đi theo đoàn.', 'sinh-thai-bau-tien,doi-cam-buoi-tan-moc,vuon-vai-luc-ngan', 'vai-thieu,cam-luc-ngan,buoi-ngot-luc-ngan', N'Cổng thông tin Du lịch Bắc Ninh · Điểm du lịch sinh thái Hồ Bầu Tiên', N'https://dulichbacninh.gov.vn/tin-du-lich/diem-du-lich-sinh-thai-ho-bau-tien-don-khoang-20-nghin-luot-khach-c251d2432.html', 80),
    ('trai-ong-mua-hoa-vai-tan-son', N'Đàn ong mùa hoa vải xã Tân Sơn, Biên Sơn & Kiên Lao', N'Nhãn hiệu chứng nhận · OCOP 3–4 sao', N'Các xã Tân Sơn, Biên Sơn, Kiên Lao & P. Phượng Sơn – Bắc Ninh', N'Mỗi độ tháng 3–4 dương lịch khi hoa vải nở trắng đồi, hàng nghìn đàn ong được đặt dưới tán cây để khai thác mật hoa vải vàng sáng, kết hợp công nghệ hạ thủy phần.', N'Khi chọn mua mật ong hoa vải, hãy hỏi rõ trại ong địa điểm đặt đàn, đợt quay mật tháng 3–4 và kiểm tra tem OCOP trên nhãn chai thủy tinh.', 'vuon-vai-luc-ngan,ho-khuon-than,cho-phien-tan-son,ban-bac-hoa', 'mat-ong', N'Báo Nhân Dân · Mùa ong lấy mật hoa vải Lục Ngạn', N'https://nhandan.vn/anh-mua-ong-lay-mat-hoa-vai-o-luc-ngan-post745203.html', 90),
    ('lo-say-vai-va-long-vai-vung-chu', N'HTX DV nông nghiệp Hằng Hiếu & Lò sấy điện Sàng Bến', N'OCOP 4 sao Vải sấy · Chế biến sau thu hoạch', N'Phường Chũ & xã Lục Ngạn (thôn Sàng Bến, Tân Quang cũ) – Bắc Ninh', N'Chế biến vải thiều tươi đạt chuẩn VietGAP bằng hệ thống sấy nhiệt điện khép kín tạo sản phẩm Vải sấy khô Hằng Hiếu OCOP 4 sao và long vải tách hạt đóng túi chân không.', N'Phân biệt rõ vải sấy nguyên quả (vỏ nâu giòn, còn hạt) và long vải (đã tách vỏ, bỏ hạt); kiểm tra kỹ tem OCOP 4 sao, độ khô ráo và hạn sử dụng.', 'vuon-vai-luc-ngan,chua-am-vai', 'vai-thieu-say-kho,vai-thieu', N'Báo Nhân Dân · Hồ sơ OCOP 4 sao Vải thiều sấy khô Hằng Hiếu', N'https://nhandan.vn/ocop/vai-thieu-say-kho-hang-hieu-prod166.html', 100),
    ('ho-nau-ruou-men-la-kien-thanh', N'Làng nghề Rượu men lá Kiên Thành (xã Kiên Lao)', N'OCOP 3 sao · Nghề cổ truyền người Nùng', N'Vùng Kiên Thành cũ (nay thuộc xã Kiên Lao) – tỉnh Bắc Ninh', N'Ủ rượu hai giai đoạn từ gạo ngon kết hợp nước suối và viên men làm từ nhiều loại lá, rễ cây thuốc rừng bí truyền của đồng bào Nùng.', N'Khi mua làm quà, hãy chọn chai có nhãn ghi rõ tên hợp tác xã tại Kiên Lao/Kiên Thành, nồng độ cồn, tem OCOP và ngày đóng chai.', 'cho-phien-tan-son,ho-cam-son,ho-khuon-than,ban-bac-hoa', 'ruou-men-la-kien-thanh', N'VOV · Nghề làm rượu men lá của người Nùng ở Kiên Thành', N'https://vov.vn/van-hoa/nghe-lam-ruou-men-la-cua-nguoi-nung-o-kien-thanh-luc-ngan-bac-giang-post1003594.vov', 110),
    ('ben-thuyen-dao-thong-khuon-than', N'Quy hoạch Khu sinh thái Khuôn Thần, 5 Đảo thông & Bến thuyền', N'Quy hoạch 873 ha (QĐ 1496/QĐ-UBND)', N'Xã Kiên Lao – tỉnh Bắc Ninh (cách trung tâm Chũ ~11 km)', N'Mặt hồ 240 ha với 5 đảo thông nổi xanh mát thuộc quy hoạch Khu đô thị – du lịch sinh thái thể thao Khuôn Thần, thích hợp dã ngoại và đi thuyền lòng hồ.', N'Mặc áo phao đầy đủ khi đi thuyền lòng hồ; tuyệt đối không đốt lửa dưới tán thông khô và thu gom toàn bộ rác sau buổi dã ngoại.', 'ho-khuon-than', 'vai-thieu,mat-ong,cam-luc-ngan', N'Cổng thông tin Du lịch Bắc Ninh · Một thoáng yên bình hồ Khuôn Thần', N'https://dulichbacninh.gov.vn/kham-pha/danh-thang/mot-thoang-yen-binh-ho-khuon-thanluc-ngan-202.html', 120),
    ('ben-dap-cam-son-va-cho-phien-tan-son', N'Bến thuyền Hồ Cấm Sơn & Phiên chợ Xuân Sloong hao Tân Sơn', N'Vùng hồ 2.600–3.000 ha & Chợ tình Thác Lười', N'Các xã Sơn Hải & Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~30 km)', N'Kết nối du thuyền mặt hồ Cấm Sơn dài gần 30 km quanh dãy núi Kẹm với chợ phiên sáng sớm, Phiên chợ Xuân (11–14 tháng Giêng) và hát Sloong hao Tân Sơn.', N'Chợ phiên họp từ 06:00 – 10:30 sáng; bánh trứng kiến (pẻng rày) có vào cuối xuân tháng 3 âm lịch, còn xôi ngũ sắc bán vào dịp lễ và sáng chợ phiên.', 'ho-cam-son,cho-phien-tan-son,ban-bac-hoa', 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh', N'Cổng thông tin Du lịch Bắc Ninh · Sloong hao và chợ xuân vùng cao', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html', 130),
    ('diem-du-lich-cong-dong-ban-bac-hoa', N'Điểm du lịch cộng đồng Bản Bắc Hoa – Nhà trình tường người Nùng', N'Cụm cộng đồng tỉnh hỗ trợ 2023–2030', N'Thôn Bắc Hoa, xã Tân Sơn – tỉnh Bắc Ninh (cách Chũ ~24–25 km)', N'Lưu giữ cụm nhà trình tường đất nện dày 40–50 cm, mái ngói âm dương không rào chắn của người Nùng cùng văn hóa dân ca Sloong hao và thung lũng hoa xuân.', N'Tôn trọng không gian riêng tư tại lõi bản cổ; nên đi buổi sáng hoặc chiều nắng dịu kết hợp thăm chợ phiên và hồ Cấm Sơn.', 'ban-bac-hoa,cho-phien-tan-son,ho-cam-son', 'xoi-ngu-sac-banh-trung-kien,mat-ong', N'Cổng thông tin Du lịch Bắc Ninh · Văn hóa bản địa vùng cao Tân Sơn', N'https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/sloong-hao-va-cho-xuan-vung-cao-sac-mau-van-hoa-doc-dao-995.html', 140),
    ('cum-di-tich-den-ha-chua-am-vai', N'Quần thể Di tích Quốc gia Đền Hả (1991) & Chùa Am Vãi (2017)', N'Hai Di tích lịch sử cấp Quốc gia', N'Thôn Kép 1 (phường Chũ) & Núi Am Vãi (xã Nam Dương) – Bắc Ninh', N'Đền Hả (xếp hạng 1991, QĐ 154/QĐ) thờ danh tướng Vũ Thành – Thân Cảnh Phúc thời Lý; Chùa Am Vãi (xếp hạng Quốc gia 2017) mang dấu ấn Trúc Lâm thời Trần và Chợ Âm Dương 1/3 âm lịch.', N'Trang phục trang nghiêm khi vào nội tự; khi leo bậc đá lên Chùa Am Vãi nên đi giày bám tốt và khởi hành buổi sáng sớm.', 'den-ha-hong-giang,chua-am-vai', 'vai-thieu,mi-chu,vai-thieu-say-kho', N'Cổng thông tin Du lịch Bắc Ninh · Di tích Chùa Am Vãi', N'https://dulichbacninh.gov.vn/rMjM4OXY.html', 150);

UPDATE target
SET target.name = seed.name,
    target.role_badge = seed.role_badge,
    target.location = seed.location,
    target.highlight = seed.highlight,
    target.visitor_guide = seed.visitor_guide,
    target.destination_slugs = seed.destination_slugs,
    target.specialty_slugs = seed.specialty_slugs,
    target.source_label = seed.source_label,
    target.source_url = seed.source_url,
    target.sort_order = seed.sort_order,
    target.updated_at = SYSUTCDATETIME()
FROM dbo.FieldHubs AS target
INNER JOIN @Hubs AS seed
    ON target.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2;

INSERT INTO dbo.FieldHubs (
    slug, name, role_badge, location, highlight, visitor_guide,
    destination_slugs, specialty_slugs, source_label, source_url, sort_order, status
)
SELECT
    seed.slug, seed.name, seed.role_badge, seed.location, seed.highlight, seed.visitor_guide,
    seed.destination_slugs, seed.specialty_slugs, seed.source_label, seed.source_url, seed.sort_order, 'PUBLISHED'
FROM @Hubs AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.FieldHubs AS existing WITH (UPDLOCK, HOLDLOCK)
    WHERE existing.slug COLLATE Latin1_General_100_BIN2 = seed.slug COLLATE Latin1_General_100_BIN2
);

/* 4: Cập nhật 6 chuyên đề tại dbo.DestinationTopicPages */
UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 01 · Hồ nước & Rừng thông',
    title = N'Hồ Khuôn Thần & Hồ Cấm Sơn: Hai mặt nước xanh giữa vùng đồi',
    subtitle = N'So sánh trọn vẹn hai hồ sinh thái tiêu biểu của Lục Ngạn — từ không gian rừng thông, 5 đảo nổi dễ đi ở Khuôn Thần đến mặt hồ 2.600 ha kỳ vĩ vùng núi Kẹm Cấm Sơn.',
    cover_image = 'ho-cam-son.webp',
    cover_alt = N'Toàn cảnh bình minh trên quần đảo xanh hồ Cấm Sơn tại Lục Ngạn',
    key_facts = N'Hồ Khuôn Thần: Rộng ~240 ha · 5 đảo thông · Cách Chũ ~11 km (xã Kiên Lao)' + NCHAR(10) + N'Hồ Cấm Sơn: Rộng >2.600 ha · Hàng chục đảo & núi Kẹm · Cách Chũ ~30 km' + NCHAR(10) + N'Khung giờ đẹp: 06:00 – 09:00 sáng & 15:30 – 17:30 chiều' + NCHAR(10) + N'Hoạt động nổi bật: Đi thuyền lòng hồ, dạo rừng thông, cắm trại & ghé bản ven hồ',
    deep_dive_title = N'Chọn hồ Khuôn Thần dịu êm hay hồ Cấm Sơn hùng vĩ cho hành trình của bạn?',
    deep_dive_body = N'Bên cạnh những đồi vải và vườn cam trĩu quả, hệ thống hồ nước lớn chính là lá phổi xanh điều hòa tiểu khí hậu cho toàn vùng Lục Ngạn. Hai hồ lớn nhất là hồ Khuôn Thần và hồ Cấm Sơn, mỗi nơi mang một vẻ đẹp và nhịp trải nghiệm rất khác nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Hồ Khuôn Thần (xã Kiên Lao) chỉ cách thị trấn Chũ khoảng 11 km đường nhựa bằng phẳng, rộng chừng 240 ha với năm đảo thông nổi giữa mặt nước. Nhờ lối tiếp cận thuận tiện và bãi cỏ ven bờ rợp bóng thông, Khuôn Thần cực kỳ phù hợp cho gia đình có trẻ nhỏ, dã ngoại cuối tuần hoặc ghé nghỉ mát buổi chiều sau buổi sáng hái vải tại Hồng Giang.' + NCHAR(10) + N'' + NCHAR(10) + N'Trong khi đó, hồ Cấm Sơn nằm ở vùng núi phía bắc giáp ranh Lạng Sơn (cách thị trấn Chũ khoảng 30 km) sở hữu diện tích mặt nước rộng hơn 2.600 ha (mùa mưa lên tới 3.000 ha) uốn lượn quanh dãy núi Kẹm. Hàng chục đảo nhỏ cùng những bến thuyền mộc và nếp nhà sàn của đồng bào Tày, Nùng ven hồ mang đến không gian khoáng đạt cho hành trình nửa ngày đến 2 ngày 1 đêm.' + NCHAR(10) + N'' + NCHAR(10) + N'Ngoài hai hồ lớn, thung lũng Quý Sơn còn có điểm sinh thái Bầu Tiên — nơi kết hợp mặt hồ yên ả ngay giữa các triền vườn vải, cam, bưởi, rất tiện cho những chuyến đi ngắn tìm không gian xanh.',
    checklist_title = N'5 lưu ý an toàn và giữ cảnh quan khi tham quan vùng hồ',
    checklist_items = N'Kiểm tra thời tiết trước khi đi thuyền: Tránh ra giữa lòng hồ rộng vào thời điểm có gió mạnh hoặc mưa giông mùa hạ.' + NCHAR(10) + N'Mặc áo phao đầy đủ: Luôn tuân thủ quy định an toàn khi lên thuyền tham quan tại Khuôn Thần và Cấm Sơn.' + NCHAR(10) + N'Không đốt lửa dưới tán rừng thông: Giữ gìn phòng cháy rừng, đặc biệt trong mùa thu – đông hanh khô.' + NCHAR(10) + N'Chuẩn bị áo khoác nhẹ khi đi sớm: Sáng sớm trên mặt hồ Cấm Sơn thường có sương mù và gió mát lạnh.' + NCHAR(10) + N'Mang toàn bộ rác cá nhân về điểm tập kết: Giữ mặt nước và bãi cỏ ven hồ luôn sạch đẹp.',
    linked_destinations = 'ho-khuon-than,ho-cam-son,sinh-thai-bau-tien',
    linked_specialties = 'vai-thieu,mat-ong,xoi-ngu-sac-banh-trung-kien',
    linked_articles = 'tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'LAKES_AND_NATURE';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 02 · Vườn cây & Sinh thái nông nghiệp',
    title = N'Từ vườn vải Hồng Giang – Bầu Tiên đến thung lũng cam bưởi Tân Mộc',
    subtitle = N'Bản đồ các vùng vườn cây ăn quả mở đón khách theo mùa: sắc đỏ vải thiều tháng 5–7, không gian hồ – vườn bốn mùa ở Bầu Tiên và sắc vàng cam bưởi thu đông.',
    cover_image = 'bau-tien-glamping.webp',
    cover_alt = N'Không gian hồ sinh thái Bầu Tiên giữa vùng cây ăn quả xã Quý Sơn',
    key_facts = N'Mùa vải chín: Tháng 5 – Tháng 7 tại Hồng Giang, Quý Sơn, Giáp Sơn, Phượng Sơn' + NCHAR(10) + N'Mùa cam bưởi: Tháng 9 – Tháng 1 tại Tân Mộc, Quý Sơn, Trù Hựu, Thanh Hải' + NCHAR(10) + N'Mô hình kết hợp: Điểm sinh thái Bầu Tiên (thôn Đồng Giao, xã Quý Sơn)' + NCHAR(10) + N'Khoảng cách từ Chũ: 3 – 12 km theo Quốc lộ 31 và đường liên xã',
    deep_dive_title = N'Nhịp bốn mùa thay sắc áo trên các triền đồi cây ăn quả Lục Ngạn',
    deep_dive_body = N'Địa hình đồi bát úp thoát nước tốt giúp Lục Ngạn trở thành vùng cây ăn quả trọng điểm suốt bốn mùa. Nếu ghé thăm đúng nhịp thu hoạch, bạn sẽ thấy những sườn đồi liên tục thay màu từ sắc hoa trắng tháng 3 sang sắc đỏ mùa vải tháng 5–7 rồi chuyển sang vàng cam rực rỡ cuối năm.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào mùa hè, vùng trọng điểm vườn vải trải dài dọc Hồng Giang, Giáp Sơn, Quý Sơn và Phượng Sơn. Nhiều nhà vườn và hợp tác xã đã chỉnh trang lối đi bê tông, giữ tán cây vừa tầm và chuẩn bị khu vực đón khách trải nghiệm hái thử, chụp ảnh và thưởng thức vải tươi tại gốc.' + NCHAR(10) + N'' + NCHAR(10) + N'Từ tháng 9 đến tháng 1 dương lịch, tâm điểm lại chuyển về vùng Tân Mộc, Quý Sơn, Trù Hựu và Thanh Hải với những đồi bưởi ngọt, cam lòng vàng và cam đường Canh trĩu quả sà sát lối đi. Tiết trời thu đông hanh nắng rất dễ chịu để dạo vườn cả buổi sáng hoặc đầu giờ chiều.' + NCHAR(10) + N'' + NCHAR(10) + N'Nếu đi cùng gia đình có trẻ nhỏ và muốn một điểm dừng tích hợp nhiều loại cây ăn quả kèm mặt hồ xanh, điểm sinh thái Bầu Tiên (thôn Đồng Giao, Quý Sơn) là lựa chọn thuận tiện quanh năm.',
    checklist_title = N'5 việc cần làm trước khi ghé vườn cây ăn quả',
    checklist_items = N'Hỏi tình trạng quả chín trước 1–2 ngày: Mỗi khoảnh đồi chín lệch nhau vài ngày nên cần xác nhận vườn đang mở đón khách.' + NCHAR(10) + N'Hỏi rõ chỗ đỗ xe & độ dốc lối đi: Đặc biệt quan trọng nếu đoàn có người cao tuổi hoặc đi xe 16–29 chỗ.' + NCHAR(10) + N'Đi giày đế bám chống trượt: Đất đồi có thể hơi dốc hoặc ẩm sương vào sáng sớm.' + NCHAR(10) + N'Cắt quả theo hướng dẫn chủ vườn: Không tự ý bẻ cành cấp hai, không rung cành làm rụng quả xanh.' + NCHAR(10) + N'Đóng thùng giữ tươi nếu mua mang về: Nhờ nhà vườn tỉa gọn lá và xếp thùng thoáng khí.',
    linked_destinations = 'vuon-vai-luc-ngan,sinh-thai-bau-tien,doi-cam-buoi-tan-moc',
    linked_specialties = 'vai-thieu,vai-chin-som,cam-luc-ngan,buoi-ngot-luc-ngan',
    linked_articles = 'doc-lich-mua-vai-luc-ngan,chuan-bi-chuyen-tham-vuon-vai,nhin-lai-quang-ba-mua-vai-2026',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'FRUIT_ORCHARDS';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 03 · Làng nghề bên sông Lục Nam',
    title = N'Khám phá Làng nghề mì Chũ Thủ Dương và cung đường phía Nam cầu Chũ',
    subtitle = N'Trải nghiệm nhịp lao động thủ công trăm năm tại thôn Thủ Dương, ngắm con đường phên mì phơi nắng và kết hợp leo đỉnh Am Vãi trong cùng một buổi.',
    cover_image = 'mi-gao.webp',
    cover_alt = N'Những bó mì gạo khô trên mẹt tre tại làng nghề Thủ Dương',
    key_facts = N'Vị trí làng nghề: Thôn Thủ Dương, xã Nam Dương (cách trung tâm Chũ ~3 km)' + NCHAR(10) + N'Thời điểm đẹp nhất: Ngày nắng hanh ráo (đẹp nhất Thu – Đông, mở quanh năm)' + NCHAR(10) + N'Khung giờ xem làm mì: 07:30 – 10:30 sáng & 13:30 – 16:30 chiều' + NCHAR(10) + N'Điểm kết hợp sát cạnh: Chùa Am Vãi trên dãy Huyền Đinh (cùng trục xã Nam Dương)',
    deep_dive_title = N'Dạo bước giữa sắc trắng phên mì phơi nắng dọc thôn Thủ Dương',
    deep_dive_body = N'Chỉ cần qua cầu Chũ rẽ về hướng xã Nam Dương khoảng 3 km là du khách đã chạm tới thôn Thủ Dương — cái nôi trăm năm của thương hiệu mì gạo Chũ bên dòng sông Lục Nam. Khác với những điểm tham quan đóng khung, làng nghề là không gian sinh hoạt sống động của hàng trăm hộ gia đình giữ nghề qua nhiều thế hệ.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào những ngày trời nắng ráo, đặc biệt từ mùa thu sang đông, khắp các khoảng sân, ngõ xóm và bãi đất thoáng dọc làng đều rực sáng những giàn phên nứa trải đầy lá bánh tráng trắng muốt. Hương thơm dịu của bột gạo Bao Thai Hồng mới tráng lan nhẹ trong nắng gió tạo nên ấn tượng rất riêng.' + NCHAR(10) + N'' + NCHAR(10) + N'Ghé thăm đúng nhịp sản xuất buổi sáng từ 07:30 đến 10:30, bạn có thể quan sát trọn vẹn công đoạn vo gạo, xay bột nước, tráng bánh trên nồi hơi, phơi phên rồi cuộn bánh thái thành từng sợi đều tăm tắp. Nhiều cơ sở cũng chia sẻ cách phân biệt mì trắng truyền thống với mì rau củ từ gấc, lá dứa, gạo lứt.' + NCHAR(10) + N'' + NCHAR(10) + N'Sau khi tìm hiểu nghề và chọn mua mì mới tại xưởng, bạn có thể chạy thẳng tiếp trục xã Nam Dương lên chân núi Huyền Đinh để chinh phục bậc đá Chùa Am Vãi và ngắm toàn cảnh thung lũng sông Lục Nam từ trên cao.',
    checklist_title = N'4 lưu ý thực tế khi tham quan cơ sở làm mì Chũ',
    checklist_items = N'Chọn ngày nắng ráo để đi: Những ngày mưa ẩm hầu hết các hộ sẽ tạm nghỉ tráng bánh và không phơi phên ngoài ngõ.' + NCHAR(10) + N'Liên hệ trước nếu đi theo đoàn: Giúp cơ sở sắp xếp khu vực quan sát gọn gàng, không cản trở lối vận chuyển phên bánh.' + NCHAR(10) + N'Giữ an toàn quanh khu vực nồi hơi: Khu tráng bánh có hơi nước nóng, cần đặc biệt chú ý khi đi cùng trẻ nhỏ.' + NCHAR(10) + N'Không chạm tay vào phên bánh đang phơi: Giữ vệ sinh an toàn thực phẩm và tránh làm rách lá bánh đang se nắng.',
    linked_destinations = 'lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang',
    linked_specialties = 'mi-chu,vai-thieu-say-kho',
    linked_articles = 'ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'CRAFT_VILLAGES';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 04 · Di tích lịch sử & Tâm linh',
    title = N'Hành trình di tích Lục Ngạn: Đền Hả linh thiêng & Chùa Am Vãi trên mây',
    subtitle = N'Tìm hiểu dấu ấn phòng tuyến chống Tống thế kỷ XI tại Đền Hả Hồng Giang và nét cổ kính thời Lý – Trần cùng phiên chợ Âm Dương kỳ bí trên đỉnh núi Am Vãi.',
    cover_image = 'den-ha.webp',
    cover_alt = N'Kiến trúc mái ngói cổ kính và sân Đền Từ Hả tại xã Hồng Giang, Lục Ngạn',
    key_facts = N'Đền Hả (Hồng Giang): Di tích Quốc gia · Thờ danh tướng Vũ Thành & Thân Cảnh Phúc' + NCHAR(10) + N'Lễ hội Đền Hả: Tổ chức vào mùng 8 tháng Giêng âm lịch hằng năm' + NCHAR(10) + N'Chùa Am Vãi (Nam Dương): Xây từ thời Lý – Trần trên đỉnh núi thuộc dãy Huyền Đinh' + NCHAR(10) + N'Hội Chợ Âm Dương: Đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch',
    deep_dive_title = N'Những dấu tích lịch sử trầm mặc giữa vùng cây trái trù phú',
    deep_dive_body = N'Không chỉ nổi tiếng với nông sản, Lục Ngạn còn lưu giữ chiều sâu lịch sử lâu đời gắn với công cuộc giữ nước và đời sống tâm linh vùng Đông Bắc. Hai điểm đến tiêu biểu nhất là Đền Hả ở xã Hồng Giang và Chùa Am Vãi trên đỉnh núi thuộc dãy Huyền Đinh.' + NCHAR(10) + N'' + NCHAR(10) + N'Nằm cách thị trấn Chũ chỉ khoảng 5 km về phía Tây ngay giữa vùng vải thiều Hồng Giang, Đền Hả là di tích lịch sử – văn hóa cấp Quốc gia thờ Thân Cảnh Phúc và danh tướng Vũ Thành — những thủ lĩnh dân tộc vùng núi phía Bắc có công lớn trong cuộc kháng chiến chống quân Tống thế kỷ XI bên phòng tuyến sông Như Nguyệt. Ngôi đền nép dưới tán cổ thụ xanh mát, rất phù hợp ghé chiêm bái kết hợp cùng buổi thăm vườn vải.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở phía Nam cầu Chũ, Chùa Am Vãi tọa lạc trên đỉnh núi cao khoảng 10 km tính từ trung tâm thị trấn. Ngôi chùa được xây dựng từ thời Lý – Trần và gắn với nhiều tích cổ như dấu chân Phật trên đá, Giếng Tiên quanh năm không cạn, Hang Tiền và Bàn cờ Tiên, mở ra tầm nhìn bao quát cả thung lũng sông Lục Nam.' + NCHAR(10) + N'' + NCHAR(10) + N'Đặc biệt vào đêm mùng 1 rạng sáng mùng 2 tháng 3 âm lịch, chùa Am Vãi diễn ra phiên chợ Âm Dương độc đáo, nối tiếp nhịp hội xuân sau lễ hội rước kiệu Đền Hả mùng 8 tháng Giêng.',
    checklist_title = N'5 kinh nghiệm khi tham quan Đền Hả và leo núi Chùa Am Vãi',
    checklist_items = N'Trang phục trang nghiêm, gọn gàng: Lựa chọn quần áo lịch sự khi bước vào không gian thờ tự tại đền và chùa.' + NCHAR(10) + N'Chuẩn bị giày thể thao khi lên Am Vãi: Đường lên chùa có đoạn bậc đá dốc cần giày bám tốt và mang theo nước lọc.' + NCHAR(10) + N'Đi vào sáng sớm để săn mây trên đỉnh Am Vãi: Khoảng 06:30–08:30 không khí mát và tầm nhìn xuống thung lũng rất thoáng.' + NCHAR(10) + N'Mang đèn pin & áo ấm nếu đi hội đêm: Dịp chợ Âm Dương đêm mùng 1/3 âm lịch trên đỉnh núi khá se lạnh.' + NCHAR(10) + N'Ghép tuyến thuận đường theo hai bờ sông: Đền Hả hợp ghép cùng Hồng Giang – Khuôn Thần; Am Vãi hợp ghép cùng làng nghề mì Chũ.',
    linked_destinations = 'den-ha-hong-giang,chua-am-vai,lang-nghe-mi-chu',
    linked_specialties = 'mi-chu,vai-thieu,mat-ong',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HERITAGE_AND_SPIRITUAL';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 05 · Văn hóa dân tộc & Chợ phiên',
    title = N'Chợ phiên Tân Sơn, hát Sloong hao & bản làng đồng bào vùng cao',
    subtitle = N'Hành trình ngược lên vùng núi phía Bắc Lục Ngạn để hòa mình vào phiên chợ sáng Tày – Nùng, nghe dân ca giao duyên mùa xuân và nếp sống ven lòng hồ Cấm Sơn.',
    cover_image = 'cho-phien-tan-son.webp',
    cover_alt = N'Hội hát đối đáp dân ca Sloong hao tại chợ xuân vùng cao Tân Sơn',
    key_facts = N'Không gian văn hóa: Xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp, Kiên Thành' + NCHAR(10) + N'Mùa hội đặc sắc: Tháng Giêng – Tháng 3 (Hội hát Sloong hao, hát Sli, Soọng Cô)' + NCHAR(10) + N'Giờ họp chợ phiên: Rất sớm từ 06:00 – 10:30 sáng tại Tân Sơn' + NCHAR(10) + N'Khoảng cách di chuyển: Cách trung tâm thị trấn Chũ ~30 – 35 km',
    deep_dive_title = N'Tìm về nhịp sống mộc mạc của đồng bào vùng cao phía Bắc Lục Ngạn',
    deep_dive_body = N'Vượt qua vùng đồi vườn trung tâm để đi chừng 30–35 km về phía Bắc là không gian núi rừng và bản làng của đồng bào Tày, Nùng, Sán Chí, Cao Lan ở các xã Tân Sơn, Sơn Hải, Cấm Sơn, Hộ Đáp. Đây là nơi lưu giữ đậm nét nhất bản sắc văn hóa phi vật thể và tập quán giao thương miền núi.' + NCHAR(10) + N'' + NCHAR(10) + N'Vào các buổi chợ phiên sáng sớm ở Tân Sơn, người dân từ các thôn bản gùi măng đắng, mật ong rừng, xôi ngũ sắc, gà đồi và nông cụ xuống chợ từ lúc sương núi còn giăng lối. Không khí mua bán mộc mạc xen lẫn tiếng trò chuyện râm ran bên những sạp hàng ẩm thực nóng hổi tạo nên bức tranh vùng cao đầy sức sống.' + NCHAR(10) + N'' + NCHAR(10) + N'Mùa xuân từ tháng Giêng đến tháng 3 là thời điểm rộn ràng nhất với Hội hát Sloong hao, hát Sli và Soọng Cô — nơi những làn điệu dân ca đối đáp giao duyên vang vọng qua các sườn đồi và thu hút đông đảo du khách phương xa.' + NCHAR(10) + N'' + NCHAR(10) + N'Vì quãng đường di chuyển qua đèo dốc quanh co và chợ họp rất sớm, du khách thường kết hợp chuyến đi Tân Sơn cùng trải nghiệm du thuyền hồ Cấm Sơn, nghỉ đêm tại bản hoặc thưởng thức rượu men lá Kiên Thành trong hành trình 1–2 ngày.',
    checklist_title = N'4 lưu ý văn hóa và thời gian khi ghé chợ phiên vùng cao',
    checklist_items = N'Xuất phát sớm trước 07:00 nếu đi từ Chũ: Chợ phiên Tân Sơn đông vui nhất từ 06:00–09:00 và thường tan nhanh sau 10:30.' + NCHAR(10) + N'Kiểm tra lịch ngày phiên & hội xuân: Hỏi trước người dân hoặc đơn vị đón tiếp để đi đúng ngày họp chợ.' + NCHAR(10) + N'Xin phép trước khi chụp ảnh chân dung: Tôn trọng đời sống riêng tư và trang phục truyền thống của bà con bản địa.' + NCHAR(10) + N'Chủ động đổ xăng và đi tốc độ vừa phải: Tuyến đường đồi núi hướng Sơn Hải – Tân Sơn có nhiều khúc cua đẹp nhưng dốc.',
    linked_destinations = 'cho-phien-tan-son,ho-cam-son',
    linked_specialties = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mat-ong',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HIGHLAND_CULTURE';

UPDATE dbo.DestinationTopicPages
SET eyebrow = N'Chuyên đề 06 · Cung đường, bản đồ & Lưu ý di chuyển',
    title = N'Cách ghép cụm điểm đến Lục Ngạn, xem tọa độ & kinh nghiệm di chuyển',
    subtitle = N'Hướng dẫn chi tiết ba cụm tuyến không chạy vòng vèo từ thị trấn Chũ, cách tra địa chỉ hành chính hiện hành, đỗ xe và chuẩn bị trang phục cho từng địa hình.',
    cover_image = 'ho-khuon-than-ben-thuyen.webp',
    cover_alt = N'Bến thuyền gỗ ven hồ Khuôn Thần giữa vùng đồi xanh Lục Ngạn',
    key_facts = N'Cụm Tây & Trung tâm (3–11 km): Vườn vải Hồng Giang ↔ Đền Hả ↔ Hồ Khuôn Thần' + NCHAR(10) + N'Cụm Nam cầu Chũ (3–10 km): Làng nghề mì Chũ Thủ Dương ↔ Núi Chùa Am Vãi' + NCHAR(10) + N'Cụm Đông Bắc vùng cao (30–35 km): Hồ Cấm Sơn ↔ Chợ phiên Tân Sơn' + NCHAR(10) + N'Lưu ý tra bản đồ: Dùng tọa độ cụ thể & địa chỉ xã Lục Ngạn (tỉnh Bắc Ninh từ 2025)',
    deep_dive_title = N'Thiết kế hành trình tự túc thông minh từ thị trấn Chũ theo 3 cụm không gian',
    deep_dive_body = N'Các điểm đến của Lục Ngạn phân bố rất rõ theo ba hướng xuất phát từ trung tâm Chũ và trục Quốc lộ 31. Nếu nắm được cấu trúc ba cụm này, bạn sẽ tiết kiệm hàng chục kilomet chạy xe vòng vèo và tận hưởng trọn vẹn từng khung giờ đẹp trong ngày.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ nhất nằm ở phía Tây – Tây Bắc (chỉ cách Chũ 3–11 km đường nhựa bằng phẳng): buổi sáng ghé vườn vải Hồng Giang hoặc điểm sinh thái Bầu Tiên (Quý Sơn), rẽ vào chiêm bái Đền Hả ngay trên trục Hồng Giang, rồi chiều lên dạo rừng thông ven hồ Khuôn Thần ở Kiên Lao.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ hai nằm ngay phía Nam cầu Chũ (cách 3–10 km): buổi sáng thăm làng nghề mì Chũ tại thôn Thủ Dương (xã Nam Dương) rồi tiếp tục đi lên chân núi Huyền Đinh để vãn cảnh Chùa Am Vãi vào buổi chiều mát.' + NCHAR(10) + N'' + NCHAR(10) + N'Cụm thứ ba là hành trình vùng cao phía Đông Bắc (30–35 km): hồ Cấm Sơn và chợ phiên Tân Sơn nên được tách thành chuyến đi riêng trọn ngày hoặc 2 ngày 1 đêm. Ngoài ra, khi tra cứu bản đồ điện tử hiện nay, lưu ý nhiều tài liệu cũ ghi huyện Lục Ngạn (tỉnh Bắc Giang) trong khi từ năm 2025 xã Lục Ngạn trực thuộc tỉnh Bắc Ninh — hãy dùng ghim tọa độ trên bản đồ khám phá của từng địa điểm để đi chính xác nhất.',
    checklist_title = N'6 bước chuẩn bị đường đi và phương tiện trước khi khởi hành',
    checklist_items = N'Mở bản đồ khám phá trên trang Địa điểm: Xem trước vị trí tương đối giữa các điểm và bấm mở tọa độ trên OpenStreetMap.' + NCHAR(10) + N'Ưu tiên một cụm tuyến cho chuyến đi 1 ngày: Tránh gộp cả phía Nam (Am Vãi) với vùng cao phía Bắc (Cấm Sơn) trong cùng một buổi.' + NCHAR(10) + N'Hỏi bãi đỗ xe với đoàn đi ô tô lớn: Xe 16–29 chỗ nên xác nhận trước điểm quay đầu với chủ vườn hoặc cơ sở làng nghề.' + NCHAR(10) + N'Chuẩn bị 2 kiểu trang phục nếu ghép điểm: Giày bám tốt cho vườn đồi/Am Vãi và trang phục kín đáo khi vào Đền Hả, Chùa Am Vãi.' + NCHAR(10) + N'Mang nước uống & phương án dự phòng thời tiết: Nếu gặp mưa mùa hạ, chuyển từ leo đồi sang thăm làng nghề mì Chũ hoặc nghỉ ven hồ.' + NCHAR(10) + N'Lưu số điện thoại điểm đón trước khi vào vùng núi: Một số đoạn đường ven hồ Cấm Sơn sóng di động có thể chập chờn.',
    linked_destinations = 'ho-khuon-than,vuon-vai-luc-ngan,lang-nghe-mi-chu,den-ha-hong-giang,ho-cam-son,cho-phien-tan-son',
    linked_specialties = 'vai-thieu,mi-chu,cam-luc-ngan',
    linked_articles = 'chuan-bi-cho-chuyen-di-trong-ngay,tu-vuon-vai-den-ho-khuon-than,ket-hop-hai-vai-voi-ho-cam-son-va-den-ha',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'ROUTES_AND_LOGISTICS';

/* 5: Cập nhật 6 chuyên đề tại dbo.SpecialtyTopicPages */
UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 01 · Nhịp mùa sản vật',
    title = N'Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn',
    subtitle = N'Nhịp sản vật nối tiếp suốt 12 tháng: mật ong hoa vải tháng 3–4, vải chín sớm Đèo Gia tháng 5–6, vải thiều Chỉ dẫn địa lý 00015 & OCOP 5 sao tháng 6–7 và cam Chỉ dẫn địa lý 00144 thu đông.',
    cover_image = 'vuon-hoa-vai-du-khach.webp',
    cover_alt = N'Toàn cảnh thung lũng vườn cây ăn quả vùng Chũ – Lục Ngạn mùa hoa vải nở rộ',
    key_facts = N'Tháng 3–4 (Mùa hoa vải): Quay mật ong hoa vải (Nhãn hiệu chứng nhận · OCOP 3–4 sao) tại Tân Sơn, Biên Sơn, Kiên Lao' + NCHAR(10) + N'Tháng 5–6 (Vải chín sớm): Vải U Hồng & Thanh Hà thôn Trại Thập (xã Đèo Gia / Tân Lập cũ)' + NCHAR(10) + N'Tháng 5–7 (Chính vụ rộ tháng 6): Vải thiều Chỉ dẫn địa lý 00015 · MAFF 107 · OCOP 5 sao Hồng Xuân (P. Chũ)' + NCHAR(10) + N'Tháng 9–1 (Cam – bưởi) & Quanh năm: Cam Chỉ dẫn địa lý 00144, Bưởi da xanh, Mì Chũ & Vải sấy OCOP 4 sao',
    deep_dive_title = N'Theo lịch của cây, của người nuôi ong và người làm nghề',
    deep_dive_body = N'Một sườn đồi vùng Chũ – Lục Ngạn nuôi dưỡng nhiều mùa sản vật gối tiếp nhau. Tháng 3–4 khi hoa vải nở trắng các xã Tân Sơn, Biên Sơn, Kiên Lao, những thùng ong cho ra lứa mật hoa vải vàng sáng thơm dịu. Sang trung tuần tháng 5, vườn vải sớm U Hồng và Thanh Hà ở thôn Trại Thập (xã Đèo Gia) mở màn mùa quả chín, trước khi toàn vùng bước vào chính vụ vải thiều Chỉ dẫn địa lý 00015 rộ nhất vào tháng 6.' + NCHAR(10) + N'' + NCHAR(10) + N'Từ tháng 9 đến tháng 1 dương lịch, không gian ẩm thực chuyển sang thung lũng cam lòng vàng CS1, cam đường Canh, cam V2 (đạt Chỉ dẫn địa lý 00144 ngày 02/04/2025) và bưởi da xanh tại P. Chũ (Xẻ Cũ), Nam Dương (Tân Mộc), P. Phượng Sơn. Suốt cả năm, du khách còn dễ dàng ghé làng nghề Thủ Dương (Nam Dương) chọn mì Chũ OCOP 3–4 sao, vải thiều sấy khô Hằng Hiếu OCOP 4 sao hoặc rượu men lá Kiên Thành (xã Kiên Lao).',
    checklist_title = N'5 gợi ý lên lịch thưởng thức đặc sản đúng mùa',
    checklist_items = N'Xem hoa: Hỏi trước vườn còn hoa và vị trí đứng quan sát trại ong an toàn.' + NCHAR(10) + N'Đi đầu vụ: Chọn vùng vải chín sớm Trại Thập (xã Đèo Gia) từ trung tuần tháng 5.' + NCHAR(10) + N'Đi chính vụ: Xem lịch mùa vải cập nhật và chọn trong nhóm vườn mẫu đạt chuẩn.' + NCHAR(10) + N'Đổi sang cây có múi: Theo độ đường cam CS1 (tháng 10–11) tới cam Canh – V2 (tháng 12–1).' + NCHAR(10) + N'Chọn quà quanh năm: Đối chiếu tem OCOP 3–5 sao, ngày sản xuất và cơ sở trên bao bì.',
    linked_destinations = 'vuon-vai-luc-ngan,doi-cam-buoi-tan-moc,lang-nghe-mi-chu,ho-cam-son',
    linked_specialties = 'mat-ong,vai-chin-som,vai-thieu,mi-chu,buoi-ngot-luc-ngan,cam-luc-ngan',
    linked_articles = 'chon-dac-san-lam-qua,doc-lich-mua-vai-luc-ngan,tu-vuon-vai-den-ho-khuon-than',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'SEASONAL_MAP';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 02 · Mùa quả ngọt Thu – Đông',
    title = N'Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn',
    subtitle = N'Ngày 02/04/2025, cam “Lục Ngạn” chính thức được cấp Chỉ dẫn địa lý số 00144 cho ba giống CS1 (lòng vàng), đường Canh và V2 bên cạnh các vườn bưởi da xanh VietGAP tại Xẻ Cũ và Tân Mộc.',
    cover_image = 'cam.webp',
    cover_alt = N'Những trái cam chín vàng rực trong giỏ thu hoạch tại vườn Lục Ngạn',
    key_facts = N'Chỉ dẫn địa lý số 00144: Cấp theo Quyết định 252/QĐ-SHTT ngày 02/04/2025 của Cục Sở hữu trí tuệ' + NCHAR(10) + N'Ba giống cam bảo hộ: Cam lòng vàng (CS1), cam đường Canh (cam ngọt) và cam V2 chín muộn' + NCHAR(10) + N'Vùng trồng & Điểm mẫu: Xẻ Cũ – Hoa Quả Sơn (P. Chũ), Tân Mộc (xã Nam Dương) & P. Phượng Sơn' + NCHAR(10) + N'Mùa thu hoạch: Tháng 9 – Tháng 1 dương lịch (đậm ngọt nhất từ tháng 11 đến giáp Tết)',
    deep_dive_title = N'Bắt đầu từ Chỉ dẫn địa lý 00144 và tên từng giống quả trên vườn đồi',
    deep_dive_body = N'Sau cột mốc ngày 02/04/2025 khi Cục Sở hữu trí tuệ ban hành Quyết định 252/QĐ-SHTT cấp Chỉ dẫn địa lý số 00144 cho sản phẩm cam “Lục Ngạn”, vùng cây có múi càng khẳng định quy trình canh tác bài bản. Ba giống cam được bảo hộ chính thức gồm cam CS1 (cam lòng vàng), cam đường Canh và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Trên thực địa, du khách có thể ghé thôn Xẻ Cũ (phường Chũ mới — Thanh Hải cũ), nơi có Điểm du lịch sinh thái Hoa Quả Sơn rộng ~10 ha (công nhận từ năm 2023) và các vườn cam bưởi hữu cơ, VietGAP xen canh cả cam lòng vàng, cam ngọt lẫn bưởi da xanh, bưởi ngọt. Cùng tuyến liên thông sang Tân Mộc (xã Nam Dương) và Đồng Dao (P. Phượng Sơn), mỗi nhà vườn đều sẵn sàng cắt mẫu cho khách nếm phân biệt trước khi mua đóng thùng.',
    checklist_title = N'4 kinh nghiệm chọn cam, bưởi ngon tại vườn đồi',
    checklist_items = N'Hỏi tên giống trước khi hái: Phân biệt cam CS1 (vắt nước, ngọt thanh), cam Canh (bóc múi, ngọt đậm) và cam V2.' + NCHAR(10) + N'Xin nếm tại cây: Hỏi chủ vườn trước khi cắt hoặc bổ quả mẫu để đúng độ chín.' + NCHAR(10) + N'Chọn theo ngày dùng: Bưởi ngọt và cam giữ nguyên cuống lá để thoáng bảo quản tốt tới dịp Tết.' + NCHAR(10) + N'Đóng thùng thoáng khí: Lưu tên HTX hoặc vườn mẫu nếu muốn đặt hàng lại những vụ sau.',
    linked_destinations = 'doi-cam-buoi-tan-moc,sinh-thai-bau-tien,ho-khuon-than',
    linked_specialties = 'cam-luc-ngan,buoi-ngot-luc-ngan',
    linked_articles = 'chon-dac-san-lam-qua,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'CITRUS_ORCHARDS';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 03 · Làng nghề truyền thống',
    title = N'Mì Chũ Thủ Dương: Từ hạt gạo Bao Thai Hồng đến sợi mì dai',
    subtitle = N'Quy trình truyền thống kết hợp chuẩn OCOP 3–4 sao (Hiền Phước, Hằng Hiếu, Trại Lâm) tại làng nghề Thủ Dương, xã Nam Dương — giữ trọn vị gạo Bao Thai Hồng không hàn the.',
    cover_image = 'mi-chu-ngu-sac.webp',
    cover_alt = N'Những cuộn mì Chũ ngũ sắc rau củ tại làng nghề Thủ Dương',
    key_facts = N'Nguyên liệu: Gạo Bao Thai Hồng trồng đất đồi & nước giếng làng Thủ Dương' + NCHAR(10) + N'Quy trình thủ công: Ngâm gạo → xay cối đá xanh → ủ bột qua đêm → tráng bánh → phơi phên nứa → thái sợi bó con' + NCHAR(10) + N'Thương hiệu & OCOP: Bảo hộ Nhãn hiệu tập thể Mì Chũ · OCOP 3–4 sao (HTX Hiền Phước, Hằng Hiếu, Trại Lâm)',
    deep_dive_title = N'Lúc nào tấm bánh trở thành sợi mì?',
    deep_dive_body = N'Từ hạt Gạo Bao Thai Hồng đã ngâm 6–8 giờ, người thợ làng Thủ Dương xay bằng cối đá xanh rồi ủ bột nước qua đêm cho bột đạt độ kết dính tự nhiên mà tuyệt đối không dùng phụ gia hay hàn the. Mỗi sáng nắng ráo, từng lá bánh mỏng trắng ngà được tráng trên nồi hơi và dàn đều khắp hàng nghìn phên nứa dọc ngõ làng.' + NCHAR(10) + N'' + NCHAR(10) + N'Tại HTX Trại Lâm, phóng sự của Báo Nhân Dân ghi lại rõ nhịp chuyển tiếp sang máy thái sợi đều tăm tắp và nhà màng phơi sạch đảm bảo vệ sinh an toàn thực phẩm. Bên cạnh bó mì gạo trắng truyền thống, HTX Hiền Phước và các cơ sở trong làng còn cho ra mắt mì gạo lứt và mì ngũ sắc rau củ đạt chuẩn OCOP 3–4 sao phục vụ rộng rãi thị trường toàn quốc và xuất khẩu.',
    checklist_title = N'5 bước chọn mua và nấu mì Chũ chuẩn sợi dai',
    checklist_items = N'Đọc tên & tem OCOP: Kiểm tra rõ tên HTX (Hiền Phước, Trại Lâm, Hằng Hiếu...) và ngày sản xuất.' + NCHAR(10) + N'Xem thành phần: Đối chiếu dòng mì gạo Bao Thai Hồng truyền thống, mì gạo lứt hay mì rau củ.' + NCHAR(10) + N'Chọn món nấu: Mì nước chần trực tiếp 1–2 phút trong nước dùng sôi; mì xào ngâm nước nguội 3–5 phút.' + NCHAR(10) + N'Kiểm tra độ khô ráo: Sợi mì đạt chuẩn không ẩm mốc, không mùi chua lạ hay vụn nát.' + NCHAR(10) + N'Giữ nhãn bảo quản: Đậy kín gói mì ở nơi thoáng mát tránh ẩm.',
    linked_destinations = 'lang-nghe-mi-chu,chua-am-vai,den-ha-hong-giang',
    linked_specialties = 'mi-chu',
    linked_articles = 'ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon,chon-dac-san-lam-qua',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'MI_CHU_CRAFT';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 04 · Quà bền vững quanh năm',
    title = N'Mật ong hoa vải, vải sấy khô và rượu men lá Kiên Thành',
    subtitle = N'Ba dòng đặc sản chế biến & khai thác đạt chuẩn OCOP 3–4 sao giúp kéo dài giá trị vùng quả sang cả bốn mùa: mật ong hạ thủy phần, vải sấy nhiệt điện Hằng Hiếu và rượu men lá người Nùng.',
    cover_image = 'mat-ong.webp',
    cover_alt = N'Thùng ong lấy mật đặt dưới tán hoa vải nở rộ tháng 3–4',
    key_facts = N'Mật ong hoa vải: Khai thác tháng 3–4 tại Tân Sơn, Biên Sơn · Công nghệ hạ thủy phần · Nhãn hiệu chứng nhận & OCOP 3–4 sao' + NCHAR(10) + N'Vải thiều sấy khô Hằng Hiếu: Đạt chuẩn OCOP 4 sao · Nguồn vải VietGAP · Công nghệ sấy nhiệt điện khép kín' + NCHAR(10) + N'Rượu men lá Kiên Thành (xã Kiên Lao): Đạt chuẩn OCOP 3 sao · Men làm từ 7–20 loại lá, rễ cây rừng của người Nùng',
    deep_dive_title = N'Từ khu vườn mùa hoa, lò sấy nhiệt điện và bài thuốc men lá rừng',
    deep_dive_body = N'Mật ong hoa vải được quay vào tháng 3–4 khi hoa nở trắng sườn đồi, sau đó được nhiều cơ sở xử lý hạ thủy phần giúp độ sánh đạt chuẩn OCOP 3–4 sao mà vẫn giữ hương hoa vải dịu nhẹ. Tiếp nối sau vụ quả tươi tháng 6–7, nguồn vải thiều VietGAP/GlobalGAP đi qua dây chuyền sấy nhiệt điện không khói tại HTX Hằng Hiếu (P. Chũ) hay các lò điện thôn Sàng Bến (xã Lục Ngạn), cho ra sản phẩm Vải thiều sấy khô Hằng Hiếu đạt OCOP 4 sao và long vải tách hạt đóng túi hút chân không.' + NCHAR(10) + N'' + NCHAR(10) + N'Ở vùng Kiên Thành cũ (từ 01/07/2025 hợp nhất thành xã Kiên Lao, tỉnh Bắc Ninh), đồng bào dân tộc Nùng vẫn giữ nghề làm rượu men lá cổ truyền với viên men phối từ 7 đến hơn 20 loại lá và rễ cây rừng (như cây trăm rễ, lá puông cai, vạt dính...) kết hợp ủ hai giai đoạn và nước suối mát — trở thành sản phẩm OCOP tiêu biểu đầu tiên của cộng đồng Nùng nơi đây.',
    checklist_title = N'5 lưu ý chọn và bảo quản bộ quà quanh năm',
    checklist_items = N'Đọc nơi sản xuất: Ghi tên cơ sở hoặc HTX để đối chiếu chứng nhận OCOP 3–4 sao.' + NCHAR(10) + N'Hỏi nguồn hoa mật ong: Xác nhận vụ quay mật tháng 3–4 và độ sánh, bảo quản nơi râm mát.' + NCHAR(10) + N'Xem quy cách vải sấy: Phân biệt quả sấy nguyên vỏ giòn với long vải tách vỏ bỏ hạt.' + NCHAR(10) + N'Xem nhãn chai rượu: Chỉ chọn sản phẩm đóng chai có nhãn ghi rõ nồng độ, ngày đóng chai của cơ sở Kiên Thành – Kiên Lao.' + NCHAR(10) + N'Đọc hạn dùng: Tuân thủ hướng dẫn đậy kín túi zip hoặc nắp chai sau mỗi lần mở.',
    linked_destinations = 'vuon-vai-luc-ngan,cho-phien-tan-son,ban-bac-hoa,ho-cam-son',
    linked_specialties = 'mat-ong,vai-thieu-say-kho,ruou-men-la-kien-thanh',
    linked_articles = 'bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,chon-dac-san-lam-qua,nhin-lai-quang-ba-mua-vai-2026',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HONEY_AND_PROCESSED';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 05 · Văn hóa ẩm thực bản địa',
    title = N'Ẩm thực dân tộc vùng cao: Xôi ngũ sắc, bánh trứng kiến & chợ phiên',
    subtitle = N'Khám phá nghệ thuật tạo năm sắc thảo mộc tự nhiên trên mâm xôi Tày – Nùng và hương vị béo bùi của bánh trứng kiến (pẻng rày) chỉ có vào cuối xuân tháng 3 âm lịch.',
    cover_image = 'xoi-ngu-sac.webp',
    cover_alt = N'Mâm xôi ngũ sắc năm màu lá rừng tự nhiên của đồng bào vùng cao',
    key_facts = N'Xôi ngũ sắc: Trắng gạo nếp · Tím lá cẩm · Đỏ gấc/lá cơm đỏ · Vàng nghệ/dành dành · Xanh lá giềng' + NCHAR(10) + N'Bánh trứng kiến (pẻng rày): Khai thác trứng kiến non cuối xuân (tháng 3 âm lịch), gói lá vả hấp chín' + NCHAR(10) + N'Không gian trải nghiệm: Chợ phiên Tân Sơn, Bản Bắc Hoa, Sơn Hải & vùng lòng hồ Cấm Sơn',
    deep_dive_title = N'Từ mâm xôi ngày lễ đến miếng bánh trứng kiến cuối xuân',
    deep_dive_body = N'Trong những dịp lễ hội Sloong hao, ngày cưới hỏi hay phiên chợ sáng của đồng bào Nùng, Tày ở Tân Sơn, Sơn Hải, Biên Sơn và Bản Bắc Hoa, mâm xôi ngũ sắc tượng trưng cho ngũ hành hòa hợp. Từng mẻ nếp được ngâm riêng bằng thảo mộc rừng hoàn toàn tự nhiên nên hạt xôi dẻo thơm, tách màu rõ rệt và không phai sang nhau.' + NCHAR(10) + N'' + NCHAR(10) + N'Cuối mùa xuân khoảng tháng 3 âm lịch, khi vào rừng tìm được tổ kiến đen làm tổ trên cành cao, người dân đãi sạch trứng kiến non, phi thơm cùng hành khô, trộn lớp bột gạo nếp dẻo và gói bằng lá vả non để hấp thành bánh trứng kiến (pẻng rày). Khi thưởng thức tại bản hoặc ven hồ Cấm Sơn, bánh cắt vuông nhỏ mang hương vị béo bùi rất riêng của núi rừng Tây Yên Tử.',
    checklist_title = N'4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn',
    checklist_items = N'Chọn dịp lễ & phiên chợ sáng: Xôi ngũ sắc có nhiều ở chợ phiên Tân Sơn (06:00–10:30); bánh trứng kiến cần đi dịp cuối xuân tháng 3 âm lịch.' + NCHAR(10) + N'Hỏi người nấu về thảo mộc tạo màu: Tìm hiểu lá cẩm, lá cơm đỏ hay dành dành tạo nên từng sắc xôi.' + NCHAR(10) + N'Xem thành phần trước khi nếm: Hỏi gia vị đi kèm bánh trứng kiến nếu có người ăn kiêng hoặc dị ứng.' + NCHAR(10) + N'Xin phép trước khi chụp ảnh: Tôn trọng mâm lễ truyền thống và sinh hoạt của bà con tại Bản Bắc Hoa.',
    linked_destinations = 'cho-phien-tan-son,ban-bac-hoa,ho-cam-son,ho-khuon-than',
    linked_specialties = 'xoi-ngu-sac-banh-trung-kien,ruou-men-la-kien-thanh,mi-chu',
    linked_articles = 'ket-hop-hai-vai-voi-ho-cam-son-va-den-ha,chuan-bi-cho-chuyen-di-trong-ngay',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'HIGHLAND_CUISINE';

UPDATE dbo.SpecialtyTopicPages
SET eyebrow = N'Chuyên đề 06 · Chọn mua & Bảo quản',
    title = N'Bí quyết đọc nhãn, chọn đặc sản làm quà và bảo quản đi xa',
    subtitle = N'Hướng dẫn kiểm chứng tem Chỉ dẫn địa lý (00015 vải thiều, 00144 cam Lục Ngạn), Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản và hệ thống chứng nhận OCOP 3–5 sao khi chọn mua đặc sản.',
    cover_image = 'mi-chu-bo.webp',
    cover_alt = N'Những bó Mì gạo Chũ đóng gói có tem nhãn cơ sở sản xuất và chứng nhận OCOP',
    key_facts = N'Chỉ dẫn địa lý Quốc gia: Số 00015 (Vải thiều Lục Ngạn, 2008) & Số 00144 (Cam Lục Ngạn, 02/04/2025)' + NCHAR(10) + N'Chỉ dẫn địa lý Quốc tế: Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản (MAFF) & bảo hộ EU (EVFTA)' + NCHAR(10) + N'Hệ thống OCOP nổi bật: Hồng Xuân 5 sao Quốc gia (vải tươi) · Hằng Hiếu 4 sao (vải sấy, mì) · Hiền Phước 3–4 sao (mì Chũ) · Rượu men lá Kiên Thành 3 sao',
    deep_dive_title = N'Từ tên vùng trồng đến mã QR của từng hợp tác xã OCOP',
    deep_dive_body = N'Khi đứng trước một giỏ đặc sản vùng Chũ – Lục Ngạn, du khách có hai lớp thông tin chuẩn xác để đối chiếu. Thứ nhất là chứng nhận bảo hộ vùng nguồn gốc như Chỉ dẫn địa lý số 00015 (vải thiều), Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản hay Chỉ dẫn địa lý số 00144 mới cấp ngày 02/04/2025 cho cam CS1, cam đường Canh và cam V2.' + NCHAR(10) + N'' + NCHAR(10) + N'Thứ hai là tên chủ thể và phân hạng OCOP ngay trên bao bì từng sản phẩm cụ thể: Vải thiều Lục Ngạn Hồng Xuân OCOP 5 sao cấp Quốc gia (QĐ 2171/QĐ-BNN-VPĐP), Vải thiều sấy khô Hằng Hiếu OCOP 4 sao, Mì Chũ Hiền Phước / Hằng Hiếu OCOP 3–4 sao, Mật ong hoa vải OCOP 3–4 sao và Rượu men lá Kiên Thành OCOP 3 sao. Giữ đầy đủ nhãn mác giúp người nhận quà biết chính xác cách chế biến và bảo quản.',
    checklist_title = N'6 bước kiểm tra trước khi thanh toán và đóng thùng mang về',
    checklist_items = N'Xem tên cơ sở / HTX: Đối chiếu tên đơn vị chịu trách nhiệm in trên bao bì hoặc tem truy xuất QR.' + NCHAR(10) + N'Xác định đúng quy cách: Phân biệt vải tươi (đầu vụ/chính vụ), vải sấy nguyên quả và long vải tách hạt.' + NCHAR(10) + N'Đối chiếu chứng nhận: Tìm tem Chỉ dẫn địa lý (00015, 00144) hoặc phân hạng OCOP 3–5 sao còn nguyên vẹn.' + NCHAR(10) + N'Kiểm tra hạn sử dụng & ngày đóng gói: Đặc biệt quan trọng đối với mì Chũ, mật ong và vải sấy khô.' + NCHAR(10) + N'Đóng gói phù hợp quãng đường: Báo rõ số giờ di chuyển để chọn thùng xốp giữ mát (4–8°C cho vải tươi) hoặc hộp cứng.' + NCHAR(10) + N'Giữ hướng dẫn sử dụng kèm quà: Nhắc người nhận thời gian chần/ngâm mì Chũ hoặc bảo quản trái cây thoáng mát.',
    linked_destinations = 'lang-nghe-mi-chu,vuon-vai-luc-ngan,doi-cam-buoi-tan-moc',
    linked_specialties = 'vai-thieu,mi-chu,mat-ong,cam-luc-ngan,vai-thieu-say-kho',
    linked_articles = 'chon-dac-san-lam-qua,bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa,ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon',
    updated_at = SYSUTCDATETIME()
WHERE topic_key = 'GIFT_AND_QUALITY_GUIDE';

COMMIT TRANSACTION;
GO

GO

/* ========================================================================= */
/* FILE: 33_tour_departures_and_rbac.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 34_customer_portal.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 35_operations_finance_reviews_notifications.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* FILE: 36_tour_locking_system.sql */
/* ========================================================================= */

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

GO

/* ========================================================================= */
/* TAI KHOAN QUAN TRI HE THONG DUY NHAT (ADMIN)                              */
/* ========================================================================= */

IF NOT EXISTS (SELECT 1 FROM dbo.Users WHERE email = 'admin@lucngan.vn')
BEGIN
    INSERT INTO dbo.Users (email, display_name, password_hash, role, is_enabled)
    VALUES ('admin@lucngan.vn', N'Quản trị viên hệ thống', '$2a$10$3NNOR.lg3k2oOU0pw2p8PuZ7OWLEOG4vNqgfvmabe5BVynutiupQW', 'ADMIN', 1);
END
ELSE
BEGIN
    UPDATE dbo.Users
    SET password_hash = '$2a$10$3NNOR.lg3k2oOU0pw2p8PuZ7OWLEOG4vNqgfvmabe5BVynutiupQW',
        role = 'ADMIN',
        is_enabled = 1
    WHERE email = 'admin@lucngan.vn'
      AND (password_hash IS NULL
           OR (password_hash NOT LIKE '$2a$%' AND password_hash NOT LIKE '$2b$%' AND password_hash NOT LIKE '$2y$%'));
END;
GO