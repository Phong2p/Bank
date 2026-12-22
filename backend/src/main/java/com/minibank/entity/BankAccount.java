package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho tài khoản ngân hàng của người dùng.
 */
@Entity
@Table(name = "tbl_bank_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 30)
    private String accountNumber;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, LOCKED, CLOSED

    @Column(name = "pin_hash")
    private String pinHash; // Mã PIN riêng cho từng tài khoản ngân hàng

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Thiết lập giá trị mặc định cho ngày tạo, ngày cập nhật, tiền tệ, trạng thái và số dư trước khi lưu mới.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (currency == null) currency = "VND";
        if (status == null) status = "ACTIVE";
        if (balance == null) balance = BigDecimal.ZERO;
    }

    /**
     * Cập nhật thời gian chỉnh sửa cuối cùng trước khi lưu thay đổi vào cơ sở dữ liệu.
     */
    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
