package com.banking.config;

import com.banking.model.User;
import com.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Initializing default users...");
            
            // Create default admin
            User admin = User.builder()
                    .username("admin")
                    .email("admin@bank.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            
            // Create default RM
            User rm = User.builder()
                    .username("rm1")
                    .email("rm1@bank.com")
                    .password(passwordEncoder.encode("rm123"))
                    .role(User.Role.RM)
                    .active(true)
                    .build();
            userRepository.save(rm);
            
            // Create default Analyst
            User analyst = User.builder()
                    .username("analyst1")
                    .email("analyst1@bank.com")
                    .password(passwordEncoder.encode("analyst123"))
                    .role(User.Role.ANALYST)
                    .active(true)
                    .build();
            userRepository.save(analyst);
            
            log.info("Default users created successfully!");
            log.info("Admin: admin/admin123");
            log.info("RM: rm1/rm123");
            log.info("Analyst: analyst1/analyst123");
        }
    }
}
