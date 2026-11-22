# Database DuLichLucNgan

## Bảng dbo.SiteContents

| Cột | Kiểu | Ý nghĩa |
|---|---|---|
| `content_key` | `VARCHAR(32)` | Khóa chính. `HOME`, `SEASON`, `SPECIALTIES` và `ABOUT` là bốn mục cơ bản. Các tiền tố `HOME_` và `ABOUT_` xác định các mục bổ sung trên trang chủ và trang Giới thiệu. |
| `title` | `NVARCHAR(160)` | Tiêu đề tiếng Việt. |
| `description` | `NVARCHAR(800)` | Mô tả tiếng Việt. |
| `status` | `VARCHAR(16)` | `DRAFT`, `PUBLISHED` hoặc `ARCHIVED`. Route công khai chỉ đọc `PUBLISHED`. |
| `created_at`, `updated_at` | `DATETIME2(3)` | Thời điểm UTC. Luồng công bố và chỉnh sửa cập nhật `updated_at`. |

`SiteContent` ánh xạ sang `dbo.SiteContents`. `SiteContentRepository` truy vấn bằng khóa trang và trạng thái. Profile `sqlserver` dùng `ddl-auto=validate`, vì vậy cần chạy script SQL trước khi khởi động.

Với database mới, chạy `01_create_database.sql` → `02_seed_data.sql` → `04_homepage_content.sql`. Với database đã có bảng `SiteContents`, chạy riêng `04_homepage_content.sql`. Script chỉ chèn các khóa còn thiếu. File `03_sample_queries.sql` dùng để kiểm tra các nội dung đã xuất bản.

| Nhóm trang chủ | Khóa nạp từ `04_homepage_content.sql` |
|---|---|
| Điểm đến trong dữ liệu trang chủ cũ | `HOME_KHUON_THAN`, `HOME_CAM_SON`. Script 10 lấy tiêu đề, mô tả và trạng thái của các khóa này khi tạo địa điểm mẫu lần đầu. |
| Đặc sản trong dữ liệu trang chủ cũ | `HOME_LYCHEE`, `HOME_MI_CHU`. Khối nổi bật hiện đọc từ `Specialties`. |
| Lịch trình | `HOME_HALF_DAY`, `HOME_FULL_DAY` |
| Cẩm nang | `HOME_GUIDE_ORCHARD`, `HOME_GUIDE_GIFTS` |

## Trang mùa vải

`05_season.sql` bổ sung `SeasonSchedules` với ngày bắt đầu, ngày kết thúc, nguồn và trạng thái công bố. `ContactMessages` lưu câu hỏi tư vấn mới ở trạng thái `NEW`. Hai bảng được truy cập bằng JDBC theo cấu hình SQL Server. Xem [hướng dẫn dữ liệu mùa vải](SEASON_GUIDE.md).

`07_season_editor.sql` bổ sung:

- `Users` lưu tài khoản theo email và mật khẩu băm. `ContactMessages.processed_by` trỏ đến người xử lý.
- `SeasonDrafts` lưu từng mục nháp của Mùa vải chín và Giới thiệu. `SiteContentEditor` ghi nội dung công bố vào `SiteContents` và xóa dòng nháp trong cùng giao dịch.
- `SeasonImages` lưu thông tin ảnh, trạng thái, thứ tự và cờ ảnh bìa. Ảnh tải lên nằm trong thư mục cấu hình, kèm bản ghi metadata. Chỉ ảnh công bố được dùng ở trang khách.

## Trang Giới thiệu

`09_about_content.sql` bổ sung những khóa còn thiếu trong `SiteContents`. Nội dung đã có và trạng thái hiện tại được giữ nguyên. Trang công khai đọc các mục `PUBLISHED`.

| Mục chỉnh sửa | Khóa |
|---|---|
| Giới thiệu mở đầu | `ABOUT` |
| Vùng đất và cảnh quan | `ABOUT_LANDSCAPE` |
| Văn hóa và làng nghề | `ABOUT_CULTURE` |
| Vai trò của cây vải | `ABOUT_LYCHEE` |

Quản trị dùng chung bảng nháp và tài khoản từ `07_season_editor.sql`. Ảnh và đường dẫn tham khảo của mỗi mục được cấu hình trong `AboutSection`.

## Danh mục đặc sản

