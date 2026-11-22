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
