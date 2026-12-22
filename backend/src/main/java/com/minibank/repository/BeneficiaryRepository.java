package com.minibank.repository;

import com.minibank.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu danh bạ người thụ hưởng ({@link Beneficiary}).
 */
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    /**
     * Lấy danh sách người thụ hưởng của một người dùng theo thứ tự thời gian tạo giảm dần.
     *
     * @param userId ID người dùng
     * @return danh sách người thụ hưởng
     */
    List<Beneficiary> findByUserIdOrderByCreatedAtDesc(Long userId);
    /**
     * Kiểm tra số tài khoản đã tồn tại trong danh bạ người thụ hưởng của người dùng hay chưa.
     *
     * @param userId        ID người dùng
     * @param accountNumber số tài khoản người thụ hưởng
     * @return true nếu đã tồn tại, ngược lại false
     */
    boolean existsByUserIdAndAccountNumber(Long userId, String accountNumber);
}
