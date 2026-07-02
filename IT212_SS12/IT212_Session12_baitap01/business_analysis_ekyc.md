# Tài liệu Phân tích Nghiệp vụ (Business Analysis Document) - Hệ thống eKYC ABC Bank

**Vai trò:** Senior Business Analyst (10 năm kinh nghiệm FinTech/Digital Banking)
**Mục tiêu cốt lõi:** "Zero manual operation" - Tự động hóa hoàn toàn quy trình mở tài khoản.

---

## 1. Actors (Các tác nhân tham gia hệ thống)
*   **Khách hàng (Customer):** Người dùng cuối thực hiện tải app và đăng ký mở tài khoản.
*   **Hệ thống eKYC (eKYC System):** Hệ thống AI/Core chịu trách nhiệm bóc tách OCR, kiểm tra Liveness, và đối chiếu sinh trắc học.
*   **Hệ thống Core Banking (Core Banking System):** Hệ thống lõi của ngân hàng, chịu trách nhiệm lưu trữ thông tin khách hàng (CIF) và sinh số tài khoản.
*   **Hệ thống bên thứ 3 (NCA/Bộ Công An - Optional):** Hệ thống cơ sở dữ liệu quốc gia về dân cư để đối chiếu thực thể (nếu có tích hợp).

---

## 2. Business Flow (Luồng nghiệp vụ cơ bản)
1.  **Tải ứng dụng & Mở luồng:** Khách hàng tải ứng dụng ABC Bank và chọn "Mở tài khoản mới".
2.  **Đăng ký thông tin cơ bản:** Khách hàng nhập số điện thoại và xác thực mã OTP.
3.  **Chụp ảnh giấy tờ (OCR):** Khách hàng chụp ảnh 2 mặt của Căn cước công dân (CCCD). Hệ thống nhận diện, bóc tách thông tin (Họ tên, ngày sinh, số CCCD, địa chỉ, ngày hết hạn) và cảnh báo nếu ảnh mờ/giả mạo.
4.  **Kiểm tra sinh trắc học (Liveness Check):** Khách hàng quay video/quét khuôn mặt theo chỉ dẫn của hệ thống (quay trái, phải, chớp mắt...).
5.  **Đối chiếu dữ liệu (Face Matching):** Hệ thống so khớp khuôn mặt trên CCCD với khuôn mặt vừa quét.
6.  **Xác nhận thông tin:** Hệ thống hiển thị lại thông tin đã bóc tách. Khách hàng kiểm tra, bổ sung thông tin (nếu cần: Email, Nghề nghiệp) và xác nhận.
7.  **Phê duyệt tự động:** Hệ thống kiểm tra các quy tắc nghiệp vụ (độ tuổi, danh sách đen, tính hợp lệ của giấy tờ).
8.  **Cấp tài khoản:** Nếu hợp lệ, Core Banking tạo mã khách hàng (CIF), cấp số tài khoản và gửi SMS/Email thông báo thành công.

---

## 3. Functional Requirements (Yêu cầu chức năng)
*   **FR01 - Xác thực OTP:** Hệ thống phải gửi và xác thực mã OTP qua số điện thoại đăng ký.
*   **FR02 - Nhận dạng ký tự quang học (OCR):** Hệ thống phải trích xuất chính xác >=95% thông tin từ ảnh chụp 2 mặt CCCD.
*   **FR03 - Phát hiện gian lận giấy tờ (Fraud Detection):** Hệ thống phải phát hiện được giấy tờ bị chỉnh sửa, chụp lại từ màn hình, hoặc giấy tờ giả mạo.
*   **FR04 - Kiểm tra thực thể sống (Liveness Check):** Hệ thống phải phát hiện và chặn các trường hợp dùng ảnh tĩnh, video phát lại hoặc mặt nạ (Anti-spoofing).
*   **FR05 - So khớp khuôn mặt (Face Matching):** Hệ thống phải so sánh và chấm điểm độ tương đồng giữa khuôn mặt thực tế và ảnh trên CCCD.
*   **FR06 - Kiểm tra tính hợp lệ (Validation):** Hệ thống tự động kiểm tra khách hàng có nằm trong Blacklist, AML (Anti-Money Laundering) hay đã có tài khoản tại ABC Bank chưa.
*   **FR07 - Tự động cấp số tài khoản:** Hệ thống tự động gọi API tới Core Banking để tạo CIF và số tài khoản ngay khi vượt qua mọi bước kiểm tra.

---

