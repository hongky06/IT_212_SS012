package com.example.account.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * DTO nhận dữ liệu đầu vào cho quá trình đăng ký tài khoản từ client.
 */
@Data
public class AccountRequest {

    /**
     * Họ tên khách hàng.
     */
    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    /**
     * Số điện thoại khách hàng.
     */
    @NotBlank(message = "Số điện thoại không được để trống")
    private String phone;

    /**
     * Email khách hàng, yêu cầu chuẩn định dạng email.
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    /**
     * Số CCCD, sử dụng regex để bắt buộc nhập đúng 12 chữ số.
     */
    @NotBlank(message = "CCCD không được để trống")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phải bao gồm đúng 12 chữ số")
    private String citizenId;
}
