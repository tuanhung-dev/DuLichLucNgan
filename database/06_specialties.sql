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
