package com.minibank.service;

import com.minibank.entity.AuditLog;
import com.minibank.entity.Notification;
import com.minibank.entity.User;
import com.minibank.repository.AuditLogRepository;
import com.minibank.repository.NotificationRepository;
import com.minibank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dịch vụ quản lý thông báo cho người dùng và gửi thông báo toàn hệ thống.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepo;
    private final UserRepository userRepo;
    private final AuditLogRepository auditLogRepo;

    /**
     * Tạo và lưu một thông báo mới cho người dùng cụ thể.
     */
    public void notify(User user, String title, String message, String type) {
        notificationRepo.save(Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build());
    }

    /**
     * Lấy danh sách thông báo của người dùng sắp xếp theo thời gian tạo mới nhất.
     */
    public List<Notification> getMyNotifications(Long userId) {
        return notificationRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Đánh dấu một thông báo là đã đọc sau khi kiểm tra quyền sở hữu.
     */
    public Notification markAsRead(Long id, Long userId) {
        Notification n = notificationRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông báo"));
        if (!n.getUser().getId().equals(userId)) {
            throw new SecurityException("Không có quyền thao tác thông báo này");
        }
        n.setRead(true);
        return notificationRepo.save(n);
    }

    /**
     * Gửi thông báo hàng loạt tới toàn bộ khách hàng và ghi nhận nhật ký kiểm toán.
     */
    @Transactional
    public int broadcastToAllCustomers(User admin, String title, String message, String type) {
        if (title == null || title.isBlank() || message == null || message.isBlank()) {
            throw new IllegalArgumentException("Tiêu đề và nội dung thông báo không được để trống");
        }
        List<User> customers = userRepo.findAll().stream()
                .filter(u -> "CUSTOMER".equals(u.getRole()))
                .toList();

        List<Notification> batch = customers.stream()
                .map(u -> Notification.builder()
                        .user(u)
                        .title(title.trim())
                        .message(message.trim())
                        .type(type != null && !type.isBlank() ? type : "SYSTEM")
                        .isRead(false)
                        .build())
                .toList();
        notificationRepo.saveAll(batch);

        auditLogRepo.save(AuditLog.builder()
                .action("BROADCAST_NOTIFICATION")
                .targetType("Notification")
                .targetId(0L)
                .details("Gửi thông báo toàn hệ thống (" + batch.size() + " khách hàng): " + title.trim())
                .actor(admin)
                .build());

        return batch.size();
    }
}
