package com.sleekflow.todoengine.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * User registration request DTO
 * Contains all information needed to register a new user
 */
@Data
@Schema(description = "User registration request")
public class UserRegistrationRequest {
    
    /** Unique username for the user */
    @NotBlank(message = "Username cannot be empty")
    @Size(min = 3, max = 50, message = "Username length must be between 3-50 characters")
    @Schema(description = "Unique username for the user", example = "sleekflow_user", minLength = 3, maxLength = 50)
    private String username;
    
    /** User's email address */
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    @Schema(description = "User's email address", example = "user@sleekflow.com", format = "email")
    private String email;
    
    /** User's password */
    @NotBlank(message = "Password cannot be empty")
    @Size(min = 6, message = "Password must be at least 6 characters")
    @Schema(description = "User's password", example = "password123", minLength = 6)
    private String password;
    
    /** User's full name (optional) */
    @Size(max = 100, message = "Full name length cannot exceed 100 characters")
    @Schema(description = "User's full name (optional)", example = "SleekFlow", maxLength = 100)
    private String fullName;
}
