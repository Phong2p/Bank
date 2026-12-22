package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho người dùng (khách hàng hoặc quản trị viên) trong hệ thống.
 */
@Entity
@Table(name = "tbl_users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "citizen_id", length = 20)
    private String citizenId; // Số CCCD/CMND để liên kết danh sách tài khoản

    @Column(name = "pin_hash")
    private String pinHash; // Mã PIN bảo mật 6 chữ số (BCrypt)

    @Column(nullable = false, length = 20)
    private String role; // CUSTOMER, ADMIN

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, LOCKED

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Khởi tạo thời điểm tạo tài khoản và trạng thái mặc định là ACTIVE trước khi lưu mới.
     */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = "ACTIVE";
    }
}
