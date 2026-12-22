package com.minibank.service;

import com.minibank.dto.TopUpCreateRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Dịch vụ quản lý yêu cầu nạp tiền của khách hàng và quy trình duyệt/từ chối của quản trị viên.
 */
@Service
@RequiredArgsConstructor
public class TopUpService {
    private final TopUpRequestRepository topUpRepo;
    private final BankAccountRepository accountRepo;
    private final TransactionRepository txRepo;
    private final AuditLogRepository auditLogRepo;
    private final NotificationService notificationService;

    /**
     * Tạo mới một yêu cầu nạp tiền ở trạng thái chờ duyệt cho tài khoản của khách hàng.
     */
    @Transactional
    public TopUpRequest createRequest(User customer, TopUpCreateRequest req) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền nạp phải lớn hơn 0");
        }
        BankAccount account = accountRepo.findById(req.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!account.getUser().getId().equals(customer.getId())) {
            throw new SecurityException("Tài khoản không thuộc quyền sở hữu của bạn");
        }
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Tài khoản không ở trạng thái ACTIVE");
        }
        return topUpRepo.save(TopUpRequest.builder()
                .requestCode("TOPUP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amount(req.getAmount())
                .status("PENDING")
                .note(req.getNote())
                .account(account)
                .build());
    }

    /**
     * Phê duyệt yêu cầu nạp tiền, cộng số dư vào tài khoản thụ hưởng, tạo giao dịch và ghi nhật ký.
     */
    @Transactional
    public TopUpRequest confirmRequest(User admin, Long requestId) {
        TopUpRequest req = topUpRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu nạp tiền"));
        if (!"PENDING".equals(req.getStatus())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó");
        }
        BankAccount account = accountRepo.findByIdForUpdate(req.getAccount().getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Tài khoản thụ hưởng không ở trạng thái ACTIVE");
        }

        account.setBalance(account.getBalance().add(req.getAmount()));
        accountRepo.save(account);

        Transaction tx = txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("TOP_UP")
                .amount(req.getAmount())
                .status("SUCCESS")
                .description("Nạp tiền mô phỏng: " + req.getRequestCode())
                .toAccount(account)
                .build());

        req.setStatus("CONFIRMED");
        req.setProcessedAt(LocalDateTime.now());
        req.setProcessedBy(admin);
        req.setTransaction(tx);
        topUpRepo.save(req);

        auditLogRepo.save(AuditLog.builder()
                .action("CONFIRM_TOPUP")
                .targetType("TopUpRequest")
                .targetId(req.getId())
                .details("Xác nhận nạp " + req.getAmount() + " VND cho " + account.getAccountNumber())
                .actor(admin)
                .build());

        notificationService.notify(account.getUser(), "Nạp tiền thành công",
                "Yêu cầu " + req.getRequestCode() + " đã được duyệt (+ " + req.getAmount() + " VND)", "TOPUP");
        return req;
    }

    /**
     * Từ chối yêu cầu nạp tiền đang chờ xử lý và lưu thông tin vào nhật ký kiểm toán.
     */
    @Transactional
    public TopUpRequest rejectRequest(User admin, Long requestId) {
        TopUpRequest req = topUpRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu nạp tiền"));
        if (!"PENDING".equals(req.getStatus())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó");
        }
        req.setStatus("REJECTED");
        req.setProcessedAt(LocalDateTime.now());
        req.setProcessedBy(admin);
        topUpRepo.save(req);

        auditLogRepo.save(AuditLog.builder()
                .action("REJECT_TOPUP")
                .targetType("TopUpRequest")
                .targetId(req.getId())
                .details("Từ chối yêu cầu nạp tiền " + req.getRequestCode())
                .actor(admin)
                .build());
        return req;
    }
}
