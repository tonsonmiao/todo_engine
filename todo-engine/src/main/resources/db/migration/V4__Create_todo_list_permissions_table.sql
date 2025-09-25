-- Create TODO list permissions table
CREATE TABLE todo_list_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Permission unique identifier',
    todo_list_id BIGINT NOT NULL COMMENT 'TODO list ID',
    user_id BIGINT NOT NULL COMMENT 'User ID who has permission',
    permission_type ENUM('READ', 'WRITE', 'ADMIN') NOT NULL COMMENT 'Permission type',
    granted_by BIGINT NOT NULL COMMENT 'User ID who granted this permission',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Permission creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    FOREIGN KEY (todo_list_id) REFERENCES todo_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_todo_list_user (todo_list_id, user_id),
    INDEX idx_todo_list_id (todo_list_id),
    INDEX idx_user_id (user_id),
    INDEX idx_permission_type (permission_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TODO list permissions table';
