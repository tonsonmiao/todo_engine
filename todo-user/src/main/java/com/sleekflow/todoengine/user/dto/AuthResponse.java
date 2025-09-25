package com.sleekflow.todoengine.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication response DTO
 * Contains JWT token and user information after successful authentication
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    /** JWT authentication token */
    private String token;
    
    /** Token type (usually "Bearer") */
    private String type;
    
    /** User information */
    private UserResponse user;
    
    /**
     * Create AuthResponse with token and user information
     * @param token JWT token
     * @param user User information
     * @return AuthResponse instance
     */
    public static AuthResponse of(String token, UserResponse user) {
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .user(user)
                .build();
    }
}
