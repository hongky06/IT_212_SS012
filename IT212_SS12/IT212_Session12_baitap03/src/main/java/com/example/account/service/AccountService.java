package com.example.account.service;

import com.example.account.dto.AccountRequest;
import com.example.account.dto.AccountResponse;

/**
 * Interface định nghĩa các nghiệp vụ liên quan đến Account.
 */
public interface AccountService {

    /**
     * Thực hiện nghiệp vụ đăng ký mở tài khoản cơ bản.
     *
     * @param request DTO chứa thông tin đăng ký của khách hàng.
     * @return AccountResponse - DTO chứa thông tin kết quả (accountId, accountNumber, status).
     */
    AccountResponse registerAccount(AccountRequest request);
}
