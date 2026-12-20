Chuẩn bị MySQL → chạy app → import collection → bấm request 01

# Quản lý thư viện

Bài thực hành REST API bằng Java 17, Spring Boot 3.5.5, Gradle Wrapper 8.14.3, Spring Data JPA, Spring Security, JJWT 0.13.0, MySQL và Cloudinary (ảnh bìa tùy chọn). Project chạy ở cổng 8080.

## 1. Chuẩn bị

Cài JDK 17, MySQL Server (8.x) và Postman. Mở terminal ngay tại thư mục chứa file `gradlew` (thư mục project này). Kiểm tra `java -version` trước khi chạy.

Mở MySQL Workbench hoặc chạy `mysql -h 127.0.0.1 -P 3306 -u root -p`. Nhập mật khẩu `12345678` và tạo database.

```sql
CREATE DATABASE IF NOT EXISTS library_db CHARACTER SET utf8mb4;
```

MySQL 8.4 đang chạy trong container với port 3306 publish tại 127.0.0.1. Spring Data JPA sẽ tạo ba bảng `users`, `books`, `loans` khi chạy app.

## 2. Cấu hình và chạy

File `src/main/resources/application.properties` đã cấu hình trực tiếp MySQL tại `jdbc:mysql://127.0.0.1:3306/library_db` với tài khoản root và mật khẩu của bài thực hành.

**Linux/macOS**

```bash
chmod +x gradlew
./gradlew test
./gradlew bootRun
```

**Windows (PowerShell)**

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

Lần đầu Gradle cần kết nối Internet để tải thư viện. Đợi console hiện thông báo `Started LibraryApplication` và giữ terminal mở. Dừng app bằng Ctrl+C, chạy lại lệnh bootRun để khởi động lại.

JWT có hạn một giờ. Mặc định app tạo khóa ngẫu nhiên mỗi lần chạy, nên đăng nhập lại sau khi khởi động lại. Nếu muốn giữ token qua lần khởi động, đặt biến môi trường `JWT_SECRET` thành khóa Base64 ngẫu nhiên ít nhất 32 byte (ví dụ tạo bằng `openssl rand -base64 32`). Giữ khóa JWT ở biến môi trường nếu có cấu hình JWT_SECRET.

### Chạy bằng VS Code (Java của Red Hat)

1. Chọn File → Open Folder, mở trực tiếp thư mục project `Quan ly thu vien`.
2. File `.vscode/settings.json` chỉ định JDK 17 có sẵn trên máy hiện tại cho Gradle và project Java. Nếu dùng máy khác, thay hai đường dẫn JDK 17 bằng đường dẫn đã cài trên máy đó.
3. Nếu VS Code đã import project trước đó bằng Java 25, mở Command Palette (Ctrl+Shift+P), chạy **Java: Clean Java Language Server Workspace** và chọn khởi động lại. Đợi Gradle import xong.
4. Mở `src/main/java/vn/library/LibraryApplication.java` và bấm **Run** trên hàm `main()` do extension Java của Red Hat cung cấp. Cấu hình MySQL đã nằm trong application.properties.

Java Language Server của Red Hat có thể dùng JDK mặc định đi kèm extension. Gradle Wrapper 8.14.3 cần chạy với JDK tương thích, ở đây là JDK 17.

### Cấu hình Cloudinary (ảnh bìa tùy chọn)

Trong Cloudinary Console, vào Settings → API Keys để lấy Cloud Name, API Key và API Secret. Tạo file `application-local.properties` cùng cấp với `build.gradle` rồi điền giá trị tài khoản Cloudinary của bạn.

```properties
cloudinary.cloud-name=YOUR_CLOUD_NAME
cloudinary.api-key=YOUR_API_KEY
cloudinary.api-secret=YOUR_API_SECRET
```

File này đã được bỏ qua trong Git. Khởi động lại ứng dụng sau khi điền. Có thể dùng ba biến môi trường `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` nếu muốn. Khi chưa cấu hình Cloudinary, CRUD sách vẫn chạy nếu không gửi file ảnh.

## 3. Tài khoản và dữ liệu mẫu

| Username | Password | Role |
| --- | --- | --- |
| admin | Admin123! | ADMIN |
| user | User123! | USER |

