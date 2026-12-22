package com.minibank.config;

import com.minibank.entity.*;
import com.minibank.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Thành phần khởi tạo dữ liệu mẫu ban đầu khi ứng dụng khởi động.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepo;
    private final BankAccountRepository accountRepo;
    private final SavingsProductRepository savingsProductRepo;
    private final ServiceProviderRepository providerRepo;
    private final ServicePackageRepository packageRepo;
    private final PromotionRepository promotionRepo;
    private final PasswordEncoder passwordEncoder;

    /**
     * Khởi tạo dữ liệu mặc định cho người dùng, tài khoản ngân hàng, sản phẩm tiết kiệm,
     * nhà cung cấp dịch vụ, gói dịch vụ và chương trình khuyến mãi nếu chưa tồn tại.
     *
     * @param args các tham số dòng lệnh khi khởi chạy ứng dụng
     */
    @Override
    public void run(String... args) {
        String defaultPinHash = passwordEncoder.encode("123456");

        // Đảm bảo 3 tài khoản đầy đủ thông tin (1 Admin + 2 Customer)
        User admin = userRepo.findByUsername("admin").orElseGet(() -> userRepo.save(User.builder()
                .username("admin")
                .passwordHash(passwordEncoder.encode("admin123"))
                .pinHash(defaultPinHash)
                .fullName("Quản trị viên MiniBank")
                .email("admin@minibank.local")
                .phoneNumber("0900000000")
                .citizenId("001090000000")
                .role("ADMIN")
                .status("ACTIVE")
                .build()));
        if (admin.getCitizenId() == null || admin.getPinHash() == null) {
            admin.setCitizenId("001090000000");
            admin.setPinHash(defaultPinHash);
            userRepo.save(admin);
        }

        User cust1 = userRepo.findByUsername("customer1").orElseGet(() -> userRepo.save(User.builder()
                .username("customer1")
                .passwordHash(passwordEncoder.encode("123456"))
                .pinHash(defaultPinHash)
                .fullName("Nguyễn Minh Anh")
                .email("minhanh@minibank.local")
                .phoneNumber("0987654321")
                .citizenId("001203000001")
                .role("CUSTOMER")
                .status("ACTIVE")
                .build()));
        if (cust1.getCitizenId() == null || cust1.getPinHash() == null) {
            cust1.setCitizenId("001203000001");
            cust1.setPinHash(defaultPinHash);
            userRepo.save(cust1);
        }

        User cust2 = userRepo.findByUsername("customer2").orElseGet(() -> userRepo.save(User.builder()
                .username("customer2")
                .passwordHash(passwordEncoder.encode("123456"))
                .pinHash(defaultPinHash)
                .fullName("Trần Văn Bình")
                .email("vanbinh@minibank.local")
                .phoneNumber("0912345678")
                .citizenId("001203000002")
                .role("CUSTOMER")
                .status("ACTIVE")
                .build()));
        if (cust2.getCitizenId() == null || cust2.getPinHash() == null) {
            cust2.setCitizenId("001203000002");
            cust2.setPinHash(defaultPinHash);
            userRepo.save(cust2);
        }

        if (accountRepo.findByAccountNumber("MB10000001").isEmpty()) {
            accountRepo.save(BankAccount.builder()
                    .accountNumber("MB10000001")
                    .balance(new BigDecimal("10000000.00"))
                    .currency("VND")
                    .status("ACTIVE")
                    .pinHash(defaultPinHash)
                    .user(cust1)
                    .build());
        }
        if (accountRepo.findByAccountNumber("MB10000002").isEmpty()) {
            accountRepo.save(BankAccount.builder()
                    .accountNumber("MB10000002")
                    .balance(new BigDecimal("5000000.00"))
                    .currency("VND")
                    .status("ACTIVE")
                    .pinHash(defaultPinHash)
                    .user(cust2)
                    .build());
        }

        if (savingsProductRepo.count() == 0) {
            savingsProductRepo.save(SavingsProduct.builder()
                    .productCode("SAV_1M").productName("Tiết kiệm kỳ hạn 1 tháng")
                    .termMonths(1).interestRate(new BigDecimal("3.50"))
                    .minAmount(new BigDecimal("1000000.00")).status("ACTIVE")
                    .description("Linh hoạt ngắn hạn, lãi suất 3.5%/năm").build());
            savingsProductRepo.save(SavingsProduct.builder()
                    .productCode("SAV_6M").productName("Tiết kiệm kỳ hạn 6 tháng")
                    .termMonths(6).interestRate(new BigDecimal("5.50"))
                    .minAmount(new BigDecimal("1000000.00")).status("ACTIVE")
                    .description("Tối ưu sinh lời trung hạn, lãi suất 5.5%/năm").build());
            savingsProductRepo.save(SavingsProduct.builder()
                    .productCode("SAV_12M").productName("Tiết kiệm kỳ hạn 12 tháng")
                    .termMonths(12).interestRate(new BigDecimal("6.50"))
                    .minAmount(new BigDecimal("2000000.00")).status("ACTIVE")
                    .description("Lãi suất cao nhất 6.5%/năm").build());
        }

        if (providerRepo.count() == 0) {
            ServiceProvider viettel = providerRepo.save(ServiceProvider.builder()
                    .providerCode("VIETTEL").providerName("Viettel")
                    .category("TELCO").status("ACTIVE").build());
            ServiceProvider vina = providerRepo.save(ServiceProvider.builder()
                    .providerCode("VINAPHONE").providerName("Vinaphone")
                    .category("TELCO").status("ACTIVE").build());

            packageRepo.save(ServicePackage.builder()
                    .packageCode("VT_50K").packageName("Nạp điện thoại Viettel 50.000đ")
                    .price(new BigDecimal("50000.00")).description("Nạp trực tiếp tài khoản chính")
                    .status("ACTIVE").provider(viettel).build());
            packageRepo.save(ServicePackage.builder()
                    .packageCode("VT_ST70K").packageName("Gói Data 4G ST70K (1GB/ngày - 30 ngày)")
                    .price(new BigDecimal("70000.00")).description("Data tốc độ cao Viettel")
                    .status("ACTIVE").provider(viettel).build());
            packageRepo.save(ServicePackage.builder()
                    .packageCode("VN_100K").packageName("Nạp điện thoại Vinaphone 100.000đ")
                    .price(new BigDecimal("100000.00")).description("Nạp trực tiếp tài khoản chính")
                    .status("ACTIVE").provider(vina).build());
        }

        if (promotionRepo.count() == 0) {
            promotionRepo.save(Promotion.builder()
                    .promoCode("GIAM10K").title("Giảm 10.000đ cho đơn nạp từ 50.000đ")
                    .discountType("FIXED").discountValue(new BigDecimal("10000.00"))
                    .minOrderAmount(new BigDecimal("50000.00")).maxUsage(100).usedCount(0)
                    .startDate(LocalDateTime.now().minusDays(1))
                    .endDate(LocalDateTime.now().plusMonths(3))
                    .status("ACTIVE").build());
            promotionRepo.save(Promotion.builder()
                    .promoCode("DATA15").title("Giảm 15% cho gói Data 4G từ 70.000đ")
                    .discountType("PERCENT").discountValue(new BigDecimal("15.00"))
                    .minOrderAmount(new BigDecimal("70000.00")).maxUsage(50).usedCount(0)
                    .startDate(LocalDateTime.now().minusDays(1))
                    .endDate(LocalDateTime.now().plusMonths(3))
                    .status("ACTIVE").build());
        }
    }
}
