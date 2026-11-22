# Nâng cấp vận hành và lộ trình phát triển

## Chạy với Windows Authentication

Với Java x64 và SQL Server cục bộ, mở PowerShell ở thư mục chứa `pom.xml` rồi chạy:

```powershell
.\run-sqlserver-windows.cmd
```

Lần đầu, Maven lấy DLL xác thực JDBC 12.10.2 x64 vào `target/jdbc-auth`. Lệnh mặc định kết nối `localhost:1433`, database `DuLichLucNgan`. Nếu SQL Server của bạn dùng cổng hoặc máy chủ khác, đặt `$env:DB_URL` thành chuỗi JDBC Windows Authentication đúng địa chỉ trước khi chạy. Khi dùng SQL Server Authentication, dùng cấu hình Maven trong README.

## Xử lý yêu cầu tham quan

- Dashboard và danh sách quản trị có bộ lọc **Chờ xác nhận quá ngày** và **Lịch đón khách hôm nay**. Số liệu và bộ lọc dùng ngày Việt Nam.
- Yêu cầu đã quá ngày đi có thể hủy. Yêu cầu đã xác nhận có thể đánh dấu hoàn thành từ ngày tham quan trở đi.
- Trước khi xác nhận, server kiểm tra lại tình trạng công bố của tour hoặc địa điểm. Với tour, server kiểm tra thêm lịch trình, lịch mùa vải và quy mô nhóm. Yêu cầu giữ mã và lịch sử khi các điều kiện thay đổi.
- Trang chi tiết hiển thị thao tác hợp lệ và nguyên nhân khi chưa thể xác nhận. Server kiểm tra lại khi nhận lệnh để xử lý trường hợp quản trị viên mở tab cũ hoặc bị thay đổi dữ liệu giữa hai thao tác.

Bản nâng cấp dùng schema hiện tại. Xem [các tình huống kiểm tra trên SQL Server](BOOKINGS_GUIDE.md).

## Lộ trình quảng bá

| Bước | Hạng mục | Kết quả hoặc tiêu chí hoàn thành |
|---|---|---|
| 1 | Trang chủ và điều hướng | Đã cập nhật. Đưa Mùa vải và Đặc sản vào phần mở đầu, gộp cẩm nang, dành chân trang cho lịch trình tham khảo. |
| 2 | Mùa vải và đặc sản | Mỗi đặc sản có câu chuyện, cách dùng và nội dung liên quan. Nhật ký mùa vải ghi địa điểm và thời điểm của tư liệu. |
| 3 | Liên kết nội dung trong quản trị | Biên tập viên chọn bài, điểm đến, đặc sản và bộ ảnh liên quan khi công bố nội dung. |
| 4 | Giao diện đọc và chia sẻ | Kiểm tra bài và album trên điện thoại, bổ sung tiêu đề, mô tả và ảnh đại diện khi chia sẻ. |
| 5 | Vận hành nội dung | Theo dõi bài được đọc, bộ ảnh được mở và thông tin cần rà soát trước mùa vụ. |

## Hướng mở rộng cho vận hành tour

| Ưu tiên | Hạng mục | Tiêu chí hoàn thành |
|---|---|---|
| 1 | Lịch khởi hành và sức chứa theo tour | Mỗi đợt có ngày, giờ, sức chứa và trạng thái mở/đóng. Xác nhận giữ chỗ trong cùng giao dịch. Hai quản trị viên xác nhận cùng lúc vẫn không vượt sức chứa. Hủy yêu cầu trả lại chỗ. |
| 2 | Tra cứu và đổi lịch | Khách tra cứu bằng mã yêu cầu và thông tin đối chiếu. Khi duyệt đổi lịch, kiểm tra chỗ ở đợt mới và lưu lịch sử trong cùng giao dịch. |
| 3 | Thông báo và nhắc lịch | Gửi thông báo khi xác nhận, đổi lịch hoặc hủy. Lưu lần gửi, thử lại khi lỗi và tránh gửi trùng. |
| 4 | Báo cáo vận hành | Lọc theo ngày, tour và trạng thái. Theo dõi tỉ lệ xác nhận và lấp đầy theo từng đợt. |
| 5 | Triển khai | Kiểm thử với SQL Server, quản lý cấu hình môi trường, sao lưu và thử khôi phục database cùng thư mục ảnh. |
