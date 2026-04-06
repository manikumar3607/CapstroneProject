package com.aerosure.config;

import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Automatically create an admin user on startup if it doesn't exist
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("============== AUTO-SEEDED DEFAULT ADMIN ==============");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
            System.out.println("=======================================================");
        }
    }
}
