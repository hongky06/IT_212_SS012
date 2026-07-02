# Software Requirements Specification (SRS) - ABC Bank eKYC System

---

## Phần 1: Introduction (Giới thiệu chung)

### 1.1 Purpose (Mục đích tài liệu)
Tài liệu Software Requirements Specification (SRS) này được lập ra nhằm mô tả chi tiết các yêu cầu kỹ thuật, chức năng và phi chức năng cho hệ thống Mở tài khoản trực tuyến (eKYC) của ABC Bank. Tài liệu đóng vai trò là bản thiết kế chuẩn mực để đội ngũ Development tiến hành lập trình và đội ngũ QA xây dựng kịch bản kiểm thử (Test Cases), đảm bảo sản phẩm đáp ứng đúng nghiệp vụ đã được Ban Giám Đốc phê duyệt.

### 1.2 Scope (Phạm vi hệ thống eKYC)
Hệ thống eKYC cho phép khách hàng cá nhân mới đăng ký mở tài khoản thanh toán tại ABC Bank hoàn toàn qua ứng dụng di động. Mục tiêu cốt lõi là đạt được "Zero manual operation", tự động hóa hoàn toàn quy trình nhận diện, bóc tách thông tin giấy tờ, xác thực khuôn mặt và cấp số tài khoản mà không cần bất kỳ sự can thiệp thủ công nào từ giao dịch viên.

### 1.3 Definitions, Acronyms (Định nghĩa & Thuật ngữ)
*   **eKYC (Electronic Know Your Customer):** Định danh khách hàng điện tử.
*   **OCR (Optical Character Recognition):** Công nghệ nhận dạng ký tự quang học, dùng để bóc tách thông tin từ ảnh chụp CCCD.
*   **Liveness Check:** Công nghệ kiểm tra thực thể sống, đảm bảo người thực hiện là người thật chứ không phải ảnh/video phát lại.
*   **Face Matching:** Công nghệ so khớp khuôn mặt giữa người thật và ảnh trên giấy tờ.
*   **CIF (Customer Information File):** Mã hồ sơ thông tin khách hàng duy nhất trên hệ thống Core Banking.
*   **AML (Anti-Money Laundering):** Phòng chống rửa tiền.
*   **NCA:** Cơ sở dữ liệu Quốc gia về Dân cư.

---

## Phần 2: Overall Description (Mô tả tổng quan)

### 2.1 Product Perspective (Góc nhìn sản phẩm)
Hệ thống eKYC là một module tích hợp trực tiếp trên ứng dụng Mobile Banking hiện tại của ABC Bank. Hệ thống đóng vai trò như một gateway đầu vào, giao tiếp với các hệ thống AI Platform (để xử lý OCR/Liveness) và Core Banking (để khởi tạo tài khoản). 

### 2.2 User Classes and Characteristics (Đặc điểm người dùng)
*   **Khách hàng cá nhân (End User):** Công dân Việt Nam từ 18 tuổi trở lên, có thiết bị Smartphone (iOS/Android) có camera và kết nối Internet. Có mức độ hiểu biết cơ bản về sử dụng ứng dụng di động.
*   **Hệ thống AI/Core (System Actors):** Hoạt động ngầm, tự động xử lý hàng ngàn request đồng thời mà không có giao diện người dùng trực tiếp trong luồng này.

### 2.3 Constraints (Các giới hạn về luật pháp, công nghệ)
*   **Luật pháp:** Phải tuân thủ các quy định của Ngân hàng Nhà nước Việt Nam về eKYC (Nghị định/Thông tư quy định về mở tài khoản trực tuyến).
*   **Công nghệ:** Camera thiết bị của người dùng có thể mờ hoặc ánh sáng môi trường kém, đòi hỏi AI phải có khả năng từ chối khéo léo và yêu cầu chụp lại. Việc tích hợp với Core Banking cũ (Legacy System) có thể gặp giới hạn về tốc độ API.

---

## Phần 3: Specific Functional Requirements (Yêu cầu chức năng chi tiết)

### 3.1 Module: Đăng ký tài khoản
*   **FR-REG-01:** Hệ thống cung cấp màn hình nhập Số điện thoại.
*   **FR-REG-02:** Hệ thống sinh mã OTP (6 số) và gửi SMS tới số điện thoại vừa nhập. Thời gian hiệu lực của OTP là 3 phút.
*   **FR-REG-03:** Hệ thống xác thực mã OTP nhập vào. Nếu sai quá 5 lần, khóa tính năng đăng ký của SĐT này trong 30 phút.

