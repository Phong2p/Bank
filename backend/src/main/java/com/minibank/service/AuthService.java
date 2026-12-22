package com.minibank.service;

import com.minibank.dto.LoginRequest;
import com.minibank.dto.RegisterRequest;
import com.minibank.entity.BankAccount;
import com.minibank.entity.User;
import com.minibank.repository.BankAccountRepository;
import com.minibank.repository.UserRepository;
import com.minibank.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Dịch vụ xử lý xác thực người dùng, đăng ký tài khoản và truy vấn thông tin người dùng hiện tại.
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final BankAccountRepository accountRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Xác thực thông tin đăng nhập của người dùng và tạo JWT token nếu hợp lệ.
     */
    public Map<String, Object> login(LoginRequest req) {
        User user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu"));
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new IllegalStateException("Tài khoản người dùng đang bị khóa");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return Map.of(
                "token", token,
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "role", user.getRole(),
                "citizenId", user.getCitizenId() != null ? user.getCitizenId() : ""
        );
    }

    /**
     * Đăng ký người dùng mới, khởi tạo tài khoản ngân hàng mặc định và trả về thông tin kèm JWT token.
     */
    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        if (req.getUsername() == null || req.getUsername().isBlank() || req.getPassword() == null || req.getPassword().length() < 6) {
            throw new IllegalArgumentException("Tên đăng nhập không được trống và mật khẩu tối thiểu 6 ký tự");
        }
        if (req.getPin() == null || !req.getPin().matches("^[0-9]{6}$")) {
            throw new IllegalArgumentException("Mã PIN phải gồm đúng 6 chữ số");
        }
        if (userRepo.existsByUsername(req.getUsername())) {
            throw new IllegalStateException("Tên đăng nhập đã tồn tại");
        }
        if (req.getEmail() != null && userRepo.existsByEmail(req.getEmail())) {
            throw new IllegalStateException("Email đã được sử dụng");
        }

        String encodedPin = passwordEncoder.encode(req.getPin());
        User user = userRepo.save(User.builder()
                .username(req.getUsername().trim())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .pinHash(encodedPin)
                .fullName(req.getFullName() != null && !req.getFullName().isBlank() ? req.getFullName().trim() : req.getUsername())
                .email(req.getEmail() != null ? req.getEmail().trim() : req.getUsername() + "@minibank.local")
                .phoneNumber(req.getPhoneNumber())
                .citizenId(req.getCitizenId() != null ? req.getCitizenId().trim() : null)
                .role("CUSTOMER")
                .status("ACTIVE")
                .build());

        String accNum = "MB" + (10000000 + new Random().nextInt(90000000));
        BankAccount newAcc = accountRepo.save(BankAccount.builder()
                .accountNumber(accNum)
                .balance(new BigDecimal("1000000.00"))
                .currency("VND")
                .status("ACTIVE")
                .pinHash(encodedPin)
                .user(user)
                .build());

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return Map.of(
                "token", token,
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "role", user.getRole(),
                "accountNumber", newAcc.getAccountNumber(),
                "citizenId", user.getCitizenId() != null ? user.getCitizenId() : ""
        );
    }

    /**
     * Lấy thông tin thực thể người dùng theo tên đăng nhập.
     */
    public User getCurrentUser(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
    }

    /**
     * Lấy danh sách ID các người dùng liên quan có cùng số CCCD (hoặc chỉ ID hiện tại nếu chưa có CCCD).
     */
    public List<Long> getRelatedUserIdsByCitizenId(User user) {
        if (user.getCitizenId() != null && !user.getCitizenId().isBlank()) {
            return userRepo.findByCitizenId(user.getCitizenId()).stream().map(User::getId).toList();
        }
        return List.of(user.getId());
    }
}
