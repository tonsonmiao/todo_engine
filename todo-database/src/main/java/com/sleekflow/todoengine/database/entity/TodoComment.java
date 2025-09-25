package com.sleekflow.todoengine.database.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TODOs comment entity
 * Represents comments on TODOs items for collaboration and discussion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoComment {
    
    /** Unique comment identifier */
    private Long id;
    
    /** Comment content */
    @NotBlank
    @Size(min = 1, max = 1000)
    private String content;
    
    /** ID of the TODOs item this comment belongs to */
    private Long todoItemId;
    
    /** ID of the user who wrote this comment */
    private Long authorId;
    
    /** Comment creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
}
