package com.minibank.controller;

import com.minibank.dto.OpenSavingsRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import com.minibank.service.AuthService;
import com.minibank.service.SavingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý các API liên quan đến sản phẩm và tài khoản tiết kiệm.
 */
@RestController
@RequestMapping("/api/savings")
@RequiredArgsConstructor
public class SavingsController {
    private final AuthService authService;
    private final SavingsService savingsService;
    private final SavingsProductRepository productRepo;
    private final SavingsAccountRepository savingsRepo;
    private final BankAccountRepository accountRepo;

    /**
     * Lấy danh sách các sản phẩm tiết kiệm đang hoạt động.
     *
     * @return danh sách sản phẩm tiết kiệm có trạng thái ACTIVE
     */
    @GetMapping("/products")
    public ResponseEntity<List<SavingsProduct>> getProducts() {
        return ResponseEntity.ok(productRepo.findByStatus("ACTIVE"));
    }

    /**
     * Lấy danh sách tài khoản tiết kiệm của người dùng hiện tại và các tài khoản liên kết theo CCCD/CMND.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @return danh sách tài khoản tiết kiệm sắp xếp theo ngày mở giảm dần
     */
    @GetMapping("/accounts/me")
    public ResponseEntity<List<SavingsAccount>> getMySavings(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> relatedUserIds = authService.getRelatedUserIdsByCitizenId(user);
        List<Long> accountIds = accountRepo.findByUserIdIn(relatedUserIds).stream().map(BankAccount::getId).toList();
        return ResponseEntity.ok(savingsRepo.findByBankAccountIdInOrderByOpenDateDesc(accountIds));
    }
}
