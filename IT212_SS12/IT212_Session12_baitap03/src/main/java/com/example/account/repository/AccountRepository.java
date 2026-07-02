package com.example.account.repository;

import com.example.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface đảm nhiệm việc tương tác với cơ sở dữ liệu
 * cho Entity Account, kế thừa từ Spring Data JPA.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Hàm kiểm tra xem một email đã được sử dụng để đăng ký hay chưa.
     *
     * @param email Email cần kiểm tra.
     * @return true nếu đã tồn tại, false nếu chưa.
     */
    boolean existsByEmail(String email);

    /**
     * Hàm kiểm tra xem một số CCCD đã được sử dụng để đăng ký hay chưa.
     *
     * @param citizenId Số CCCD cần kiểm tra.
     * @return true nếu đã tồn tại, false nếu chưa.
     */
    boolean existsByCitizenId(String citizenId);
}
