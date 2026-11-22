# Cấu trúc dự án

| Vị trí | Trách nhiệm |
|---|---|
| `pom.xml` | Khai báo Java, Spring Boot, Maven và các thư viện. |
| `.mvn/wrapper/`, `mvnw`, `mvnw.cmd` | Tải trình khởi chạy Apache Maven Wrapper và bản Maven đã ghim. |
| `src/main/java/vn/edu/lucngan/controller/` | Khai báo route công khai và truyền mô hình trang cho Thymeleaf. |
| `src/main/java/vn/edu/lucngan/service/` | Đọc nội dung theo profile. `HomePageService` gộp các mục đã xuất bản cho trang chủ từ nội dung và danh mục công khai. |
| `src/main/java/vn/edu/lucngan/entity/`, `repository/`, `dto/` | Ánh xạ `SiteContents`, đọc theo trạng thái và biểu diễn dữ liệu của trang. |
| `src/main/java/vn/edu/lucngan/config/` | Cấu hình Spring Security cho các route. |
| `src/main/resources/templates/` | Layout và template Thymeleaf. |
| `src/main/resources/static/` | CSS, JavaScript và ảnh minh họa. |
| `database/` | Script tạo database, seed và truy vấn mẫu bằng SSMS. |

## Luồng hiện tại

| Route | Controller | Template | Khóa trong SQL Server |
|---|---|---|---|
| `/` | `HomeController.home` | `index.html` | Nội dung `HOME`, `ABOUT`, `SEASON`, `SPECIALTIES`, các mục lịch trình và cẩm nang, địa điểm, đặc sản, tour, bài viết, ảnh nổi bật và 6 trang thông tin trang chủ |
| `/trang-chu/chuyen-de/{slug}` | `HomeController.topic` | `home/topic.html` | 6 trang thông tin chuyên đề tổng quan từ `dbo.HomeTopicPages` |
| `/mua-vai-chin` | `SeasonController.index` | `season/index.html` | `SEASON` và lịch công bố trong `SeasonSchedules` |
| `POST /mua-vai-chin/tu-van` | `SeasonController.inquire` | `season/index.html` | Ghi câu hỏi vào `ContactMessages` khi có SQL Server |
| `/mua-vai-chin/anh/{id}` | `SeasonPhotoController.publicPhoto` | Tệp ảnh | Ảnh tải lên đã công bố |
| `/admin/login` | `SeasonAdminAccountController.login` | `admin/season/login.html` | `Users` |
| `/admin/mua-vai-chin` | `SeasonAdminController.content` | `admin/season/content.html` | `SeasonDrafts`, `SiteContents` |
| `/admin/mua-vai-chin/lich`, `/anh`, `/tu-van` dưới cùng route admin | `SeasonAdminController` | `admin/season/` | Lịch, ảnh và tư vấn |
| `/dac-san` | `SpecialtyController.list` | `specialties/index.html` | `SPECIALTIES` và các mục đã công bố trong bảng `Specialties` |
| `/dac-san/{slug}` | `SpecialtyController.detail` | `specialties/detail.html` | Một đặc sản đã công bố |
| `/dac-san/anh/{slug}` | `SpecialtyPhotoController.publicPhoto` | Tệp ảnh | Ảnh tải lên của đặc sản đã công bố |
| `/admin/dac-san`, `/moi`, `/{id}`, `/{id}/sua` dưới route quản trị đặc sản | `SpecialtyAdminController` | `admin/specialties/` | Danh sách, chi tiết, form và thao tác trạng thái của bảng `Specialties` |
| `/gioi-thieu` | `AboutController.page` | `about/index.html` | `ABOUT`, `ABOUT_LANDSCAPE`, `ABOUT_CULTURE`, `ABOUT_LYCHEE` |
| `/admin/gioi-thieu` | `AboutAdminController.edit` | `admin/about/index.html` | `SeasonDrafts` và `SiteContents` |
| `/dia-diem`, `/dia-diem/{slug}` | `DestinationController` | `destinations/index.html`, `destinations/detail.html` | Địa điểm đã công bố và album |
| `/dia-diem/{slug}/anh/{photoId}`, `/admin/dia-diem/{id}/anh/{photoId}` | `DestinationPhotoController` | Tệp ảnh | Ảnh tải lên đủ điều kiện công khai hoặc ảnh xem trước của Admin |
| `/admin/dia-diem`, `/moi`, `/{id}` dưới route quản trị địa điểm | `DestinationAdminController` | `admin/destinations/` | `Destinations`, `DestinationImages` |
| `/tour`, `/tour/{slug}` | `TourController` | `tours/index.html`, `tours/detail.html` | Tour, album, địa điểm đã công bố và lịch mùa vải |
| `/tour/{slug}/anh/{photoId}`, `/admin/tour/{id}/anh/{photoId}` | `TourPhotoController` | Tệp ảnh | Ảnh công khai theo trạng thái hoặc ảnh xem trước của quản trị viên |
| `/admin/tour`, `/moi`, `/{id}` dưới route quản trị tour | `TourAdminController` | `admin/tours/` | Tour, chặng và ảnh công bố, bản nháp và lựa chọn địa điểm |
| GET và POST `/dang-ky-tham-quan` | `BookingController` | `bookings/form.html` | Lựa chọn đã công bố, lịch mùa vải, `Bookings` và `BookingHistory` |
| `/dang-ky-tham-quan/da-gui` | `BookingController.receipt` | `bookings/receipt.html` | Mã xác nhận |
| `/admin/dang-ky-tham-quan`, `/{id}`, `/{id}/trang-thai`, `/{id}/luu-tru` | `BookingAdminController` | `admin/bookings/` | Yêu cầu, lịch sử và tài khoản xử lý |
| `/admin` | `DashboardController` | `admin/dashboard.html` | Tổng danh mục, hàng chờ, trạng thái, yêu cầu gần đây và tin nhắn mới |
| GET và POST `/lien-he` | `ContactController` | `contact/index.html` | Thông tin công khai và tin nhắn `GENERAL` |
| `/admin/lien-he`, `/{id}`, `/cau-hinh` | `ContactAdminController` | `admin/contact/` | `ContactMessages`, cấu hình `CONTACT_*` trong `SiteContents` |
| `/admin/tai-khoan`, `/moi`, `/{id}`, `/mat-khau` | `AccountManagementController`, `SeasonAdminAccountController` | `admin/accounts/`, `admin/season/password.html` | `Users`, phiên đăng nhập, vai trò và mật khẩu |
| `/bai-viet`, `/bai-viet/{slug}`, `/thu-vien` | `EditorialController` | `editorial/` | Bài viết và ảnh đã công bố |
| `/admin/bai-viet`, `/admin/thu-vien` | `EditorialAdminController` | `admin/editorial/index.html`, `admin/editorial/form.html` | `Articles`, `GalleryImages`, bản nháp và trạng thái |
| `/admin/trang-chu` | `HomeAdminController` | `admin/editorial/home.html` | `SeasonDrafts`, khóa `HOME` trong `SiteContents` |

