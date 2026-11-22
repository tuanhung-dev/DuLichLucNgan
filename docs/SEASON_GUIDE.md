# Mùa vải chín

## Xem giao diện

Chạy `preview` rồi mở [trang mùa vải](http://localhost:8080/mua-vai-chin). Chế độ này có vườn cây mẫu, nội dung trồng và thu hoạch, ba trải nghiệm, lịch trình gợi ý, cẩm nang 28 mục, thư viện ảnh và phần hỏi đáp. Biểu mẫu tư vấn, lịch công bố và các thao tác quản trị sử dụng SQL Server.

## Nâng cấp database và khởi động

1. Nếu đã có database `DuLichLucNgan`, chạy `05_season.sql` nếu chưa chạy, sau đó chạy `07_season_editor.sql` bằng SSMS. Với cài mới, làm theo thứ tự script trong README.
2. Dùng PowerShell tại thư mục có `pom.xml`. Đặt `DB_URL`, `DB_USERNAME` và `DB_PASSWORD` như trong README. Với database chưa có quản trị viên, chọn email của bạn và đặt mật khẩu khi được hỏi.

```powershell
$env:APP_ADMIN_EMAIL = "admin@example.com"
$seasonAdminCredential = Get-Credential -UserName $env:APP_ADMIN_EMAIL -Message "Đặt mật khẩu quản trị"
$env:APP_ADMIN_PASSWORD = $seasonAdminCredential.GetNetworkCredential().Password
.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
```

Dùng tài khoản đầu tiên khi thấy log `Initial admin account created.` Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte. Khi tài khoản đã được tạo, đăng nhập bằng mật khẩu hiện hành. Sau khi dừng ứng dụng, có thể xóa biến mật khẩu bằng `Remove-Item Env:APP_ADMIN_PASSWORD`.

Tài khoản chạy ứng dụng cần đọc `SiteContents`, `Users`, `SeasonDrafts`, `SeasonSchedules`, `SeasonImages` và `ContactMessages`. Các thao tác quản trị dùng quyền thêm và cập nhật trên các bảng liên quan, cùng quyền xóa dòng bản nháp trên `SeasonDrafts` khi công bố. Tài khoản dùng để chạy script cần quyền tạo hoặc sửa bảng.

## Nạp dữ liệu Cẩm nang mùa vải

Với database đã chạy các script đến 14, mở và chạy `database/15_season_guide.sql` trong SSMS. Script bổ sung các mục còn thiếu vào `SiteContents`, giữ nội dung đã công bố, đã lưu trữ và bản nháp đang chỉnh sửa khi chạy lại. Tài khoản thực thi script cần đọc `SiteContents`, `SeasonDrafts` và thêm bản ghi vào `SiteContents`.

Cẩm nang có sáu nhóm gồm mùa vụ, vùng vải, ghé nhà vườn, điểm dừng kết hợp, mua vải làm quà và niên vụ 2026. Mỗi nhóm có các liên kết tham khảo trên trang. Các mốc dự kiến và số liệu của năm 2026 nằm trong nhóm **Nhìn lại mùa vải 2026**. Phần **Khi nào nên đi?** của trang vẫn đọc lịch được công bố qua mục **Lịch mùa vải**.

## Quản trị trên website

Mở [Quản trị mùa vải](http://localhost:8080/admin/mua-vai-chin). Website chuyển đến trang đăng nhập nếu phiên chưa xác thực.

| Mục | Luồng sử dụng |
|---|---|
| Nội dung | Chọn một mục trong nhóm **Nội dung chính** hoặc chọn theo chủ đề cẩm nang. Sửa rồi chọn **Lưu bản nháp**. Kiểm tra bản đang hiển thị và chọn **Công bố bản nháp đã lưu** để cập nhật khách truy cập. |
| Lịch mùa vải | Nhập ngày bắt đầu, ngày kết thúc và đường dẫn HTTPS của nguồn công bố. Lưu lịch nháp rồi bấm **Công bố**. Khi sửa lịch đang hiển thị, nút lưu chuyển lịch về nháp để kiểm tra lại. |
| Thư viện và ảnh bìa | Chọn JPEG/PNG, điền chú thích và mô tả thay thế, đánh dấu ảnh minh họa nếu phù hợp. Sau khi tải nháp, xem ảnh, công bố, chọn làm ảnh bìa hoặc lưu trữ để ẩn. |
| Câu hỏi tư vấn | Khách gửi câu hỏi tại `/mua-vai-chin#hoi-tu-van`. Quản trị viên xem danh sách, xác nhận đã xử lý hoặc lưu trữ. Phản hồi thực hiện thủ công theo thông tin khách nhập. |
| Đổi mật khẩu | Nhập mật khẩu hiện tại và xác nhận mật khẩu mới. Sau khi đổi, đăng nhập lại với mật khẩu mới. |

Trang chủ và trang Mùa vải chín dùng cùng nguồn lịch công bố theo giờ Việt Nam. Nếu chưa có lịch còn hiệu lực, cả hai trang hiển thị **Lịch mùa vải đang được cập nhật**. Trang Mùa vải chín có liên kết đến nguồn của lịch đang hiển thị.

Mục **Ghé đâu vào mùa vải?** lấy tối đa ba địa điểm đã công bố thuộc nhóm **Vườn cây**. Có thể thêm hoặc chỉnh sửa địa điểm ở mục **Quản trị địa điểm**. Khối **Đặc sản mang về** hiện khi trang Đặc sản đã công bố.

Ảnh mới lưu ngoài mã nguồn trong `uploads/season/` mặc định. Đặt `APP_UPLOAD_DIR` để đổi thư mục gốc và giữ thư mục này khi chuyển bản dự án. Mặc định tệp tối đa 5 MB và tổng request tối đa 6 MB. Hai giới hạn có thể cấu hình qua `APP_UPLOAD_MAX_SIZE` và `APP_UPLOAD_MAX_REQUEST_SIZE`. Khi sao lưu, giữ cả database và thư mục ảnh.

## Kiểm tra sau khi chạy

1. Mở trang công khai trước và sau khi lưu bản nháp. Kiểm tra thay đổi chỉ xuất hiện sau công bố.
2. Tạo một lịch lấy từ nguồn thật rồi công bố. Kiểm tra khoảng ngày và trạng thái trùng nhau trên Trang chủ và trang Mùa vải chín, cùng đường dẫn nguồn ở trang Mùa vải chín. Ẩn lịch để kiểm tra thông báo đang cập nhật ở cả hai nơi.
3. Tải một ảnh hợp lệ, xem bản nháp trong quản trị, rồi công bố và chọn làm bìa. Thử tệp sai định dạng và thử lưu trữ ảnh để xác nhận đường dẫn ảnh tải lên chuyển sang 404 trên trang khách.
4. Gửi một câu hỏi hợp lệ. Tải lại trang xác nhận và kiểm tra danh sách quản trị chỉ có một bản ghi. Thử gửi thiếu email để thấy lỗi cạnh trường.
5. Dùng cửa sổ ẩn danh mở đường dẫn admin. Thử trang công khai ở 360 px, 768 px và 1440 px, kiểm tra các nút **Xem lịch mùa vải** và **Tìm điểm ghé vườn**, rồi chọn ảnh bằng bàn phím và đóng bằng Escape.

## Nguồn nội dung và ảnh

Tham khảo cách chăm sóc vườn và hoạt động trải nghiệm tại địa phương. [Hội Nông dân tỉnh Bắc Ninh](https://hoinongdan.bacninh.gov.vn/18903-nha-vuon-luc-ngan-cham-soc-vai-thieu-theo-quy-trinh-an-toan-sinh-hoc.html) · [Cổng thông tin du lịch địa phương](https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/mua-du-lich-tren-vuong-quoc-vai-thieu-781.html)

`vuon-vai.webp`, `thu-hoach-vai.webp` và `ro-vai.webp` là ảnh minh họa được tạo cho dự án.
