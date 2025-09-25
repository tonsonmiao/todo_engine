-- Create TODO items table (MySQL stores only relational data)
CREATE TABLE todo_items (
    id BIGINT NOT NULL PRIMARY KEY COMMENT 'TODO item unique identifier (Snowflake ID)',
    todo_list_id BIGINT NOT NULL COMMENT 'Parent TODO list ID',
    assignee_id BIGINT COMMENT 'User ID assigned to this item',
    status ENUM('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'NOT_STARTED' COMMENT 'Item status',
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM' COMMENT 'Item priority level',
    due_date TIMESTAMP NULL COMMENT 'Item due date',
    completed_at TIMESTAMP NULL COMMENT 'Item completion timestamp',
    created_by BIGINT NOT NULL COMMENT 'User ID who created this item',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Item creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    FOREIGN KEY (todo_list_id) REFERENCES todo_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_todo_list_id (todo_list_id),
    INDEX idx_assignee_id (assignee_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TODO items relational data table';
