package com.minibank.repository;

import com.minibank.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu nhật ký kiểm toán hệ thống ({@link AuditLog}).
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    /**
     * Lấy toàn bộ bản ghi nhật ký kiểm toán theo thứ tự thời gian tạo giảm dần.
     *
     * @return danh sách nhật ký kiểm toán mới nhất trước
     */
    List<AuditLog> findAllByOrderByCreatedAtDesc();
}
