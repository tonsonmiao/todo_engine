package com.sleekflow.todoengine.user.controller;

import com.sleekflow.todoengine.user.dto.AuthResponse;
import com.sleekflow.todoengine.user.dto.UserLoginRequest;
import com.sleekflow.todoengine.user.dto.UserRegistrationRequest;
import com.sleekflow.todoengine.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AuthController unit tests
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private UserRegistrationRequest registrationRequest;
    private UserLoginRequest loginRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        registrationRequest = new UserRegistrationRequest();
        registrationRequest.setUsername("testuser");
        registrationRequest.setEmail("test@example.com");
        registrationRequest.setPassword("password123");
        registrationRequest.setFullName("Test User");

        loginRequest = new UserLoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        authResponse = AuthResponse.builder()
                .token("jwt-token")
                .user(com.sleekflow.todoengine.user.dto.UserResponse.builder()
                        .id(1L)
                        .username("testuser")
                        .email("test@example.com")
                        .fullName("Test User")
                        .build())
                .build();
    }

    @Test
    void register_ShouldReturnSuccess_WhenValidRequest() {
        // Given
        when(userService.register(any(UserRegistrationRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.register(registrationRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).register(registrationRequest);
    }

    @Test
    void register_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(userService.register(any(UserRegistrationRequest.class)))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            authController.register(registrationRequest);
        });
    }

    @Test
    void register_ShouldCallServiceWithCorrectRequest_WhenValidInput() {
        // Given
        when(userService.register(any(UserRegistrationRequest.class))).thenReturn(authResponse);

        // When
        authController.register(registrationRequest);

        // Then
        verify(userService).register(argThat(request -> 
            request.getUsername().equals("testuser") &&
            request.getEmail().equals("test@example.com") &&
            request.getPassword().equals("password123") &&
            request.getFullName().equals("Test User")
        ));
    }

    @Test
    void login_ShouldReturnSuccess_WhenValidRequest() {
        // Given
        when(userService.login(any(UserLoginRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).login(loginRequest);
    }

    @Test
    void login_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(userService.login(any(UserLoginRequest.class)))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            authController.login(loginRequest);
        });
    }

    @Test
    void login_ShouldCallServiceWithCorrectRequest_WhenValidInput() {
        // Given
        when(userService.login(any(UserLoginRequest.class))).thenReturn(authResponse);

        // When
        authController.login(loginRequest);

        // Then
        verify(userService).login(argThat(request -> 
            request.getUsername().equals("testuser") &&
            request.getPassword().equals("password123")
        ));
    }

    @Test
    void register_ShouldHandleNullValues_WhenRequestHasNullFields() {
        // Given
        UserRegistrationRequest nullRequest = new UserRegistrationRequest();
        nullRequest.setUsername("testuser");
        nullRequest.setEmail(null);
        nullRequest.setPassword("password123");
        nullRequest.setFullName(null);

        when(userService.register(any(UserRegistrationRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.register(nullRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).register(nullRequest);
    }

    @Test
    void login_ShouldHandleNullValues_WhenRequestHasNullFields() {
        // Given
        UserLoginRequest nullRequest = new UserLoginRequest();
        nullRequest.setUsername("testuser");
        nullRequest.setPassword(null);

        when(userService.login(any(UserLoginRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.login(nullRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).login(nullRequest);
    }

    @Test
    void register_ShouldHandleEmptyStrings_WhenRequestHasEmptyFields() {
        // Given
        UserRegistrationRequest emptyRequest = new UserRegistrationRequest();
        emptyRequest.setUsername("");
        emptyRequest.setEmail("");
        emptyRequest.setPassword("");
        emptyRequest.setFullName("");

        when(userService.register(any(UserRegistrationRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.register(emptyRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).register(emptyRequest);
    }

    @Test
    void login_ShouldHandleEmptyStrings_WhenRequestHasEmptyFields() {
        // Given
        UserLoginRequest emptyRequest = new UserLoginRequest();
        emptyRequest.setUsername("");
        emptyRequest.setPassword("");

        when(userService.login(any(UserLoginRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.login(emptyRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).login(emptyRequest);
    }

    @Test
    void register_ShouldReturnCorrectResponseStructure_WhenSuccessful() {
        // Given
        when(userService.register(any(UserRegistrationRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.register(registrationRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void login_ShouldReturnCorrectResponseStructure_WhenSuccessful() {
        // Given
        when(userService.login(any(UserLoginRequest.class))).thenReturn(authResponse);

        // When
        ResponseEntity<?> response = authController.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }
}
