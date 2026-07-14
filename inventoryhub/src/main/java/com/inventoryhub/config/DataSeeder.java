package com.inventoryhub.config;

import com.inventoryhub.entity.Role;
import com.inventoryhub.entity.User;
import com.inventoryhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Seeds a default ADMIN account on first startup so there's always a way in.
 * Change this password immediately in any non-local environment.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("admin")) {
            return;
        }

        User admin = User.builder()
                .username("admin")
                .email("admin@inventoryhub.local")
                .password(passwordEncoder.encode("Admin@123"))
                .fullName("System Administrator")
                .roles(Set.of(Role.ROLE_ADMIN))
                .enabled(true)
                .build();

        userRepository.save(admin);
        log.info("Seeded default admin user -> username: admin / password: Admin@123 (change this immediately)");
    }
}
