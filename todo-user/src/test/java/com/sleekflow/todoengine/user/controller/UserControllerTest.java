package com.sleekflow.todoengine.user.controller;

import com.sleekflow.todoengine.user.dto.UserResponse;
import com.sleekflow.todoengine.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserController unit tests
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private org.springframework.security.core.Authentication authentication;

    @InjectMocks
    private UserController userController;

    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userResponse = UserResponse.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .avatarUrl("avatar-url")
                .build();
    }

    @Test
    void getCurrentUser_ShouldReturnUser_WhenValidAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.getCurrentUser("testuser")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.getCurrentUser(authentication);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).getCurrentUser("testuser");
    }

    @Test
    void getCurrentUser_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.getCurrentUser("testuser"))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userController.getCurrentUser(authentication);
        });
    }

    @Test
    void getCurrentUser_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        when(userService.getCurrentUser(anyString())).thenReturn(userResponse);

        // When
        userController.getCurrentUser(authentication);

        // Then
        verify(userService).getCurrentUser("differentuser");
    }

    @Test
    void updateProfile_ShouldReturnUpdatedUser_WhenValidRequest() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", "New Name", "new-avatar")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, "New Name", "new-avatar");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).updateProfile("testuser", "New Name", "new-avatar");
    }

    @Test
    void updateProfile_ShouldHandleNullDisplayName_WhenOnlyAvatarProvided() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", null, "new-avatar")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, null, "new-avatar");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).updateProfile("testuser", null, "new-avatar");
    }

    @Test
    void updateProfile_ShouldHandleNullAvatar_WhenOnlyDisplayNameProvided() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", "New Name", null)).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, "New Name", null);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).updateProfile("testuser", "New Name", null);
    }

    @Test
    void updateProfile_ShouldHandleBothNullValues_WhenNoParametersProvided() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", null, null)).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, null, null);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).updateProfile("testuser", null, null);
    }

    @Test
    void updateProfile_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", "New Name", "new-avatar"))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userController.updateProfile(authentication, "New Name", "new-avatar");
        });
    }

    @Test
    void updateProfile_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        when(userService.updateProfile(anyString(), anyString(), anyString())).thenReturn(userResponse);

        // When
        userController.updateProfile(authentication, "New Name", "new-avatar");

        // Then
        verify(userService).updateProfile("differentuser", "New Name", "new-avatar");
    }

    @Test
    void updateProfile_ShouldHandleEmptyStrings_WhenEmptyParametersProvided() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", "", "")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, "", "");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(userService).updateProfile("testuser", "", "");
    }

    @Test
    void getCurrentUser_ShouldReturnCorrectResponseStructure_WhenSuccessful() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.getCurrentUser("testuser")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.getCurrentUser(authentication);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void updateProfile_ShouldReturnCorrectResponseStructure_WhenSuccessful() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(userService.updateProfile("testuser", "New Name", "new-avatar")).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = userController.updateProfile(authentication, "New Name", "new-avatar");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void getCurrentUser_ShouldCallServiceWithCorrectUsername_WhenAuthenticationProvided() {
        // Given
        when(authentication.getName()).thenReturn("specificuser");
        when(userService.getCurrentUser(anyString())).thenReturn(userResponse);

        // When
        userController.getCurrentUser(authentication);

        // Then
        verify(userService).getCurrentUser("specificuser");
    }

    @Test
    void updateProfile_ShouldCallServiceWithCorrectParameters_WhenAllParametersProvided() {
        // Given
        when(authentication.getName()).thenReturn("specificuser");
        when(userService.updateProfile(anyString(), anyString(), anyString())).thenReturn(userResponse);

        // When
        userController.updateProfile(authentication, "Updated Name", "updated-avatar");

        // Then
        verify(userService).updateProfile("specificuser", "Updated Name", "updated-avatar");
    }
}
