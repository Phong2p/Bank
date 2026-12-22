package com.minibank.repository;

import com.minibank.entity.UserPromotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu mã khuyến mãi đã lưu của người dùng.
 */
public interface UserPromotionRepository extends JpaRepository<UserPromotion, Long> {
    /**
     * Lấy danh sách khuyến mãi mà người dùng đã nhận.
     *
     * @param userId ID người dùng
     * @return danh sách khuyến mãi của người dùng
     */
    List<UserPromotion> findByUserId(Long userId);

    /**
     * Kiểm tra người dùng đã nhận chương trình khuyến mãi cụ thể hay chưa.
     *
     * @param userId ID người dùng
     * @param promotionId ID chương trình khuyến mãi
     * @return true nếu người dùng đã nhận khuyến mãi, ngược lại là false
     */
    boolean existsByUserIdAndPromotionId(Long userId, Long promotionId);
}
