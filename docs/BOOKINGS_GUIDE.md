# Đăng ký tham quan

## Khởi động

1. Mở `database/12_bookings.sql` trong SSMS và chạy sau khi database `DuLichLucNgan` đã cài các script đến `11_tours.sql`. Script tạo bảng `Bookings` và `BookingHistory`.
2. Mở PowerShell ở thư mục có `pom.xml`, dùng cấu hình SQL Server hiện tại rồi chạy `.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run`.
3. Mở [biểu mẫu đăng ký](http://localhost:8080/dang-ky-tham-quan) hoặc chọn **Xem lịch trình tham khảo** ở chân trang, mở một tour rồi chọn **Gửi yêu cầu tham quan** bên dưới các chặng. Profile `preview` hiển thị giao diện với dữ liệu mẫu. Profile `sqlserver` xử lý gửi và lưu yêu cầu.
4. Quản trị mở [danh sách yêu cầu](http://localhost:8080/admin/dang-ky-tham-quan) và đăng nhập bằng tài khoản admin hiện có.

## Gửi và xử lý yêu cầu

- Từ trang Tour, khách có thể bấm **Gửi yêu cầu tham quan** để điền sẵn tour. Khi kết quả kiểm tra ngày đi hợp lệ, nút **Gửi yêu cầu cho ngày này** mang theo cả ngày và số người.
- Từ trang Địa điểm, khách có thể xem các lịch trình đi qua địa điểm đó. Trong biểu mẫu, khách có thể chọn tour, địa điểm hoặc **Tư vấn chung**. Đường dẫn có tham số `diaDiem` điền sẵn địa điểm. Khách điền họ tên, điện thoại, ngày đi và số người. Email và ghi chú là tùy chọn.
- Server kiểm tra lại ngày theo giờ Việt Nam, số người, trạng thái công bố, các điểm dừng và lịch mùa vải của tour. Kết quả hợp lệ được lưu **Chờ xác nhận**. Trang thông báo hiển thị mã yêu cầu để đối chiếu khi được liên hệ.
- Admin tìm theo tên, điện thoại hoặc mã yêu cầu, lọc theo trạng thái và khoảng ngày đi, xem chi tiết và ghi chú. Tên tour hoặc địa điểm lúc gửi được lưu lại để tra cứu khi nội dung đổi tên hoặc bị ẩn.

| Trạng thái | Thao tác tiếp theo |
|---|---|
| Chờ xác nhận | Xác nhận đến hết ngày đi nếu điều kiện hiện tại vẫn hợp lệ. Có thể hủy cả yêu cầu đã qua ngày đi. |
| Đã xác nhận | Đánh dấu hoàn thành từ ngày đi hoặc hủy. |
| Hoàn thành, Đã hủy | Xem hoặc lưu trữ. |

Dashboard và danh sách quản trị có bộ lọc nhanh cho yêu cầu chờ xác nhận quá ngày và lịch đã xác nhận hôm nay. Khi xác nhận, server kiểm tra lại tour hoặc địa điểm có công bố, lịch trình, lịch mùa vải và giới hạn số người áp dụng. Admin có thể ghi lý do hoặc ghi chú cho từng thao tác. Bản lưu trữ chuyển sang tab **Đã lưu trữ**. Lịch sử ghi trạng thái, thời điểm theo giờ Việt Nam và tài khoản xử lý.

## Kiểm tra với SQL Server

| Thử | Kết quả cần xem |
|---|---|
| Gửi từ một tour đang nhận yêu cầu | Trang thông báo có mã; trong admin có đúng tour, ngày, số người và trạng thái Chờ xác nhận. |
| Tải lại trang thông báo hoặc gửi lại cùng mã biểu mẫu | Mã yêu cầu giữ nguyên và SQL Server chỉ có một bản ghi cho lượt gửi đó. |
| Ngày quá khứ, số người bằng 0, tour theo mùa với ngày ngoài lịch hoặc vượt số người | Giữ dữ liệu đã nhập và hiển thị lỗi ở trường tương ứng. |
| Mở biểu mẫu rồi ẩn tour, địa điểm hoặc một điểm dừng của tour | Server từ chối lượt gửi mới. Admin vẫn mở được yêu cầu đã lưu trước đó. |
| Mở hai tab cùng một yêu cầu, cập nhật ở tab thứ nhất rồi thao tác ở tab thứ hai | Tab thứ hai nhận thông báo trạng thái đã thay đổi. Không ghi thêm lịch sử từ thao tác cũ. |
| Ẩn tour hoặc chuyển lịch mùa vải sau khi có yêu cầu | Chi tiết giải thích vì sao chưa thể xác nhận. Gửi thao tác từ một tab cũ cũng bị từ chối. |
| Yêu cầu chờ xử lý đã qua ngày đi | Xuất hiện ở bộ lọc quá ngày, chỉ có thao tác hủy. |
| Xác nhận, hoàn thành rồi lưu trữ một yêu cầu | Có thể đánh dấu hoàn thành từ ngày đi. Các thao tác thành công xuất hiện trong lịch sử; bản ghi chuyển sang tab Đã lưu trữ. |
| Mở trang chi tiết admin từ trình duyệt chưa đăng nhập | Hệ thống chuyển tới đăng nhập. Thông báo gửi thành công công khai chỉ hiển thị mã yêu cầu. |

Kiểm tra các mốc bằng database thử. Giữ database và thư mục ảnh khi cập nhật mã nguồn.
