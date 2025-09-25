package com.sleekflow.todoengine.common.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoException unit tests
 */
class TodoExceptionTest {

    @Test
    void constructor_ShouldCreateException_WhenCodeAndMessageProvided() {
        // Given
        String code = "TEST_ERROR";
        String message = "Test error message";

        // When
        TodoException exception = new TodoException(code, message);

        // Then
        assertEquals(code, exception.getCode());
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_ShouldCreateException_WhenCodeMessageAndCauseProvided() {
        // Given
        String code = "TEST_ERROR";
        String message = "Test error message";
        RuntimeException cause = new RuntimeException("Root cause");

        // When
        TodoException exception = new TodoException(code, message, cause);

        // Then
        assertEquals(code, exception.getCode());
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void getCode_ShouldReturnCode_WhenCodeIsSet() {
        // Given
        String code = "TEST_ERROR";
        TodoException exception = new TodoException(code, "message");

        // When
        String result = exception.getCode();

        // Then
        assertEquals(code, result);
    }
}