DataSeeder tạo ba sách Java căn bản (5 bản), Spring Boot thực hành (3 bản), SQL nhập môn (4 bản). Mật khẩu demo được lưu dưới dạng BCrypt. Mỗi sách mẫu có `sampleCode` cố định, giúp nhận diện dù đã sửa tên. Khi khởi động lại, sách và tài khoản đang tồn tại được giữ dữ liệu hiện tại.

## 4. Chạy Postman

1. Mở Postman → Import → chọn `postman/Quan ly thu vien.postman_collection.json`.
2. Mở collection **Quản lý thư viện**. Trong Variables, kiểm tra `baseUrl` là `http://localhost:8080`.
3. Bấm Send từng request từ 01 đến 15. Có thể dùng Run collection khi đã hiểu trình tự.
4. Xem Status và tab Test Results sau mỗi request. Request 13, 14, 15 có mã lỗi mong đợi và vẫn phải pass test.

| Request | Mã mong đợi | Nội dung |
| --- | --- | --- |
| 01 | 200 | Lưu adminToken |
| 02 | 200 | Xem danh sách |
| 03 | 201 | Lưu newBookId |
| 04 | 200 | Xem sách vừa thêm |
| 05 | 200 | Sửa sách |
| 06 | 204 | Xóa sách vừa thêm |
| 07 | 200 | Lưu userToken |
| 08 | 200 | Tìm JAVA_BASIC, lưu borrowBookId và số bản ban đầu |
| 09 | 200 | Mượn một bản |
| 10 | 200 | Số bản giảm một |
| 11 | 200 | Trả một bản |
| 12 | 200 | Số bản trở về ban đầu |
| 13 | 409 | Trả lần hai |
| 14 | 403 | USER thử thêm sách |
| 15 | 401 | Không gửi token |

Sau 13, có thể bấm lại 12 để kiểm tra số bản vẫn giữ nguyên. Nếu dừng demo giữa 09 và 11, hãy trả sách trước khi chạy lại. Sách dùng để mượn là sách mẫu JAVA_BASIC trên trang đầu (size 100), khác sách thêm và xóa ở 03–06.

**Xem và dán token thủ công**

Response 01 hoặc 07 có dạng `{"accessToken":"eyJ..."}`. Copy giá trị accessToken, mở Authorization của request cần dùng, chọn Bearer Token và dán chuỗi token vào ô Token (Postman tự thêm chữ Bearer). Collection đã cấu hình tự lưu và sử dụng đúng adminToken hoặc userToken. Request 15 chọn No Auth.

**Body mẫu thêm/sửa sách có ảnh (request 03 và 05)**

Trong Postman chọn Body → form-data. Ô `book` có Content-Type riêng là `application/json`. Bật checkbox ở dòng `image` rồi chọn một ảnh trên máy (tối đa 5 MB).

| Key | Type | Value |
| --- | --- | --- |
| book | Text | JSON bên dưới |
| image | File | Chọn ảnh bìa, ví dụ cover.jpg (tùy chọn) |

JSON cho ô book.

```json
{"title":"Java thực hành","author":"Học viên","availableCopies":2}
```

Postman tự tạo header multipart/form-data kèm boundary. Nếu chỉ gửi JSON qua Body → raw → JSON, API thêm và sửa sách vẫn hỗ trợ như trước.

Response chứa `imageUrl` (đường dẫn HTTPS Cloudinary hoặc null nếu chưa có ảnh). Khi sửa mà bỏ dòng image, ảnh cũ được giữ nguyên. Bấm request 04 để xem URL ảnh vừa thêm, rồi mở URL đó để xem ảnh. Cloudinary lưu file ảnh, MySQL lưu đường dẫn. Ảnh cũ trên Cloudinary vẫn nằm trong Media Library sau khi thay ảnh hoặc xóa sách.

Body mượn/trả sách (thay 1 bằng ID ở request 08).

```json
{"bookId":1}
```

## 5. API

