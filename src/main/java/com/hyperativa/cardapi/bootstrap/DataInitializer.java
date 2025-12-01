package com.hyperativa.cardapi.bootstrap;

import com.hyperativa.cardapi.entity.Role;
import com.hyperativa.cardapi.entity.User;
import com.hyperativa.cardapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();

            User normalUser = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build();

            userRepository.save(adminUser);
            userRepository.save(normalUser);

            log.info("Default users created successfully");
            log.info("Admin user - username: admin, password: admin123");
            log.info("Normal user - username: user, password: user123");
        }
    }
}

