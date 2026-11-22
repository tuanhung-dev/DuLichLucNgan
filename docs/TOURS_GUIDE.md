# Tour và lịch mùa vải

## Khởi động

1. Mở `database/11_tours.sql` trong SSMS và chạy sau khi database `DuLichLucNgan` đã có các script đến `10_destinations.sql`. Script tạo danh mục tour, các chặng và album. Hai tour tham khảo được thêm khi có địa điểm tương ứng và slug tour còn thiếu.
2. Mở PowerShell tại thư mục chứa `pom.xml`. Dùng thiết lập kết nối SQL Server hiện có, rồi chạy `.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run`.
3. Mở [danh sách tour](http://localhost:8080/tour) và [quản trị tour](http://localhost:8080/admin/tour). Dùng tài khoản quản trị đã tạo cho Mùa vải.

Profile `preview` có hai tour tham khảo, bộ lọc và album. Tour quanh năm dùng được chức năng kiểm tra ngày và số khách. Tour mùa vải hiển thị trạng thái chờ lịch khi chưa có lịch đã công bố trong SQL Server.

## Biên tập tour

1. Chọn **Thêm tour**. Nhập tên, nội dung, thời lượng tham quan tính theo phút, số khách tối thiểu và giới hạn tối đa nếu có. Đánh dấu **Chỉ tham quan trong lịch mùa vải đã công bố** nếu tour phụ thuộc mùa vải. Giá tham khảo cần có đơn vị và nguồn HTTPS.
2. Lưu nháp, mở **Lịch trình nháp** rồi thêm các chặng. Chọn ngày và thứ tự trong ngày. Ví dụ, đặt thứ tự 10 và 20 để chèn chặng 15 vào giữa. Chặng nghỉ có thể để trống địa điểm. Tour cần có ít nhất một chặng gắn với địa điểm đã công bố.
3. Mở **Album ảnh** để tải JPEG hoặc PNG, nhập mô tả thay thế và chọn ảnh đại diện. Ảnh được lưu ở `uploads/tours/` theo mặc định. Sao lưu thư mục ảnh cùng database.
4. Bấm **Công bố bản nháp đã lưu**. Nội dung, chặng và ảnh được công bố cùng nhau. Khi sửa tour đã hiển thị, trang khách giữ bản công bố trước đến lần công bố tiếp theo. Ảnh bỏ khỏi album nháp có thể chọn lại sau.
5. Dùng **Ẩn về bản nháp** hoặc **Lưu trữ tour** khi cần gỡ khỏi danh mục. Bản lưu trữ có thể khôi phục về nháp. Khi hai phiên cùng sửa một tour, tải lại trang sau khi nhận thông báo xung đột.

## Kiểm tra với dữ liệu thật

| Thao tác | Kết quả cần xem |
|---|---|
| Thêm các chặng theo thứ tự nhập khác thứ tự ngày | Trang chi tiết sắp theo ngày, rồi theo thứ tự trong ngày. |
| Mở tour có cờ theo mùa khi chưa công bố lịch | Hiện **Chờ công bố lịch mùa vải**. |
| Công bố lịch thử có nguồn trong `/admin/mua-vai-chin/lich` | Tour lấy khoảng ngày đã công bố. Ngày đầu và ngày cuối đều được chấp nhận. Ngày quá khứ, ngày ngoài lịch và số khách ngoài giới hạn bị từ chối. |
| Ẩn lịch đã công bố và tải lại tour | Trạng thái chờ lịch trở lại khi hết các kỳ đang diễn ra hoặc sắp tới. |
| Ẩn một địa điểm có trong lịch trình đang công bố | Tour hiện **Đang cập nhật lịch trình**, ẩn chi tiết chặng đó và tạm dừng kiểm tra ngày đi. |
| Đổi địa điểm trong bản nháp rồi công bố | Tour dùng chặng mới. Tour quanh năm có thể lên lịch lại, tour theo mùa vẫn áp dụng lịch đã công bố. |
| Lưu nháp tour đã công bố và tải ảnh mới | Trang khách vẫn thấy lịch trình và album cũ. Công bố để áp dụng bản mới. |

Sau khi kiểm tra ngày đi và số khách, nút **Gửi yêu cầu cho ngày này** đưa thông tin đã chọn sang biểu mẫu. Server kiểm tra lại điều kiện lúc khách gửi. Xem [hướng dẫn đăng ký tham quan](BOOKINGS_GUIDE.md).

Các tour mẫu là lịch trình minh họa. Ảnh minh họa dùng chung tài nguyên cục bộ của các trang Mùa vải và Địa điểm.
