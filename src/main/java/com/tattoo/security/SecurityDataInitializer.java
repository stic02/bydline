package com.tattoo.security;

import com.tattoo.model.UserAccount;
import com.tattoo.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityDataInitializer {
    @Bean
    CommandLineRunner createDemoAdmin(UserAccountRepository repository, PasswordEncoder passwordEncoder,
                                     @Value("${BYDLINE_ADMIN_PASSWORD:admin123}") String adminPassword) {
        return args -> {
            if (!repository.existsByUsername("admin")) {
                repository.save(new UserAccount(
                        "admin",
                        passwordEncoder.encode(adminPassword),
                        "ADMIN"
                ));
            }
        };
    }
}
