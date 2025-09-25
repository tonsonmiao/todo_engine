package com.sleekflow.todoengine.user.controller;

import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.user.dto.UserResponse;
import com.sleekflow.todoengine.user.service.UserServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * User management controller
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "User information management related APIs")
public class UserController {
    
    private final UserServiceInterface userService;
    
    @GetMapping("/me")
    @Operation(summary = "Get Current User Info", description = "Get detailed information of the current logged-in user")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        log.info("Get user info: {}", username);
        UserResponse user = userService.getCurrentUser(username);
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @PutMapping("/me")
    @Operation(summary = "Update User Info", description = "Update current user's full name and avatar URL")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            Authentication authentication,
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "avatarUrl", required = false) String avatarUrl) {
        String username = authentication.getName();
        log.info("Update user info: {}", username);
        UserResponse user = userService.updateProfile(username, fullName, avatarUrl);
        return ResponseEntity.ok(ApiResponse.success("Update successful", user));
    }
}
