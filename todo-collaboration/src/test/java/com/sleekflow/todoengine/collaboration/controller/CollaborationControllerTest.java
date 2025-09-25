package com.sleekflow.todoengine.collaboration.controller;

import com.sleekflow.todoengine.collaboration.dto.PermissionRequest;
import com.sleekflow.todoengine.collaboration.service.CollaborationService;
import com.sleekflow.todoengine.database.entity.TodoListPermission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CollaborationController unit tests
 */
@ExtendWith(MockitoExtension.class)
class CollaborationControllerTest {

    @Mock
    private CollaborationService collaborationService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CollaborationController collaborationController;

    private PermissionRequest permissionRequest;
    private TodoListPermission permission;

    @BeforeEach
    void setUp() {
        // Setup test data

        permissionRequest = new PermissionRequest();
        permissionRequest.setUserId(2L);
        permissionRequest.setPermission(TodoListPermission.PermissionType.READ);

        permission = TodoListPermission.builder()
                .id(1L)
                .todoListId(1L)
                .userId(2L)
                .permission(TodoListPermission.PermissionType.READ)
                .build();
    }

    @Test
    void shareTodoList_ShouldReturnSuccess_WhenValidRequest() throws Exception {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doNothing().when(collaborationService).shareTodoList("testuser", 1L, permissionRequest);

        // When
        ResponseEntity<?> response = collaborationController.shareTodoList(authentication, 1L, permissionRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(collaborationService).shareTodoList("testuser", 1L, permissionRequest);
    }

    @Test
    void shareTodoList_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doThrow(new RuntimeException("Service error")).when(collaborationService)
                .shareTodoList("testuser", 1L, permissionRequest);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            collaborationController.shareTodoList(authentication, 1L, permissionRequest);
        });
    }

    @Test
    void updatePermission_ShouldReturnSuccess_WhenValidRequest() throws Exception {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doNothing().when(collaborationService).updatePermission("testuser", 1L, 2L, permissionRequest);

        // When
        ResponseEntity<?> response = collaborationController.updatePermission(authentication, 1L, 2L, permissionRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(collaborationService).updatePermission("testuser", 1L, 2L, permissionRequest);
    }

    @Test
    void updatePermission_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doThrow(new RuntimeException("Service error")).when(collaborationService)
                .updatePermission("testuser", 1L, 2L, permissionRequest);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            collaborationController.updatePermission(authentication, 1L, 2L, permissionRequest);
        });
    }

    @Test
    void removePermission_ShouldReturnSuccess_WhenValidRequest() throws Exception {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doNothing().when(collaborationService).removePermission("testuser", 1L, 2L);

        // When
        ResponseEntity<?> response = collaborationController.removePermission(authentication, 1L, 2L);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(collaborationService).removePermission("testuser", 1L, 2L);
    }

    @Test
    void removePermission_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doThrow(new RuntimeException("Service error")).when(collaborationService)
                .removePermission("testuser", 1L, 2L);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            collaborationController.removePermission(authentication, 1L, 2L);
        });
    }

    @Test
    void getListPermissions_ShouldReturnPermissions_WhenValidRequest() throws Exception {
        // Given
        List<TodoListPermission> permissions = Arrays.asList(permission);
        when(authentication.getName()).thenReturn("testuser");
        when(collaborationService.getListPermissions("testuser", 1L)).thenReturn(permissions);

        // When
        ResponseEntity<?> response = collaborationController.getListPermissions(authentication, 1L);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(collaborationService).getListPermissions("testuser", 1L);
    }

    @Test
    void getListPermissions_ShouldReturnEmptyList_WhenNoPermissions() throws Exception {
        // Given
        List<TodoListPermission> emptyPermissions = Arrays.asList();
        when(authentication.getName()).thenReturn("testuser");
        when(collaborationService.getListPermissions("testuser", 1L)).thenReturn(emptyPermissions);

        // When
        ResponseEntity<?> response = collaborationController.getListPermissions(authentication, 1L);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(collaborationService).getListPermissions("testuser", 1L);
    }

    @Test
    void getListPermissions_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(collaborationService.getListPermissions("testuser", 1L))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            collaborationController.getListPermissions(authentication, 1L);
        });
    }

    @Test
    void shareTodoList_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        doNothing().when(collaborationService).shareTodoList(anyString(), anyLong(), any(PermissionRequest.class));

        // When
        collaborationController.shareTodoList(authentication, 1L, permissionRequest);

        // Then
        verify(collaborationService).shareTodoList("differentuser", 1L, permissionRequest);
    }

    @Test
    void updatePermission_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        doNothing().when(collaborationService).updatePermission(anyString(), anyLong(), anyLong(), any(PermissionRequest.class));

        // When
        collaborationController.updatePermission(authentication, 1L, 2L, permissionRequest);

        // Then
        verify(collaborationService).updatePermission("differentuser", 1L, 2L, permissionRequest);
    }

    @Test
    void removePermission_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        doNothing().when(collaborationService).removePermission(anyString(), anyLong(), anyLong());

        // When
        collaborationController.removePermission(authentication, 1L, 2L);

        // Then
        verify(collaborationService).removePermission("differentuser", 1L, 2L);
    }

    @Test
    void getListPermissions_ShouldExtractUsernameFromAuthentication() {
        // Given
        List<TodoListPermission> permissions = Arrays.asList(permission);
        when(authentication.getName()).thenReturn("differentuser");
        when(collaborationService.getListPermissions(anyString(), anyLong())).thenReturn(permissions);

        // When
        collaborationController.getListPermissions(authentication, 1L);

        // Then
        verify(collaborationService).getListPermissions("differentuser", 1L);
    }
}
