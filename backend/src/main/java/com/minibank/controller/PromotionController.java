package com.minibank.controller;

import com.minibank.entity.Promotion;
import com.minibank.entity.User;
import com.minibank.entity.UserPromotion;
import com.minibank.repository.PromotionRepository;
import com.minibank.repository.UserPromotionRepository;
import com.minibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller cung cấp các API xem chương trình khuyến mãi và lưu voucher cá nhân.
 */
@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
public class PromotionController {
    private final AuthService authService;
    private final PromotionRepository promoRepo;
    private final UserPromotionRepository userPromoRepo;

    /**
     * Lấy danh sách các chương trình khuyến mãi đang hoạt động.
     */
    @GetMapping
    public ResponseEntity<List<Promotion>> getActivePromotions() {
        return ResponseEntity.ok(promoRepo.findByStatus("ACTIVE"));
    }

    /**
     * Lấy danh sách voucher mà người dùng hiện tại đã lưu.
     */
    @GetMapping("/me")
    public ResponseEntity<List<UserPromotion>> getMyVouchers(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(userPromoRepo.findByUserId(user.getId()));
    }

    /**
     * Cho phép người dùng lưu một mã khuyến mãi vào ví voucher cá nhân.
     */
    @PostMapping("/{id}/claim")
    public ResponseEntity<UserPromotion> claimVoucher(Authentication auth, @PathVariable Long id) {
        User user = authService.getCurrentUser(auth.getName());
        if (userPromoRepo.existsByUserIdAndPromotionId(user.getId(), id)) {
            throw new IllegalStateException("Bạn đã lưu mã ưu đãi này rồi");
        }
        Promotion promo = promoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chương trình ưu đãi"));
        return ResponseEntity.ok(userPromoRepo.save(UserPromotion.builder()
                .user(user).promotion(promo).status("AVAILABLE").build()));
    }
}
