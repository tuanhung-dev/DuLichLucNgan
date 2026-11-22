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
