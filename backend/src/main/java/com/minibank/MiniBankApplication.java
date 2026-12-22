package com.minibank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy chính của ứng dụng Spring Boot MiniBank.
 */
@SpringBootApplication
public class MiniBankApplication {
    /**
     * Điểm khởi đầu (entry point) để khởi chạy ứng dụng MiniBank.
     *
     * @param args các tham số dòng lệnh truyền vào ứng dụng
     */
    public static void main(String[] args) {
        SpringApplication.run(MiniBankApplication.class, args);
    }
}
