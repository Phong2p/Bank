package com.minibank.repository;

import com.minibank.entity.TopUpRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu yêu cầu nạp tiền.
 */
public interface TopUpRequestRepository extends JpaRepository<TopUpRequest, Long> {
    /**
     * Tìm danh sách yêu cầu nạp tiền thuộc các tài khoản chỉ định, sắp xếp mới nhất trước.
     *
     * @param accountIds danh sách ID tài khoản ngân hàng
     * @return danh sách yêu cầu nạp tiền
     */
    List<TopUpRequest> findByAccountIdInOrderByCreatedAtDesc(List<Long> accountIds);

    /**
     * Lấy toàn bộ yêu cầu nạp tiền trong hệ thống, sắp xếp mới nhất trước.
     *
     * @return danh sách tất cả yêu cầu nạp tiền
     */
    List<TopUpRequest> findAllByOrderByCreatedAtDesc();

    /**
     * Tìm danh sách yêu cầu nạp tiền theo trạng thái xử lý, sắp xếp mới nhất trước.
     *
     * @param status trạng thái yêu cầu nạp tiền
     * @return danh sách yêu cầu nạp tiền phù hợp
     */
    List<TopUpRequest> findByStatusOrderByCreatedAtDesc(String status);
}
