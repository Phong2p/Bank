package com.minibank.controller;

import com.minibank.dto.TelcoOrderRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import com.minibank.service.AuthService;
import com.minibank.service.TelcoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý các API dịch vụ viễn thông (gói cước, nạp tiền điện thoại, lịch sử đơn hàng).
 */
@RestController
@RequestMapping("/api/telco")
@RequiredArgsConstructor
public class TelcoController {
    private final AuthService authService;
    private final TelcoService telcoService;
    private final ServicePackageRepository packageRepo;
    private final ServiceOrderRepository orderRepo;
    private final BankAccountRepository accountRepo;

    /**
     * Lấy danh sách các gói dịch vụ viễn thông đang hoạt động.
     *
     * @return danh sách gói dịch vụ có trạng thái ACTIVE
     */
    @GetMapping("/packages")
    public ResponseEntity<List<ServicePackage>> getPackages() {
        return ResponseEntity.ok(packageRepo.findByStatus("ACTIVE"));
    }

    /**
     * Thanh toán đơn hàng dịch vụ viễn thông cho người dùng hiện tại.
     *
     * @param auth           thông tin xác thực của người dùng hiện tại
     * @param idempotencyKey khóa chống trùng lặp giao dịch (tùy chọn)
     * @param req            thông tin yêu cầu đặt hàng dịch vụ viễn thông
     * @return đơn hàng dịch vụ đã được tạo và thanh toán
     */
    @PostMapping("/orders")
    public ResponseEntity<ServiceOrder> payOrder(
            Authentication auth,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody TelcoOrderRequest req) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(telcoService.payTelcoOrder(user, req, idempotencyKey));
    }

    /**
     * Lấy lịch sử đơn hàng dịch vụ viễn thông của người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @return danh sách đơn hàng dịch vụ sắp xếp theo thời gian tạo giảm dần
     */
    @GetMapping("/orders/me")
    public ResponseEntity<List<ServiceOrder>> getMyOrders(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> accountIds = accountRepo.findByUserId(user.getId()).stream().map(BankAccount::getId).toList();
        return ResponseEntity.ok(orderRepo.findByAccountIdInOrderByCreatedAtDesc(accountIds));
    }
}
