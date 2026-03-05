package com.example.taskapi.config;

import com.example.taskapi.entity.User;
import com.example.taskapi.enums.Role;
import com.example.taskapi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }

            if (userRepository.findByUsername("normal").isEmpty()) {
                User normal = new User();
                normal.setUsername("normal");
                normal.setPasswordHash(passwordEncoder.encode("Normal@123"));
                normal.setRole(Role.NORMAL);
                userRepository.save(normal);
            }
        };
    }
}
