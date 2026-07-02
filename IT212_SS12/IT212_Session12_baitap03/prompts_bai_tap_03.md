# Danh sách các Prompt sử dụng cho Bài tập 03

## Prompt 1: Thiết kế tài liệu Backend Architecture
**Nội dung:**
> Bạn là Senior Backend Architect chuyên thiết kế hệ thống Spring Boot.
>
> Tôi có tài liệu SRS cho chức năng "Đăng ký mở tài khoản cơ bản".
>
> Hãy phân tích yêu cầu nghiệp vụ và đưa ra thiết kế backend.
>
> Thông tin nghiệp vụ:
>
> Chức năng:
> Đăng ký mở tài khoản cơ bản.
>
> Input Request:
> - fullName: Họ tên khách hàng
> - phone: Số điện thoại
> - email: Email khách hàng
> - citizenId: Số CCCD
>
> Output Response:
> - accountId: ID tài khoản
> - accountNumber: Số tài khoản ngân hàng sinh tự động
> - status: Trạng thái tài khoản (PENDING hoặc ACTIVE)
>
> Yêu cầu phân tích:
> 1. Xác định Entity cần tạo.
> 2. Xác định DTO Request/Response.
> 3. Thiết kế Repository.
> 4. Thiết kế Service Interface và Service Implementation.
> 5. Thiết kế Controller API.
> 6. Đề xuất package structure chuẩn Spring Boot.
> 7. Mô tả flow xử lý request từ Client đến Database.
>
> Trình bày theo chuẩn tài liệu thiết kế backend. @[c:\Users\DoKhacQuyen\Documents\IT212\SS12\Bai_tap_02\prompts_srs.txt] và code

---

## Prompt 2: Sinh mã nguồn chuẩn MVC
**Nội dung:**
> Bạn là Senior Backend Developer Java Spring Boot.
>
> Hãy xây dựng source code hoàn chỉnh cho chức năng:
>
> "Đăng ký mở tài khoản cơ bản"
>
> Dựa trên SRS:
>
> Input:
> - fullName
> - phone
> - email
> - citizenId
>
> Output:
> - accountId
> - accountNumber
> - status
>
> Yêu cầu kỹ thuật:
>
> Framework:
> - Java 17
> - Spring Boot 3
> - Spring Data JPA
> - Hibernate
> - Lombok
> - Validation API
>
> Hãy sinh đầy đủ cấu trúc MVC:
>
> src/main/java/com/example/account
> ├── controller
> │   └── AccountController.java
> ├── service
> │   ├── AccountService.java
> │   └── AccountServiceImpl.java
> ├── repository
> │   └── AccountRepository.java
> ├── entity
> │   └── Account.java
> ├── dto
> │   ├── AccountRequest.java
> │   └── AccountResponse.java
> ├── exception
> │   └── GlobalExceptionHandler.java
>
> Yêu cầu Code Quality:
> 1. Entity:
> - Mapping database bằng JPA.
> - Có @Entity.
> - Có primary key.
> - Có createdAt.
> - Có enum AccountStatus.
> 
> 2. DTO Request:
> Validation:
> fullName: @NotBlank
> phone: @NotBlank
> email: @NotBlank, @Email
> citizenId: Custom validation: Bắt buộc 12 chữ số, Chỉ chứa số.
> 
> 3. Service:
> - Tạo accountNumber tự động.
> - Mặc định status = PENDING.
> - Kiểm tra email hoặc citizenId đã tồn tại.
> 
> 4. Controller:
> Tạo API: POST /api/accounts/register
> Request:
> {
>  "fullName":"Nguyen Van A",
>  "phone":"0900000000",
>  "email":"test@gmail.com",
>  "citizenId":"001234567890"
> }
> Response:
> {
>  "accountId":1,
>  "accountNumber":"123456789",
>  "status":"PENDING"
> }
> 
> 5. Code phải có:
> - JavaDoc cho class.
> - JavaDoc cho method.
> - Comment tiếng Việt giải thích logic quan trọng.
> - Clean Code.
> - Dependency Injection bằng constructor.
> - Không dùng field injection.
> 
> Hãy xuất toàn bộ code từng file riêng biệt.

---

## Prompt 3: Vẽ sơ đồ kiến trúc hệ thống
**Nội dung:**
> Bạn là System Architect.
> 
> Dựa trên chức năng:
> 
> "Đăng ký mở tài khoản cơ bản"
> 
> Hãy tạo sơ đồ kiến trúc hệ thống bằng Mermaid.
> 
> Luồng:
> 
> Client
>  -> Controller
>  -> Service
>  -> Repository
>  -> Database
> 
> Bao gồm:
> - API Request
> - Validation
> - Business Logic
> - Generate account number
> - Save database
> - Response trả về client
> 
> Sử dụng:
> mermaid
> flowchart
> 
> Giải thích từng thành phần bên dưới sơ đồ.
