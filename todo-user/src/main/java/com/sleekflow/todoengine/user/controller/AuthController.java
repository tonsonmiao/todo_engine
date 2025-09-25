package com.sleekflow.todoengine.user.controller;

import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.user.dto.AuthResponse;
import com.sleekflow.todoengine.user.dto.UserLoginRequest;
import com.sleekflow.todoengine.user.dto.UserRegistrationRequest;
import com.sleekflow.todoengine.user.service.UserServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Management", description = "User registration, login and other authentication related APIs")
public class AuthController {
    
    private final UserServiceInterface userService;
    
    @PostMapping("/register")
    @Operation(summary = "User Registration", description = "Register a new user")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody UserRegistrationRequest request) {
        log.info("User registration request: {}", request.getUsername());
        AuthResponse response = userService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Registration successful", response));
    }
    
    @PostMapping("/login")
    @Operation(summary = "User Login", description = "User login to get JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody UserLoginRequest request) {
        log.info("User login request: {}", request.getUsername());
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
