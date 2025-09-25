-- Create TODO lists table
CREATE TABLE todo_lists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'TODO list unique identifier',
    name VARCHAR(100) NOT NULL COMMENT 'TODO list name',
    description TEXT COMMENT 'TODO list description',
    owner_id BIGINT NOT NULL COMMENT 'User ID who owns this list',
    is_public BOOLEAN DEFAULT FALSE COMMENT 'Whether the list is public',
    status ENUM('ACTIVE', 'ARCHIVED', 'DELETED') DEFAULT 'ACTIVE' COMMENT 'List status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'List creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_owner_id (owner_id),
    INDEX idx_status (status),
    INDEX idx_is_public (is_public)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TODO lists table';
