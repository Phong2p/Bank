package com.minibank.dto;

import lombok.Data;

/**
 * DTO chứa thông tin đăng ký tài khoản người dùng mới.
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String citizenId;
    private String pin; // Mã PIN 6 chữ số tạo ngay khi đăng ký
}
