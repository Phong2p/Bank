package com.minibank.repository;

import com.minibank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Repository truy vấn dữ liệu người dùng hệ thống.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Tìm người dùng theo tên đăng nhập.
     *
     * @param username tên đăng nhập
     * @return đối tượng Optional chứa người dùng nếu tồn tại
     */
    Optional<User> findByUsername(String username);

    /**
     * Kiểm tra tên đăng nhập đã tồn tại trong hệ thống hay chưa.
     *
     * @param username tên đăng nhập cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại là false
     */
    boolean existsByUsername(String username);

    /**
     * Kiểm tra địa chỉ email đã được đăng ký hay chưa.
     *
     * @param email địa chỉ email cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại là false
     */
    boolean existsByEmail(String email);

    /**
     * Tìm danh sách người dùng theo số căn cước công dân / CMND.
     *
     * @param citizenId số CCCD/CMND
     * @return danh sách người dùng có cùng số định danh
     */
    List<User> findByCitizenId(String citizenId);
}
