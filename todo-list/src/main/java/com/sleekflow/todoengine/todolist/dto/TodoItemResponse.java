package com.sleekflow.todoengine.todolist.dto;

import com.sleekflow.todoengine.database.entity.TodoItem;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * TODOs item response DTO
 * Contains all information about a TODOs item for API responses
 */
@Data
@Builder
public class TodoItemResponse {
    /** Unique item identifier */
    private Long id;
    
    /** Item name */
    private String name;
    
    /** Item description */
    private String description;
    
    /** Current status of the item */
    private TodoItem.TodoStatus status;
    
    /** Priority level of the item */
    private TodoItem.Priority priority;
    
    /** Due date for the item */
    private LocalDateTime dueDate;
    
    /** ID of the assigned user */
    private Long assignedUserId;
    
    /** Name of the assigned user */
    private String assignedUserName;
    
    /** Item creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /**
     * Create TodoItemResponse from TodoItem entity
     * @param todoItem TodoItem entity
     * @return TodoItemResponse instance
     */
    public static TodoItemResponse fromEntity(TodoItem todoItem) {
        return TodoItemResponse.builder()
                .id(todoItem.getId())
                // Note: name and description are stored in MongoDB, not in relational table
                .name("") // TODOs: Get from MongoDB
                .description("") // TODOs: Get from MongoDB
                .status(todoItem.getStatus())
                .priority(todoItem.getPriority())
                .dueDate(todoItem.getDueDate())
                .assignedUserId(todoItem.getAssigneeId())
                .assignedUserName(null) // TODOs: Get from User service if needed
                .createdAt(todoItem.getCreatedAt())
                .updatedAt(todoItem.getUpdatedAt())
                .build();
    }
}
