# Ôn bài Quản lý thư viện

## 1. Mở project để tìm code

Toàn bộ Java nằm trong `src/main/java/vn/library/`.

| File | Vai trò |
| --- | --- |
| LibraryApplication.java | Hàm main khởi động Spring Boot |
| controller/AuthController.java | Nhận yêu cầu đăng nhập |
| controller/BookController.java | Nhận các yêu cầu sách |
| service/AuthService.java | Kiểm tra mật khẩu và gọi sinh JWT |
| service/BookService.java | Xử lý danh sách, CRUD, mượn, trả và lưu URL ảnh bìa |
| service/CloudinaryService.java | Upload file ảnh và trả URL |
| repository/UserRepository.java | Tìm tài khoản |
| repository/BookRepository.java | Truy vấn sách |
| repository/LoanRepository.java | Tìm phiếu mượn |
| entity/User.java, Book.java, Loan.java | Ánh xạ ba bảng MySQL |
| dto/*.java | Các lớp POJO chứa dữ liệu nhận vào và trả về API, có constructor, getter và setter |
| security/JwtService.java | Sinh và kiểm JWT |
| security/JwtFilter.java | Đọc Bearer Token và xác định người dùng |
| config/SecurityConfig.java | Định nghĩa quyền và chế độ stateless |
| config/DataSeeder.java | Tạo tài khoản và sách mẫu |
| error/ApiExceptionHandler.java | Trả thông báo lỗi JSON |

Hãy mở `src/main/resources/application.properties` để xem cấu hình MySQL.

## 2. Ví dụ đăng nhập lấy token (request 01 hoặc 07)

Postman gửi POST /api/auth/login với body JSON.

```json
{"username":"user","password":"User123!"}
```

1. `SecurityConfig.securityFilterChain()` cho phép POST /api/auth/login đi qua mà không cần token.
2. `AuthController.login()` dùng `@RequestBody` nhận JSON và `@Valid` kiểm tra DTO LoginRequest. Hàm gọi AuthService.
3. `AuthService.login()` gọi `UserRepository.findByUsername()` để tìm dòng trong bảng users. BCryptPasswordEncoder dùng `matches()` so sánh mật khẩu nhập với passwordHash.
4. Nếu hợp lệ, gọi `JwtService.generateToken()`. JJWT tạo token gồm subject là username, thời điểm phát hành và hết hạn, rồi ký bằng khóa bí mật.
5. `LoginResponse` chỉ có accessToken. Postman tự lưu token vào biến userToken hoặc adminToken theo request.
6. Các request tiếp theo có header Authorization với giá trị Bearer và token. `JwtFilter.doFilterInternal()` lấy chuỗi token, gọi `JwtService.getUsername()` để kiểm chữ ký và hạn bằng JJWT. Filter tìm User trong MySQL, tạo Authentication có username và role trong SecurityContext. Spring Security đọc role để quyết định route nào được phép.

## 3. Ví dụ mượn sách (request 09)

Postman dùng userToken từ 07, bookId lấy từ 08.

```json
{"bookId":1}
```

Ví dụ ID 1 có 5 bản đang còn.

1. JwtFilter xác minh token rồi lưu Authentication. `SecurityConfig.securityFilterChain()` cho ADMIN và USER gửi POST /api/books/borrow.
2. `BookController.borrow()` nhận BorrowRequest và Principal. Hàm lấy bookId và gọi `principal.getName()` để biết username đang đăng nhập.
3. `BookService.borrow()` mở transaction bằng `@Transactional`. `findBookForUpdate()` gọi `BookRepository.findByIdForUpdate()`, khóa hàng sách trong MySQL để các yêu cầu đồng thời không cùng thay đổi số bản.
4. `findUser()` tìm User. `LoanRepository.findByUserIdAndBookIdAndReturnedAtIsNull()` tìm phiếu đang mượn của chính tài khoản này với sách đã chọn. Có phiếu hoặc số bản bằng 0 thì ném lỗi 409.
5. Giảm availableCopies từ 5 xuống 4, lưu Book qua bookRepository.save(). Tạo Loan chứa User, Book và ngày mượn rồi lưu qua loanRepository.save(). returnedAt đang null.
6. `toLoanResponse()` map sang DTO LoanResponse, trả dữ liệu phiếu và số bản còn. Khi hàm thành công, transaction commit vào MySQL. Request 10 GET chi tiết sách sẽ thấy số bản là 4.

Khi trả ở request 11, `BookController.returnBook()` gọi `BookService.returnBook()`. Hàm tìm cùng người và sách, chỉ lấy phiếu có returnedAt null. Hàm đặt returnedAt và tăng availableCopies lên 5 trong một transaction. Request 13 tìm lại phiếu đang mượn, không có nên trả 409 và giữ số bản là 5.

### Vì sao dùng DTO?

DTO định nghĩa dữ liệu API được nhận và được trả, ví dụ BookRequest chứa title, author và availableCopies. BookResponse chứa ID, tên sách, tác giả, số bản, mã sách mẫu và URL ảnh bìa. Entity dùng cho ánh xạ MySQL. Trong AuthService và BookService, các hàm tạo DTO bằng tay nên dễ lần theo và không để lộ passwordHash.

### Vì sao lấy người mượn từ token?

Token đã được kiểm tra chữ ký và hạn. Principal được tạo từ tài khoản đã xác thực, do đó người dùng chỉ có thể tác động đến phiếu của mình dù họ đổi bookId trong Postman.

### Vì sao cùng transaction?

Một lần mượn phải giảm sách và tạo phiếu cùng thành công. Nếu lưu phiếu lỗi, transaction rollback cả thay đổi số bản. Khóa hàng sách giúp serialize các thao tác ghi lên một đầu sách trong thời gian transaction, tránh hai người cùng lấy bản cuối cùng.

## 4. Câu hỏi thầy có thể hỏi

**1. GET, POST, PUT, DELETE được dùng để làm gì?**

GET đọc danh sách hoặc chi tiết, POST tạo sách hoặc thực hiện đăng nhập/mượn/trả. PUT cập nhật thông tin đầy đủ của sách, DELETE xóa sách theo ID.

**2. Body, path variable và query parameter khác nhau thế nào?**

Body chứa JSON gửi lên, ví dụ BookRequest trong POST /api/books. Path variable là ID trong đường dẫn /api/books/{id}, còn query parameter như page và size nằm sau dấu ? trong URL.

**3. DTO và Entity dùng ở đâu?**

Entity ánh xạ bảng database bằng @Entity, ví dụ Book ánh xạ bảng books. DTO là dữ liệu giao tiếp với Postman, BookService map từ Book sang BookResponse.

**4. BCrypt làm gì?**

BCrypt tạo hash mật khẩu có salt, DataSeeder.seedUser() gọi encode() trước khi lưu. AuthService.login() dùng matches() để kiểm tra mật khẩu người dùng nhập với hash đã lưu.

**5. JWT được sinh và kiểm ở đâu?**

JwtService.generateToken() tạo và ký token sau khi kiểm tra tài khoản ở AuthService.login(). JwtFilter.doFilterInternal() gọi JwtService.getUsername() để JJWT xác minh chữ ký và hạn, sau đó lấy quyền từ MySQL.

**6. JWT được ký có nghĩa là đã mã hóa nội dung không?**

JWT ở project này là token ký, payload có thể đọc được khi giải mã Base64URL. Chữ ký giúp phát hiện dữ liệu bị thay đổi và token giả, vì vậy JWT chỉ chứa username cùng thông tin thời gian cần thiết.

**7. Xác thực và phân quyền là gì?**

Xác thực xác định tài khoản qua login hoặc token hợp lệ. Phân quyền dùng role ADMIN/USER trong SecurityConfig để quyết định tài khoản có được thực hiện route hay không.

**8. Khác nhau giữa 401 và 403?**

401 là chưa có thông tin xác thực hợp lệ, ví dụ thiếu token hoặc token hết hạn. 403 là đã xác thực nhưng thiếu quyền, ví dụ USER gọi POST /api/books.

**9. CommandLineRunner chạy khi nào?**

Spring Boot gọi DataSeeder.run() khi ứng dụng khởi động. Hàm kiểm tra username và sampleCode trước khi lưu nên chạy lại giữ dữ liệu đã tồn tại.

**10. Tại sao mượn/trả dùng @Transactional?**

BookService.borrow() và returnBook() tác động đồng thời đến books và loans. Transaction bảo đảm các thay đổi cùng commit hoặc rollback khi lỗi.

## 5. Tự tập demo trong 3 phút

- 0:00–0:30. Mở application.properties và chỉ MySQL URL. Mở DataSeeder.run() giải thích tài khoản mẫu và BCrypt. Bấm 01 rồi xem accessToken.
- 0:30–1:15. Bấm 02–06, chỉ các method trong BookController và BookService. Nói ADMIN được CRUD và DELETE trả 204.
- 1:15–2:15. Bấm 07, 08, 09, 10, 11, 12. Chỉ JwtFilter, Principal trong BookController.borrow() và @Transactional trong BookService.borrow()/returnBook(). Đọc số bản trước, sau khi mượn và trả.
- 2:15–3:00. Bấm 13, 14, 15. Giải thích 409 trả lần hai, 403 sai quyền, 401 thiếu token. Bấm lại 12 để thấy số bản giữ nguyên.

Tập demo với app đang chạy và collection đã import. Khi thầy hỏi, mở đúng file và hàm, giải thích bằng lời của mình.

## 6. Thêm hoặc sửa sách kèm ảnh

Request 03 và 05 dùng multipart/form-data. Trong cùng request, phần book chứa JSON được Spring chuyển thành BookRequest qua @RequestPart, phần image chứa MultipartFile.

1. `BookController.createWithImage()` hoặc `updateWithImage()` nhận hai phần dữ liệu, kiểm tra BookRequest bằng @Valid và gọi BookService.
2. `BookService.create()` hoặc `update()` gọi `CloudinaryService.uploadImage()` nếu có ảnh. SDK gửi file đến Cloudinary và lấy secure_url.
3. BookService gán URL vào Book.imageUrl, gọi bookRepository.save() để lưu sách vào MySQL rồi trả BookResponse có imageUrl.
4. Nếu bỏ file khi sửa sách, BookService giữ ảnh cũ. Khi dùng JSON thông thường, BookController.create() hoặc update() vẫn gọi cùng nghiệp vụ với image bằng null.

**@RequestBody và @RequestPart khác nhau thế nào?** @RequestBody dùng để nhận JSON của toàn bộ request. @RequestPart dùng khi request multipart có nhiều phần, giúp Spring đọc JSON và file riêng trong cùng một request.
