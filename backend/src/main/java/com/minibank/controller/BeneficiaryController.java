package com.minibank.controller;

import com.minibank.entity.Beneficiary;
import com.minibank.entity.User;
import com.minibank.repository.BeneficiaryRepository;
import com.minibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller quản lý danh bạ người thụ hưởng của người dùng.
 */
@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {
    private final AuthService authService;
    private final BeneficiaryRepository beneficiaryRepo;

    /**
     * Lấy danh sách người thụ hưởng đã lưu của người dùng hiện tại.
     */
    @GetMapping
    public ResponseEntity<List<Beneficiary>> getMyBeneficiaries(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(beneficiaryRepo.findByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    /**
     * Lưu một người thụ hưởng mới vào danh bạ của người dùng sau khi kiểm tra trùng lặp.
     */
    @PostMapping
    public ResponseEntity<Beneficiary> saveBeneficiary(Authentication auth, @RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser(auth.getName());
        String accNum = body.get("accountNumber");
        if (accNum == null || accNum.isBlank()) {
            throw new IllegalArgumentException("Số tài khoản không được để trống");
        }
        if (beneficiaryRepo.existsByUserIdAndAccountNumber(user.getId(), accNum.trim())) {
            throw new IllegalStateException("Người nhận này đã có trong danh bạ");
        }
        return ResponseEntity.ok(beneficiaryRepo.save(Beneficiary.builder()
                .user(user)
                .bankName(body.getOrDefault("bankName", "MiniBank"))
                .accountNumber(accNum.trim())
                .accountHolderName(body.getOrDefault("accountHolderName", accNum.trim()))
                .nickname(body.getOrDefault("nickname", ""))
                .build()));
    }

    /**
     * Xóa người thụ hưởng khỏi danh bạ sau khi kiểm tra quyền sở hữu.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteBeneficiary(Authentication auth, @PathVariable Long id) {
        User user = authService.getCurrentUser(auth.getName());
        Beneficiary b = beneficiaryRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người nhận"));
        if (!b.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Không có quyền xóa người nhận này");
        }
        beneficiaryRepo.delete(b);
        return ResponseEntity.ok(Map.of("message", "Đã xóa người nhận khỏi danh bạ"));
    }
}
