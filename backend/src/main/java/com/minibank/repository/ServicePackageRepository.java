package com.minibank.repository;

import com.minibank.entity.ServicePackage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu gói dịch vụ viễn thông.
 */
public interface ServicePackageRepository extends JpaRepository<ServicePackage, Long> {
    /**
     * Tìm danh sách gói dịch vụ theo trạng thái hoạt động.
     *
     * @param status trạng thái gói dịch vụ
     * @return danh sách gói dịch vụ phù hợp
     */
    List<ServicePackage> findByStatus(String status);
}
