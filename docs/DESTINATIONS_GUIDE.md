# Địa điểm du lịch

## Mở module

1. Dùng SSMS mở và chạy `database/10_destinations.sql` trên SQL Server đang chứa database DuLichLucNgan. Cài mới thì chạy theo thứ tự các script trong README. Script 10 giữ bản ghi địa điểm đã có, kể cả bản lưu trữ và tùy chọn album.
2. Mở PowerShell tại thư mục chứa `pom.xml`. Dùng cấu hình kết nối SQL Server hiện tại rồi chạy `.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run`. Xem phần kết nối trong README nếu cần cấu hình Windows Authentication.
3. Mở [Địa điểm](http://localhost:8080/dia-diem) và [Quản trị địa điểm](http://localhost:8080/admin/dia-diem). Quản trị dùng chung tài khoản của module Mùa vải. Với database mới, xem [hướng dẫn tạo tài khoản](SEASON_GUIDE.md).

Profile `preview` có bốn địa điểm để xem giao diện và bộ lọc. Profile `sqlserver` đọc danh mục, album và thẻ Trang chủ từ database.

## Tạo và công bố một địa điểm

1. Chọn **Thêm địa điểm**, điền tên, nhóm, khu vực và mô tả. Để trống đường dẫn để tạo slug từ tên. Dùng địa chỉ và liên kết Google Maps đã xác minh nếu có. Chọn **Nổi bật trên trang chủ** nếu muốn đưa địa điểm vào khối nổi bật.
2. Bấm **Lưu bản nháp**, mở **Album ảnh** và thêm JPEG hoặc PNG. Nhập mô tả thay thế và đánh dấu ảnh minh họa khi phù hợp. Ảnh đại diện mặc định là ảnh được chọn có thứ tự nhỏ nhất. Có thể chỉ định ảnh khác với **Chọn làm ảnh đại diện**.
3. Chọn **Công bố bản nháp đã lưu**. Trang chi tiết và Trang chủ lấy cùng tiêu đề, mô tả ngắn và ảnh đại diện. Trang chủ chọn tối đa ba địa điểm nổi bật theo thứ tự ưu tiên.
4. Khi sửa lại, lưu bản nháp nội dung hoặc chọn album mới rồi kiểm tra trang khách. Khách thấy bản cũ cho đến khi công bố. **Ẩn về bản nháp** gỡ khỏi trang khách ngay. **Lưu trữ** giữ dữ liệu để tra cứu, rồi có thể khôi phục về nháp.
5. Nếu admin nhận báo xung đột, tải lại trang và đối chiếu bản mới nhất trước khi sửa tiếp.

Ảnh tải lên lưu trong `uploads/destinations/` theo mặc định. Sao lưu thư mục tải lên cùng database. Ảnh đã bỏ khỏi album vẫn có bản ghi để admin có thể chọn lại.

## Kiểm tra với SQL Server

| Thao tác | Kết quả mong đợi |
|---|---|
| Tạo nháp có đánh dấu nổi bật rồi thêm ảnh | URL chi tiết và URL ảnh công khai trả 404, ảnh mở được từ trang quản trị. |
| Công bố tải lại danh sách, chi tiết và Trang chủ | Cả ba màn hình hiển thị nội dung đã công bố và Trang chủ dùng ảnh đại diện mới. |
| Sửa tiêu đề, thêm ảnh và chọn làm ảnh đại diện | Trang khách vẫn hiện bản trước. Sau khi công bố, các màn hình cập nhật cùng bản mới. Đường dẫn slug giữ nguyên. |
| Bỏ ảnh khỏi album rồi công bố | Ảnh biến mất khỏi album. URL ảnh đã tải lên trả 404. |
| Ẩn địa điểm | Thẻ biến mất khỏi Trang chủ và danh sách. URL chi tiết và ảnh tải lên trả 404. |
| Mở hai tab admin thao tác trên cùng bản ghi | Tab có revision cũ nhận thông báo tải lại. |
| Chạy lại script 10 sau khi đổi dữ liệu | Giữ nguyên bản ghi, trạng thái và album đã sửa. |

Các ảnh mẫu trong dự án là ảnh minh họa. Thông tin đã đối chiếu với cổng du lịch địa phương. [Hồ và vườn cây](https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html) · [Nhà vườn](https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/nha-vuon-hut-khach-tham-quan-1027.html) · [Làng nghề mì Chũ](https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html)

## 6 trang thông tin chuyên đề Địa điểm

- Chạy `database/25_destination_info_pages.sql` trên SQL Server (sau khi đã chạy đến script 20) để tạo bảng `dbo.DestinationTopicPages` và nạp sẵn 6 trang thông tin: hồ nước & sinh thái, vườn cây 4 mùa, làng nghề mì Chũ Thủ Dương, di tích Đền Hả – Chùa Am Vãi, chợ phiên vùng cao Tân Sơn và cung đường & di chuyển.
- Trang công khai nằm tại `/dia-diem/chuyen-de/{slug}` (kèm bản đồ tương tác cho các điểm trong chuyên đề); quản trị viên chỉnh sửa nội dung, thông số nhanh, bảng kiểm, trạng thái công bố và liên kết chéo tại `/admin/dia-diem/chuyen-de`.
