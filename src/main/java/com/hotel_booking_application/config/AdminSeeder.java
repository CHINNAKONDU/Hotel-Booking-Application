package com.hotel_booking_application.config;

import com.hotel_booking_application.entity.User;
import com.hotel_booking_application.enums.Role;
import com.hotel_booking_application.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner createAdmin(UserRepository repo, PasswordEncoder encoder,
                                  @Value("${admin.password}") String password) {
        return args -> {
            if (!repo.existsByEmail("admin@hotel.com")) {
                User admin = new User();
                admin.setEmail("admin@hotel.com");
                admin.setPassword(encoder.encode(password));
                admin.setRole(Role.ADMIN);
                repo.save(admin);
            }
        };
    }
}