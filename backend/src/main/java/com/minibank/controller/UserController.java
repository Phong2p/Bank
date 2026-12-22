package com.minibank.controller;

import com.minibank.entity.User;
import com.minibank.repository.UserRepository;
import com.minibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller xử lý các API quản lý thông tin cá nhân, mật khẩu và mã PIN của người dùng.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final AuthService authService;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    /**
     * Lấy thông tin hồ sơ cá nhân của người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @return thông tin chi tiết của người dùng hiện tại
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getProfile(Authentication auth) {
        User u = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "fullName", u.getFullName(),
                "email", u.getEmail(),
                "phoneNumber", u.getPhoneNumber() != null ? u.getPhoneNumber() : "",
                "citizenId", u.getCitizenId() != null ? u.getCitizenId() : "",
                "role", u.getRole(),
                "status", u.getStatus()
        ));
    }

    /**
     * Cập nhật thông tin hồ sơ cá nhân (họ tên, email, số điện thoại, CCCD/CMND) của người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @param body dữ liệu các trường thông tin cần cập nhật
     * @return thông báo kết quả và thông tin cá nhân sau khi cập nhật
     */
    @PutMapping("/me")
    public ResponseEntity<Map<String, Object>> updateProfile(Authentication auth, @RequestBody Map<String, String> body) {
        User u = authService.getCurrentUser(auth.getName());
        if (body.get("fullName") != null && !body.get("fullName").isBlank()) {
            u.setFullName(body.get("fullName").trim());
        }
        if (body.get("email") != null && !body.get("email").isBlank()) {
            u.setEmail(body.get("email").trim());
        }
        if (body.get("phoneNumber") != null) {
            u.setPhoneNumber(body.get("phoneNumber").trim());
        }
        if (body.get("citizenId") != null) {
            u.setCitizenId(body.get("citizenId").trim());
        }
        userRepo.save(u);
        return ResponseEntity.ok(Map.of(
                "message", "Cập nhật thông tin cá nhân thành công",
                "fullName", u.getFullName(),
                "email", u.getEmail(),
                "phoneNumber", u.getPhoneNumber() != null ? u.getPhoneNumber() : "",
                "citizenId", u.getCitizenId() != null ? u.getCitizenId() : ""
        ));
    }

    /**
     * Đổi mật khẩu đăng nhập cho người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @param body chứa mật khẩu cũ (oldPassword) và mật khẩu mới (newPassword)
     * @return thông báo đổi mật khẩu thành công
     */
    @PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(Authentication auth, @RequestBody Map<String, String> body) {
        User u = authService.getCurrentUser(auth.getName());
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || !passwordEncoder.matches(oldPassword, u.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải tối thiểu 6 ký tự");
        }
        u.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }

    /**
     * Xác thực mã PIN giao dịch của người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @param body chứa mã PIN cần kiểm tra
     * @return kết quả xác thực mã PIN hợp lệ
     */
    @PostMapping("/me/verify-pin")
    public ResponseEntity<Map<String, Object>> verifyPin(Authentication auth, @RequestBody Map<String, String> body) {
        User u = authService.getCurrentUser(auth.getName());
        String pin = body.get("pin");
        if (pin == null || pin.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã PIN");
        }
        // Fallback cho tài khoản cũ chưa có pinHash: mặc định là 123456
        boolean valid = (u.getPinHash() == null)
                ? "123456".equals(pin)
                : passwordEncoder.matches(pin, u.getPinHash());
        if (!valid) {
            throw new IllegalArgumentException("Mã PIN không chính xác");
        }
        return ResponseEntity.ok(Map.of("valid", true, "message", "Xác thực mã PIN thành công"));
    }

    /**
     * Đổi mã PIN giao dịch cho người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @param body chứa mã PIN cũ (oldPin) và mã PIN mới gồm 6 chữ số (newPin)
     * @return thông báo đổi mã PIN thành công
     */
    @PutMapping("/me/pin")
    public ResponseEntity<Map<String, String>> changePin(Authentication auth, @RequestBody Map<String, String> body) {
        User u = authService.getCurrentUser(auth.getName());
        String oldPin = body.get("oldPin");
        String newPin = body.get("newPin");
        boolean oldValid = (u.getPinHash() == null)
                ? "123456".equals(oldPin)
                : (oldPin != null && passwordEncoder.matches(oldPin, u.getPinHash()));
        if (!oldValid) {
            throw new IllegalArgumentException("Mã PIN hiện tại không đúng");
        }
        if (newPin == null || !newPin.matches("^[0-9]{6}$")) {
            throw new IllegalArgumentException("Mã PIN mới phải gồm đúng 6 chữ số");
        }
        u.setPinHash(passwordEncoder.encode(newPin));
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("message", "Đổi mã PIN thành công"));
    }
}
