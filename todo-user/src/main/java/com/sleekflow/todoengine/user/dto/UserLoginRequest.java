package com.sleekflow.todoengine.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * User login request DTO
 * Contains credentials needed for user authentication
 */
@Data
@Schema(description = "User login request")
public class UserLoginRequest {
    
    /** Username or email address for login */
    @NotBlank(message = "Username or email cannot be empty")
    @Schema(description = "Username or email address", example = "sleekflow_user")
    private String username;
    
    /** User's password for authentication */
    @NotBlank(message = "Password cannot be empty")
    @Schema(description = "User's password", example = "password123")
    private String password;
}
