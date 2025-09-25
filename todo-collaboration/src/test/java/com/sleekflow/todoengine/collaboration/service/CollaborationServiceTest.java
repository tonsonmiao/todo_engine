package com.sleekflow.todoengine.collaboration.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.TodoListPermission;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.TodoListPermissionMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.collaboration.dto.PermissionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Collaboration service unit tests
 */
@ExtendWith(MockitoExtension.class)
class CollaborationServiceTest {

    @Mock
    private TodoListPermissionMapper permissionMapper;

    @Mock
    private TodoListMapper todoListMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private CollaborationService collaborationService;

    private User owner;
    private User targetUser;
    private TodoList todoList;
    private TodoListPermission permission;
    private PermissionRequest permissionRequest;

    @BeforeEach
    void setUp() {
        owner = User.builder()
                .id(1L)
                .username("owner")
                .email("owner@example.com")
                .fullName("Owner")
                .status(User.UserStatus.ACTIVE)
                .build();

        targetUser = User.builder()
                .id(2L)
                .username("target")
                .email("target@example.com")
                .fullName("Target User")
                .status(User.UserStatus.ACTIVE)
                .build();

        todoList = TodoList.builder()
                .id(1L)
                .name("Test List")
                .description("Test Description")
                .ownerId(1L)
                .isPublic(false)
                .status(TodoList.TodoListStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        permission = TodoListPermission.builder()
                .id(1L)
                .todoListId(1L)
                .userId(2L)
                .permission(TodoListPermission.PermissionType.READ)
                .createdAt(LocalDateTime.now())
                .build();

        permissionRequest = new PermissionRequest();
        permissionRequest.setUserId(2L);
        permissionRequest.setPermission(TodoListPermission.PermissionType.READ);
    }

    @Test
    void shareTodoList_ShouldCreatePermission_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.empty());
        when(permissionMapper.insert(any(TodoListPermission.class))).thenReturn(1);

        // When
        collaborationService.shareTodoList("owner", 1L, permissionRequest);

        // Then
        verify(userMapper).findByUsername("owner");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
        verify(permissionMapper).insert(any(TodoListPermission.class));
    }

    @Test
    void shareTodoList_ShouldThrowException_WhenOwnerNotFound() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            collaborationService.shareTodoList("owner", 1L, permissionRequest);
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
        verify(userMapper).findByUsername("owner");
        verify(permissionMapper, never()).insert(any(TodoListPermission.class));
    }

    @Test
    void shareTodoList_ShouldThrowException_WhenListNotFound() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            collaborationService.shareTodoList("owner", 1L, permissionRequest);
        });

        assertEquals("LIST_NOT_FOUND", exception.getCode());
        assertEquals("TODOs list not found", exception.getMessage());
        verify(permissionMapper, never()).insert(any(TodoListPermission.class));
    }

    @Test
    void shareTodoList_ShouldThrowException_WhenNotOwner() {
        // Given
        todoList.setOwnerId(3L); // Different owner
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            collaborationService.shareTodoList("owner", 1L, permissionRequest);
        });

        assertEquals("LIST_NOT_FOUND", exception.getCode());
        assertEquals("TODOs list not found or no permission", exception.getMessage());
        verify(permissionMapper, never()).insert(any(TodoListPermission.class));
    }

    @Test
    void shareTodoList_ShouldThrowException_WhenPermissionAlreadyExists() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.of(permission));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            collaborationService.shareTodoList("owner", 1L, permissionRequest);
        });

        assertEquals("PERMISSION_EXISTS", exception.getCode());
        assertEquals("User already has permission for this list", exception.getMessage());
        verify(permissionMapper, never()).insert(any(TodoListPermission.class));
    }

    @Test
    void updatePermission_ShouldUpdatePermission_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.of(permission));
        when(permissionMapper.update(any(TodoListPermission.class))).thenReturn(1);

        // When
        collaborationService.updatePermission("owner", 1L, 2L, permissionRequest);

        // Then
        verify(userMapper).findByUsername("owner");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
        verify(permissionMapper).update(any(TodoListPermission.class));
    }

    @Test
    void updatePermission_ShouldThrowException_WhenPermissionNotFound() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            collaborationService.updatePermission("owner", 1L, 2L, permissionRequest);
        });

        assertEquals("PERMISSION_NOT_FOUND", exception.getCode());
        assertEquals("Permission not found", exception.getMessage());
        verify(permissionMapper, never()).update(any(TodoListPermission.class));
    }

    @Test
    void removePermission_ShouldDeletePermission_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.of(permission));
        when(permissionMapper.deleteById(1L)).thenReturn(1);

        // When
        collaborationService.removePermission("owner", 1L, 2L);

        // Then
        verify(userMapper).findByUsername("owner");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
        verify(permissionMapper).deleteById(1L);
    }

    @Test
    void getListPermissions_ShouldReturnPermissions_WhenValidRequest() {
        // Given
        List<TodoListPermission> permissions = Arrays.asList(permission);
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListId(1L)).thenReturn(permissions);

        // When
        List<TodoListPermission> result = collaborationService.getListPermissions("owner", 1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(permission, result.get(0));

        verify(userMapper).findByUsername("owner");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListId(1L);
    }

    @Test
    void hasPermission_ShouldReturnTrue_WhenUserIsOwner() {
        // Given
        when(userMapper.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));

        // When
        boolean result = collaborationService.hasPermission("owner", 1L, TodoListPermission.PermissionType.ADMIN);

        // Then
        assertTrue(result);
        verify(userMapper).findByUsername("owner");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper, never()).findByTodoListIdAndUserId(anyLong(), anyLong());
    }

    @Test
    void hasPermission_ShouldReturnTrue_WhenListIsPublicAndReadPermission() {
        // Given
        todoList.setIsPublic(true);
        when(userMapper.findByUsername("otheruser")).thenReturn(Optional.of(targetUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));

        // When
        boolean result = collaborationService.hasPermission("otheruser", 1L, TodoListPermission.PermissionType.READ);

        // Then
        assertTrue(result);
        verify(userMapper).findByUsername("otheruser");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper, never()).findByTodoListIdAndUserId(anyLong(), anyLong());
    }

    @Test
    void hasPermission_ShouldReturnFalse_WhenListIsPublicButNotReadPermission() {
        // Given
        todoList.setIsPublic(true);
        when(userMapper.findByUsername("otheruser")).thenReturn(Optional.of(targetUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        // When
        boolean result = collaborationService.hasPermission("otheruser", 1L, TodoListPermission.PermissionType.WRITE);

        // Then
        assertFalse(result);
        verify(userMapper).findByUsername("otheruser");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
    }

    @Test
    void hasPermission_ShouldReturnTrue_WhenUserHasRequiredPermission() {
        // Given
        when(userMapper.findByUsername("target")).thenReturn(Optional.of(targetUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.of(permission));

        // When
        boolean result = collaborationService.hasPermission("target", 1L, TodoListPermission.PermissionType.READ);

        // Then
        assertTrue(result);
        verify(userMapper).findByUsername("target");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
    }

    @Test
    void hasPermission_ShouldReturnFalse_WhenUserHasNoPermission() {
        // Given
        when(userMapper.findByUsername("target")).thenReturn(Optional.of(targetUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(todoList));
        when(permissionMapper.findByTodoListIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        // When
        boolean result = collaborationService.hasPermission("target", 1L, TodoListPermission.PermissionType.WRITE);

        // Then
        assertFalse(result);
        verify(userMapper).findByUsername("target");
        verify(todoListMapper).findById(1L);
        verify(permissionMapper).findByTodoListIdAndUserId(1L, 2L);
    }
}
