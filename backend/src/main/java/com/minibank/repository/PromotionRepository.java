package com.minibank.repository;

import com.minibank.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu chương trình khuyến mãi ({@link Promotion}).
 */
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    /**
     * Tìm danh sách chương trình khuyến mãi theo trạng thái.
     *
     * @param status trạng thái khuyến mãi
     * @return danh sách khuyến mãi có trạng thái tương ứng
     */
    List<Promotion> findByStatus(String status);
}
