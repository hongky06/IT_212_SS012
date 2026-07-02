package com.example.account.controller;

import com.example.account.dto.AccountRequest;
import com.example.account.dto.AccountResponse;
import com.example.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý các HTTP request (REST API) liên quan đến tài khoản.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    // Dependency Injection qua constructor
    private final AccountService accountService;

    /**
     * API endpoint tiếp nhận yêu cầu đăng ký mở tài khoản.
     *
     * @param request Payload (JSON) chứa thông tin đăng ký, được kiểm tra bằng @Valid.
     * @return ResponseEntity bọc AccountResponse kèm mã HTTP 201 (Created).
     */
    @PostMapping("/register")
    public ResponseEntity<AccountResponse> registerAccount(
            @Valid @RequestBody AccountRequest request) {
        
        // Gọi xuống tầng Service để xử lý logic nghiệp vụ
        AccountResponse response = accountService.registerAccount(request);
        
        // Trả về JSON cho client với Status code 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
