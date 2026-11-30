# HƯỚNG DẪN CHẠY DỰ ÁN DU LỊCH LỤC NGẠN TRÊN MÁY MỚI

Tài liệu này giúp bạn chạy **toàn bộ dự án** (bao gồm Web Khách tham quan, Đặt tour trực tuyến, Cổng thành viên Khách hàng và Trang Quản trị Admin) trên bất kỳ máy tính nào chỉ trong 3 bước.

---

## 1. Yêu cầu cài đặt trên máy mới
- **Java JDK 17 hoặc Java 21 trở lên**: Tải tại [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) hoặc [Eclipse Temurin](https://adoptium.net/).
- **Microsoft SQL Server (2019/2022 hoặc Express)** kèm **SSMS (SQL Server Management Studio)**.

---

## 2. Bước 1: Khởi tạo Cơ sở Dữ liệu (Chỉ 1 lần duy nhất)
Trong thư mục dự án đã có sẵn file tổng hợp toàn bộ 35 script:
1. Mở phần mềm **SQL Server Management Studio (SSMS)** và kết nối vào máy chủ SQL Server của bạn.
2. Mở file: `database/00_FULL_DATABASE_ALL_IN_ONE.sql`.
3. Nhấn **Execute (F5)** để chạy.
   > Hệ thống sẽ tự động tạo cơ sở dữ liệu `DuLichLucNgan`, toàn bộ các bảng, ràng buộc và dữ liệu mẫu (đặc sản, điểm đến, tour, mùa vải...).

---

## 3. Bước 2: Cấu hình kết nối SQL Server (nếu cần)
- Nếu dùng **Windows Authentication** (Mặc định khi cài SQL Server nội bộ): Bạn không cần cấu hình gì thêm.
- Nếu dùng tài khoản **SQL Server Authentication** (User: `sa`):
  Mở PowerShell trong thư mục dự án và gõ lệnh:
  ```powershell
  $env:DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=DuLichLucNgan;encrypt=true;trustServerCertificate=true"
  $env:DB_USERNAME = "sa"
  $env:DB_PASSWORD = "Mật_khẩu_SQL_của_bạn"
  ```

---

## 4. Bước 3: Khởi động dự án
### Cách 1: Chạy bằng file kịch bản có sẵn (Nhanh nhất)
Nhấp đúp chuột vào file:
- **`run-sqlserver-windows.cmd`** : Chạy toàn bộ tính năng đầy đủ với cơ sở dữ liệu SQL Server.
- **`run-preview-windows.cmd`** : Chạy xem trước giao diện nhanh không cần kết nối SQL Server.

### Cách 2: Chạy bằng dòng lệnh Maven Wrapper
Mở terminal/PowerShell tại thư mục dự án:
```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
```

Sau khi màn hình hiển thị `Started DuLichLucNganApplication`, mở trình duyệt truy cập:
👉 **http://localhost:8080**

---

## 5. Tài khoản dùng thử có sẵn trong hệ thống
- **Quản trị viên (Admin)**:
  - Link đăng nhập: `http://localhost:8080/dang-nhap` hoặc `http://localhost:8080/admin/login`
  - Email: `admin@lucngan.vn`
  - Mật khẩu: `Admin123`
- **Khách hàng mẫu (Customer)**:
  - Link đăng nhập: `http://localhost:8080/dang-nhap`
  - Email: `khachhang@lucngan.vn`
  - Mật khẩu: `KhachHang123`
*(Giao diện đăng nhập đã tích hợp sẵn nút bấm "Admin demo" và "Khách hàng demo" để bạn nhấp 1 phát là đăng nhập ngay).*
