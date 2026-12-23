package com.mgm.college_placement_backend.config;

import com.mgm.college_placement_backend.entity.Admin;
import com.mgm.college_placement_backend.repository.AdminRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public AdminDataInitializer(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            Environment environment
    ) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {

        String email = environment.getProperty("ADMIN_EMAIL");
        String password = environment.getProperty("ADMIN_PASSWORD");
        String name = environment.getProperty("ADMIN_NAME");

        if (email == null || password == null || name == null) {
            System.out.println(
                    "Admin initialization skipped: configure ADMIN_EMAIL, ADMIN_PASSWORD and ADMIN_NAME."
            );
            return;
        }

        email = email.trim().toLowerCase();

        if (adminRepository.existsByEmail(email)) {
            System.out.println("Admin already exists: " + email);
            return;
        }

        Admin admin = new Admin();

        admin.setName(name);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));

        adminRepository.save(admin);

        System.out.println("Initial admin created successfully: " + email);
    }
}