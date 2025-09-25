package com.sleekflow.todoengine.common.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ApiResponse unit tests
 */
class ApiResponseTest {

    @Test
    void success_ShouldReturnSuccessResponse_WhenDataProvided() {
        // Given
        String testData = "test data";

        // When
        ApiResponse<String> response = ApiResponse.success(testData);

        // Then
        assertEquals("SUCCESS", response.getCode());
        assertEquals(testData, response.getData());
        assertEquals("Operation successful", response.getMessage());
        assertNotNull(response.getTimestamp());
    }


    @Test
    void error_ShouldReturnErrorResponse_WhenCodeAndMessageProvided() {
        // Given
        String code = "ERROR_CODE";
        String message = "Error occurred";

        // When
        ApiResponse<Void> response = ApiResponse.error(code, message);

        // Then
        assertEquals(code, response.getCode());
        assertNull(response.getData());
        assertEquals(message, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void builder_ShouldCreateResponse_WhenAllFieldsSet() {
        // Given & When
        ApiResponse<String> response = ApiResponse.<String>builder()
                .data("test data")
                .message("test message")
                .code("TEST_CODE")
                .timestamp(java.time.Instant.now())
                .build();

        // Then
        assertEquals("TEST_CODE", response.getCode());
        assertEquals("test data", response.getData());
        assertEquals("test message", response.getMessage());
        assertNotNull(response.getTimestamp());
    }
}
