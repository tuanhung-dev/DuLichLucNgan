# DuLichLucNgan

Dự án **Xây dựng website quảng bá du lịch mùa vải chín và đặc sản Lục Ngạn**. Mã nguồn dùng Java 17, Spring Boot 3.5, Thymeleaf, Spring Data JPA, Spring Security, Microsoft SQL Server, Bootstrap 5 và Font Awesome.

## 1. Mở giao diện trên Windows

Để xem ngay bản giao diện mới, giải nén toàn bộ ZIP và nhấp đúp `run-preview-windows.cmd` trên máy có Java 17 trở lên. Mở [localhost:8080](http://localhost:8080/) sau khi ứng dụng khởi động. Tệp JAR đi kèm đã có các template, CSS và JavaScript mới. Nhấn `Ctrl+C` trong cửa sổ chạy để dừng.

Muốn chỉnh sửa và biên dịch lại từ mã nguồn, dùng Maven Wrapper theo các bước dưới đây.

Cài JDK 17 trở lên, giải nén và mở thư mục `DuLichLucNgan` chứa `pom.xml` trong IntelliJ IDEA hoặc VS Code. Tại PowerShell mở trong thư mục này, chạy:

```powershell
java -version
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

Mở [localhost:8080](http://localhost:8080/). Lần chạy đầu cần truy cập Maven Central để Maven Wrapper tải Maven và thư viện. Nếu máy đã cài Maven, dùng `mvn clean verify` và `mvn spring-boot:run`. Trên Linux/macOS, dùng `./mvnw clean verify` và `./mvnw spring-boot:run`.

Mặc định, Spring dùng profile **preview** với nội dung mẫu ngay trong mã nguồn. Bạn có thể xem cả biểu mẫu tham quan. Dùng profile `sqlserver` để gửi yêu cầu và mở các module quản trị. Để đổi cổng, đặt `SERVER_PORT` trước khi chạy.

## 2. Chạy với SQL Server

1. Với database `DuLichLucNgan` đã chạy đến script 16, chạy thêm `database/17_rich_specialties.sql`, `database/18_rich_destinations.sql`, `database/19_cross_linking.sql`, `database/20_map_and_seasons.sql`, `database/21_rich_season_content.sql`, `database/22_rich_specialties_content.sql` và `database/23_season_info_pages.sql` trong SSMS để mở rộng hồ sơ chuyên sâu cho đặc sản, cảnh quan/di tích, liên kết chéo toàn trang, tọa độ bản đồ, 6 trang thông tin chuyên đề mùa vải chín (kèm quản trị `/admin/mua-vai-chin/chuyen-de`) và nội dung chi tiết cho trang mùa vải chín, đặc sản & giới thiệu. Với database cũ hơn, chạy các script nâng cấp còn thiếu theo thứ tự.
2. Nếu cài mới, chạy lần lượt `01_create_database.sql`, `02_seed_data.sql`, `04_homepage_content.sql`, `05_season.sql`, `06_specialties.sql`, `07_season_editor.sql`, `08_specialty_admin.sql`, `09_about_content.sql`, `10_destinations.sql`, `11_tours.sql`, `12_bookings.sql`, `13_admin_workspace.sql`, `14_editorial_content.sql`, `15_season_guide.sql`, `16_editorial_topics.sql`, `17_rich_specialties.sql`, `18_rich_destinations.sql`, `19_cross_linking.sql`, `20_map_and_seasons.sql`, `21_rich_season_content.sql`, `22_rich_specialties_content.sql` và `23_season_info_pages.sql`. File `03_sample_queries.sql` dùng để xem các mục nội dung đã công bố.
3. Dừng phiên preview nếu đang dùng cổng 8080. Với tài khoản SQL Server Authentication, đặt các biến kết nối trong PowerShell rồi bật profile `sqlserver`.

```powershell
$env:DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=DuLichLucNgan;encrypt=true;trustServerCertificate=true"
$lucNganDbCredential = Get-Credential -Message "Nhập tài khoản SQL Server"
$env:DB_USERNAME = $lucNganDbCredential.UserName
$env:DB_PASSWORD = $lucNganDbCredential.GetNetworkCredential().Password

.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
```

Ví dụ URL dùng cho SQL Server **cục bộ** với chứng chỉ tự ký. Thay `localhost:1433` bằng máy chủ và cổng TCP được cấu hình trên máy bạn. Với môi trường dùng chứng chỉ được tin cậy, dùng `encrypt=true;trustServerCertificate=false`. Tài khoản thực thi ứng dụng cần quyền kết nối database, đọc bảng `dbo.SiteContents` và thấy metadata của bảng.

Nếu SSMS dùng **Windows Authentication** và Java x64, chạy `.\run-sqlserver-windows.cmd` bằng tài khoản Windows có quyền trên database. Lệnh dùng SQL Server cục bộ ở cổng 1433 theo mặc định và tự chuẩn bị DLL xác thực. Xem cách đặt máy chủ hoặc cổng khác trong [hướng dẫn vận hành](docs/NANG_CAP_VA_LO_TRINH.md).

Tài khoản quản trị website đăng nhập qua `/admin/login` và được tạo theo [hướng dẫn quản trị](docs/SEASON_GUIDE.md).

Profile `sqlserver` đọc các khối nội dung đã xuất bản từ SQL Server. Hibernate kiểm tra schema khi khởi động. Nếu trang chủ chỉ có các khối cơ bản, dùng truy vấn mẫu kiểm tra các khóa `HOME_...` đã được nạp và có trạng thái `PUBLISHED`. Nếu kết nối lỗi, đối chiếu máy chủ, cổng TCP, chế độ SQL Server Authentication, tài khoản và tên database.

Có thể chạy JAR sau khi build:

```powershell
java -jar target/DuLichLucNgan.jar
# Chọn profile sqlserver sau khi cấu hình kết nối SQL Server
java -jar target/DuLichLucNgan.jar --spring.profiles.active=sqlserver
```

**Khám phá sản vật** ở `/dac-san` có chín hồ sơ và sáu chuyên đề. Mì Chũ, vải thiều và vải sấy có lối vào ngay trước danh mục. Mỗi bài có mục lục, thông tin về địa phương và liên kết tới tư liệu gốc ở cạnh đoạn liên quan.

Để xem ngay, chạy `run-preview-windows.cmd` rồi mở `http://localhost:8080/dac-san`. Với SQL Server, sau khi chạy các script đến 28, chạy `database/29_verified_specialty_readings.sql` trong SSMS trên database `DuLichLucNgan`. Xem nguyên tắc bảo toàn bài đã biên tập và cách kiểm tra trong `docs/SPECIALTIES_GUIDE.md`.

## 3. Tính năng hiện có

| Thành phần | Đã có trong source |
|---|---|
| Trang chủ | Hai lối vào Mùa vải chín và Đặc sản. Bài viết nổi bật dẫn vào đặc sản, địa điểm, cẩm nang và thư viện ảnh. Mục Cẩm nang có gợi ý lịch trình tự đi. |
| Bài viết | Tìm kiếm, lọc theo chủ đề, phân trang và xem chi tiết tại `/bai-viet`. Admin lưu nháp, thay ảnh, công bố và lưu trữ. [Hướng dẫn nội dung](docs/EDITORIAL_GUIDE.md). |
| Thư viện ảnh | Lọc theo chủ đề, xem ảnh lớn, chú thích và nguồn tại `/thu-vien`. Admin quản lý ảnh và chọn nội dung nổi bật. [Hướng dẫn nội dung](docs/EDITORIAL_GUIDE.md). |
| Địa điểm | Danh mục, lọc, tìm kiếm và phân trang tại `/dia-diem`. Chi tiết có album và liên kết chỉ đường khi đã cấu hình. Admin lưu nháp, thay ảnh đại diện, chọn nổi bật, công bố và ẩn tại `/admin/dia-diem`. [Hướng dẫn địa điểm](docs/DESTINATIONS_GUIDE.md). |
| Tour | Danh mục và lịch trình theo ngày tại `/tour`, kiểm tra ngày đi theo lịch mùa vải công bố và giới hạn đoàn. Admin biên tập, công bố lịch trình và album tại `/admin/tour`. [Hướng dẫn tour](docs/TOURS_GUIDE.md). |
| Đăng ký tham quan | Khách gửi yêu cầu theo tour, địa điểm hoặc tư vấn chung và nhận mã. Admin tìm, lọc nhanh theo ngày đi, xác nhận sau khi kiểm tra lại điều kiện hiện tại, hoàn thành, hủy và lưu trữ. [Hướng dẫn đăng ký tham quan](docs/BOOKINGS_GUIDE.md). |
| Tổng quan quản trị | `/admin` hiển thị số liệu SQL Server, các yêu cầu gần đây và lối mở bộ lọc tương ứng. |
| Liên hệ và tài khoản | Liên hệ chung và Tư vấn mùa vải vào một hộp thư. Admin có thể cấu hình thông tin công khai, quản lý tài khoản và đổi mật khẩu. [Hướng dẫn quản trị](docs/ADMIN_WORKSPACE_GUIDE.md). |
| Mùa vải chín | Lịch đã công bố, vườn cây đã công bố, trải nghiệm, lịch trình gợi ý, đặc sản, cẩm nang 28 mục, thư viện ảnh và tư vấn. Xem [hướng dẫn khởi tạo quản trị và công bố nội dung](docs/SEASON_GUIDE.md). |
| Đặc sản | Danh mục, tìm kiếm có hoặc không dấu, lọc theo nhóm, phân trang và chi tiết. Xem [cách quản lý dữ liệu đặc sản](docs/SPECIALTIES_GUIDE.md). |
| Quản trị đặc sản | Tạo nháp, chỉnh sửa, thay ảnh, công bố, chọn nổi bật trên trang chủ và lưu trữ tại `/admin/dac-san`. |
| Giới thiệu | Trang `/gioi-thieu` gồm phần mở đầu và ba mục về cảnh quan, văn hóa, cây vải. Quản trị viên có thể sửa tiêu đề và nội dung tại `/admin/gioi-thieu`. |
| Điều hướng | Menu chính gồm Trang chủ, Mùa vải chín, Đặc sản, Địa điểm, Cẩm nang và Thư viện ảnh. Chân trang dẫn đến Giới thiệu, Liên hệ và lịch trình tham khảo. Nút gửi yêu cầu tham quan nằm ở chi tiết tour đủ điều kiện. |
| Dữ liệu | Bảng `SiteContents` chứa nội dung bốn trang và các khối nội dung trang chủ. |
| Quản trị mùa vải | Đăng nhập, đổi mật khẩu, lưu và công bố nội dung, quản lý lịch, tải ảnh, chọn ảnh bìa và xử lý tư vấn tại `/admin/mua-vai-chin`. |
| Kiểm thử | `PreviewWebsiteTest` kiểm tra các route công khai và điều kiện chặn truy cập Admin. Xem [kết quả kiểm tra](docs/TEST_CHECKLIST.md). |

## 4. Chỉnh sửa trang Giới thiệu

1. Chạy script `09_about_content.sql` rồi khởi động với profile `sqlserver`.
2. Mở [quản trị Giới thiệu](http://localhost:8080/admin/gioi-thieu) và đăng nhập bằng tài khoản quản trị đã dùng cho Mùa vải chín. Với lần cài đầu, xem [cách tạo tài khoản quản trị](docs/SEASON_GUIDE.md).
3. Chọn một mục, sửa tiêu đề và nội dung rồi bấm **Lưu bản nháp**. Kiểm tra bản đang hiển thị ở cột bên cạnh.
4. Bấm **Công bố bản nháp đã lưu** và tải lại [trang Giới thiệu](http://localhost:8080/gioi-thieu). Khi công bố phần mở đầu, phần giới thiệu ngắn trên trang chủ cũng dùng nội dung mới.

Xem [cấu trúc mã nguồn](docs/PROJECT_STRUCTURE.md) và [schema SQL Server](docs/DATABASE_DESIGN.md) để tiếp tục làm các module.

Xem [hướng dẫn nâng cấp vận hành và lộ trình phát triển](docs/NANG_CAP_VA_LO_TRINH.md).
