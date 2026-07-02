# Tài liệu Thiết kế Backend - Chức năng Đăng ký mở tài khoản cơ bản

**Vai trò:** Senior Backend Architect
**Tech Stack:** Java, Spring Boot, Spring Data JPA, Hibernate, RESTful API.

---

## 1. Package Structure Đề xuất
Theo chuẩn thiết kế của Spring Boot (Layered Architecture), cấu trúc dự án sẽ được chia như sau:

```text
com.abcbank.ekyc
├── config            # Cấu hình hệ thống (Security, Swagger, JPA...)
├── controller        # Tiếp nhận HTTP Request (REST API)
├── dto               # Data Transfer Objects (Request/Response)
│   ├── request
│   └── response
├── entity            # Các thực thể ánh xạ tới Database
├── exception         # Xử lý ngoại lệ tập trung (@ControllerAdvice)
├── repository        # Tương tác với Database (Spring Data JPA)
├── service           # Xử lý logic nghiệp vụ
│   └── impl          # Triển khai Service
└── utils             # Các hàm tiện ích (Ví dụ: sinh số tài khoản ngẫu nhiên)
```

---

## 2. Thiết kế Entity
Thực thể `Account` lưu trữ thông tin đăng ký cơ bản của khách hàng.

```java
// File: src/main/java/com/abcbank/ekyc/entity/Account.java
package com.abcbank.ekyc.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "citizen_id", nullable = false, unique = true, length = 12)
    private String citizenId;

    @Column(name = "account_number", unique = true, length = 20)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AccountStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

// File: src/main/java/com/abcbank/ekyc/entity/AccountStatus.java
package com.abcbank.ekyc.entity;

public enum AccountStatus {
    PENDING, ACTIVE, REJECTED
}
```

---

## 3. Thiết kế DTO Request/Response
Sử dụng DTO để giao tiếp giữa Client và Controller, đảm bảo chỉ những dữ liệu cần thiết mới được phơi bày ra bên ngoài.

```java
// File: src/main/java/com/abcbank/ekyc/dto/request/AccountRegistrationRequest.java
package com.abcbank.ekyc.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AccountRegistrationRequest {

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0[3|5|7|8|9])+([0-9]{8})$", message = "Số điện thoại không hợp lệ")
    private String phone;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;

    @NotBlank(message = "Số CCCD không được để trống")
    @Pattern(regexp = "^[0-9]{12}$", message = "Số CCCD phải bao gồm 12 chữ số")
    private String citizenId;
}

// File: src/main/java/com/abcbank/ekyc/dto/response/AccountRegistrationResponse.java
package com.abcbank.ekyc.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRegistrationResponse {
    private Long accountId;
    private String accountNumber;
    private String status;
}
```

---

## 4. Thiết kế Repository
Interface kế thừa `JpaRepository` để thao tác trực tiếp với Database mà không cần viết lệnh SQL thủ công.

```java
// File: src/main/java/com/abcbank/ekyc/repository/AccountRepository.java
package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
    boolean existsByCitizenId(String citizenId);
    Optional<Account> findByAccountNumber(String accountNumber);
}
```

---

## 5. Thiết kế Service Interface và Service Implementation
Tầng Service xử lý các Logic nghiệp vụ (Business Logic) như kiểm tra trùng lặp thông tin, sinh số tài khoản.

```java
// File: src/main/java/com/abcbank/ekyc/service/AccountService.java
package com.abcbank.ekyc.service;

import com.abcbank.ekyc.dto.request.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.response.AccountRegistrationResponse;

public interface AccountService {
    AccountRegistrationResponse registerAccount(AccountRegistrationRequest request);
}

// File: src/main/java/com/abcbank/ekyc/service/impl/AccountServiceImpl.java
package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.dto.request.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.response.AccountRegistrationResponse;
import com.abcbank.ekyc.entity.Account;
import com.abcbank.ekyc.entity.AccountStatus;
import com.abcbank.ekyc.repository.AccountRepository;
import com.abcbank.ekyc.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountRegistrationResponse registerAccount(AccountRegistrationRequest request) {
        // 1. Validate tính duy nhất của dữ liệu (Phone, Email, CCCD)
        if (accountRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã tồn tại trong hệ thống!");
        }
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại trong hệ thống!");
        }
        if (accountRepository.existsByCitizenId(request.getCitizenId())) {
            throw new IllegalArgumentException("Số CCCD đã tồn tại trong hệ thống!");
        }

        // 2. Sinh số tài khoản ngân hàng tự động 
        // Logic giả lập: 10 chữ số, bắt đầu bằng tiền tố '88'
        String newAccountNumber = generateAccountNumber();

        // 3. Khởi tạo Entity
        Account account = Account.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .citizenId(request.getCitizenId())
                .accountNumber(newAccountNumber)
                .status(AccountStatus.PENDING) // Trạng thái mặc định ban đầu là PENDING (chờ duyệt KYC)
                .build();

        // 4. Lưu dữ liệu vào Database
        Account savedAccount = accountRepository.save(account);

        // 5. Trả về Response DTO
        return AccountRegistrationResponse.builder()
                .accountId(savedAccount.getId())
                .accountNumber(savedAccount.getAccountNumber())
                .status(savedAccount.getStatus().name())
                .build();
    }

    private String generateAccountNumber() {
        Random random = new Random();
        int suffix = 10000000 + random.nextInt(90000000); // Sinh random 8 số
        return "88" + suffix; 
    }
}
```

