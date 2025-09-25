package com.sleekflow.todoengine.config;

import org.springframework.context.annotation.Configuration;

/**
 * Flyway database migration configuration
 * Flyway will automatically run migrations on application startup
 * based on the configuration in application.yml files
 */
@Configuration
public class FlywayConfig {
    // Flyway is automatically configured by Spring Boot
    // No additional configuration needed
}
