package com.STPManagement.config;

import com.STPManagement.service.PackageService;
import com.STPManagement.service.UserService;
import com.STPManagement.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private PackageService packageService;

    @Override
    public void run(String... args) throws Exception {
        // Initialize default admin user if no users exist
        if (userService.getAllUsers().isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // Will be encoded by service
            admin.setFullName("System Administrator");
            admin.setEmail("admin@stpmanagement.com");
            admin.setRole(User.UserRole.ADMIN);

            userService.createUser(admin);
            System.out.println("Default admin user created: username=admin, password=admin123");
        }

        // Initialize default packages
        packageService.initializeDefaultPackages();
        System.out.println("Default packages initialized");
    }
}