### 3.2 Module: Upload & Đọc CCCD (OCR)
*   **FR-OCR-01:** Mở camera trong app để khách hàng chụp ảnh mặt trước và mặt sau CCCD (không cho phép tải ảnh từ thư viện để chống gian lận).
*   **FR-OCR-02:** Hệ thống phát hiện độ mờ/lóa và yêu cầu chụp lại nếu chất lượng ảnh không đạt yêu cầu (< 70% độ rõ nét).
*   **FR-OCR-03:** Trích xuất các trường dữ liệu: Số CCCD, Họ tên, Ngày sinh, Giới tính, Quê quán, Nơi thường trú, Ngày hết hạn.
*   **FR-OCR-04:** Phát hiện Fraud: Cảnh báo và từ chối nếu phát hiện ảnh chụp từ màn hình thiết bị khác hoặc giấy tờ bị cắt ghép, tẩy xóa.

### 3.3 Module: Xác thực khuôn mặt (Liveness Check & Face Match)
*   **FR-LIV-01:** Yêu cầu khách hàng đưa mặt vào khung hình tròn, thực hiện các hành động ngẫu nhiên: Quay trái, quay phải, mỉm cười, chớp mắt.
*   **FR-LIV-02:** Hệ thống từ chối (Anti-spoofing) nếu phát hiện mặt nạ 3D, ảnh tĩnh hoặc video giả mạo.
*   **FR-LIV-03:** So khớp Face Matching: Cắt ảnh khuôn mặt từ CCCD và so khớp với khuôn mặt Liveness. Hệ thống chỉ chấp nhận nếu điểm tương đồng (Similarity Score) >= 85%.

### 3.4 Module: Kích hoạt tài khoản
*   **FR-ACT-01:** Hiển thị màn hình xác nhận toàn bộ thông tin đã trích xuất, cho phép user nhập thêm Email.
*   **FR-ACT-02:** Gửi dữ liệu qua hệ thống Rule Engine/AML để quét Blacklist. Nếu dính Blacklist -> Từ chối mở tài khoản.
*   **FR-ACT-03:** Nếu mọi điều kiện hợp lệ, gọi API tới Core Banking để tạo mã CIF và Account Number tự động.
*   **FR-ACT-04:** Hiển thị thông báo thành công và gửi Email/SMS Welcome chứa số tài khoản.

---

## Phần 4: Non-Functional Requirements (Yêu cầu phi chức năng)

### 4.1 Security (Bảo mật)
*   **NFR-SEC-01:** Toàn bộ ảnh CCCD, Video khuôn mặt và thông tin PII phải được mã hóa AES-256 at-rest tại database và TLS 1.2+ in-transit khi truyền tải qua API.
*   **NFR-SEC-02:** Không lưu trữ dữ liệu nhạy cảm (ảnh CCCD) trên cache của thiết bị di động người dùng sau khi giao dịch hoàn tất.
*   **NFR-SEC-03:** Tuân thủ tiêu chuẩn bảo mật PCI-DSS và các nghị định về bảo vệ dữ liệu cá nhân (NDCP).

### 4.2 Performance (Hiệu năng)
*   **NFR-PER-01:** API xử lý OCR trả kết quả trong tối đa **3 giây** kể từ khi nhận được ảnh.
*   **NFR-PER-02:** API Liveness Check và Face Matching trả kết quả trong tối đa **2 giây**.
*   **NFR-PER-03:** Hệ thống có khả năng chịu tải đồng thời (Concurrency) ít nhất 500 CCU (Concurrent Users) mà không bị suy giảm hiệu năng.

### 4.3 Availability (Tính sẵn sàng)
*   **NFR-AVA-01:** Thời gian hoạt động (Uptime) của toàn bộ luồng eKYC phải đạt 99.99%.
*   **NFR-AVA-02:** Có cơ chế Auto-Scaling cho các container xử lý AI vào các khung giờ cao điểm để tránh nghẽn cổ chai.

---

## Phần 5: Visual Diagram (Sơ đồ trực quan)

Dưới đây là Use Case Diagram mô tả sự tương tác giữa Khách hàng và các thành phần Hệ thống trong quá trình eKYC:

```mermaid
flowchart LR
    %% Actors
    Customer((Khách Hàng))
    CoreSystem((Core Banking))
    AISystem((Hệ thống AI eKYC))

    %% Use Cases
    subgraph App["ABC Bank eKYC App"]
        direction TB
        UC1([Đăng ký SĐT & OTP])
        UC2([Chụp ảnh CCCD])
        UC3([Xác thực khuôn mặt])
        UC4([Xác nhận thông tin])
        UC5([Tạo CIF & Tài khoản])
    end
    
    Customer --> UC1
    Customer --> UC2
    Customer --> UC3
    Customer --> UC4
    
    UC2 -- "Gửi ảnh (OCR & Fraud)" --> AISystem
    UC3 -- "Gửi Video (Liveness & Face Match)" --> AISystem
    
    UC4 -. "<<include>> Kích hoạt" .-> UC5
    
    UC5 -- "Gọi API tạo CIF/Account" --> CoreSystem
```
