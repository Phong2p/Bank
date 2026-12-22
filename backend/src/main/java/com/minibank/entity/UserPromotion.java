package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity lưu trữ trạng thái mã khuyến mãi mà người dùng đã nhận và sử dụng.
 */
@Entity
@Table(name = "tbl_user_promotions",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "promotion_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserPromotion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String status; // AVAILABLE, USED, EXPIRED

    @Column(name = "claimed_at", nullable = false)
    private LocalDateTime claimedAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    /**
     * Khởi tạo thời điểm nhận khuyến mãi và trạng thái mặc định là AVAILABLE trước khi lưu mới.
     */
    @PrePersist
    public void prePersist() {
        if (claimedAt == null) claimedAt = LocalDateTime.now();
        if (status == null) status = "AVAILABLE";
    }
}
