# HƯỚNG DẪN TRIỂN KHAI DỰ ÁN LÊN TÊN MIỀN RIÊNG CHẠY 24/7 (KHI TẮT MÁY CÁ NHÂN)

Tài liệu này hướng dẫn từng bước đưa dự án **DuLichLucNgan** lên đám mây miễn phí (**Render** cụm máy chủ Singapore), gắn **tên miền riêng có HTTPS miễn phí**, và giữ website **luôn thức 24/7** ngay cả khi bạn tắt hoàn toàn máy tính cá nhân.

---

## Phần 1: Đẩy toàn bộ mã nguồn mới nhất lên GitHub

Dự án đã được cấu hình sẵn các tệp triển khai tự động:
- `Dockerfile` & `.dockerignore`: Đóng gói ứng dụng Spring Boot 3.5 + JRE 17 tối ưu cho gói Free 512MB RAM.
- `render.yaml`: Cấu hình tự động máy chủ tại Singapore (`region: singapore`) cho tốc độ truy cập nhanh nhất từ Việt Nam.
- Endpoint `/healthz`: Kiểm tra sức khỏe siêu nhẹ để giữ server hoạt động 24/7.

Mở **Terminal / PowerShell** tại thư mục dự án và chạy:

```powershell
git add .
git commit -m "chore: add Docker and Render cloud deployment config"
git push origin main
```
*(Nếu nhánh chính của bạn tên là `master`, thay `main` bằng `master`).*

---

## Phần 2: Triển khai lên Render (Miễn phí + Tự động cấp SSL/HTTPS)

1. Truy cập **https://dashboard.render.com/** và đăng nhập bằng tài khoản **GitHub** (`tuanhung-dev`).
2. Trên góc phải trên cùng, nhấn nút **New +** ➔ chọn **Blueprint** *(hoặc chọn **Web Service**)*.
   - **Cách nhanh nhất (Blueprint)**:
     1. Chọn kho mã nguồn **`tuanhung-dev/DuLichLucNgan`** ➔ nhấn **Connect**.
     2. Render sẽ tự động đọc file `render.yaml`, thiết lập gói **Free**, vùng **Singapore** và cấu hình Docker.
     3. Nhấn **Apply** / **Deploy**.
   - **Nếu tạo thủ công qua Web Service**:
     1. Chọn repo `DuLichLucNgan` ➔ **Runtime**: chọn `Docker`.
     2. **Region**: chọn `Singapore (Southeast Asia)`.
     3. **Instance Type**: chọn `Free` ($0/month).
     4. Nhấn **Deploy Web Service**.
3. Chờ khoảng **3 – 5 phút** để Render build ảnh Docker lần đầu. Khi dòng trạng thái hiện chữ màu xanh **`Live`**, bạn đã có thể mở đường dẫn dạng `https://dulich-lucngan.onrender.com` để kiểm tra.

---

## Phần 3: Trỏ tên miền riêng của bạn vào Render (Tenten / Mắt Bão / Nhân Hòa / Cloudflare)

1. Trong trang quản lý dịch vụ `dulich-lucngan` trên **Render**, vào mục **Settings** (cột menu trái) ➔ cuộn xuống phần **Custom Domains**.
2. Nhấn **Add Custom Domain**, nhập tên miền của bạn (ví dụ: `dulichlucngan.id.vn` hoặc `dulichlucngan.vn`) ➔ nhấn **Save**.
   - Render sẽ tự động thêm cả tên miền gốc (`@`) và tên miền phụ `www`.
3. Mở trang quản trị DNS nơi bạn mua tên miền (**Tenten / Mắt Bão / Nhân Hòa / P.A Việt Nam / Cloudflare**) và cấu hình **2 bản ghi DNS** sau *(xóa các bản ghi `A` hoặc `CNAME` cũ trùng tên nếu có)*:

