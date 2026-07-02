package com.example.account.service;

import com.example.account.dto.AccountRequest;
import com.example.account.dto.AccountResponse;
import com.example.account.entity.Account;
import com.example.account.entity.AccountStatus;
import com.example.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

/**
 * Class triển khai cụ thể các logic nghiệp vụ đăng ký tài khoản.
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    // Inject repository qua constructor (tạo tự động bằng @RequiredArgsConstructor của Lombok)
    private final AccountRepository accountRepository;

    /**
     * Hàm xử lý logic chính cho việc tạo mới tài khoản.
     * Gắn @Transactional để đảm bảo toàn vẹn dữ liệu (sẽ tự động rollback nếu xảy ra lỗi).
     */
    @Override
    @Transactional
    public AccountResponse registerAccount(AccountRequest request) {
        
        // 1. Kiểm tra nghiệp vụ: Email đã tồn tại hay chưa
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại trong hệ thống.");
        }

        // 2. Kiểm tra nghiệp vụ: Số CCCD đã tồn tại hay chưa
        if (accountRepository.existsByCitizenId(request.getCitizenId())) {
            throw new IllegalArgumentException("Số CCCD đã tồn tại trong hệ thống.");
        }

        // 3. Logic sinh tự động số tài khoản
        String newAccountNumber = generateRandomAccountNumber();

        // 4. Xây dựng Entity để lưu xuống database
        Account account = Account.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .citizenId(request.getCitizenId())
                .accountNumber(newAccountNumber)
                .status(AccountStatus.PENDING) // Mặc định trạng thái là PENDING theo yêu cầu
                .build();

        // 5. Yêu cầu Repository lưu thông tin vào CSDL
        Account savedAccount = accountRepository.save(account);

        // 6. Map kết quả sang DTO Response để trả về Controller
        return AccountResponse.builder()
                .accountId(savedAccount.getId())
                .accountNumber(savedAccount.getAccountNumber())
                .status(savedAccount.getStatus().name())
                .build();
    }

    /**
     * Hàm private xử lý logic sinh số tài khoản ngân hàng ngẫu nhiên gồm 9 chữ số.
     *
     * @return Chuỗi số tài khoản.
     */
    private String generateRandomAccountNumber() {
        Random random = new Random();
        int min = 100000000;
        int max = 999999999;
        // Sinh random trong khoảng từ 100.000.000 đến 999.999.999 để đảm bảo luôn có 9 chữ số
        int randomNumber = random.nextInt((max - min) + 1) + min;
        return String.valueOf(randomNumber);
    }
}
