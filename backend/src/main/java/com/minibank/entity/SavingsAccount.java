package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho sổ tiết kiệm có kỳ hạn của khách hàng.
 */
@Entity
@Table(name = "tbl_savings_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SavingsAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "savings_code", nullable = false, unique = true, length = 50)
    private String savingsCode;

    @Column(name = "principal_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal principalAmount;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "term_months", nullable = false)
    private int termMonths;

    @Column(name = "estimated_interest", nullable = false, precision = 18, scale = 2)
    private BigDecimal estimatedInterest;

    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, SETTLED

    @Column(name = "settled_at")
    private LocalDateTime settledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "savings_product_id", nullable = false)
    private SavingsProduct savingsProduct;
}
