package com.sleekflow.todoengine.todolist.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * TODOs list request DTO
 * Contains all information needed to create or update a TODOs list
 */
@Data
@Schema(description = "TODOs list request")
public class TodoListRequest {
    
    /** Name of the TODOs list */
    @NotBlank(message = "List name cannot be empty")
    @Size(min = 1, max = 200, message = "List name length must be between 1-200 characters")
    @Schema(description = "Name of the TODOs list", example = "My Work Tasks", minLength = 1, maxLength = 200)
    private String name;
    
    /** Description of the TODOs list */
    @Size(max = 1000, message = "Description length cannot exceed 1000 characters")
    @Schema(description = "Description of the TODOs list", example = "Tasks related to my work projects", maxLength = 1000)
    private String description;
    
    /** Whether the list is public (visible to other users) */
    @Schema(description = "Whether the list is public (visible to other users)", example = "false", defaultValue = "false")
    private Boolean isPublic = false;
}
