package com.sleekflow.todoengine.database.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User entity representing system users
 * Contains user authentication and profile information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    /** Unique user identifier */
    private Long id;
    
    /** Unique username for login */
    @NotBlank
    @Size(min = 3, max = 50)
    private String username;
    
    /** User email address */
    @NotBlank
    @Email
    private String email;
    
    /** Encrypted password */
    @NotBlank
    @Size(min = 6)
    private String password;
    
    /** User's full name for display */
    @Size(max = 100)
    private String fullName;
    
    /** URL to user's avatar image */
    @Size(max = 500)
    private String avatarUrl;
    
    /** User account status */
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;
    
    /** Account creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /**
     * User account status enumeration
     */
    public enum UserStatus {
        /** Active user account */
        ACTIVE, 
        /** Inactive user account */
        INACTIVE, 
        /** Suspended user account */
        SUSPENDED
    }
}
