package com.example.account.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO đóng gói dữ liệu trả về cho client sau khi đăng ký thành công.
 */
@Data
@Builder
public class AccountResponse {
    
    /**
     * ID hệ thống của tài khoản.
     */
    private Long accountId;

    /**
     * Số tài khoản ngân hàng sinh tự động.
     */
    private String accountNumber;

    /**
     * Trạng thái của tài khoản (VD: PENDING).
     */
    private String status;
}
