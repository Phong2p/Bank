package com.minibank.repository;

import com.minibank.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu tài khoản tiết kiệm ({@link SavingsAccount}).
 */
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {
    /**
     * Lấy danh sách tài khoản tiết kiệm thuộc danh sách ID tài khoản ngân hàng theo ngày mở giảm dần.
     *
     * @param bankAccountIds danh sách ID tài khoản ngân hàng
     * @return danh sách tài khoản tiết kiệm sắp xếp theo ngày mở giảm dần
     */
    List<SavingsAccount> findByBankAccountIdInOrderByOpenDateDesc(List<Long> bankAccountIds);
}
