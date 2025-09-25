package com.sleekflow.todoengine.todolist.dto;

import com.sleekflow.todoengine.database.entity.TodoItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * TODOs item request DTO
 * Contains all information needed to create or update a TODOs item
 */
@Data
@Schema(description = "TODOs item request")
public class TodoItemRequest {
    
    /** Name of the TODOs item */
    @NotBlank(message = "Item name cannot be empty")
    @Size(min = 1, max = 200, message = "Item name length must be between 1-200 characters")
    @Schema(description = "Name of the TODOs item", example = "Complete project documentation", minLength = 1, maxLength = 200)
    private String name;
    
    /** Detailed description of the TODOs item */
    @Size(max = 2000, message = "Description length cannot exceed 2000 characters")
    @Schema(description = "Detailed description of the TODOs item", example = "Write comprehensive documentation for the new API endpoints", maxLength = 2000)
    private String description;
    
    /** Current status of the TODOs item */
    @Schema(description = "Status of the TODOs item", example = "NOT_STARTED", allowableValues = {"NOT_STARTED", "IN_PROGRESS", "COMPLETED", "CANCELLED"}, defaultValue = "NOT_STARTED")
    private TodoItem.TodoStatus status = TodoItem.TodoStatus.NOT_STARTED;
    
    /** Priority level of the TODOs item */
    @Schema(description = "Priority level of the TODOs item", example = "MEDIUM", allowableValues = {"LOW", "MEDIUM", "HIGH", "URGENT"}, defaultValue = "MEDIUM")
    private TodoItem.Priority priority = TodoItem.Priority.MEDIUM;
    
    /** Due date for the TODOs item */
    @Schema(description = "Due date for the TODOs item", example = "2024-12-31T23:59:59")
    private LocalDateTime dueDate;
    
    /** ID of the user assigned to this TODOs item */
    @Schema(description = "ID of the user assigned to this TODOs item", example = "123")
    private Long assignedUserId;
}
