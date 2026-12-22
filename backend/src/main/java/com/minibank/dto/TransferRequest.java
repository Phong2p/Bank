package com.minibank.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * DTO chứa thông tin yêu cầu chuyển khoản nội bộ giữa các tài khoản.
 */
@Data
public class TransferRequest {
    private Long fromAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
    private String description;
}
