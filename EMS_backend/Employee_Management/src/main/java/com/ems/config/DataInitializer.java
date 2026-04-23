package com.ems.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.RoleRepository;
import com.ems.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepo,
            UserRepository userRepo,
            BCryptPasswordEncoder encoder) {

        return args -> {

            // Create Roles
            Role adminRole = roleRepo.findByName("ADMIN")
                    .orElseGet(() -> roleRepo.save(new Role("ADMIN")));

            roleRepo.findByName("HR")
                    .orElseGet(() -> roleRepo.save(new Role("HR")));

            roleRepo.findByName("EMPLOYEE")
                    .orElseGet(() -> roleRepo.save(new Role("EMPLOYEE")));

            // Create Default Admin
            if (userRepo.findByEmail("admin@ems.com").isEmpty()) {
                User admin = new User();
                admin.setName("System Admin");
                admin.setEmail("admin@ems.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(adminRole);
                admin.setDepartment("ADMIN");
                admin.setDesignation("SUPER ADMIN");
                admin.setDateOfJoining(LocalDate.now());
                admin.setActive(true);

                userRepo.save(admin);
            }
        };
    }
}
