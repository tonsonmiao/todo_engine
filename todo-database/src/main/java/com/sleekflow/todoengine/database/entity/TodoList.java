package com.sleekflow.todoengine.database.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TODOs list entity representing a collection of TODOs items
 * Supports both private and public lists with permission management
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoList {
    
    /** Unique list identifier */
    private Long id;
    
    /** List name */
    @NotBlank
    @Size(min = 1, max = 200)
    private String name;
    
    /** List description */
    @Size(max = 1000)
    private String description;
    
    /** ID of the user who owns this list */
    private Long ownerId;
    
    /** List status */
    @Builder.Default
    private TodoListStatus status = TodoListStatus.ACTIVE;
    
    /** Whether the list is publicly accessible */
    @Builder.Default
    private Boolean isPublic = false;
    
    /** List creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /**
     * TODOs list status enumeration
     */
    public enum TodoListStatus {
        /** Active list */
        ACTIVE, 
        /** Archived list */
        ARCHIVED, 
        /** Deleted list */
        DELETED
    }
}
