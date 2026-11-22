# Quản trị và xem đặc sản

## Nâng cấp database

Trong SSMS, chạy `08_specialty_admin.sql` trên database `DuLichLucNgan`. Nếu chưa cài đặc sản và quản trị mùa vải, chạy `06_specialties.sql` và `07_season_editor.sql` cùng các script phụ thuộc theo README. Script 08 bổ sung trường quản trị và đánh dấu hai món mẫu nổi bật ở lần chạy đầu.

Chạy profile `sqlserver` với `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Dùng tài khoản quản trị đã tạo ở phần mùa vải. Nếu đây là lần đầu cấu hình Admin, làm theo [hướng dẫn tạo tài khoản](SEASON_GUIDE.md). Tài khoản kết nối SQL cần quyền đọc, thêm và sửa trên bảng `dbo.Specialties`.

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=sqlserver" spring-boot:run
```

- [Danh mục đặc sản](http://localhost:8080/dac-san)
- [Quản trị đặc sản](http://localhost:8080/admin/dac-san)

## Làm việc trong quản trị

1. Bấm **Thêm đặc sản**, nhập tên, nhóm, nguồn gốc, mô tả ngắn và nội dung chi tiết. Nhập slug riêng hoặc để ứng dụng tạo từ tên. Slug được giữ khi chỉnh sửa để đường dẫn chi tiết tiếp tục dùng được.
2. Tải JPEG hoặc PNG nếu có ảnh. Xem ảnh ở trang chi tiết quản trị. Ảnh dùng giới hạn tải lên chung và lưu trong `APP_UPLOAD_DIR/specialties` (mặc định `uploads/specialties`).
3. Lưu nháp rồi bấm **Công bố**. Các thay đổi lưu trên bản đang công bố sẽ xuất hiện khi tải lại trang. Tùy chọn **Nổi bật trên trang chủ** có hiệu lực sau khi món đã công bố. Trang chủ hiện tối đa bốn món theo thứ tự hiển thị.
4. Có thể **Ẩn về bản nháp** hoặc **Lưu trữ**. Mục đã lưu trữ có thể khôi phục về nháp. Kiểm tra danh sách, trang chi tiết công khai và trang chủ sau khi đổi trạng thái.
5. Khi nhập giá, điền số tiền nguyên dương bằng VND, đơn vị và URL HTTPS của nguồn giá. Khi để trống số tiền, website hiện thông báo giá đang cập nhật.

Admin hỗ trợ tìm tiếng Việt có dấu hoặc không dấu và lọc theo trạng thái. Khi hai phiên cập nhật cùng một mục, phiên lưu sau cần xem lại bản mới nhất trước khi sửa. Ứng dụng chỉ dọn tệp ảnh đã hết tham chiếu sau khi đổi hoặc gỡ ảnh thành công.

## Chạy xem trước

Profile `preview` dùng bộ sản vật mẫu đầy đủ (trái cây tươi, mì gạo, đồ chế biến, mật ong, ẩm thực vùng cao) cùng 6 trang thông tin chuyên đề tại `/dac-san/chuyen-de/{slug}`. Trang `/dac-san` hỗ trợ tham số `q`, `nhom` và `trang` cho 5 nhóm (`trai-cay`, `che-bien`, `mi-gao`, `mat-ong`, `am-thuc`). Ảnh đi kèm mã nguồn là ảnh minh họa. Trang chi tiết hiển thị nguồn nội dung nếu đã cấu hình.

## 6 trang thông tin chuyên đề Đặc sản

- Chạy `database/24_specialty_info_pages.sql` trên SQL Server (sau khi đã chạy đến script 22) để tạo bảng `dbo.SpecialtyTopicPages` và nạp sẵn 6 trang thông tin: lịch đặc sản 4 mùa, cam bưởi thu đông, làng nghề mì Chũ, mật ong & đồ khô, ẩm thực vùng cao và cẩm nang chọn quà & truy xuất nguồn gốc.
- Quản trị viên chỉnh sửa nội dung, thông số nhanh, bảng kiểm, trạng thái công bố và các liên kết chéo tại `/admin/dac-san/chuyen-de`.


## Bài đọc Khám phá sản vật

Từ danh mục, mở **Đọc nhanh** để đọc đoạn đầu ngay trên thẻ. Chọn **Khám phá sản vật** để đọc mục **Chi tiết sản phẩm**, tra lịch mùa vụ, cách nhận diện, các bước làm, cách thưởng thức và bảo quản khi hồ sơ có các thông tin này. Chuyên đề liên quan lấy từ những chuyên đề đã công bố có liên kết tới đúng sản vật.

Trong quản trị, mở sản vật ở `/admin/dac-san` và sửa trường **Câu chuyện sản vật & Thổ nhưỡng**. Viết đoạn đầu sao cho người đọc hiểu ngay một nét riêng của món, sau đó để một dòng trống giữa các đoạn. Cả thẻ và trang chi tiết dùng cùng một nội dung. Với hồ sơ cũ chỉ có mô tả chi tiết, website hiển thị văn bản đã nhập vào trường **Lưu ý chung cho du khách**.

Bản `preview` có sẵn bài đọc cho chín sản vật. Trên SQL Server, sau khi đã có bảng và các cột từ script 17, chạy `database/28_specialty_reading.sql` trong SSMS để bổ sung các đoạn mới vào chín câu chuyện mẫu. Script đối chiếu nguyên văn từng câu chuyện mẫu, giữ đoạn gốc ở giữa và tăng số phiên bản của hàng được cập nhật. Bài biên tập riêng hoặc đã bổ sung sẽ được bỏ qua. Kết quả `so_ho_so_da_bo_sung` cho biết số hàng vừa cập nhật. Để quản trị các liên kết chuyên đề của riêng bạn, dùng bảng và màn hình ở mục trên.


## Bài đọc có tư liệu cho chín sản vật

Ở `/dac-san`, khách có thể mở một bài gợi ý, đọc nhanh từng thẻ hoặc tìm bằng chữ có dấu và không dấu. Trang `/dac-san/mi-chu#chi-tiet-san-pham` dẫn tới câu chuyện Thủ Dương và phóng sự ảnh ở Trại Lâm. Bài về xôi ngũ sắc và bánh trứng kiến có hai mục riêng. Các liên kết nguồn nằm ngay dưới đoạn dựa vào tư liệu đó. Những gợi ý thưởng thức và chọn quà nằm trong mục riêng. Ảnh minh họa của dự án vẫn có chú thích ban đầu.

Bài mẫu, tiêu đề mục và liên kết tư liệu nằm trong `src/main/resources/content/specialty-readings.json`. Khi chạy với dữ liệu thật, trang lấy phần văn bản, ảnh, giá và trạng thái từ SQL Server. Chỉ khi tiêu đề, nhóm và nội dung bài đọc khớp bản đã đối chiếu, ứng dụng mới ghép các tiêu đề mục và nguồn tương ứng. Bài riêng vẫn đọc được qua cùng một URL và dùng nguồn do quản trị nhập.

### Nâng cấp cơ sở dữ liệu

Trong SSMS, chọn `DuLichLucNgan`, chạy các script sẵn có đến 28 rồi chạy `database/29_verified_specialty_readings.sql`. Script đối chiếu nguyên cụm trường văn bản, kể cả dấu tiếng Việt và khoảng trắng, với dữ liệu mẫu trước và sau script 28, đồng thời đối chiếu sáu chuyên đề với bản mẫu của script 24. Nếu một trường trong cụm đã được sửa, toàn bộ cụm chữ của bản ghi đó được giữ lại. Với hàng còn khớp, script cập nhật văn bản, ghi thời điểm sửa và tăng revision của sản vật. Giá, ảnh, nguồn gốc đã dẫn qua URL, liên kết giữa các trang, trạng thái công bố và thứ tự được bảo toàn.

Bảng kết quả chỉ rõ từng slug vừa cập nhật, đã ở phiên bản mới, đã biên tập riêng hoặc chưa tồn tại. Chạy lại ngay sau khi nâng cấp sẽ không tăng revision lần nữa. Bài đã lưu riêng có thể được người quản trị đối chiếu với nguồn trong tệp JSON khi muốn cập nhật thủ công.

### Kiểm tra trên dữ liệu của bạn

Ở profile `preview`, mở danh mục, ba bài gợi ý và sáu chuyên đề. Thử lọc nhóm, tìm `mi chu`, mở một chú thích nguồn rồi quay lại đúng đoạn. Logo và ảnh sẵn có là tài nguyên của dự án. Liên kết phóng sự mở trang của cơ quan xuất bản.

Ở profile `sqlserver`, trên bản sao cơ sở dữ liệu, lưu một thay đổi vào câu chuyện của một món, chọn thêm một mặt hàng ở trạng thái nháp, ghi lại giá, ảnh và revision trước khi chạy script 29. Đối chiếu bảng kết quả, truy cập trực tiếp hai slug để kiểm tra bài đã sửa và điều kiện công bố, rồi chạy lại script và so sánh revision. Lịch tham quan hiện hành vẫn đọc tại trang Mùa vải chín.
