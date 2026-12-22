package com.minibank.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * DTO chứa thông tin yêu cầu mở sổ tiết kiệm mới.
 */
@Data
public class OpenSavingsRequest {
    private Long bankAccountId;
    private Long savingsProductId;
    private BigDecimal principalAmount;
}