`06_specialties.sql` tạo bảng `Specialties` và thêm các món còn thiếu theo slug. Danh mục dùng các cột nội dung, ảnh, nguồn, nhóm và trạng thái. Giá tham khảo chỉ hiển thị khi đủ số tiền, đơn vị và nguồn HTTPS. Xem [hướng dẫn dữ liệu đặc sản](SPECIALTIES_GUIDE.md).

`08_specialty_admin.sql` bổ sung `image_key` cho tệp ảnh ngoài JAR, `is_featured` cho vị trí nổi bật trên trang chủ và `revision` để phát hiện chỉnh sửa trùng. Món mới có trạng thái `DRAFT`. Các truy vấn công khai chỉ dùng `PUBLISHED`. `ARCHIVED` là trạng thái lưu trữ để giữ dữ liệu và lịch sử chỉnh sửa.

## Địa điểm và album

`10_destinations.sql` tạo quan hệ một địa điểm với nhiều ảnh qua `DestinationImages.destination_id`. Slug duy nhất dùng cho liên kết công khai. Các khóa ngoại ảnh đại diện yêu cầu ảnh thuộc đúng địa điểm.

| Bảng | Dữ liệu biên tập và công bố |
|---|---|
| `Destinations` | Nội dung đã lưu gồm tiêu đề, nhóm, khu vực, mô tả, nguồn, bản đồ và vị trí nổi bật. `draft_content` chứa thay đổi đang chờ công bố. `cover_photo_id` là ảnh đại diện công khai, `draft_cover_id` là lựa chọn nháp. |
| `DestinationImages` | Khóa ảnh, chữ thay thế, chú thích và thứ tự. `selected` là lựa chọn trong album nháp, `published` xác định ảnh thuộc album công khai khi địa điểm có trạng thái `PUBLISHED`. |

`DestinationEditor` khóa hàng địa điểm và kiểm tra `revision` khi lưu, đổi trạng thái hoặc sửa album. Công bố chuyển nội dung nháp, ảnh đại diện và trạng thái ảnh trong một giao dịch. Ẩn chuyển địa điểm về `DRAFT`. Lưu trữ chuyển sang `ARCHIVED` để có thể khôi phục về nháp.

Chỉ mục danh mục hỗ trợ lọc, thứ tự và danh sách nổi bật. Truy vấn ảnh công khai kiểm tra đồng thời slug, ID ảnh và trạng thái. Tệp tải lên nằm trong `APP_UPLOAD_DIR/destinations`. Xem [hướng dẫn địa điểm](DESTINATIONS_GUIDE.md).

## Tour, lịch trình và lịch mùa vải

`11_tours.sql` thêm ba bảng. Các tour mẫu được chèn khi slug tương ứng còn thiếu.

| Bảng | Dữ liệu và quan hệ |
|---|---|
| `Tours` | Slug duy nhất, nội dung, số phút tham quan, số khách tối thiểu và tối đa, cờ theo mùa vải, giá tham khảo, trạng thái và revision. `draft_content` giữ nội dung cùng các chặng đang chờ công bố. |
| `TourItineraryItems` | Chặng đã công bố, ngày, thứ tự và khóa ngoại tùy chọn tới `Destinations`. Mỗi cặp ngày và thứ tự duy nhất trong một tour. |
| `TourImages` | Album với thứ tự, mô tả ảnh và hai cờ lựa chọn nháp, công bố. Ảnh đại diện phải thuộc đúng tour. |

Công bố áp dụng nội dung, các chặng và album trong một giao dịch. `TourAvailability` đọc nguồn lịch dùng chung từ `SeasonSchedules`. Tour theo mùa kiểm tra điều kiện `starts_on <= ngày đi <= ends_on` trên lịch đã công bố. Khi một địa điểm chuyển về nháp hoặc lưu trữ, tour vẫn xem được nhưng chặng bị ẩn và trạng thái chuyển sang **Đang cập nhật lịch trình**. Tệp ảnh lưu trong `APP_UPLOAD_DIR/tours`. Xem [hướng dẫn tour](TOURS_GUIDE.md).

## Đăng ký tham quan

