package com.classvault.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {
    // Custom DataSource bean removed to allow Spring Boot's auto-configuration
    // to configure the DataSource based on properties. Leaving this class
    // in place in case other DB-related configuration is added later.
}