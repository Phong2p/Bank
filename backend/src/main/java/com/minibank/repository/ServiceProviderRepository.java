package com.minibank.repository;

import com.minibank.entity.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu nhà cung cấp dịch vụ.
 */
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    /**
     * Tìm danh sách nhà cung cấp dịch vụ theo trạng thái hoạt động.
     *
     * @param status trạng thái nhà cung cấp
     * @return danh sách nhà cung cấp phù hợp
     */
    List<ServiceProvider> findByStatus(String status);
}
