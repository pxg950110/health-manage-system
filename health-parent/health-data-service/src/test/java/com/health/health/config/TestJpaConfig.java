package com.health.health.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;

/**
 * Test configuration for JPA-related components
 * This configuration is used to exclude JPA auto-configuration in tests
 */
@Configuration
@SpringBootApplication(scanBasePackages = "com.health.health")
public class TestJpaConfig {
    // This configuration class is used to enable component scanning
    // while excluding JPA auto-configuration at the test class level
}
