package com.minibank.service;

import com.minibank.dto.TransferRequest;
import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.User;
import com.minibank.repository.BankAccountRepository;
import com.minibank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Dịch vụ xử lý giao dịch chuyển tiền nội bộ giữa các tài khoản ngân hàng.
 */
@Service
@RequiredArgsConstructor
public class TransferService {
    private final BankAccountRepository accountRepo;
    private final TransactionRepository txRepo;
    private final NotificationService notificationService;

    /**
     * Thực hiện chuyển tiền giữa tài khoản nguồn và tài khoản đích với khóa chống deadlock và hỗ trợ idempotency.
     */
    @Transactional
    public Transaction executeTransfer(User currentUser, TransferRequest req, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<Transaction> existing = txRepo.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (req.getAmount() == null || req.getAmount().compareTo(new BigDecimal("1000")) < 0) {
            throw new IllegalArgumentException("Số tiền chuyển phải tối thiểu 1.000 VND");
        }

        BankAccount toLookup = accountRepo.findByAccountNumber(req.getToAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản người nhận không tồn tại"));

        if (req.getFromAccountId().equals(toLookup.getId())) {
            throw new IllegalArgumentException("Không thể tự chuyển tiền cho chính mình");
        }

        // Lock in consistent ID order to prevent deadlock
        Long firstId = Math.min(req.getFromAccountId(), toLookup.getId());
        Long secondId = Math.max(req.getFromAccountId(), toLookup.getId());
        BankAccount first = accountRepo.findByIdForUpdate(firstId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        BankAccount second = accountRepo.findByIdForUpdate(secondId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));

        BankAccount fromAccount = first.getId().equals(req.getFromAccountId()) ? first : second;
        BankAccount toAccount = first.getId().equals(toLookup.getId()) ? first : second;

        if (!fromAccount.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Bạn không sở hữu tài khoản nguồn này");
        }
        if (!"ACTIVE".equals(fromAccount.getStatus()) || !"ACTIVE".equals(toAccount.getStatus())) {
            throw new IllegalStateException("Tài khoản nguồn hoặc đích không ở trạng thái ACTIVE");
        }
        if (fromAccount.getBalance().compareTo(req.getAmount()) < 0) {
            throw new IllegalArgumentException("Số dư khả dụng không đủ để thực hiện giao dịch");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(req.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(req.getAmount()));
        accountRepo.save(fromAccount);
        accountRepo.save(toAccount);

        Transaction tx = txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("TRANSFER")
                .amount(req.getAmount())
                .status("SUCCESS")
                .description(req.getDescription())
                .idempotencyKey(idempotencyKey)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .build());

        notificationService.notify(fromAccount.getUser(), "Biến động số dư (-)",
                "Bạn đã chuyển " + req.getAmount() + " VND tới " + toAccount.getAccountNumber(), "BALANCE_CHANGE");
        notificationService.notify(toAccount.getUser(), "Biến động số dư (+)",
                "Bạn vừa nhận " + req.getAmount() + " VND từ " + fromAccount.getAccountNumber(), "BALANCE_CHANGE");

        return tx;
    }
}
