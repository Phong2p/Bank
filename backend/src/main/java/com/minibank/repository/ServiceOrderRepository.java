package com.minibank.repository;

import com.minibank.entity.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu đơn hàng dịch vụ viễn thông.
 */
public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    /**
     * Tìm danh sách đơn hàng dịch vụ thuộc các tài khoản chỉ định, sắp xếp mới nhất trước.
     *
     * @param accountIds danh sách ID tài khoản ngân hàng
     * @return danh sách đơn hàng dịch vụ
     */
    List<ServiceOrder> findByAccountIdInOrderByCreatedAtDesc(List<Long> accountIds);
}
