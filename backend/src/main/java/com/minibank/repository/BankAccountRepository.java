package com.minibank.repository;

import com.minibank.entity.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Repository truy vấn và thao tác dữ liệu tài khoản ngân hàng ({@link BankAccount}).
 */
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    /**
     * Tìm danh sách tài khoản ngân hàng theo ID người dùng.
     *
     * @param userId ID người dùng
     * @return danh sách tài khoản ngân hàng thuộc người dùng
     */
    List<BankAccount> findByUserId(Long userId);
    /**
     * Tìm danh sách tài khoản ngân hàng thuộc tập hợp các ID người dùng.
     *
     * @param userIds danh sách ID người dùng
     * @return danh sách tài khoản ngân hàng tương ứng
     */
    List<BankAccount> findByUserIdIn(List<Long> userIds);
    /**
     * Tìm tài khoản ngân hàng theo số tài khoản.
     *
     * @param accountNumber số tài khoản ngân hàng
     * @return Optional chứa tài khoản nếu tìm thấy
     */
    Optional<BankAccount> findByAccountNumber(String accountNumber);

    /**
     * Tìm tài khoản ngân hàng theo ID kèm khóa ghi bi quan (PESSIMISTIC_WRITE) để đảm bảo an toàn khi cập nhật số dư.
     *
     * @param id ID tài khoản ngân hàng
     * @return Optional chứa tài khoản đã được khóa để cập nhật
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM BankAccount a WHERE a.id = :id")
    Optional<BankAccount> findByIdForUpdate(@Param("id") Long id);
}
