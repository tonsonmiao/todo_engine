-- Database initialization script
CREATE DATABASE IF NOT EXISTS todo_engine CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS todo_engine_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS todo_engine_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user and grant permissions
CREATE USER IF NOT EXISTS 'todo_user'@'%' IDENTIFIED BY 'todo_password';
GRANT ALL PRIVILEGES ON todo_engine.* TO 'todo_user'@'%';
GRANT ALL PRIVILEGES ON todo_engine_dev.* TO 'todo_user'@'%';
GRANT ALL PRIVILEGES ON todo_engine_test.* TO 'todo_user'@'%';
FLUSH PRIVILEGES;

-- Use todo_engine database
USE todo_engine;

-- Create indexes to optimize query performance
-- These indexes will be manually added after JPA automatically creates tables
-- CREATE INDEX idx_users_username ON users(username);
-- CREATE INDEX idx_users_email ON users(email);
-- CREATE INDEX idx_todo_lists_owner ON todo_lists(owner_id);
-- CREATE INDEX idx_todo_lists_public ON todo_lists(is_public);
-- CREATE INDEX idx_todo_items_list ON todo_items(todo_list_id);
-- CREATE INDEX idx_todo_items_status ON todo_items(status);
-- CREATE INDEX idx_todo_items_due_date ON todo_items(due_date);
-- CREATE INDEX idx_permissions_list_user ON todo_list_permissions(todo_list_id, user_id);
