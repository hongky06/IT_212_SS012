package com.example.account.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity ánh xạ tới bảng accounts trong cơ sở dữ liệu.
 * Lưu trữ thông tin đăng ký tài khoản cơ bản của khách hàng.
 */
@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    /**
     * Khóa chính, tự động tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Họ và tên khách hàng.
     */
    @Column(name = "full_name", nullable = false)
    private String fullName;

    /**
     * Số điện thoại khách hàng.
     */
    @Column(name = "phone", nullable = false, unique = true, length = 20)
    private String phone;

    /**
     * Email khách hàng.
     */
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Số Căn cước công dân.
     */
    @Column(name = "citizen_id", nullable = false, unique = true, length = 12)
    private String citizenId;

    /**
     * Số tài khoản ngân hàng được cấp phát tự động.
     */
    @Column(name = "account_number", unique = true, length = 20)
    private String accountNumber;

    /**
     * Trạng thái tài khoản hiện tại.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AccountStatus status;

    /**
     * Thời điểm tạo bản ghi đăng ký.
     */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Phương thức callback được gọi tự động bởi JPA trước khi persist (lưu lần đầu).
     * Dùng để gán giá trị thời gian hiện tại cho createdAt.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
