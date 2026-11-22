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
