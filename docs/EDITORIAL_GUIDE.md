# Cẩm nang, thư viện ảnh và trang chủ

## Cẩm nang và thư viện theo chủ đề

Trang **Cẩm nang** hiện theo ba nhóm **Mùa vải chín**, **Cẩm nang du lịch** và **Tin tức**. Trang **Thư viện ảnh** chia thành **Mùa vải chín**, **Phong cảnh** và **Đặc sản**. Mỗi nhóm cho xem trước tối đa ba mục, có liên kết mở danh sách đầy đủ. Tìm kiếm, bộ lọc và phân trang dùng danh sách các mục đã công bố.

Script 16 thêm năm bài và bốn ảnh minh họa vào các bảng hiện tại. Mở một ảnh để xem chú thích, số thứ tự và dùng nút thích hợp hoặc phím trái/phải để xem các ảnh cùng chủ đề đang hiển thị. Phím Escape đóng ảnh và trả tiêu điểm về vị trí ban đầu.

Các bài biên tập trong gói có liên kết gợi ý theo slug đến lịch mùa vải, địa điểm, đặc sản hoặc bộ ảnh. Các liên kết chi tiết được dẫn khi mục tương ứng còn công bố. Phần nguồn dẫn tới tài liệu tham khảo đã dùng cho các bài mới.

## Cập nhật dự án đang chạy

