package com.sleekflow.todoengine.collaboration.dto;

import com.sleekflow.todoengine.database.entity.TodoListPermission;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Permission request DTO
 * Contains information needed to grant permissions for TODOs list sharing
 */
@Data
@Schema(description = "Permission request for TODOs list sharing")
public class PermissionRequest {
    
    /** ID of the user to grant permission to */
    @NotNull(message = "User ID cannot be empty")
    @Schema(description = "ID of the user to grant permission to", example = "123")
    private Long userId;
    
    /** Type of permission to grant */
    @NotNull(message = "Permission type cannot be empty")
    @Schema(description = "Type of permission to grant", example = "READ", allowableValues = {"READ", "WRITE", "ADMIN"})
    private TodoListPermission.PermissionType permission;
}
