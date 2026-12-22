package com.minibank.controller;

import com.minibank.dto.TransferRequest;
import com.minibank.entity.Transaction;
import com.minibank.entity.User;
import com.minibank.service.AuthService;
import com.minibank.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý các API thực hiện chuyển khoản giữa các tài khoản ngân hàng.
 */
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {
    private final AuthService authService;
    private final TransferService transferService;

    /**
     * Thực hiện giao dịch chuyển khoản cho người dùng hiện tại.
     *
     * @param auth           thông tin xác thực của người dùng hiện tại
     * @param idempotencyKey khóa chống trùng lặp giao dịch (tùy chọn)
     * @param req            thông tin yêu cầu chuyển khoản
     * @return thông tin giao dịch chuyển khoản đã thực hiện
     */
    @PostMapping
    public ResponseEntity<Transaction> executeTransfer(
            Authentication auth,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody TransferRequest req) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(transferService.executeTransfer(user, req, idempotencyKey));
    }
}
