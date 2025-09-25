package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.todolist.dto.TodoListRequest;
import com.sleekflow.todoengine.todolist.dto.TodoListResponse;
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
 * TODOs list service unit tests
 */
@ExtendWith(MockitoExtension.class)
class TodoListServiceTest {

    @Mock
    private TodoListMapper todoListMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private TodoListService todoListService;

    private User testUser;
    private TodoList testTodoList;
    private TodoListRequest todoListRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .status(User.UserStatus.ACTIVE)
                .build();

        testTodoList = TodoList.builder()
                .id(1L)
                .name("Test List")
                .description("Test Description")
                .ownerId(1L)
                .isPublic(false)
                .status(TodoList.TodoListStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        todoListRequest = new TodoListRequest();
        todoListRequest.setName("Test List");
        todoListRequest.setDescription("Test Description");
        todoListRequest.setIsPublic(false);
    }

    @Test
    void createTodoList_ShouldReturnTodoListResponse_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.insert(any(TodoList.class))).thenAnswer(invocation -> {
            TodoList todoList = invocation.getArgument(0);
            todoList.setId(1L);
            return null;
        });

        // When
        TodoListResponse response = todoListService.createTodoList("testuser", todoListRequest);

        // Then
        assertNotNull(response);
        assertEquals("Test List", response.getName());
        assertEquals("Test Description", response.getDescription());
        assertEquals(1L, response.getOwnerId());
        assertFalse(response.getIsPublic());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).insert(any(TodoList.class));
    }

    @Test
    void createTodoList_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoListService.createTodoList("testuser", todoListRequest);
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper, never()).insert(any(TodoList.class));
    }

    @Test
    void getTodoLists_ShouldReturnListOfTodoListResponses_WhenValidUser() {
        // Given
        List<TodoList> todoLists = Arrays.asList(testTodoList);
        
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findByOwnerId(1L)).thenReturn(todoLists);

        // When
        List<TodoListResponse> response = todoListService.getTodoLists("testuser");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Test List", response.get(0).getName());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findByOwnerId(1L);
    }

    @Test
    void getTodoListById_ShouldReturnTodoListResponse_WhenUserIsOwner() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When
        TodoListResponse response = todoListService.getTodoListById("testuser", 1L);

        // Then
        assertNotNull(response);
        assertEquals("Test List", response.getName());
        assertEquals(1L, response.getId());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
    }

    @Test
    void getTodoListById_ShouldReturnTodoListResponse_WhenListIsPublic() {
        // Given
        testTodoList.setIsPublic(true);
        User otherUser = User.builder()
                .id(2L)
                .username("otheruser")
                .email("other@example.com")
                .build();

        when(userMapper.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When
        TodoListResponse response = todoListService.getTodoListById("otheruser", 1L);

        // Then
        assertNotNull(response);
        assertEquals("Test List", response.getName());
        assertTrue(response.getIsPublic());
    }

    @Test
    void getTodoListById_ShouldThrowException_WhenAccessDenied() {
        // Given
        User otherUser = User.builder()
                .id(2L)
                .username("otheruser")
                .email("other@example.com")
                .build();

        when(userMapper.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoListService.getTodoListById("otheruser", 1L);
        });

        assertEquals("ACCESS_DENIED", exception.getCode());
        assertEquals("Access denied", exception.getMessage());
    }

    @Test
    void updateTodoList_ShouldReturnUpdatedResponse_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoListMapper.update(any(TodoList.class))).thenReturn(1);

        // When
        TodoListResponse response = todoListService.updateTodoList("testuser", 1L, todoListRequest);

        // Then
        assertNotNull(response);
        assertEquals("Test List", response.getName());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoListMapper).update(any(TodoList.class));
    }

    @Test
    void updateTodoList_ShouldThrowException_WhenNoPermission() {
        // Given
        User otherUser = User.builder()
                .id(2L)
                .username("otheruser")
                .email("other@example.com")
                .build();

        when(userMapper.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoListService.updateTodoList("otheruser", 1L, todoListRequest);
        });

        assertEquals("ACCESS_DENIED", exception.getCode());
        assertEquals("No permission to update this list", exception.getMessage());
    }

    @Test
    void deleteTodoList_ShouldMarkAsDeleted_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoListMapper.update(any(TodoList.class))).thenReturn(1);

        // When
        todoListService.deleteTodoList("testuser", 1L);

        // Then
        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoListMapper).update(any(TodoList.class));
    }

    @Test
    void searchTodoLists_ShouldReturnPublicLists_WhenKeywordMatches() {
        // Given
        testTodoList.setIsPublic(true);
        List<TodoList> todoLists = Arrays.asList(testTodoList);
        
        when(todoListMapper.findByOwnerId(null)).thenReturn(todoLists);

        // When
        List<TodoListResponse> response = todoListService.searchTodoLists("Test");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Test List", response.get(0).getName());
        assertTrue(response.get(0).getIsPublic());
    }
}