---

## 6. Thiết kế Controller API
Tầng tiếp nhận Request từ Client, Mapping dữ liệu và định tuyến tới Service.

```java
// File: src/main/java/com/abcbank/ekyc/controller/AccountController.java
package com.abcbank.ekyc.controller;

import com.abcbank.ekyc.dto.request.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.response.AccountRegistrationResponse;
import com.abcbank.ekyc.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/register")
    public ResponseEntity<AccountRegistrationResponse> registerAccount(
            @Valid @RequestBody AccountRegistrationRequest request) {
        
        // Gọi tới tầng Service xử lý nghiệp vụ
        AccountRegistrationResponse response = accountService.registerAccount(request);
        
        // Trả kết quả về cho Client với HTTP Status 201 (Created)
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
```

---

## 7. Mô tả flow xử lý request từ Client đến Database (Request/Response Lifecycle)

1.  **Client (Mobile App/Web):** Người dùng nhập form mở tài khoản và ấn nút Đăng ký. Client gửi một HTTP POST Request tới endpoint `/api/v1/accounts/register` với Body chứa dữ liệu JSON (`fullName`, `phone`, `email`, `citizenId`).
2.  **Dispatcher Servlet & Controller:** Spring Framework tiếp nhận Request. Framework tự động parse (deserialize) dữ liệu JSON thành object `AccountRegistrationRequest`.
    *   Annotation `@Valid` ở tham số truyền vào Controller sẽ tự động kích hoạt kiểm tra tính hợp lệ của dữ liệu (Validate không được để trống, định dạng Email, CCCD gồm 12 số,...). Nếu sai, ném ra ngoại lệ `MethodArgumentNotValidException`.
    *   Nếu dữ liệu hợp lệ, `AccountController` sẽ gọi hàm `registerAccount(request)` của interface `AccountService`.
3.  **Service Layer (`AccountServiceImpl`):**
    *   Hàm được đánh dấu `@Transactional` để đảm bảo tính toàn vẹn dữ liệu (Nếu lỗi sẽ rollback).
    *   Kiểm tra Business Logic: Gọi các hàm `existsBy...` của `AccountRepository` để kiểm tra trùng lặp SĐT, Email hoặc CCCD. Nếu đã tồn tại, ném ra `IllegalArgumentException`.
    *   Nếu dữ liệu an toàn, gọi logic sinh số tài khoản ngân hàng.
    *   Map thông tin từ DTO Request sang `Account` Entity, set thuộc tính `status` mặc định là `PENDING`.
    *   Gọi `accountRepository.save(account)` để yêu cầu lưu xuống DB.
4.  **Repository Layer & Database:**
    *   Hibernate (JPA Provider) sẽ sinh ra câu lệnh SQL `INSERT INTO accounts (...) VALUES (...)` tương ứng.
    *   Thực thi câu lệnh SQL vào CSDL (MySQL/PostgreSQL) thông qua JDBC. Dữ liệu được ghi thành công vào bảng `accounts` và DB trả về Auto-increment ID.
5.  **Return Response:**
    *   Hàm `save()` trả về chính đối tượng Entity sau khi đã lưu (có thêm `id` và `createdAt`).
    *   Service trích xuất `id`, `accountNumber`, `status` từ Entity để map sang DTO `AccountRegistrationResponse` và trả lại cho Controller.
    *   Controller nhận DTO, đóng gói thành đối tượng `ResponseEntity` và trả ngược JSON Response kèm theo mã **HTTP Status 201 (Created)** về cho Client. Hệ thống kết thúc một chu kỳ Request.
