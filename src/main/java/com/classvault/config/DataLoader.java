package com.classvault.config;

import com.classvault.entity.User;
import com.classvault.entity.UserRole;
import com.classvault.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@ConditionalOnProperty(name = "app.data.init", havingValue = "true", matchIfMissing = true)
public class DataLoader {

    @Bean
    public CommandLineRunner initData(UserService userService, PasswordEncoder passwordEncoder) {
        return args -> {
            // Create admin user if not exists
            if (userService.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(UserRole.ADMIN);
                admin.setEnabled(true);
                userService.saveUser(admin);
            }

            // Create sample faculty
            if (userService.findByUsername("faculty1").isEmpty()) {
                User faculty = new User();
                faculty.setUsername("faculty1");
                faculty.setPassword(passwordEncoder.encode("faculty123"));
                faculty.setRole(UserRole.FACULTY);
                faculty.setEnabled(true);
                userService.saveUser(faculty);
            }

            // Create sample student
            if (userService.findByUsername("student1").isEmpty()) {
                User student = new User();
                student.setUsername("student1");
                student.setPassword(passwordEncoder.encode("student123"));
                student.setRole(UserRole.STUDENT);
                student.setEnabled(true);
                userService.saveUser(student);
            }

            // Create sample HOD
            if (userService.findByUsername("hod1").isEmpty()) {
                User hod = new User();
                hod.setUsername("hod1");
                hod.setPassword(passwordEncoder.encode("hod123"));
                hod.setRole(UserRole.HOD);
                hod.setEnabled(true);
                userService.saveUser(hod);
            }
        };
    }
}