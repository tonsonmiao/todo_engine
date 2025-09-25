package com.sleekflow.todoengine.user.service;

import com.sleekflow.todoengine.user.dto.AuthResponse;
import com.sleekflow.todoengine.user.dto.UserLoginRequest;
import com.sleekflow.todoengine.user.dto.UserRegistrationRequest;
import com.sleekflow.todoengine.user.dto.UserResponse;

/**
 * User service interface
 */
public interface UserServiceInterface {
    
    /**
     * Register a new user
     * @param request User registration request
     * @return Authentication response with token
     */
    AuthResponse register(UserRegistrationRequest request);
    
    /**
     * Login user
     * @param request User login request
     * @return Authentication response with token
     */
    AuthResponse login(UserLoginRequest request);
    
    /**
     * Get current user profile
     * @param username Username
     * @return User response
     */
    UserResponse getCurrentUser(String username);
    
    /**
     * Update user profile
     * @param username Username
     * @param fullName Full name
     * @param avatarUrl Avatar URL
     * @return Updated user response
     */
    UserResponse updateProfile(String username, String fullName, String avatarUrl);
}
