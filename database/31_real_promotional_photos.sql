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
