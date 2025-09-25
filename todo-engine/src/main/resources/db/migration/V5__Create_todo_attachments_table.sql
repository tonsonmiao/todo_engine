-- Create TODO attachments table
CREATE TABLE todo_attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Attachment unique identifier',
    todo_item_id BIGINT NOT NULL COMMENT 'TODO item ID this attachment belongs to',
    file_name VARCHAR(255) NOT NULL COMMENT 'Original file name',
    file_path VARCHAR(500) NOT NULL COMMENT 'File storage path',
    file_size BIGINT NOT NULL COMMENT 'File size in bytes',
    mime_type VARCHAR(100) NOT NULL COMMENT 'File MIME type',
    uploaded_by BIGINT NOT NULL COMMENT 'User ID who uploaded this file',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Upload timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    FOREIGN KEY (todo_item_id) REFERENCES todo_items(id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_todo_item_id (todo_item_id),
    INDEX idx_uploaded_by (uploaded_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TODO item attachments table';
