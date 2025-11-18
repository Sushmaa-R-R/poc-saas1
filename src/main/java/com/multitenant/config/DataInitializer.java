package com.multitenant.config;

import com.multitenant.entity.User;
import com.multitenant.entity.UserRole;
import com.multitenant.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default platform admin if not exists
        if (userRepository.findByEmail("platformadmin@saas.com").isEmpty()) {
            User platformAdmin = User.builder()
                    .email("platformadmin@saas.com")
                    .firstName("Platform")
                    .lastName("Admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(UserRole.PLATFORM_ADMIN)
                    .tenantId(null) // Platform admins don't belong to a tenant
                    .build();
            userRepository.save(platformAdmin);
            log.info("✓ Platform admin created: platformadmin@saas.com / admin123");
        }
    }
}
