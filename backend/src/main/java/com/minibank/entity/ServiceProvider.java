package com.minibank.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity đại diện cho nhà cung cấp dịch vụ viễn thông hoặc dữ liệu.
 */
@Entity
@Table(name = "tbl_service_providers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceProvider {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_code", nullable = false, unique = true, length = 30)
    private String providerCode;

    @Column(name = "provider_name", nullable = false, length = 100)
    private String providerName;

    @Column(nullable = false, length = 20)
    private String category; // TELCO, DATA

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, INACTIVE
}
