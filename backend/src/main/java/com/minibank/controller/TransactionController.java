package com.minibank.controller;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.User;
import com.minibank.repository.BankAccountRepository;
import com.minibank.repository.TransactionRepository;
import com.minibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý các API truy vấn lịch sử giao dịch.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final AuthService authService;
    private final BankAccountRepository accountRepo;
    private final TransactionRepository txRepo;

    /**
     * Lấy lịch sử giao dịch (toàn bộ hệ thống nếu là ADMIN, hoặc theo các tài khoản của người dùng hiện tại).
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @return danh sách giao dịch tương ứng
     */
    @GetMapping
    public ResponseEntity<List<Transaction>> getHistory(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        if ("ADMIN".equals(user.getRole())) {
            return ResponseEntity.ok(txRepo.findAll());
        }
        List<Long> accountIds = accountRepo.findByUserId(user.getId()).stream().map(BankAccount::getId).toList();
        return ResponseEntity.ok(txRepo.findByAccountIds(accountIds));
    }
}
