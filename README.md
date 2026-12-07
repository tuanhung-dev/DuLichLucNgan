# 🌿 DuLichLucNgan — Hệ Thống Quảng Bá Du Lịch & Đặt Khóa Tour Lục Ngạn

> **Dự án Website Cổng Thông tin Du lịch Sinh thái, Cẩm nang Lịch trình Khóa tour, Đặt tour Trực tuyến & Quản trị Điều hành Lục Ngạn (Bắc Ninh).**  
> Xây dựng trên nền tảng **Java 17/21**, **Spring Boot 3.5**, **Spring Security**, **Thymeleaf**, **Spring Data JPA / JDBC**, **Microsoft SQL Server**, **Bootstrap 5**, **Font Awesome** và **GSAP / Motion CSS**.

---

## 📌 MỤC LỤC
1. [Tổng quan & Kiến trúc dự án](#1-tổng-quan--kiến-trúc-dự-án)
2. [Hướng dẫn chuyển sang máy khác & Cài đặt chạy](#2-hướng-dẫn-chuyển-sang-máy-khác--cài-đặt-chạy)
   - [Chế độ 1: Chạy ngay không cần cài Database (Preview / In-Memory)](#chế-độ-1-chạy-ngay-không-cần-cài-database-preview--in-memory)
   - [Chế độ 2: Chạy với Database thật (Microsoft SQL Server)](#chế-độ-2-chạy-với-database-thật-microsoft-sql-server)
3. [Tài khoản hệ thống & Xác thực](#3-tài-khoản-hệ-thống--xác-thực)
4. [Toàn bộ Logic nghiệp vụ của dự án](#4-toàn-bộ-logic-nghiệp-vụ-của-dự-án)
   - [4.1. Khám phá & Cẩm nang Lịch trình các khóa tour](#41-khám-phá--cẩm-nang-lịch-trình-các-khóa-tour-bai-viet-tour)
   - [4.2. Hệ thống Đặt tour trực tuyến & Tính giá thông minh](#42-hệ-thống-đặt-tour-trực-tuyến--tính-giá-thông-minh-dat-tour)
   - [4.3. Cổng Thành viên & Trung tâm Cài đặt cá nhân](#43-cổng-thành-viên--trung-tâm-cài-đặt-cá-nhân-tai-khoan)
   - [4.4. Hệ sinh thái Quản trị Điều hành chuyên sâu](#44-hệ-sinh-thái-quản-trị-điều-hành-chuyên-sâu-admin)
   - [4.5. Cơ chế Khóa tour & Bảo trì an toàn](#45-cơ-chế-khóa-tour--bảo-trì-an-toàn-tour-locking)
5. [Cấu trúc mã nguồn & Thư mục cơ sở dữ liệu](#5-cấu-trúc-mã-nguồn--thư-mục-cơ-sở-dữ-liệu)
6. [Chạy Kiểm thử tự động (Unit & Integration Tests)](#6-chạy-kiểm-thử-tự-động-unit--integration-tests)

---

## 1. Tổng quan & Kiến trúc dự án

Dự án **DuLichLucNgan** được thiết kế theo mô hình **Tam giác đồng bộ (Synchronized Triangle)**:
```
           [ 1. CẨM NANG & LỊCH TRÌNH ]
             (/bai-viet, /tour/{slug})
                    ▲         ▲
                   /           \
                  ▼             ▼
   [ 2. ĐẶT TOUR TRỰC TUYẾN ] ◄─► [ 3. QUẢN TRỊ ADMIN ]
          (/dat-tour)                (/admin/tour)
```
- Khách hàng xem **Cẩm nang & Lịch trình** có thể bấm 1-chạm quay về **Đặt tour** đúng khóa tour đang tìm hiểu.
- Từ trang **Đặt tour**, khách hàng có thể bấm liên kết mở lại cẩm nang của khóa tour đó để đọc kỹ quyền lợi và chặng dừng.
- Quản trị viên cập nhật giá vé, thêm chặng dừng, thay đổi mô tả hoặc tạm khóa tour trên **Admin**, dữ liệu lập tức phản ánh đồng thời sang cả **Cẩm nang** và biểu mẫu **Đặt tour**.

---

## 2. Hướng dẫn chuyển sang máy khác & Cài đặt chạy

Dự án đã được đóng gói linh hoạt để chạy trên bất kỳ máy tính mới nào (Windows, macOS hoặc Linux).

### ⚙️ Yêu cầu môi trường máy mới:
- **Java**: JDK 17 hoặc JDK 21 (khuyến nghị JDK 21).
- **Bộ mã nguồn**: Copy toàn bộ thư mục dự án sang máy mới (có thể xóa thư mục `target/` để file nén nhẹ hơn, Maven sẽ tự tạo lại khi build).

---

### 👉 Chế độ 1: Chạy ngay không cần cài Database (Preview / In-Memory)
> **Phù hợp nhất khi**: Chuyển máy để **Báo cáo, Thuyết trình, Nộp đồ án, Xem thử giao diện nhanh** mà không muốn mất thời gian cài SQL Server nặng máy.

Dự án được cấu hình mặc định chạy profile `preview` (`spring.profiles.default=preview` trong `application.properties`). Toàn bộ dữ liệu tour, cẩm nang, tài khoản admin, đặt vé đều chạy bằng **Mock Repository In-Memory** trên RAM.

1. Mở PowerShell hoặc Terminal tại thư mục gốc của dự án.
2. Gõ lệnh chạy:
   ```powershell
   # Trên Windows
   .\mvnw.cmd spring-boot:run

   # Trên macOS / Linux
   ./mvnw spring-boot:run
   ```
3. Mở trình duyệt truy cập: **`http://localhost:8080`**.
   - Mọi trang công khai, cẩm nang, đặt tour, tài khoản cá nhân và trang quản trị Admin đều hoạt động trọn vẹn 100%.
   - *Lưu ý*: Do dữ liệu lưu trên RAM nên khi tắt ứng dụng (`Ctrl + C`) và bật lại, các tour mới tạo hoặc đơn mới đặt sẽ được hoàn nguyên về bộ dữ liệu mẫu mặc định.

---

### 👉 Chế độ 2: Chạy với Database thật (Microsoft SQL Server)
> **Phù hợp khi**: Triển khai sử dụng thực tế, muốn **lưu trữ dữ liệu vĩnh viễn** trên ổ cứng, không bị mất khi tắt máy hoặc restart ứng dụng.

Toàn bộ cấu trúc bảng và dữ liệu mẫu đã được tích hợp đầy đủ vào **DUY NHẤT 1 FILE**:
📁 **`database/00_FULL_DATABASE_ALL_IN_ONE.sql`** (hơn 6.200 dòng lệnh chuẩn T-SQL).

#### Bước 1: Chạy script database trên máy mới
1. Cài đặt **Microsoft SQL Server** (bản Developer hoặc Express) và công cụ **SSMS** (SQL Server Management Studio) hoặc Azure Data Studio trên máy mới.
2. Mở SSMS, kết nối vào SQL Server.
3. Mở file `database/00_FULL_DATABASE_ALL_IN_ONE.sql` và bấm **Execute (F5)**.
   - Script đã có sẵn lệnh `CREATE DATABASE [DuLichLucNgan]` nếu database chưa có.
   - Script tự động tạo toàn bộ bảng (`SiteContents`, `Destinations`, `Tours`, `TourStops`, `TourDepartures`, `Bookings`, `Users`, `FieldHubs`...).
   - Script tự động nạp toàn bộ dữ liệu mẫu cẩm nang, lịch trình, bảng giá, địa điểm, đặc sản và tài khoản Admin duy nhất.

#### Bước 2: Chạy ứng dụng kết nối SQL Server
Mở PowerShell tại thư mục dự án trên máy mới và chạy:

```powershell
# Đặt biến môi trường kết nối (thay đổi mật khẩu 'sa' theo máy mới của bạn)
$env:DB_URL="jdbc:sqlserver://localhost:1433;databaseName=DuLichLucNgan;encrypt=false;trustServerCertificate=true"
$env:DB_USERNAME="sa"
$env:DB_PASSWORD="Mat_Khau_Sa_Cua_May_Moi"

# Kích hoạt profile sqlserver và chạy
$env:SPRING_PROFILES_ACTIVE="sqlserver"
.\mvnw.cmd spring-boot:run
```
*(Nếu muốn chạy qua tệp JAR đã đóng gói: `java -jar target/DuLichLucNgan.jar --spring.profiles.active=sqlserver`)*

---

## 3. Tài khoản hệ thống & Xác thực

Hệ thống tuân thủ nguyên tắc xác thực chặt chẽ, **không sử dụng tài khoản demo tự điền**:

| Loại tài khoản | Email đăng nhập | Mật khẩu mặc định | Quyền hạn (Role) | Cổng đăng nhập |
| :--- | :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin duy nhất)** | `admin@lucngan.vn` | `Admin123` | `ROLE_ADMIN` | `/admin/login` hoặc `/dang-nhap` |
| **Khách hàng (Người dùng)** | *Email tự đăng ký* | *Mật khẩu tự đặt* | `ROLE_USER` | `/dang-nhap` |

- **Chỉ có duy nhất 1 tài khoản Admin**: `admin@lucngan.vn`. Không tồn tại các tài khoản demo nhân viên phụ.
- **Người dùng bắt buộc đăng ký**: Khách hàng cần đăng ký tài khoản tại `/dang-ky` để đăng nhập. Toàn bộ các nút bấm demo/chọn sẵn tài khoản trước đây đã được gỡ bỏ hoàn toàn khỏi giao diện.
- **Tự động đồng bộ**: Khi người dùng đăng ký mới, hệ thống sẽ lưu vào kho xác thực, đồng bộ các đơn tour theo email về tài khoản và hiển thị trên màn hình quản lý tài khoản của Admin (`/admin/tai-khoan`).

---

## 4. Toàn bộ Logic nghiệp vụ của dự án

### 4.1. Khám phá & Cẩm nang Lịch trình các khóa tour (`/bai-viet`, `/tour`)
- **Trang Cẩm nang trung tâm (`/bai-viet`, `/tour`)**:
  - **Banner ngữ cảnh thông minh**: Tự động nhận diện khi khách hàng chuyển từ trang Đặt tour sang để tra cứu (`?tuTour=...`), đánh dấu nổi bật khóa tour đó và cung cấp nút quay về biểu mẫu giữ nguyên lựa chọn.
  - **Bộ lọc đa chiều**: Lọc theo từ khóa tìm kiếm, theo mùa (Theo mùa vải chín / Mở quanh năm), hoặc theo điểm dừng thực địa.
  - **Hồ sơ khóa tour đa tab (Interactive Course Dossier)**: Mỗi khóa tour hiển thị dạng hồ sơ chuyên sâu với 3 tab tương tác mượt mà không cần tải lại trang:
    1. *Lịch trình các chặng*: Timeline nối liền đánh số chặng, ghi chú khung giờ chi tiết và liên kết mở hồ sơ địa điểm du lịch tương ứng.
    2. *Quyền lợi & Dịch vụ đi kèm*: Danh mục dịch vụ bao gồm (vé cổng, trái cây hái tại vườn, trà hoa sen, HDV bản địa, suất ăn trưa, bảo hiểm) và quy định ghép đoàn/đi riêng.
    3. *Kinh nghiệm & Lưu ý chuẩn bị*: Khung giờ chụp ảnh đẹp nhất, trang phục dạo vườn đồi, cách bảo quản thùng xốp giữ lạnh khi mua đặc sản mang về.
  - **Bảng so sánh giá chung (`#bang-gia`)**: Bảng so sánh trực quan toàn bộ các khóa tour với các cột giá: Ghép đoàn chuẩn, Nhóm riêng 3–4 khách, Nhóm riêng 1–2 khách, Trẻ em 5–10 tuổi, kèm 4 thẻ chính sách minh bạch.
  - **Chuyên mục Hỏi – Đáp Cẩm nang (`#cam-nang-hoi-dap`)**: Giải đáp các thắc mắc thường gặp của du khách lần đầu đến Lục Ngạn.
- **Trang Chi tiết khóa tour (`/bai-viet/{slug}`, `/tour/{slug}`)**:
  - Tích hợp thanh điều hướng nhanh nội bộ, bản đồ lộ trình tuyến chặng dừng tương tác (Leaflet Maps), album ảnh thực tế có lightbox phóng to và thanh cố định đặt tour nhanh (`tour-sticky-bar`).

### 4.2. Hệ thống Đặt tour trực tuyến & Tính giá thông minh (`/dat-tour`)
- **Tự động tính tiền theo thời gian thực (Live Price Matrix)**:
  - Nhập số lượng khách, hệ thống tự áp dụng quy tắc phân hạng:
    - *Đoàn ghép chuẩn (từ 5 người)*: Giá niêm yết chuẩn tốt nhất.
    - *Nhóm riêng 3–4 khách*: Áp dụng hệ số phụ thu xe & HDV riêng (+15%).
    - *Nhóm riêng 1–2 khách*: Áp dụng hệ số tour riêng trọn gói (+30%).
  - Tự động hiển thị chính sách trẻ em (dưới 5 tuổi miễn phí, 5–10 tuổi tính 65%) và người cao tuổi (giảm 10%).
- **Lựa chọn ca linh hoạt**: Hỗ trợ chọn **Ca sáng (07:30 – 11:30)** hoặc **Ca chiều (13:30 – 17:30)**.
- **Cấp mã vé điện tử tức thì**: Khách hàng không cần thanh toán trước. Sau khi gửi biểu mẫu, hệ thống cấp ngay mã vé định dạng `LN-XXXXXXXXXXXXXXXXXXXX` (20 ký tự hex) để tra cứu và theo dõi trạng thái.

### 4.3. Cổng Thành viên & Trung tâm Cài đặt cá nhân (`/tai-khoan`)
- **Vé & Lịch sử tour của tôi**:
  - Thống kê 4 chỉ số: Tổng đơn, Đang xử lý/đã duyệt, Hoàn thành, Đã hủy.
  - Bộ lọc vé theo 4 tab: Tất cả, Đang hoạt động, Hoàn thành, Đã hủy.
  - Thẻ vé Boarding Pass: Hiển thị mã vé, nút sao chép 1-chạm, tiến trình xử lý vé (Đã gửi yêu cầu → Đã xác nhận → Hoàn thành), thông tin ngày đi, buổi đi và chi phí.
  - **Tự hủy đơn trực tuyến**: Cho phép khách tự hủy đơn trước ngày khởi hành mà không cần gọi điện thoại.
- **Trung tâm Cài đặt tài khoản & Tùy chọn Đặt tour thông minh**:
  - Lưu thông tin họ tên, số điện thoại liên hệ đón đoàn.
  - **Bộ chọn Buổi khởi hành ưa thích**: Chọn sẵn Ca sáng hoặc Ca chiều.
  - **Chip gợi ý điểm đón nhanh**: 1 chạm để chèn ghi chú (*Đón tại ngã tư Chũ*, *Đón tại bến xe Chũ*, *Có trẻ em & người cao tuổi*...).
  - **Hộp xem trước trực tiếp (Live Autofill Preview)**: Thấy ngay thông tin sẽ tự động điền sang biểu mẫu Đặt tour.
- **Bảo mật & Đổi mật khẩu**:
  - Nút ẩn/hiện mật khẩu, **thanh đo độ mạnh mật khẩu 4 cấp độ** theo thời gian thực và cảnh báo trùng khớp mật khẩu xác nhận.

### 4.4. Hệ sinh thái Quản trị Điều hành chuyên sâu (`/admin`)
- **Quản trị Cẩm nang & Khóa tour (`/admin/tour`, `/admin/bai-viet`)**:
  - Tạo mới khóa tour kèm công bố 1-chạm (`publishNow=true`).
  - Thêm, sửa, xóa, sắp xếp lại thứ tự các chặng dừng lịch trình.
  - Nhân bản khóa tour thành bản sao để chỉnh sửa nhanh.
  - Tạm khóa nhận khách trực tiếp trên từng khóa tour.
  - Xem số lượng đơn đặt tour thực tế của từng khóa ngay trong bảng quản trị.
- **Quản trị Đơn đặt tour (`/admin/dang-ky-tham-quan`)**:
  - Tiếp nhận đơn đặt vé từ web, duyệt xác nhận chỗ cho đoàn, chuyển trạng thái hoàn thành hoặc hủy đơn.
  - Tra cứu, lọc theo ngày đi, trạng thái và từ khóa.
- **Quản lý Tài khoản & Phân quyền (`/admin/tai-khoan`)**:
  - Xem danh sách tài khoản quản trị và tài khoản khách hàng đã đăng ký.
  - Khóa/mở khóa tài khoản, đặt lại mật khẩu.
- **Tổng quan Dashboard (`/admin`)**:
  - Thống kê thời gian thực số lượng đơn chờ duyệt, đơn hôm nay, doanh thu dự kiến và lối tắt xử lý nhanh các khóa tour.

### 4.5. Cơ chế Khóa tour & Bảo trì an toàn (Tour Locking)
- Quản trị viên có thể tạm khóa một tour cụ thể (ví dụ: bến thuyền bảo trì, vườn vải đang phun thuốc sinh học) hoặc khóa toàn bộ hệ thống đặt tour.
- Khi một tour bị khóa:
  - Trang chi tiết và cẩm nang sẽ hiện thông báo lý do bảo trì rõ ràng.
  - Nút "Đặt tour này ngay" bị vô hiệu hóa.
  - Biểu mẫu `/dat-tour` tự động chặn gửi đơn đối với khóa tour đó để bảo vệ quyền lợi du khách.

---

## 5. Cấu trúc mã nguồn & Thư mục cơ sở dữ liệu

```
DuLichLucNgan/
├── database/
│   ├── 00_FULL_DATABASE_ALL_IN_ONE.sql   <-- File SQL tổng hợp DUY NHẤT để chạy trên máy mới
│   ├── 01_create_database.sql ... 36_...  <-- Các script migration phân tách theo từng giai đoạn
├── src/
│   ├── main/
│   │   ├── java/vn/edu/lucngan/
│   │   │   ├── config/                   <-- Cấu hình Spring Security, lọc phiên làm việc
│   │   │   ├── controller/               <-- Controller trang công khai, cẩm nang, đặt tour, tài khoản
│   │   │   │   └── admin/                <-- Controller khu vực quản trị điều hành
│   │   │   ├── dto/                      <-- Data Transfer Objects, Form binding, View models
│   │   │   ├── entity/                   <-- JPA Entities (Booking, Tour, User, Status enum...)
│   │   │   ├── repository/               <-- JDBC & Spring Data JPA Repositories (hỗ trợ cả Preview & SQL Server)
│   │   │   └── service/                  <-- Business Logic, Pricing, TourEditor, Availability, LockService...
│   │   └── resources/
│   │       ├── application.properties    <-- Cấu hình chính (mặc định profile preview)
│   │       ├── application-preview.properties    <-- Cấu hình in-memory
│   │       ├── application-sqlserver.properties  <-- Cấu hình kết nối SQL Server
│   │       ├── static/css/               <-- Bảng kiểu giao diện (tours.css, account.css, style.css...)
│   │       └── templates/                <-- Giao diện Thymeleaf
│   │           ├── admin/                <-- Giao diện quản trị Admin
│   │           ├── auth/                 <-- Đăng nhập, đăng ký
│   │           ├── account/              <-- Trang tài khoản khách & cài đặt cá nhân
│   │           └── tours/                <-- Cẩm nang danh sách & chi tiết khóa tour
│   └── test/                             <-- 99 bài kiểm thử tự động toàn diện
├── pom.xml                               <-- File cấu hình Maven và dependencies
└── README.md                             <-- Tài liệu hướng dẫn dự án
```

---

## 6. Chạy Kiểm thử tự động (Unit & Integration Tests)

Dự án bao gồm **99 bài kiểm thử tự động** bao phủ toàn bộ các luồng bảo mật, phân quyền, đồng bộ dữ liệu cẩm nang – đặt tour – admin, kiểm tra CSRF và phiên đăng nhập.

Để chạy kiểm thử trên máy mới:
```powershell
# Chạy toàn bộ 99 tests
.\mvnw.cmd test
```

Kết quả kiểm thử đạt **100% BUILD SUCCESS (99/99 Tests Passed)**.

---
*© Dự án Du lịch Lục Ngạn — Miệt vườn & Di sản bốn mùa.*
