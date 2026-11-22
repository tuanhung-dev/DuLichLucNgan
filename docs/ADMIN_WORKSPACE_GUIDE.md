# Dashboard, Liên hệ và Tài khoản

## Khởi động

1. Nếu database `DuLichLucNgan` đã có script 12, chạy `database/13_admin_workspace.sql` trong SSMS. Với cài mới, chạy theo thứ tự trong README. Script bổ sung cột phân loại tin nhắn, người lưu trữ và phiên bản tài khoản. Tin tư vấn mùa vải cũ giữ nội dung và trạng thái.
2. Mở PowerShell trong thư mục chứa `pom.xml`, dùng cấu hình kết nối SQL Server hiện có rồi chạy `.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run`.
3. Đăng nhập bằng tài khoản admin hiện có. Nếu khởi tạo lần đầu, dùng mục tạo tài khoản trong [hướng dẫn Mùa vải](SEASON_GUIDE.md).

## Màn hình sử dụng

| Màn hình | Thao tác |
|---|---|
| [Dashboard](http://localhost:8080/admin) | Xem số yêu cầu chờ, tổng đăng ký, tin mới, phân bố trạng thái và sáu yêu cầu gần đây. Số liệu lấy từ bảng đã cài. Bấm thẻ hoặc tên trạng thái để mở danh sách đã lọc. |
| [Liên hệ](http://localhost:8080/lien-he) | Khách nhập họ tên, email, tiêu đề và nội dung. Điện thoại là tùy chọn. Sau khi gửi, trang hiển thị thông báo đã tiếp nhận. |
| [Hộp thư](http://localhost:8080/admin/lien-he) | Lọc theo nguồn và trạng thái. Mở tin, đánh dấu đã xử lý hoặc lưu trữ. Tin mới từ Mùa vải và Liên hệ chung nằm trong cùng danh sách. |
| [Thông tin liên hệ](http://localhost:8080/admin/lien-he/cau-hinh) | Điền địa chỉ, email, số điện thoại, Facebook và Zalo muốn công khai. Bỏ trống trường để ẩn. Liên kết mạng xã hội cần dùng HTTPS đến đúng nền tảng. |
| [Tài khoản](http://localhost:8080/admin/tai-khoan) | Thêm tài khoản, đổi tên/email, sửa vai trò, bật hoặc tắt đăng nhập và đặt lại mật khẩu cho tài khoản khác. Tài khoản có vai trò người dùng truy cập khu vực công khai. |
| [Đổi mật khẩu](http://localhost:8080/admin/tai-khoan/mat-khau) | Đổi mật khẩu của chính bạn bằng mật khẩu hiện tại. Đăng nhập lại sau khi đổi. |

Mật khẩu lưu dưới dạng BCrypt, từ 8 ký tự và tối đa 72 byte UTF-8. Phiên quản trị cũ hết hiệu lực ở lần truy cập quản trị kế tiếp nếu mật khẩu, email, vai trò hoặc trạng thái đăng nhập đã đổi.

## Kiểm tra luồng đầy đủ

| Thao tác | Kết quả mong đợi |
|---|---|
| Gửi một yêu cầu tham quan và mở dashboard | Số đang chờ tăng một. Bấm thẻ để mở đúng danh sách PENDING. |
| Xác nhận yêu cầu rồi tải lại dashboard | Số đang chờ giảm một, nhóm Đã xác nhận tăng một và tổng giữ đúng. |
| Gửi một tin Liên hệ và một tin Tư vấn mùa vải | Cả hai có trong hộp thư, mỗi tin có đúng nguồn. Tải lại trang thông báo sau khi gửi Liên hệ vẫn giữ một lượt gửi. |
| Đánh dấu đã xử lý và lưu trữ tin nhắn | Tin chuyển danh sách tương ứng, ghi người và thời điểm thao tác. |
| Lưu thông tin liên hệ hợp lệ rồi thử một URL sai nền tảng | Trang khách hiện cấu hình đã lưu. Form từ chối URL sai và giữ thông tin cũ. |
| Tạo tài khoản người dùng và đăng nhập bằng tài khoản đó | Tài khoản vào trang công khai. Các route quản trị yêu cầu quyền ADMIN. |
| Thử tắt hoặc hạ quyền ADMIN hoạt động cuối cùng | Hệ thống từ chối thay đổi. |
| Với hai ADMIN, đổi vai trò hoặc vô hiệu hóa một tài khoản đang mở phiên quản trị | Truy cập quản trị tiếp theo bằng phiên cũ yêu cầu đăng nhập lại. |

Chạy các ca trên với database thử. Tên email thực của quản trị viên chỉ hiện trong khu vực quản trị, trừ khi bạn chủ động nhập email dùng công khai vào trang cấu hình Liên hệ.
