package com.sleekflow.todoengine.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Custom business exception for TODOs Engine application
 * Provides structured error handling with error codes and HTTP status
 */
@Getter
public class TodoException extends RuntimeException {
    /** Error code for client-side error handling */
    private final String code;
    
    /** HTTP status code for the response */
    private final HttpStatus httpStatus;

    /**
     * Create a business exception with default BAD_REQUEST status
     * @param code Error code
     * @param message Error message
     */
    public TodoException(String code, String message) {
        super(message);
        this.code = code;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }

    /**
     * Create a business exception with custom HTTP status
     * @param code Error code
     * @param message Error message
     * @param httpStatus HTTP status code
     */
    public TodoException(String code, String message, HttpStatus httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    /**
     * Create a business exception with cause and default BAD_REQUEST status
     * @param code Error code
     * @param message Error message
     * @param cause Root cause of the exception
     */
    public TodoException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }
}