Các template dùng `fragments/layout.html` cho phần đầu trang, điều hướng và chân trang. Trang chủ, trang mùa vải và thư viện dùng chung `css/gallery.css`, `js/gallery.js` và hộp xem ảnh. Mỗi trang có CSS riêng tương ứng. Trang chủ cần bản ghi `HOME` đã xuất bản.

## Ảnh và nguồn nội dung

Các tệp `vuon-vai.webp`, `doi-ho.webp` và `mi-gao.webp` trong `static/images/` là ảnh minh họa được tạo cho dự án. Ảnh hồ minh họa cảnh quan vùng đồi. Thông tin về Hồ Khuôn Thần và Hồ Cấm Sơn dựa trên giới thiệu của cổng thông tin du lịch địa phương. [Nguồn về điểm đến](https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/du-lich-cong-dong-huong-di-ben-vung-cua-luc-ngan-642.html)

Phần Giới thiệu dùng ảnh minh họa `gioi-thieu-luc-ngan.webp` làm ảnh bìa. Ba mục nội dung có đường dẫn tham khảo ngay dưới bài viết. [Nguồn về làn điệu Sloong hao](https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/luc-ngan-khai-thac-le-hoi-truyen-thong-de-phat-trien-du-lich-725.html) · [Nguồn về làng nghề mì Chũ](https://dulichbacninh.gov.vn/tin-du-lich/bac-ninh-khao-sat-diem-den-du-lich-vung-cay-an-qua-c0d2805.html)

Phần đặc sản giới thiệu mì gạo Chũ và nghề làm mì tại địa phương. [Nguồn về mì Chũ](https://sct.bacninh.gov.vn/news/-/details/197188/mi-gao-chu-san-pham-ac-san-vuon-xa-thi-truong-trong-va-ngoai-nuoc-25299301)

## Bước 5

Xem [hướng dẫn biên tập và kiểm tra](EDITORIAL_GUIDE.md) để quản trị bài viết, thư viện ảnh và các khối nổi bật.
