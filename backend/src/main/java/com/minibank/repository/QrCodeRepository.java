package com.minibank.repository;

import com.minibank.entity.QrCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Repository truy vấn dữ liệu mã QR của tài khoản ({@link QrCode}).
 */
public interface QrCodeRepository extends JpaRepository<QrCode, Long> {
    /**
     * Tìm mã QR theo ID tài khoản ngân hàng.
     *
     * @param accountId ID tài khoản ngân hàng
     * @return Optional chứa thông tin mã QR nếu tồn tại
     */
    Optional<QrCode> findByAccountId(Long accountId);
}
