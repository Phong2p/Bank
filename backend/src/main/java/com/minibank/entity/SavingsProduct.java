package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Entity định nghĩa sản phẩm tiết kiệm (kỳ hạn, lãi suất và hạn mức tối thiểu).
 */
@Entity
@Table(name = "tbl_savings_products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SavingsProduct {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_code", nullable = false, unique = true, length = 30)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "term_months", nullable = false)
    private int termMonths;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "min_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal minAmount;

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, INACTIVE

    @Column(length = 255)
    private String description;
}
