package com.minibank.repository;

import com.minibank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Repository truy vấn dữ liệu giao dịch ngân hàng.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    /**
     * Tìm giao dịch theo khóa chống trùng lặp (idempotency key).
     *
     * @param idempotencyKey khóa định danh duy nhất của yêu cầu giao dịch
     * @return đối tượng Optional chứa giao dịch nếu tồn tại
     */
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    /**
     * Tìm lịch sử giao dịch liên quan đến danh sách tài khoản (với vai trò nguồn hoặc đích), sắp xếp mới nhất trước.
     *
     * @param accountIds danh sách ID tài khoản ngân hàng
     * @return danh sách giao dịch liên quan
     */
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount.id IN :accountIds OR t.toAccount.id IN :accountIds) ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountIds(@Param("accountIds") List<Long> accountIds);
}
