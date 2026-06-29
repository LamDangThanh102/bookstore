package com.bookstore.config;

import com.bookstore.entity.User;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {

            // Chỉ tạo nếu chưa có data
            if (userRepository.count() > 0) {
                log.info("Data đã tồn tại, bỏ qua seeding...");
                return;
            }

            // Tạo Admin
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@gmail.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(User.Role.ADMIN)
                    .build();

            // Tạo Customer
            User customer = User.builder()
                    .name("Nguyễn Văn A")
                    .email("customer@gmail.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(User.Role.CUSTOMER)
                    .build();

            userRepository.save(admin);
            userRepository.save(customer);

            log.info("✅ Đã tạo data mẫu:");
            log.info("   Admin    → admin@gmail.com / password123");
            log.info("   Customer → customer@gmail.com / password123");
        };
    }
}