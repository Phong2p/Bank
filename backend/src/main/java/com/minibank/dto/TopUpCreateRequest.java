package com.minibank.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * DTO chứa thông tin yêu cầu tạo lệnh nạp tiền vào tài khoản ngân hàng.
 */
@Data
public class TopUpCreateRequest {
    private Long accountId;
    private BigDecimal amount;
    private String note;
}
