package com.minibank.controller;

import com.minibank.entity.BankAccount;
import com.minibank.entity.QrCode;
import com.minibank.entity.User;
import com.minibank.repository.BankAccountRepository;
import com.minibank.repository.QrCodeRepository;
import com.minibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller cung cấp các API quản lý tài khoản ngân hàng, mã QR và mã PIN của người dùng.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AuthService authService;
    private final BankAccountRepository accountRepo;
    private final QrCodeRepository qrRepo;
    private final PasswordEncoder passwordEncoder;

    /**
     * Lấy danh sách tài khoản ngân hàng thuộc người dùng hiện tại và các hồ sơ cùng CCCD.
     */
    @GetMapping("/me")
    public ResponseEntity<List<BankAccount>> getMyAccounts(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> relatedUserIds = authService.getRelatedUserIdsByCitizenId(user);
        return ResponseEntity.ok(accountRepo.findByUserIdIn(relatedUserIds));
    }

    /**
     * Kiểm tra và trả về thông tin người nhận theo số tài khoản để xác thực trước khi chuyển tiền.
     */
    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyRecipient(@RequestParam String accountNumber) {
        BankAccount acc = accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản người nhận"));
        if (!"ACTIVE".equals(acc.getStatus())) {
            throw new IllegalStateException("Tài khoản người nhận đang bị khóa");
        }
        return ResponseEntity.ok(Map.of(
                "accountNumber", acc.getAccountNumber(),
                "fullName", acc.getUser().getFullName(),
                "status", acc.getStatus()
        ));
    }

    /**
     * Lấy hoặc khởi tạo mã QR nội bộ cho tài khoản thuộc quyền sở hữu của người dùng.
     */
    @GetMapping("/{id}/qr")
    public ResponseEntity<Map<String, String>> getInternalQr(@PathVariable Long id, Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        BankAccount acc = accountRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!acc.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Không có quyền truy cập tài khoản này");
        }
        QrCode qr = qrRepo.findByAccountId(id).orElseGet(() ->
                qrRepo.save(QrCode.builder()
                        .account(acc)
                        .qrPayload("MINIBANK:" + acc.getAccountNumber() + ":" + user.getFullName())
                        .build()));
        return ResponseEntity.ok(Map.of(
                "accountNumber", acc.getAccountNumber(),
                "qrPayload", qr.getQrPayload()
        ));
    }

    /**
     * Xác thực mã PIN của tài khoản ngân hàng cụ thể.
     */
    @PostMapping("/{id}/verify-pin")
    public ResponseEntity<Map<String, Object>> verifyAccountPin(@PathVariable Long id, Authentication auth, @RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> relatedIds = authService.getRelatedUserIdsByCitizenId(user);
        BankAccount acc = accountRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!relatedIds.contains(acc.getUser().getId())) {
            throw new SecurityException("Không có quyền truy cập tài khoản này");
        }
        String pin = body.get("pin");
        boolean valid = (acc.getPinHash() == null)
                ? "123456".equals(pin)
                : (pin != null && passwordEncoder.matches(pin, acc.getPinHash()));
        if (!valid) {
            throw new IllegalArgumentException("Mã PIN tài khoản không chính xác");
        }
        return ResponseEntity.ok(Map.of("valid", true));
    }

    /**
     * Đổi mã PIN cho tài khoản ngân hàng sau khi kiểm tra mã PIN hiện tại.
     */
    @PutMapping("/{id}/pin")
    public ResponseEntity<Map<String, String>> changeAccountPin(@PathVariable Long id, Authentication auth, @RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> relatedIds = authService.getRelatedUserIdsByCitizenId(user);
        BankAccount acc = accountRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!relatedIds.contains(acc.getUser().getId())) {
            throw new SecurityException("Không có quyền thao tác tài khoản này");
        }
        String oldPin = body.get("oldPin");
        String newPin = body.get("newPin");
        boolean oldValid = (acc.getPinHash() == null)
                ? "123456".equals(oldPin)
                : (oldPin != null && passwordEncoder.matches(oldPin, acc.getPinHash()));
        if (!oldValid) {
            throw new IllegalArgumentException("Mã PIN hiện tại của tài khoản không đúng");
        }
        if (newPin == null || !newPin.matches("^[0-9]{6}$")) {
            throw new IllegalArgumentException("Mã PIN mới phải gồm đúng 6 chữ số");
        }
        acc.setPinHash(passwordEncoder.encode(newPin));
        accountRepo.save(acc);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật mã PIN cho tài khoản " + acc.getAccountNumber()));
    }

    /**
     * Đóng tài khoản ngân hàng sau khi xác thực quyền, mã PIN và đảm bảo số dư bằng 0.
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<Map<String, String>> closeAccount(@PathVariable Long id, Authentication auth, @RequestBody Map<String, String> body) {
        User actor = authService.getCurrentUser(auth.getName());
        BankAccount acc = accountRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));

        if (!"ADMIN".equals(actor.getRole())) {
            List<Long> relatedIds = authService.getRelatedUserIdsByCitizenId(actor);
            if (!relatedIds.contains(acc.getUser().getId())) {
                throw new SecurityException("Bạn không có quyền hủy tài khoản này");
            }
        }
        if ("CLOSED".equals(acc.getStatus())) {
            throw new IllegalStateException("Tài khoản này đã được hủy trước đó");
        }
        String pin = body.get("pin");
        boolean pinValid = (acc.getPinHash() == null)
                ? "123456".equals(pin)
                : (pin != null && passwordEncoder.matches(pin, acc.getPinHash()));
        if (!pinValid) {
            throw new IllegalArgumentException("Mã PIN xác thực chủ tài khoản không chính xác");
        }
        if (acc.getBalance().compareTo(java.math.BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Tài khoản vẫn còn số dư (" + acc.getBalance() + " VND). Vui lòng rút/chuyển hết tiền trước khi hủy.");
        }

        acc.setStatus("CLOSED");
        accountRepo.save(acc);
        return ResponseEntity.ok(Map.of("message", "Đã hủy tài khoản " + acc.getAccountNumber() + " thành công"));
    }
}
