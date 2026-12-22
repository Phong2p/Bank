package com.minibank.controller;

import com.minibank.dto.TopUpCreateRequest;
import com.minibank.entity.BankAccount;
import com.minibank.entity.TopUpRequest;
import com.minibank.entity.User;
import com.minibank.repository.BankAccountRepository;
import com.minibank.repository.TopUpRequestRepository;
import com.minibank.service.AuthService;
import com.minibank.service.TopUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý các API yêu cầu nạp tiền vào tài khoản ngân hàng.
 */
@RestController
@RequestMapping("/api/topups")
@RequiredArgsConstructor
public class TopUpController {
    private final AuthService authService;
    private final TopUpService topUpService;
    private final BankAccountRepository accountRepo;
    private final TopUpRequestRepository topUpRepo;

    /**
     * Tạo mới yêu cầu nạp tiền cho người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @param req  thông tin yêu cầu nạp tiền
     * @return yêu cầu nạp tiền vừa được tạo
     */
    @PostMapping
    public ResponseEntity<TopUpRequest> create(Authentication auth, @RequestBody TopUpCreateRequest req) {
        User user = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(topUpService.createRequest(user, req));
    }

    /**
     * Lấy danh sách các yêu cầu nạp tiền của người dùng hiện tại.
     *
     * @param auth thông tin xác thực của người dùng hiện tại
     * @return danh sách yêu cầu nạp tiền sắp xếp theo thời gian tạo giảm dần
     */
    @GetMapping("/me")
    public ResponseEntity<List<TopUpRequest>> getMyRequests(Authentication auth) {
        User user = authService.getCurrentUser(auth.getName());
        List<Long> accountIds = accountRepo.findByUserId(user.getId()).stream().map(BankAccount::getId).toList();
        return ResponseEntity.ok(topUpRepo.findByAccountIdInOrderByCreatedAtDesc(accountIds));
    }
}
