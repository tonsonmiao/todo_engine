package com.sleekflow.todoengine.database.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TODOs attachment entity
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoAttachment {
    
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    private String fileName;
    
    @NotBlank
    @Size(max = 500)
    private String filePath;
    
    @Size(max = 100)
    private String mimeType;
    
    private Long fileSize;
    
    private Long todoItemId;
    
    private Long uploadedById;
    
    private LocalDateTime createdAt;
    
    public enum AttachmentType {
        IMAGE, VIDEO, DOCUMENT, OTHER
    }
}
