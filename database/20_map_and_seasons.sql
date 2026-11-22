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
