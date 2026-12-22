package com.minibank.service;

import com.minibank.dto.OpenSavingsRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Dịch vụ xử lý các nghiệp vụ mở, tất toán và hủy sổ tiết kiệm do nhân viên/admin thực hiện.
 */
@Service
@RequiredArgsConstructor
public class SavingsService {
    private final SavingsProductRepository productRepo;
    private final SavingsAccountRepository savingsRepo;
    private final BankAccountRepository accountRepo;
    private final TransactionRepository txRepo;
    private final AuditLogRepository auditLogRepo;
    private final NotificationService notificationService;

    /**
     * Mở sổ tiết kiệm mới cho khách hàng, trừ tiền từ tài khoản thanh toán và ghi nhận giao dịch, nhật ký.
     */
    @Transactional
    public SavingsAccount openSavingsByAdmin(User admin, OpenSavingsRequest req) {
        SavingsProduct product = productRepo.findById(req.getSavingsProductId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm tiết kiệm"));
        if (req.getPrincipalAmount() == null || req.getPrincipalAmount().compareTo(product.getMinAmount()) < 0) {
            throw new IllegalArgumentException("Số tiền gửi tối thiểu là " + product.getMinAmount() + " VND");
        }

        BankAccount account = accountRepo.findByIdForUpdate(req.getBankAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản thanh toán"));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Tài khoản khách hàng không ở trạng thái ACTIVE");
        }
        if (account.getBalance().compareTo(req.getPrincipalAmount()) < 0) {
            throw new IllegalArgumentException("Số dư khả dụng của khách hàng không đủ để mở sổ tiết kiệm");
        }

        account.setBalance(account.getBalance().subtract(req.getPrincipalAmount()));
        accountRepo.save(account);

        BigDecimal estimatedInterest = req.getPrincipalAmount()
                .multiply(product.getInterestRate())
                .multiply(BigDecimal.valueOf(product.getTermMonths()))
                .divide(BigDecimal.valueOf(1200), 2, RoundingMode.HALF_UP);

        LocalDate today = LocalDate.now();
        SavingsAccount savings = savingsRepo.save(SavingsAccount.builder()
                .savingsCode("SAV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .principalAmount(req.getPrincipalAmount())
                .interestRate(product.getInterestRate())
                .termMonths(product.getTermMonths())
                .estimatedInterest(estimatedInterest)
                .openDate(today)
                .maturityDate(today.plusMonths(product.getTermMonths()))
                .status("ACTIVE")
                .bankAccount(account)
                .savingsProduct(product)
                .build());

        txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("OPEN_SAVINGS")
                .amount(req.getPrincipalAmount())
                .status("SUCCESS")
                .description("Nhân viên mở sổ tiết kiệm " + savings.getSavingsCode())
                .fromAccount(account)
                .build());

        auditLogRepo.save(AuditLog.builder()
                .action("OPEN_SAVINGS")
                .targetType("SavingsAccount")
                .targetId(savings.getId())
                .details("Mở sổ " + savings.getSavingsCode() + " (" + req.getPrincipalAmount() + " VND) cho STK " + account.getAccountNumber())
                .actor(admin)
                .build());

        notificationService.notify(account.getUser(), "Mở sổ tiết kiệm thành công",
                "Sổ " + savings.getSavingsCode() + " đã được mở với gốc " + req.getPrincipalAmount() + " VND", "SAVINGS");
        return savings;
    }

    /**
     * Tất toán sổ tiết kiệm, cộng gốc cùng lãi dự kiến vào tài khoản thanh toán của khách hàng.
     */
    @Transactional
    public SavingsAccount settleSavingsByAdmin(User admin, Long savingsId) {
        SavingsAccount savings = savingsRepo.findById(savingsId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sổ tiết kiệm"));
        if (!"ACTIVE".equals(savings.getStatus())) {
            throw new IllegalStateException("Sổ tiết kiệm không còn ở trạng thái ACTIVE");
        }

        BankAccount account = accountRepo.findByIdForUpdate(savings.getBankAccount().getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản thanh toán"));
        BigDecimal totalAmount = savings.getPrincipalAmount().add(savings.getEstimatedInterest());
        account.setBalance(account.getBalance().add(totalAmount));
        accountRepo.save(account);

        savings.setStatus("SETTLED");
        savings.setSettledAt(LocalDateTime.now());
        savingsRepo.save(savings);

        txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("SETTLE_SAVINGS")
                .amount(totalAmount)
                .status("SUCCESS")
                .description("Tất toán & rút lãi sổ tiết kiệm " + savings.getSavingsCode())
                .toAccount(account)
                .build());

        auditLogRepo.save(AuditLog.builder()
                .action("SETTLE_SAVINGS")
                .targetType("SavingsAccount")
                .targetId(savings.getId())
                .details("Tất toán/rút lãi sổ " + savings.getSavingsCode() + " (+ " + totalAmount + " VND)")
                .actor(admin)
                .build());

        notificationService.notify(account.getUser(), "Tất toán sổ tiết kiệm thành công",
                "Sổ " + savings.getSavingsCode() + " đã tất toán (+ " + totalAmount + " VND vào STK " + account.getAccountNumber() + ")", "SAVINGS");
        return savings;
    }

    /**
     * Hủy sổ tiết kiệm trước hạn và hoàn lại toàn bộ số tiền gốc vào tài khoản thanh toán.
     */
    @Transactional
    public SavingsAccount cancelSavingsByAdmin(User admin, Long savingsId) {
        SavingsAccount savings = savingsRepo.findById(savingsId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sổ tiết kiệm"));
        if (!"ACTIVE".equals(savings.getStatus())) {
            throw new IllegalStateException("Sổ tiết kiệm không còn ở trạng thái ACTIVE");
        }

        BankAccount account = accountRepo.findByIdForUpdate(savings.getBankAccount().getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản thanh toán"));
        BigDecimal refundPrincipal = savings.getPrincipalAmount();
        account.setBalance(account.getBalance().add(refundPrincipal));
        accountRepo.save(account);

        savings.setStatus("CANCELLED");
        savings.setSettledAt(LocalDateTime.now());
        savingsRepo.save(savings);

        txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("CANCEL_SAVINGS")
                .amount(refundPrincipal)
                .status("SUCCESS")
                .description("Hủy sổ tiết kiệm trước hạn " + savings.getSavingsCode() + " (hoàn gốc)")
                .toAccount(account)
                .build());

        auditLogRepo.save(AuditLog.builder()
                .action("CANCEL_SAVINGS")
                .targetType("SavingsAccount")
                .targetId(savings.getId())
                .details("Hủy sổ " + savings.getSavingsCode() + " hoàn gốc " + refundPrincipal + " VND")
                .actor(admin)
                .build());

        notificationService.notify(account.getUser(), "Hủy sổ tiết kiệm trước hạn",
                "Sổ " + savings.getSavingsCode() + " đã được hủy, hoàn gốc " + refundPrincipal + " VND", "SAVINGS");
        return savings;
    }
}
