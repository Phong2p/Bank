package com.minibank.service;

import com.minibank.dto.TelcoOrderRequest;
import com.minibank.entity.*;
import com.minibank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Dịch vụ xử lý thanh toán gói cước viễn thông và áp dụng mã khuyến mãi cho khách hàng.
 */
@Service
@RequiredArgsConstructor
public class TelcoService {
    private final ServicePackageRepository packageRepo;
    private final ServiceOrderRepository orderRepo;
    private final BankAccountRepository accountRepo;
    private final UserPromotionRepository userPromoRepo;
    private final PromotionRepository promoRepo;
    private final TransactionRepository txRepo;
    private final NotificationService notificationService;

    /**
     * Thực hiện thanh toán đơn nạp viễn thông, kiểm tra áp dụng voucher, trừ số dư và tạo giao dịch tương ứng.
     */
    @Transactional
    public ServiceOrder payTelcoOrder(User customer, TelcoOrderRequest req, String idempotencyKey) {
        if (req.getTargetPhone() == null || !req.getTargetPhone().matches("^0[0-9]{9}$")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số và bắt đầu bằng 0");
        }
        ServicePackage pkg = packageRepo.findById(req.getPackageId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy gói dịch vụ"));
        if (!"ACTIVE".equals(pkg.getStatus())) {
            throw new IllegalStateException("Gói dịch vụ hiện không khả dụng");
        }

        BigDecimal originalAmount = pkg.getPrice();
        BigDecimal discountAmount = BigDecimal.ZERO;
        UserPromotion userPromo = null;

        if (req.getUserPromotionId() != null) {
            userPromo = userPromoRepo.findById(req.getUserPromotionId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Voucher"));
            if (!userPromo.getUser().getId().equals(customer.getId())) {
                throw new SecurityException("Voucher không thuộc tài khoản của bạn");
            }
            if (!"AVAILABLE".equals(userPromo.getStatus())) {
                throw new IllegalStateException("Voucher đã được sử dụng hoặc hết hạn");
            }
            Promotion promo = userPromo.getPromotion();
            LocalDateTime now = LocalDateTime.now();
            if (!"ACTIVE".equals(promo.getStatus()) || now.isBefore(promo.getStartDate()) || now.isAfter(promo.getEndDate())) {
                throw new IllegalStateException("Chương trình ưu đãi đã hết hạn");
            }
            if (originalAmount.compareTo(promo.getMinOrderAmount()) < 0) {
                throw new IllegalArgumentException("Đơn hàng chưa đạt giá trị tối thiểu " + promo.getMinOrderAmount() + " VND");
            }
            if ("FIXED".equals(promo.getDiscountType())) {
                discountAmount = promo.getDiscountValue();
            } else {
                discountAmount = originalAmount.multiply(promo.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            if (discountAmount.compareTo(originalAmount) > 0) {
                discountAmount = originalAmount;
            }
        }

        BigDecimal finalAmount = originalAmount.subtract(discountAmount);
        BankAccount account = accountRepo.findByIdForUpdate(req.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản thanh toán"));
        if (!account.getUser().getId().equals(customer.getId())) {
            throw new SecurityException("Bạn không sở hữu tài khoản này");
        }
        if (account.getBalance().compareTo(finalAmount) < 0) {
            throw new IllegalArgumentException("Số dư khả dụng không đủ để thanh toán");
        }

        account.setBalance(account.getBalance().subtract(finalAmount));
        accountRepo.save(account);

        if (userPromo != null) {
            userPromo.setStatus("USED");
            userPromo.setUsedAt(LocalDateTime.now());
            userPromoRepo.save(userPromo);

            Promotion promo = userPromo.getPromotion();
            promo.setUsedCount(promo.getUsedCount() + 1);
            promoRepo.save(promo);
        }

        Transaction tx = txRepo.save(Transaction.builder()
                .transactionCode("TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .type("TELCO_TOPUP")
                .amount(finalAmount)
                .status("SUCCESS")
                .description("Nạp " + pkg.getPackageName() + " cho SĐT " + req.getTargetPhone())
                .idempotencyKey(idempotencyKey)
                .fromAccount(account)
                .build());

        ServiceOrder order = orderRepo.save(ServiceOrder.builder()
                .orderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .targetPhone(req.getTargetPhone())
                .originalAmount(originalAmount)
                .discountAmount(discountAmount)
                .finalAmount(finalAmount)
                .status("SUCCESS")
                .account(account)
                .servicePackage(pkg)
                .userPromotion(userPromo)
                .transaction(tx)
                .build());

        notificationService.notify(customer, "Thanh toán dịch vụ thành công",
                "Đã nạp " + pkg.getPackageName() + " cho " + req.getTargetPhone() + " (- " + finalAmount + " VND)", "BALANCE_CHANGE");
        return order;
    }
}
