package com.sleekflow.todoengine;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * TODOs Engine main application class
 * 
 * This is the entry point for the TODOs Engine application.
 * It configures Spring Boot with component scanning, MyBatis mapper scanning,
 * and enables asynchronous processing.
 */
@SpringBootApplication(scanBasePackages = "com.sleekflow.todoengine")
@MapperScan(basePackages = "com.sleekflow.todoengine.database.mapper")
@EnableAsync
public class TodoEngineApplication {

    /**
     * Main method to start the TODOs Engine application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(TodoEngineApplication.class, args);
    }
}
