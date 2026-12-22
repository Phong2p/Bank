package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity lưu trữ mã QR thanh toán gắn với tài khoản ngân hàng.
 */
@Entity
@Table(name = "tbl_qr_codes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QrCode {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "qr_payload", nullable = false, length = 255)
    private String qrPayload;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private BankAccount account;

    /**
     * Khởi tạo thời điểm tạo mã QR trước khi lưu mới xuống cơ sở dữ liệu.
     */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
