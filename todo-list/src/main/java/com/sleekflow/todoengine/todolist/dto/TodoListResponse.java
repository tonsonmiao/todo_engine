package com.sleekflow.todoengine.todolist.dto;

import com.sleekflow.todoengine.database.entity.TodoList;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * TODOs list response DTO
 * Contains all information about a TODOs list for API responses
 */
@Data
@Builder
public class TodoListResponse {
    /** Unique list identifier */
    private Long id;
    
    /** List name */
    private String name;
    
    /** List description */
    private String description;
    
    /** ID of the list owner */
    private Long ownerId;
    
    /** Name of the list owner */
    private String ownerName;
    
    /** Current status of the list */
    private TodoList.TodoListStatus status;
    
    /** Whether the list is publicly accessible */
    private Boolean isPublic;
    
    /** List creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /** Total number of items in the list */
    private Long totalItems;
    
    /** Number of completed items in the list */
    private Long completedItems;
    
    /**
     * Create TodoListResponse from TodoList entity
     * @param todoList TodoList entity
     * @return TodoListResponse instance
     */
    public static TodoListResponse fromEntity(TodoList todoList) {
        return TodoListResponse.builder()
                .id(todoList.getId())
                .name(todoList.getName())
                .description(todoList.getDescription())
                .ownerId(todoList.getOwnerId())
                .ownerName(null) // Will need to be populated separately if needed
                .status(todoList.getStatus())
                .isPublic(todoList.getIsPublic())
                .createdAt(todoList.getCreatedAt())
                .updatedAt(todoList.getUpdatedAt())
                .totalItems(0L) // Will need to be calculated separately
                .completedItems(0L) // Will need to be calculated separately
                .build();
    }
}
