package com.example.sirh.shared.config;

import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("admin")) {
            log.info("Admin user already exists — skipping seed.");
            return;
        }

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles(Set.of(Role.ADMIN))
                .build();

        userRepository.save(admin);
        log.info("Default admin user created (username=admin). Change the password after first login.");
    }
}
