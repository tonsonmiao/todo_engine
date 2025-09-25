package com.sleekflow.todoengine.database.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TODOs item entity representing individual tasks
 * Uses hybrid storage: relational data in MySQL, detailed content in MongoDB
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoItem {
    
    /** Unique item identifier */
    private Long id;
    
    // Note: name and description are stored in MongoDB, not in this relational table
    
    /** ID of the TODOs list this item belongs to */
    private Long todoListId;
    
    /** Current status of the TODOs item */
    @Builder.Default
    private TodoStatus status = TodoStatus.NOT_STARTED;
    
    /** Priority level of the TODOs item */
    @Builder.Default
    private Priority priority = Priority.MEDIUM;
    
    /** Due date for the TODOs item */
    private LocalDateTime dueDate;
    
    /** ID of the user assigned to this item */
    private Long assigneeId;
    
    /** ID of the user who created this item */
    private Long createdBy;
    
    /** Item creation timestamp */
    private LocalDateTime createdAt;
    
    /** Last update timestamp */
    private LocalDateTime updatedAt;
    
    /**
     * TODOs item status enumeration
     */
    public enum TodoStatus {
        /** Not started */
        NOT_STARTED, 
        /** In progress */
        IN_PROGRESS, 
        /** Completed */
        COMPLETED, 
        /** Cancelled */
        CANCELLED
    }
    
    /**
     * TODOs item priority enumeration
     */
    public enum Priority {
        /** Low priority */
        LOW, 
        /** Medium priority */
        MEDIUM, 
        /** High priority */
        HIGH, 
        /** Urgent priority */
        URGENT
    }
}
