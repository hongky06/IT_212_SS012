# Sơ đồ Kiến trúc Hệ thống - Chức năng Đăng ký mở tài khoản

**Vai trò:** System Architect

Dưới đây là sơ đồ luồng dữ liệu (Data Flow) mô tả cách hệ thống xử lý một Request đăng ký mở tài khoản từ lúc Client gửi lên cho đến khi lưu xuống Database và trả về kết quả.

## 1. Sơ đồ luồng (Flowchart)

```mermaid
flowchart TD
    %% Định nghĩa các node
    Client([Client / Mobile App / Web])
    
    subgraph SpringBoot [Spring Boot Application]
        direction TB
        Controller[AccountController\n(REST API)]
        Service[AccountService\n(Business Logic)]
        Repository[AccountRepository\n(Data Access)]
    end
    
    DB[(Database\nMySQL/PostgreSQL)]
    
    %% Luồng đi xuống (Request)
    Client -- "1. POST /api/accounts/register\n(JSON: fullName, phone, email, citizenId)" --> Controller
    Controller -- "2. Tự động Validate DTO\n(@Valid)" --> Controller
    Controller -- "3. Chuyển tiếp Request DTO" --> Service
    
    Service -- "4. Query kiểm tra trùng lặp\n(email, citizenId)" --> Repository
    Repository -. "5. Kết quả kiểm tra (Boolean)" .-> Service
    
    Service -- "6. Logic:\n- Sinh Account Number tự động\n- Set Status = PENDING" --> Service
    
    Service -- "7. Gọi hàm save(entity)" --> Repository
    Repository -- "8. Chuyển đổi thành lệnh INSERT SQL" --> DB
    
    %% Luồng đi lên (Response)
    DB -. "9. Trả kết quả tạo thành công (Kèm ID)" .-> Repository
    Repository -. "10. Trả về Saved Entity" .-> Service
    Service -. "11. Map Entity sang Response DTO" .-> Controller
    Controller -. "12. Trả về Response JSON\n(HTTP Status 201 Created)" .-> Client
```

## 2. Giải thích chi tiết các thành phần

### 1. Client (Mobile App / Web Front-end)
*   **Vai trò:** Điểm khởi đầu của luồng nghiệp vụ. Nơi người dùng nhập thông tin và bấm nút "Đăng ký".
*   **Nhiệm vụ:** Đóng gói thông tin người dùng thành chuỗi JSON và gọi HTTP POST Request tới API của hệ thống Backend.

### 2. AccountController (Presentation Layer)
*   **Vai trò:** "Người tiếp tân" của hệ thống, đón nhận HTTP Request.
*   **Nhiệm vụ:** 
    *   Nhận chuỗi JSON từ Client và tự động Parse (chuyển đổi) thành Object `AccountRequest`.
    *   **Validation:** Chạy cơ chế kiểm tra tính hợp lệ dữ liệu (thông qua Annotation `@Valid`). Nếu sai định dạng (ví dụ CCCD không đủ 12 số, thiếu Email), nó sẽ lập tức chặn lại và ném ra lỗi `400 Bad Request`.
    *   Nếu dữ liệu sạch, nó gọi xuống tầng Service để xử lý tiếp.

### 3. AccountService (Business Logic Layer)
*   **Vai trò:** "Bộ não" của ứng dụng, chứa toàn bộ quy tắc nghiệp vụ cốt lõi.
*   **Nhiệm vụ:**
    *   **Business Logic:** Gọi tầng Repository để kiểm tra xem Email hay số CCCD đã từng đăng ký hay chưa. Nếu đã có, ném ra ngoại lệ từ chối phục vụ.
    *   **Generate account number:** Thực thi thuật toán sinh số ngẫu nhiên để cấp phát cho tài khoản mới.
    *   Khởi tạo Entity `Account` với thông tin khách hàng và đặt trạng thái mặc định là `PENDING`.
    *   Gọi tầng Repository để yêu cầu lưu dữ liệu và sau đó Map (chuyển đổi) kết quả sang định dạng DTO an toàn để trả ngược lên Controller.

### 4. AccountRepository (Data Access Layer)
*   **Vai trò:** "Người phiên dịch" giữa Code Java và Database.
*   **Nhiệm vụ:**
    *   Kế thừa Spring Data JPA, cung cấp các hàm thao tác DB có sẵn như `save()`, `existsByEmail()`.
    *   Chịu trách nhiệm dịch các lời gọi hàm Java thành các câu lệnh SQL (SELECT, INSERT) và quản lý kết nối xuống cơ sở dữ liệu.

### 5. Database (Cơ sở dữ liệu)
*   **Vai trò:** Nơi lưu trữ thông tin vật lý vĩnh viễn (Persistent Storage).
*   **Nhiệm vụ:**
    *   Tiếp nhận lệnh SQL từ Repository, thực thi ghi dữ liệu vào bảng `accounts` trên đĩa cứng.
    *   **Save database:** Sinh ra khóa chính tự động (Auto-increment ID) cho bản ghi vừa lưu.
    *   Trả kết quả xác nhận lưu thành công ngược lại cho Repository.
