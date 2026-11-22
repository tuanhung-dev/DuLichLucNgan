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
