package com.sleekflow.todoengine.user.dto;

import com.sleekflow.todoengine.database.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * User response DTO
 * Contains all information about a user for API responses
 */
@Data
@Builder
public class UserResponse {
    /** Unique user identifier */
    private Long id;
    
    /** Username */
    private String username;
    
    /** Email address */
    private String email;
    
    /** Full name of the user */
    private String fullName;
    
    /** URL of the user's avatar image */
    private String avatarUrl;
    
    /** Current status of the user account */
    private User.UserStatus status;
    
    /** Account creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /**
     * Create UserResponse from User entity
     * @param user User entity
     * @return UserResponse instance
     */
    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
