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