| Bảng | Dữ liệu và quan hệ |
|---|---|
| `Bookings` | Họ tên, điện thoại, email tùy chọn, ngày đi, số người, ghi chú, mã yêu cầu, mã biểu mẫu duy nhất, khóa ngoại tour hoặc địa điểm, tên lựa chọn tại lúc gửi, trạng thái, revision và thông tin lưu trữ. |
| `BookingHistory` | Nhiều sự kiện thuộc một yêu cầu, giữ trạng thái trước và sau, thời điểm UTC, ID và email tài khoản xử lý, ghi chú. |

Tour và địa điểm liên kết qua khóa chính. Ràng buộc cho phép tối đa một khóa ngoại có giá trị. Tư vấn chung để trống cả hai khóa. Trang thông báo công khai chỉ đọc sự tồn tại của mã yêu cầu.

Giao dịch gửi khóa mã biểu mẫu, kiểm tra lại lựa chọn đã công bố, sau đó ghi yêu cầu và sự kiện tiếp nhận. Một lượt gửi lại cùng mã biểu mẫu trả mã yêu cầu hiện có. Trạng thái mới là `PENDING`. Admin có thể đi từ `PENDING` đến `CONFIRMED`, sau đó đến `COMPLETED`. `CANCELLED` dùng từ `PENDING` hoặc `CONFIRMED`. `archived_at` xác định yêu cầu đã lưu trữ ở trạng thái kết thúc.

Thay đổi quản trị kiểm tra revision, cập nhật bản ghi và ghi lịch sử trong cùng giao dịch. Khóa ngoại giữ liên kết với tour hoặc địa điểm đã ẩn để yêu cầu cũ vẫn tra cứu được. Xem [hướng dẫn đăng ký tham quan](BOOKINGS_GUIDE.md).

## Dashboard, hộp thư và tài khoản

`13_admin_workspace.sql` nâng cấp các bảng hiện có.

| Bảng | Phần bổ sung |
|---|---|
| `ContactMessages` | `source_type` phân biệt `SEASON` và `GENERAL`. `archived_by` giữ ID tài khoản thực hiện lưu trữ. Chỉ mục hộp thư hỗ trợ lọc trạng thái và nguồn. |
| `Users` | `revision` để kiểm tra lần sửa cũ. `auth_version` thay đổi khi đổi email, mật khẩu, vai trò hoặc trạng thái hoạt động. |
| `SiteContents` | Các khóa `CONTACT_ADDRESS`, `CONTACT_PHONE`, `CONTACT_EMAIL`, `CONTACT_FACEBOOK`, `CONTACT_ZALO` được lưu từ trang cấu hình liên hệ. |

Mỗi lần sửa tài khoản quản trị khóa tập quản trị viên đang hoạt động trước khi kiểm tra số còn lại và cập nhật. Phiên quản trị đối chiếu trạng thái và phiên bản truy cập với database. Dashboard tổng hợp trạng thái và số đã lưu trữ từ `Bookings`, tin mới từ `ContactMessages`, số nội dung từ các bảng đã cài. Xem [hướng dẫn quản trị](ADMIN_WORKSPACE_GUIDE.md).

## Bài viết và thư viện ảnh

`14_editorial_content.sql` thêm `Articles` và `GalleryImages`. Các bảng dùng chung nhóm cột nội dung, chủ đề, nguồn và mô tả ảnh, thứ tự, trạng thái, thời điểm UTC và `revision`. Bài viết dùng `slug` duy nhất và nội dung văn bản trong `body`.

`draft_payload` lưu bản chỉnh sửa đang chờ công bố. Cập nhật nháp, công bố và lưu trữ chỉ ghi khi `revision` trùng với phiên đang sửa. Công bố cập nhật các cột công khai và xóa nháp trong cùng một lệnh SQL. Truy vấn công khai chỉ chọn hàng `PUBLISHED` và bỏ qua trường nháp. Tệp cũ được dọn sau khi không còn được bản công khai hoặc bản nháp sử dụng.

Ảnh minh họa có tên tệp tĩnh. Ảnh tải lên dùng khóa lưu trữ trong `APP_UPLOAD_DIR/articles` hoặc `APP_UPLOAD_DIR/gallery`. Các thao tác trên tiêu đề và mô tả phần mở đầu trang chủ dùng khóa `HOME` trong `SiteContents` và `SeasonDrafts`. Xem [hướng dẫn biên tập](EDITORIAL_GUIDE.md).
