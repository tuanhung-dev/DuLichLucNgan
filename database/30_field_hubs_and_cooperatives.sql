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
