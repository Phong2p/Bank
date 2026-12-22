package com.minibank.repository;

import com.minibank.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu thông báo của người dùng ({@link Notification}).
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    /**
     * Lấy danh sách thông báo của một người dùng theo thứ tự thời gian tạo giảm dần.
     *
     * @param userId ID người dùng
     * @return danh sách thông báo mới nhất trước
     */
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
