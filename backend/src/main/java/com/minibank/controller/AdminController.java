package com.minibank.controller;

import com.minibank.dto.OpenSavingsRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import com.minibank.service.AuthService;
import com.minibank.service.NotificationService;
import com.minibank.service.SavingsService;
import com.minibank.service.TopUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller cung cấp các API quản trị hệ thống: duyệt nạp tiền, tra cứu CCCD, quản lý sổ tiết kiệm, ưu đãi, audit log và gửi thông báo.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AuthService authService;
    private final TopUpService topUpService;
    private final SavingsService savingsService;
    private final NotificationService notificationService;
    private final TopUpRequestRepository topUpRepo;
    private final PromotionRepository promoRepo;
    private final AuditLogRepository auditLogRepo;
    private final UserRepository userRepo;
    private final BankAccountRepository accountRepo;
    private final SavingsAccountRepository savingsRepo;

    /**
     * Lấy danh sách yêu cầu nạp tiền, hỗ trợ lọc theo trạng thái.
     */
    @GetMapping("/topups")
    public ResponseEntity<List<TopUpRequest>> getAllTopUps(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(topUpRepo.findByStatusOrderByCreatedAtDesc(status));
        }
        return ResponseEntity.ok(topUpRepo.findAllByOrderByCreatedAtDesc());
    }

    /**
     * Phê duyệt yêu cầu nạp tiền theo ID.
     */
    @PostMapping("/topups/{id}/confirm")
    public ResponseEntity<TopUpRequest> confirmTopUp(Authentication auth, @PathVariable Long id) {
        User admin = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(topUpService.confirmRequest(admin, id));
    }

    /**
     * Từ chối yêu cầu nạp tiền theo ID.
     */
    @PostMapping("/topups/{id}/reject")
    public ResponseEntity<TopUpRequest> rejectTopUp(Authentication auth, @PathVariable Long id) {
        User admin = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(topUpService.rejectRequest(admin, id));
    }

    // === Tra cứu khách hàng & tài khoản theo Số CCCD ===
    /**
     * Tra cứu thông tin khách hàng, tài khoản thanh toán và sổ tiết kiệm theo số CCCD.
     */
    @GetMapping("/accounts/search")
    public ResponseEntity<Map<String, Object>> searchByCitizenId(@RequestParam String citizenId) {
        if (citizenId == null || citizenId.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập số CCCD để tra cứu");
        }
        List<User> users = userRepo.findByCitizenId(citizenId.trim());
        if (users.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng nào với số CCCD: " + citizenId);
        }
        List<Long> userIds = users.stream().map(User::getId).toList();
        List<BankAccount> accounts = accountRepo.findByUserIdIn(userIds);
        List<Long> accountIds = accounts.stream().map(BankAccount::getId).toList();
        List<SavingsAccount> savings = accountIds.isEmpty()
                ? List.of()
                : savingsRepo.findByBankAccountIdInOrderByOpenDateDesc(accountIds);

        return ResponseEntity.ok(Map.of(
                "citizenId", citizenId.trim(),
                "customerName", users.get(0).getFullName(),
                "accounts", accounts,
                "savingsAccounts", savings
        ));
    }

    // === Nghiệp vụ Sổ tiết kiệm do Nhân viên / Admin thực hiện ===
    /**
     * Mở sổ tiết kiệm mới cho khách hàng dưới quyền nhân viên/admin.
     */
    @PostMapping("/savings/open")
    public ResponseEntity<SavingsAccount> openSavings(Authentication auth, @RequestBody OpenSavingsRequest req) {
        User admin = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(savingsService.openSavingsByAdmin(admin, req));
    }

    /**
     * Tất toán sổ tiết kiệm theo ID dưới quyền nhân viên/admin.
     */
    @PostMapping("/savings/{id}/settle")
    public ResponseEntity<SavingsAccount> settleSavings(Authentication auth, @PathVariable Long id) {
        User admin = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(savingsService.settleSavingsByAdmin(admin, id));
    }

    /**
     * Hủy sổ tiết kiệm trước hạn theo ID dưới quyền nhân viên/admin.
     */
    @PostMapping("/savings/{id}/cancel")
    public ResponseEntity<SavingsAccount> cancelSavings(Authentication auth, @PathVariable Long id) {
        User admin = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(savingsService.cancelSavingsByAdmin(admin, id));
    }

    /**
     * Tạo mới chương trình khuyến mãi và ghi nhận vào nhật ký kiểm toán.
     */
    @PostMapping("/promotions")
    public ResponseEntity<Promotion> createPromotion(Authentication auth, @RequestBody Promotion promo) {
        User admin = authService.getCurrentUser(auth.getName());
        Promotion saved = promoRepo.save(promo);
        auditLogRepo.save(AuditLog.builder()
                .action("MANAGE_PROMO").targetType("Promotion").targetId(saved.getId())
                .details("Tạo chương trình ưu đãi " + saved.getPromoCode()).actor(admin).build());
        return ResponseEntity.ok(saved);
    }

    /**
     * Lấy toàn bộ danh sách nhật ký kiểm toán sắp xếp theo thời gian mới nhất.
     */
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditLogRepo.findAllByOrderByCreatedAtDesc());
    }

    /**
     * Gửi thông báo toàn hệ thống tới tất cả khách hàng.
     */
    @PostMapping("/notifications/broadcast")
    public ResponseEntity<Map<String, Object>> broadcastNotification(Authentication auth, @RequestBody Map<String, String> body) {
        User admin = authService.getCurrentUser(auth.getName());
        int count = notificationService.broadcastToAllCustomers(
                admin,
                body.get("title"),
                body.get("message"),
                body.get("type")
        );
        return ResponseEntity.ok(Map.of(
                "message", "Đã gửi thông báo thành công tới " + count + " khách hàng",
                "recipientCount", count
        ));
    }
}
