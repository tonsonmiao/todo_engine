package com.sleekflow.todoengine.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sleekflow.todoengine.common.util.TimezoneUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Unified API response format with timezone support
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    /** Response status code */
    private String code;
    
    /** Response message */
    private String message;
    
    /** Response data payload */
    private T data;
    
    /** Response timestamp in UTC */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Instant timestamp;
    
    /** User's timezone for display */
    private String userTimezone;
    
    /** Formatted time in user's timezone */
    private String userTime;

    /**
     * Create a successful response with data
     * @param data Response data
     * @return ApiResponse with SUCCESS code
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code("SUCCESS")
                .message("Operation successful")
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Create a successful response with custom message and data
     * @param message Custom success message
     * @param data Response data
     * @return ApiResponse with SUCCESS code
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .code("SUCCESS")
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Create a successful response with timezone support
     * @param data Response data
     * @param userTimezone User's timezone
     * @return ApiResponse with SUCCESS code and timezone info
     */
    public static <T> ApiResponse<T> success(T data, String userTimezone) {
        Instant now = Instant.now();
        return ApiResponse.<T>builder()
                .code("SUCCESS")
                .message("Operation successful")
                .data(data)
                .timestamp(now)
                .userTimezone(userTimezone)
                .userTime(TimezoneUtil.formatForUser(now, userTimezone))
                .build();
    }

    /**
     * Create a successful response with custom message and timezone support
     * @param message Custom success message
     * @param data Response data
     * @param userTimezone User's timezone
     * @return ApiResponse with SUCCESS code and timezone info
     */
    public static <T> ApiResponse<T> success(String message, T data, String userTimezone) {
        Instant now = Instant.now();
        return ApiResponse.<T>builder()
                .code("SUCCESS")
                .message(message)
                .data(data)
                .timestamp(now)
                .userTimezone(userTimezone)
                .userTime(TimezoneUtil.formatForUser(now, userTimezone))
                .build();
    }

    /**
     * Create an error response
     * @param code Error code
     * @param message Error message
     * @return ApiResponse with error code
     */
    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Create an error response with data
     * @param code Error code
     * @param message Error message
     * @param data Error data
     * @return ApiResponse with error code and data
     */
    public static <T> ApiResponse<T> error(String code, String message, T data) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Create an error response with timezone support
     * @param code Error code
     * @param message Error message
     * @param userTimezone User's timezone
     * @return ApiResponse with error code and timezone info
     */
    public static <T> ApiResponse<T> error(String code, String message, String userTimezone) {
        Instant now = Instant.now();
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .timestamp(now)
                .userTimezone(userTimezone)
                .userTime(TimezoneUtil.formatForUser(now, userTimezone))
                .build();
    }
}