1. Giải nén bản mới. Nếu chuyển sang thư mục chạy mới, giữ thư mục `uploads` hiện tại hoặc cấu hình lại `APP_UPLOAD_DIR` tới nơi đang lưu ảnh.
2. Mở SSMS. Với database `DuLichLucNgan` đã chạy đến script 15, chạy `database/16_editorial_topics.sql`. Với bản cũ hoặc cài mới, chạy các script còn thiếu theo thứ tự trong [README](../README.md).
3. Dừng phiên đang chạy bằng `Ctrl+C` rồi chạy lại bằng PowerShell từ thư mục chứa `pom.xml`, dùng cấu hình SQL Server hiện tại.

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
```

Nếu kết nối bằng Windows Authentication, dùng `.\run-sqlserver-windows.cmd` theo [README](../README.md).

Script 14 tạo bảng bài viết và ảnh. Script 16 nạp thêm nội dung theo slug. Chạy lại script 16 giữ các bản ghi đã chỉnh sửa và đã lưu trữ. Tài khoản chạy ứng dụng cần quyền đọc, thêm và cập nhật trong `dbo.Articles` và `dbo.GalleryImages` để quản trị.

## Khách truy cập

| Đường dẫn | Thao tác |
|---|---|
| `/bai-viet` | Tìm có dấu hoặc không dấu, lọc theo Mùa vải chín, Cẩm nang du lịch hoặc Tin tức, phân trang. |
| `/bai-viet/{slug}` | Đọc bài, xem ảnh bìa, ngày công bố và bài cùng chủ đề nếu có. |
| `/thu-vien` | Lọc ảnh theo Mùa vải chín, Phong cảnh hoặc Đặc sản, xem chú thích, nguồn và mở ảnh lớn. |
| `/` | Đọc bài nổi bật đầu tiên. Các bài còn lại trong nhóm được giới thiệu ở mục Cẩm nang, sau đó là thư viện ảnh. |

Chạy `.\mvnw.cmd spring-boot:run` để xem nội dung mẫu với profile `preview`. Dùng `sqlserver` để thao tác với nội dung trên website.

## Quản trị viên

Đăng nhập tại `/admin/login` bằng tài khoản có vai trò `ADMIN`.

- **Bài viết** `/admin/bai-viet`. Thêm tiêu đề, chủ đề, tóm tắt, nội dung và ảnh bìa. Có thể nhập slug một lần hoặc dùng slug tạo từ tiêu đề. Dùng một dòng trống để tách các đoạn.
- **Thư viện ảnh** `/admin/thu-vien`. Tải JPEG hoặc PNG, chọn chủ đề, nhập chú thích, văn bản thay thế và tên tác giả hoặc nguồn.
- **Trang chủ** `/admin/trang-chu`. Sửa tiêu đề và mô tả phần mở đầu, lưu nháp rồi công bố.
- **Nổi bật**. Bật **Hiển thị nổi bật trên trang chủ** trong biểu mẫu bài viết hoặc ảnh, lưu nháp rồi công bố. Mỗi khối hiện tối đa ba mục, theo số thứ tự tăng dần. Khi chưa chọn bài nổi bật, trang chủ dùng ba bài công bố gần nhất. Khối ảnh chỉ dùng ảnh đã chọn và công bố.
- **Vòng đời**. Khi lưu bản nháp mới cho nội dung đã công bố, bản công khai và ảnh bìa hiện tại tiếp tục hiển thị. Nút **Công bố nội dung đã lưu** áp dụng bản nháp. **Ẩn và lưu trữ** gỡ khỏi trang công khai, giữ nội dung để có thể công bố lại.

Ảnh tải lên mặc định tối đa 5 MB và lưu trong hai thư mục `articles` và `gallery` dưới `APP_UPLOAD_DIR`. Với triển khai trên máy khác, chuyển cả database và thư mục ảnh.

## Các luồng kiểm tra trên SQL Server

1. Tạo bài mới kèm ảnh bìa, lưu nháp. Kiểm tra bài chưa hiện ở `/bai-viet`.
2. Công bố và tìm theo tiêu đề không dấu. Mở bài trực tiếp, kiểm tra slug và văn bản thay thế.
3. Sửa tiêu đề và tải ảnh thay thế. Kiểm tra bản công khai vẫn có tiêu đề và ảnh cũ. Công bố lại và kiểm tra phiên bản mới.
4. Tạo ảnh theo chủ đề, chọn nổi bật rồi công bố. Kiểm tra thẻ ảnh mở được ở thư viện và trang chủ.
5. Lưu trữ bài hoặc ảnh đã công bố. Kiểm tra danh sách, khối trang chủ và liên kết trực tiếp đến nội dung hoặc ảnh đã tải lên. Mở danh sách **Đã lưu trữ** và công bố lại.
6. Mở một bản ghi trong hai tab. Lưu trong tab thứ nhất rồi thử công bố từ tab thứ hai. Trang cần báo dữ liệu đã thay đổi.

## 6 trang thông tin chuyên đề Cẩm nang

- Chạy `database/26_article_info_pages.sql` trên SQL Server (sau khi đã chạy đến script 16) để tạo bảng `dbo.ArticleTopicPages` và nạp sẵn 6 trang thông tin: lịch trình 1 ngày, cuối tuần 2N1Đ, gia đình & nhóm đoàn, cẩm nang 4 mùa, mẹo chụp ảnh & mang quà và tra cứu địa giới – nguồn chính thức.
- Trang công khai nằm tại `/bai-viet/chuyen-de/{slug}`; quản trị viên chỉnh sửa nội dung, thông số nhanh, bảng kiểm, trạng thái công bố và liên kết chéo tại `/admin/bai-viet/chuyen-de`.

## 6 trang thông tin chuyên đề Trang chủ

- Chạy `database/27_home_info_pages.sql` trên SQL Server (sau khi đã chạy đến script 04) để tạo bảng `dbo.HomeTopicPages` và nạp sẵn 6 trang thông tin tổng quan từ Trang chủ: tổng quan vùng đất, hành trình 4 mùa, tâm điểm mùa vải, hệ sinh thái đặc sản – quà tặng, sinh thái – di sản và cung đường tự túc.
- Trang công khai nằm tại `/trang-chu/chuyen-de/{slug}` (`/trang-chu/chuyen-de` chuyển hướng về `/#chuyen-de-trang-chu`); quản trị viên chỉnh sửa nội dung, thông số nhanh, bảng kiểm, trạng thái công bố và liên kết chéo tại `/admin/trang-chu/chuyen-de`.
