package com.sleekflow.todoengine.collaboration.controller;

import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.collaboration.dto.PermissionRequest;
import com.sleekflow.todoengine.collaboration.service.CollaborationServiceInterface;
import com.sleekflow.todoengine.database.entity.TodoListPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Collaboration management controller
 */
@Slf4j
@RestController
@RequestMapping("/api/collaboration")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Collaboration Management", description = "TODOs list sharing and permission management")
public class CollaborationController {
    
    private final CollaborationServiceInterface collaborationService;
    
    @PostMapping("/lists/{listId}/share")
    @Operation(summary = "Share TODOs List", description = "Share TODOs list with other users and set permissions")
    public ResponseEntity<ApiResponse<Void>> shareTodoList(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Valid @RequestBody PermissionRequest request) {
        String username = authentication.getName();
        collaborationService.shareTodoList(username, listId, request);
        return ResponseEntity.ok(ApiResponse.<Void>success("Shared successfully", null));
    }
    
    @PutMapping("/lists/{listId}/permissions/{userId}")
    @Operation(summary = "Update User Permission", description = "Update specified user's permission for TODOs list")
    public ResponseEntity<ApiResponse<Void>> updatePermission(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "User ID") @PathVariable("userId") Long userId,
            @Valid @RequestBody PermissionRequest request) {
        String username = authentication.getName();
        collaborationService.updatePermission(username, listId, userId, request);
        return ResponseEntity.ok(ApiResponse.<Void>success("Permission updated successfully", null));
    }
    
    @DeleteMapping("/lists/{listId}/permissions/{userId}")
    @Operation(summary = "Remove User Permission", description = "Remove specified user's access permission for TODOs list")
    public ResponseEntity<ApiResponse<Void>> removePermission(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "User ID") @PathVariable("userId") Long userId) {
        String username = authentication.getName();
        collaborationService.removePermission(username, listId, userId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Permission removed successfully", null));
    }
    
    @GetMapping("/lists/{listId}/permissions")
    @Operation(summary = "Get List Permissions", description = "Get all user permissions for TODOs list")
    public ResponseEntity<ApiResponse<List<TodoListPermission>>> getListPermissions(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId) {
        String username = authentication.getName();
        List<TodoListPermission> permissions = collaborationService.getListPermissions(username, listId);
        return ResponseEntity.ok(ApiResponse.success(permissions));
    }
}
