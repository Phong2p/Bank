package com.minibank.dto;

import lombok.Data;

/**
 * DTO chứa thông tin yêu cầu mua gói cước hoặc nạp tiền dịch vụ viễn thông.
 */
@Data
public class TelcoOrderRequest {
    private Long accountId;
    private Long packageId;
    private String targetPhone;
    private Long userPromotionId;
}
