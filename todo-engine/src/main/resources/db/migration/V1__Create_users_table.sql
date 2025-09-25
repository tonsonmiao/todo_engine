-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'User unique identifier',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'User login name',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT 'User email address',
    password VARCHAR(255) NOT NULL COMMENT 'Encrypted user password',
    full_name VARCHAR(100) COMMENT 'User full display name',
    avatar_url VARCHAR(500) COMMENT 'User avatar image URL',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE' COMMENT 'User account status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Account creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User accounts table';
