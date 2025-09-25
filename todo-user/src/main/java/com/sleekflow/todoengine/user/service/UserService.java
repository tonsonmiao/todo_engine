package com.sleekflow.todoengine.user.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.security.service.JwtService;
import com.sleekflow.todoengine.user.dto.AuthResponse;
import com.sleekflow.todoengine.user.dto.UserLoginRequest;
import com.sleekflow.todoengine.user.dto.UserRegistrationRequest;
import com.sleekflow.todoengine.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * User service implementation
 * Handles user registration, authentication, and profile management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserServiceInterface {
    
    /** User data access mapper */
    private final UserMapper userMapper;
    
    /** Password encoder for secure password handling */
    private final PasswordEncoder passwordEncoder;
    
    /** JWT service for token generation */
    @Lazy
    private final JwtService jwtService;
    
    /**
     * Load user details for JWT token generation
     * This method is used internally by the service, not by Spring Security
     * @param username Username to load
     * @return UserDetails for JWT token generation
     */
    public UserDetails loadUserDetailsForToken(String username) {
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(new ArrayList<>())
                .build();
    }
    
    /**
     * Register a new user
     * @param request User registration request
     * @return Authentication response with JWT token
     */
    @Transactional
    public AuthResponse register(UserRegistrationRequest request) {
        log.info("User registration: {}", request.getUsername());
        
        // Check if username already exists
        if (userMapper.existsByUsername(request.getUsername())) {
            throw new TodoException("USERNAME_EXISTS", "Username already exists");
        }
        
        // Check if email already exists
        if (userMapper.existsByEmail(request.getEmail())) {
            throw new TodoException("EMAIL_EXISTS", "Email already exists");
        }
        
        // Create user
        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName() != null ? request.getFullName() : request.getUsername())
                .status(User.UserStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
        
        userMapper.insert(user);
        
        // Generate JWT token
        String token = jwtService.generateToken(loadUserDetailsForToken(user.getUsername()));
        
        return AuthResponse.of(token, UserResponse.fromEntity(user));
    }
    
    /**
     * Authenticate user login
     * @param request User login request
     * @return Authentication response with JWT token
     */
    public AuthResponse login(UserLoginRequest request) {
        log.info("User login: {}", request.getUsername());
        
        // Get user information
        User user = userMapper.findByUsername(request.getUsername())
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        // Check user status
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new TodoException("USER_INACTIVE", "User account has been disabled");
        }
        
        // Generate JWT token
        String token = jwtService.generateToken(loadUserDetailsForToken(user.getUsername()));
        
        return AuthResponse.of(token, UserResponse.fromEntity(user));
    }
    
    /**
     * Get current user information
     * @param username Username
     * @return User response
     */
    public UserResponse getCurrentUser(String username) {
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        return UserResponse.fromEntity(user);
    }
    
    /**
     * Update user profile information
     * @param username Username
     * @param fullName New full name (optional)
     * @param avatarUrl New avatar URL (optional)
     * @return Updated user response
     */
    @Transactional
    public UserResponse updateProfile(String username, String fullName, String avatarUrl) {
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        if (fullName != null) {
            user.setFullName(fullName);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        
        userMapper.update(user);
        return UserResponse.fromEntity(user);
    }
}
