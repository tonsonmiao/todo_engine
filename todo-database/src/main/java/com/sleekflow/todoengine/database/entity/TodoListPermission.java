package com.sleekflow.todoengine.database.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TODOs list permission entity
 * Manages access permissions for shared TODOs lists
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoListPermission {
    
    /** Unique permission identifier */
    private Long id;
    
    /** ID of the TODOs list */
    private Long todoListId;
    
    /** ID of the user who has permission */
    private Long userId;
    
    /** Type of permission granted */
    private PermissionType permission;
    
    /** ID of the user who granted this permission */
    private Long grantedBy;
    
    /** Permission creation timestamp */
    private LocalDateTime createdAt;
    
    /**
     * Permission type enumeration
     */
    public enum PermissionType {
        /** Read-only access */
        READ, 
        /** Read and write access */
        WRITE, 
        /** Full administrative access */
        ADMIN
    }
}
