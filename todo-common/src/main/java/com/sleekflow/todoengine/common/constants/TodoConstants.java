package com.sleekflow.todoengine.common.constants;

/**
 * TODOs Engine application constant definitions
 * Contains all system-wide constants used across the application
 */
public class TodoConstants {
    
    /** TODOs item status constants */
    public static final String STATUS_NOT_STARTED = "NOT_STARTED";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    
    /** TODOs item priority constants */
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";
    
    /** Permission type constants */
    public static final String PERMISSION_READ = "READ";
    public static final String PERMISSION_WRITE = "WRITE";
    public static final String PERMISSION_ADMIN = "ADMIN";
    
    /** User role constants */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    
    /** Pagination constants */
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    
    /** File size limits in bytes */
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final long MAX_VIDEO_SIZE = 4 * 60 * 1024 * 1024; // 4-minute video approximately 240MB
    
    /** JWT authentication constants */
    public static final String JWT_HEADER = "Authorization";
    public static final String JWT_PREFIX = "Bearer ";
    
    /** Cache key prefixes for Redis */
    public static final String CACHE_USER_PREFIX = "user:";
    public static final String CACHE_TODO_PREFIX = "todo:";
    public static final String CACHE_LIST_PREFIX = "list:";
}