| Method và route | Quyền | Thành công |
| --- | --- | --- |
| POST /api/auth/login | Công khai | 200 |
| GET /api/books?page=0&size=10 | ADMIN, USER | 200 |
| GET /api/books/{id} | ADMIN, USER | 200 |
| POST /api/books | ADMIN | 201 |
| PUT /api/books/{id} | ADMIN | 200 |
| DELETE /api/books/{id} | ADMIN | 204 |
| POST /api/books/borrow | ADMIN, USER | 200 |
| POST /api/books/return | ADMIN, USER | 200 |

page đếm từ 0, size từ 1 đến 100. Response danh sách gồm content, page, size, totalElements, totalPages. availableCopies là số bản đang còn để cho mượn. Sửa sách bằng PUT cần gửi đầy đủ title, author và availableCopies. POST và PUT nhận JSON hoặc multipart/form-data, phần book là JSON và phần image là file tùy chọn.

Lỗi nghiệp vụ trả JSON có trường message. Dữ liệu sai trả 400, sách không tồn tại trả 404. Sách hết bản, đang mượn cùng đầu sách, trả sách không có phiếu đang mượn hoặc xóa sách có lịch sử mượn trả 409.

## 6. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
| --- | --- |
| Communications link failure | Mở MySQL Server; kiểm tra host, port trong application.properties |
| Unknown database | Tạo library_db trước khi chạy |
| Access denied for user | Kiểm tra username và password trong application.properties |
| Java version sai | Cài JDK 17 và chỉnh JAVA_HOME |
| Gradle không tải được dependency | Kiểm tra Internet, proxy hoặc kho Maven Central |
| Port 8080 already in use | Dừng app khác dùng cổng 8080 hoặc cấu hình SERVER_PORT và sửa baseUrl |
| 401 | Đăng nhập lại, kiểm tra token và Authorization |
| 403 | Kiểm tra quyền và biến token đang dùng |
| 409 khi mượn | Xem số bản và trả phiếu đang mượn trước khi thử lại |
| 415 khi thêm/sửa có ảnh | Đặt Content-Type của dòng book là application/json, để Postman tự tạo header multipart/form-data |
| 413 | Chọn ảnh tối đa 5 MB |
| 503 khi upload | Điền cấu hình Cloudinary rồi khởi động lại app |
| 502 khi upload | Kiểm tra Cloudinary API Key, API Secret và kết nối Internet |
| ID rỗng | Bấm request 03 hoặc 08 trước, xem biến collection |

## 7. Ôn bài và kiểm tra dữ liệu

Đọc [docs/ON-BAI.md](docs/ON-BAI.md). Để quan sát MySQL, chạy các câu SQL sau trong library_db.

```sql
SELECT id, username, role FROM users;
SELECT id, title, author, available_copies, sample_code, image_url FROM books;
SELECT id, user_id, book_id, borrowed_at, returned_at FROM loans;
```

Kiểm tra seed bằng cách ghi số dòng và nội dung books/users, sửa một sách, khởi động lại app rồi so sánh. Sau 09–13, xem loans để thấy ngày trả được cập nhật cùng số lượng sách.

## 8. Trạng thái bàn giao

Workspace không có đề chấm chính thức. Phạm vi triển khai theo yêu cầu bài thực hành. Đã đọc build.gradle của [repo lớp](https://github.com/hunghx/BRSE-PTON-NI260625-MD4-SS12-SpringSecurity), sử dụng Spring Boot 4.2.0 và JJWT 0.13.0; chưa mở được cây mã nguồn do giới hạn truy cập.  project chọn Spring Boot 3.5.5 cùng Java 17 để dùng cấu trúc Spring MVC quen thuộc.

Đã chạy `./gradlew test --no-daemon` với Java 17 sau khi thêm Cloudinary: 14/14 test đi kèm source thành công, gồm nghiệp vụ sách, JWT và các request JSON/multipart qua MockMvc. Hai test kiểm tra cấu hình/file ảnh Cloudinary được chạy riêng ở local và cũng thành công. Đã tải dependency Cloudinary 2.6.0 sau khi được người dùng đồng ý. Collection có 15 request và đã kiểm tra cấu trúc, cú pháp script bằng Postman Collection SDK.

Chưa thử upload ảnh thật vì cần tài khoản Cloudinary được cấu hình ở máy chạy app. Chưa chạy collection trong ứng dụng Postman và chưa xác minh transaction hoặc seed qua hai lần khởi động trên MySQL trong môi trường Codex.
