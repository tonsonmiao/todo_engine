-- Create TODO comments table
CREATE TABLE todo_comments (
    id BIGINT NOT NULL PRIMARY KEY COMMENT 'Comment unique identifier (Snowflake ID)',
    todo_item_id BIGINT NOT NULL COMMENT 'TODO item ID this comment belongs to',
    content TEXT NOT NULL COMMENT 'Comment content',
    author_id BIGINT NOT NULL COMMENT 'User ID who wrote this comment',
    parent_comment_id BIGINT NULL COMMENT 'Parent comment ID for nested comments',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Comment creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    FOREIGN KEY (todo_item_id) REFERENCES todo_items(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_comment_id) REFERENCES todo_comments(id) ON DELETE CASCADE,
    INDEX idx_todo_item_id (todo_item_id),
    INDEX idx_author_id (author_id),
    INDEX idx_parent_comment_id (parent_comment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TODO item comments table';
