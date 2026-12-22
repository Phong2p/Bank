package com.minibank.dto;

import lombok.Data;

/**
 * DTO chứa thông tin yêu cầu đăng nhập của người dùng.
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