| Loại bản ghi (Type) | Tên / Host | Giá trị / Trỏ tới (Value / Target) | Ghi chú |
| :--- | :--- | :--- | :--- |
| **A** | `@` | **`216.24.57.1`** | Trỏ tên miền gốc (không có `www`) về Render |
| **CNAME** | `www` | **`dulich-lucngan.onrender.com`** *(thay bằng đúng tên `.onrender.com` của bạn)* | Trỏ `www` về dịch vụ Render |

> **Lưu ý nếu dùng Cloudflare**: Trong tab DNS của Cloudflare, hãy chuyển biểu tượng đám mây từ màu cam (**Proxied**) sang màu xám (**DNS only**) trong lúc chờ Render xác thực chứng chỉ SSL. Sau khi Render báo `Certificate Issued` xanh lá, bạn có thể giữ nguyên hoặc bật lại tùy ý.

4. Quay lại mục **Custom Domains** trên Render, nhấn nút **Verify**. Sau khoảng 2 – 10 phút cập nhật DNS, Render sẽ tự động cấp chứng chỉ bảo mật **HTTPS (`https://`) miễn phí** cho tên miền của bạn!

---

## Phần 4: Giữ Website hoạt động xuyên suốt 24/7 không bị ngủ (UptimeRobot miễn phí)

Gói miễn phí của Render mặc định sẽ tạm nghỉ (sleep) nếu sau **15 phút** không có người truy cập (khi có khách vào lại sẽ mất ~30 giây để khởi động). Để website **luôn mở tức thì 24/7 ngay cả khi bạn tắt máy**:

1. Đăng ký tài khoản miễn phí tại **https://uptimerobot.com/** (hoặc **https://cron-job.org/**).
2. Nhấn **+ Add New Monitor**:
   - **Monitor Type**: `HTTP(s)`
   - **Friendly Name**: `DuLichLucNgan Keep Alive`
   - **URL (or IP)**: `https://<ten-mien-cua-ban>/healthz` *(ví dụ: `https://dulichlucngan.vn/healthz`)*
   - **Monitoring Interval**: `5 minutes` (5 phút ping 1 lần)
3. Nhấn **Create Monitor**.

Cứ mỗi 5 phút, UptimeRobot trên mây sẽ tự động gọi vào `/healthz` (chỉ tốn 2 byte phản hồi `OK`, không tốn RAM), giúp máy chủ Render luôn thức 24/7 hoàn toàn tự động!

---

## Phần 5: Kiểm tra quan trọng trên máy tính của bạn (File `hosts` Windows)

Nếu trước đây bạn từng chạy kịch bản nội bộ cổng 80 và thêm dòng trỏ tên miền về `127.0.0.1` trong máy cá nhân:
1. Mở **Notepad** bằng quyền **Run as administrator**.
2. Mở file: `C:\Windows\System32\drivers\etc\hosts`
3. Nếu thấy dòng nào chứa tên miền của bạn (ví dụ `127.0.0.1 dulichlucngan.vn`), hãy **xóa dòng đó đi** và nhấn **Save**.
4. Mở CMD chạy lệnh `ipconfig /flushdns` để máy tính của bạn truy cập thẳng vào máy chủ Internet thật thay vì tìm trong máy nội bộ.

---

## Lưu ý về dữ liệu ở chế độ Cloud Miễn phí (`preview`)
- Toàn bộ giao diện khách hàng, tìm kiếm, xem lịch trình, đặt tour, đăng ký tài khoản và trang Quản trị Admin (`admin@lucngan.vn` / `Admin123`) đều **hoạt động đầy đủ 100%**.
- Do chạy ở chế độ In-Memory không dùng SQL Server trả phí, dữ liệu mẫu luôn sẵn sàng; các đơn đặt tour mới hoặc chỉnh sửa mới trong phiên sẽ lưu trên RAM của server (và sẽ quay về bộ dữ liệu gốc nếu bạn bấm *Redeploy* hoặc *Restart* server).
- Nếu sau này cần lưu trữ cơ sở dữ liệu SQL Server vĩnh viễn cho vận hành thương mại, bạn chỉ cần thuê 1 VPS Linux/Windows (~80.000đ/tháng) và chạy với biến môi trường `SPRING_PROFILES_ACTIVE=sqlserver`.
