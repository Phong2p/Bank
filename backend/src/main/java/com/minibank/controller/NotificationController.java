package com.minibank.controller;

import com.minibank.entity.Notification;
import com.minibank.entity.User;
import com.minibank.service.AuthService;
import com.minibank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller cung cấp API xem và cập nhật trạng thái thông báo của người dùng.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final AuthService authService;
    private final NotificationService notificationService;

    /**
     * Lấy danh sách thông báo của người dùng hiện tại.
     */
    @GetMapping("/me")
    public ResponseEntity<List<Notification>> getMyNotifications(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(notificationService.getMyNotifications(user.getId()));
    }

    /**
     * Đánh dấu một thông báo của người dùng hiện tại là đã đọc.
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(Authentication auth, @PathVariable Long id) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(notificationService.markAsRead(id, user.getId()));
    }
}
