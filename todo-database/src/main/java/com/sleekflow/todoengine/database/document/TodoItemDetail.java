package com.sleekflow.todoengine.database.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * MongoDB document for TODOs item details and extended fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "todo_item_details")
public class TodoItemDetail {
    
    @Id
    @Field("_id")
    private Long id; // Same as MySQL todo_items.id (Snowflake ID)
    
    @Field("title")
    private String title;
    
    @Field("description")
    private String description;
    
    @Field("content")
    private String content; // Rich text content
    
    @Field("tags")
    private List<String> tags;
    
    @Field("custom_fields")
    private Map<String, Object> customFields; // Dynamic custom fields
    
    @Field("attachments")
    private List<AttachmentInfo> attachments;
    
    @Field("checklist")
    private List<ChecklistItem> checklist;
    
    @Field("notes")
    private List<Note> notes;
    
    @Field("metadata")
    private Map<String, Object> metadata; // Additional metadata
    
    @Field("created_at")
    private Instant createdAt;
    
    @Field("updated_at")
    private Instant updatedAt;
    
    @Field("version")
    private Integer version; // For optimistic locking
    
    /**
     * Attachment information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentInfo {
        @Field("file_id")
        private String fileId;
        
        @Field("file_name")
        private String fileName;
        
        @Field("file_type")
        private String fileType;
        
        @Field("file_size")
        private Long fileSize;
        
        @Field("file_url")
        private String fileUrl;
        
        @Field("uploaded_at")
        private Instant uploadedAt;
        
        @Field("uploaded_by")
        private Long uploadedBy;
    }
    
    /**
     * Checklist item
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChecklistItem {
        @Field("id")
        private String id;
        
        @Field("text")
        private String text;
        
        @Field("completed")
        private Boolean completed;
        
        @Field("created_at")
        private Instant createdAt;
        
        @Field("completed_at")
        private Instant completedAt;
    }
    
    /**
     * Note item
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Note {
        @Field("id")
        private String id;
        
        @Field("content")
        private String content;
        
        @Field("author_id")
        private Long authorId;
        
        @Field("created_at")
        private Instant createdAt;
        
        @Field("updated_at")
        private Instant updatedAt;
    }
}