## 4. Non-Functional Requirements (Yêu cầu phi chức năng)
*   **NFR01 - Performance (Hiệu năng):** Toàn bộ quy trình eKYC (từ lúc chụp ảnh đến khi có kết quả OCR/Liveness) không được vượt quá 5 giây/request.
*   **NFR02 - Availability (Tính sẵn sàng):** Hệ thống phải đảm bảo uptime 99.99%, hoạt động 24/7 không cần nhân sự trực ca phê duyệt.
*   **NFR03 - Security (Bảo mật):**
    *   Toàn bộ dữ liệu PII (Personally Identifiable Information) phải được mã hóa in-transit và at-rest.
    *   Tuân thủ tiêu chuẩn PCI-DSS và các quy định của Ngân hàng Nhà nước về eKYC.
*   **NFR04 - Usability (Tính khả dụng):** Giao diện UI/UX phải trực quan, có hướng dẫn bằng giọng nói hoặc hình ảnh động minh họa cho bước chụp CCCD và Liveness check.

---

## 5. Assumptions & Business Rules (Giả định & Quy tắc nghiệp vụ)
### Giả định (Assumptions)
*   Khách hàng sử dụng thiết bị di động có camera (độ phân giải tối thiểu 720p) và có kết nối internet ổn định.
*   Các API kết nối với Core Banking và hệ thống kiểm tra Blacklist hoạt động ổn định và độ trễ thấp.

### Quy tắc nghiệp vụ (Business Rules)
*   **BR01:** Khách hàng phải từ đủ 18 tuổi trở lên (tính theo ngày tháng năm sinh trên CCCD).
*   **BR02:** Giấy tờ tùy thân phải là CCCD gắn chip hoặc hợp lệ theo quy định nhà nước, chưa hết hạn sử dụng.
*   **BR03:** Điểm số (Score) của quá trình Face Matching phải đạt ngưỡng tối thiểu >= 85% mới được tính là hợp lệ.
*   **BR04 (Zero Manual Rule):** Nếu bất kỳ bước nào (OCR, Liveness, AML) thất bại hoặc có nghi ngờ gian lận, hệ thống từ chối mở tài khoản tự động và yêu cầu khách hàng ra quầy (không chuyển cho giao dịch viên duyệt tay trên hệ thống digital).

---

## 6. Danh sách User Story
*   **US01:** *As a* Khách hàng, *I want to* đăng ký tài khoản bằng số điện thoại và OTP *So that* hệ thống có thể xác thực danh tính ban đầu của tôi.
*   **US02:** *As a* Khách hàng, *I want to* chụp ảnh 2 mặt CCCD của mình trực tiếp trên app *So that* tôi không phải nhập thông tin cá nhân bằng tay.
*   **US03:** *As a* Khách hàng, *I want to* được hệ thống hướng dẫn quét khuôn mặt (quay trái, phải) *So that* hệ thống biết tôi là người thật đang thực hiện giao dịch.
*   **US04:** *As a* Khách hàng, *I want to* xem lại thông tin cá nhân đã bóc tách và chỉnh sửa (nếu cho phép) *So that* tôi đảm bảo thông tin đăng ký với ngân hàng là chính xác.
*   **US05:** *As a* Khách hàng, *I want to* nhận được số tài khoản ngay lập tức sau khi hoàn tất *So that* tôi có thể thực hiện giao dịch ngân hàng ngay.
*   **US06:** *As a* Ngân hàng (Hệ thống), *I want to* tự động kiểm tra thông tin khách hàng qua danh sách đen (Blacklist) *So that* ngăn chặn rủi ro rửa tiền và tuân thủ pháp luật.

---

## 7. Danh sách Use Case
1.  **UC01 - Đăng ký số điện thoại:** Nhập SĐT, nhận và xác thực OTP.
2.  **UC02 - Chụp ảnh & Bóc tách thông tin (OCR):** Cấp quyền camera, chụp ảnh mặt trước/sau CCCD, hệ thống trả về text.
3.  **UC03 - Thực hiện Liveness Check:** Thực hiện các hành động theo yêu cầu (nháy mắt, mỉm cười) để hệ thống ghi nhận.
4.  **UC04 - So khớp khuôn mặt:** Hệ thống so sánh ảnh selfie và ảnh cắt từ CCCD.
5.  **UC05 - Xác nhận thông tin:** Hiển thị form thông tin đã điền sẵn, cho phép nhập thêm Email, Người giới thiệu.
6.  **UC06 - Đánh giá rủi ro (Risk Scoring):** Hệ thống chạy Rule Engine để kiểm tra độ tuổi, tính hợp lệ giấy tờ, danh sách đen AML.
7.  **UC07 - Khởi tạo tài khoản Core Banking:** Đẩy thông tin hợp lệ vào Core, tạo CIF, tạo Account Number.
8.  **UC08 - Gửi thông báo:** Gửi SMS/Email chào mừng kèm số tài khoản cho khách hàng.
