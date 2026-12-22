package com.minibank.repository;

import com.minibank.entity.SavingsProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu sản phẩm tiết kiệm ({@link SavingsProduct}).
 */
public interface SavingsProductRepository extends JpaRepository<SavingsProduct, Long> {
    /**
     * Tìm danh sách sản phẩm tiết kiệm theo trạng thái.
     *
     * @param status trạng thái sản phẩm tiết kiệm
     * @return danh sách sản phẩm tiết kiệm có trạng thái tương ứng
     */
    List<SavingsProduct> findByStatus(String status);
}
