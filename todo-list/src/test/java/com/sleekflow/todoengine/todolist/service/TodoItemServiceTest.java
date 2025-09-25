package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoItemMapper;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.todolist.dto.TodoItemRequest;
import com.sleekflow.todoengine.todolist.dto.TodoItemResponse;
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
 * TODOs item service unit tests
 */
@ExtendWith(MockitoExtension.class)
class TodoItemServiceTest {

    @Mock
    private TodoItemMapper todoItemMapper;

    @Mock
    private TodoListMapper todoListMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private TodoItemService todoItemService;

    private User testUser;
    private TodoList testTodoList;
    private TodoItem testTodoItem;
    private TodoItemRequest todoItemRequest;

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

        testTodoItem = TodoItem.builder()
                .id(1L)
                .todoListId(1L)
                .status(TodoItem.TodoStatus.NOT_STARTED)
                .priority(TodoItem.Priority.MEDIUM)
                .assigneeId(1L)
                .createdBy(1L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        todoItemRequest = new TodoItemRequest();
        todoItemRequest.setStatus(TodoItem.TodoStatus.NOT_STARTED);
        todoItemRequest.setPriority(TodoItem.Priority.MEDIUM);
        todoItemRequest.setAssignedUserId(1L);
    }

    @Test
    void createTodoItem_ShouldReturnTodoItemResponse_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(userMapper.findById(1L)).thenReturn(Optional.of(testUser));
        when(todoItemMapper.insert(any(TodoItem.class))).thenAnswer(invocation -> {
            TodoItem todoItem = invocation.getArgument(0);
            todoItem.setId(1L);
            return null;
        });

        // When
        TodoItemResponse response = todoItemService.createTodoItem("testuser", 1L, todoItemRequest);

        // Then
        assertNotNull(response);
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, response.getStatus());
        assertEquals(TodoItem.Priority.MEDIUM, response.getPriority());
        assertEquals(1L, response.getAssignedUserId());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).insert(any(TodoItem.class));
    }

    @Test
    void createTodoItem_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoItemService.createTodoItem("testuser", 1L, todoItemRequest);
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
        verify(todoItemMapper, never()).insert(any(TodoItem.class));
    }

    @Test
    void createTodoItem_ShouldThrowException_WhenListNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoItemService.createTodoItem("testuser", 1L, todoItemRequest);
        });

        assertEquals("LIST_NOT_FOUND", exception.getCode());
        assertEquals("TODOs list not found", exception.getMessage());
        verify(todoItemMapper, never()).insert(any(TodoItem.class));
    }

    @Test
    void createTodoItem_ShouldThrowException_WhenAccessDenied() {
        // Given
        testTodoList.setOwnerId(2L); // Different owner
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoItemService.createTodoItem("testuser", 1L, todoItemRequest);
        });

        assertEquals("ACCESS_DENIED", exception.getCode());
        assertEquals("Access denied", exception.getMessage());
        verify(todoItemMapper, never()).insert(any(TodoItem.class));
    }

    @Test
    void getTodoItems_ShouldReturnListOfTodoItemResponses_WhenValidUser() {
        // Given
        List<TodoItem> todoItems = Arrays.asList(testTodoItem);
        
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findByTodoListId(1L)).thenReturn(todoItems);

        // When
        List<TodoItemResponse> response = todoItemService.getTodoItems("testuser", 1L);

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, response.get(0).getStatus());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).findByTodoListId(1L);
    }

    @Test
    void getTodoItemById_ShouldReturnTodoItemResponse_WhenUserIsOwner() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));

        // When
        TodoItemResponse response = todoItemService.getTodoItemById("testuser", 1L, 1L);

        // Then
        assertNotNull(response);
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, response.getStatus());
        assertEquals(1L, response.getId());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).findById(1L);
    }

    @Test
    void getTodoItemById_ShouldThrowException_WhenItemNotInList() {
        // Given
        testTodoItem.setTodoListId(2L); // Different list
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoItemService.getTodoItemById("testuser", 1L, 1L);
        });

        assertEquals("ITEM_NOT_FOUND", exception.getCode());
        assertEquals("TODOs item not found in this list", exception.getMessage());
    }

    @Test
    void updateTodoItem_ShouldReturnUpdatedResponse_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));
        when(userMapper.findById(1L)).thenReturn(Optional.of(testUser));
        when(todoItemMapper.update(any(TodoItem.class))).thenReturn(1);

        // When
        TodoItemResponse response = todoItemService.updateTodoItem("testuser", 1L, 1L, todoItemRequest);

        // Then
        assertNotNull(response);
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, response.getStatus());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).findById(1L);
        verify(todoItemMapper).update(any(TodoItem.class));
    }

    @Test
    void updateTodoItem_ShouldThrowException_WhenNoPermission() {
        // Given
        testTodoList.setOwnerId(2L); // Different owner
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            todoItemService.updateTodoItem("testuser", 1L, 1L, todoItemRequest);
        });

        assertEquals("ACCESS_DENIED", exception.getCode());
        assertEquals("Access denied", exception.getMessage());
        verify(todoItemMapper, never()).update(any(TodoItem.class));
    }

    @Test
    void deleteTodoItem_ShouldDeleteItem_WhenValidRequest() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));
        when(todoItemMapper.deleteById(1L)).thenReturn(1);

        // When
        todoItemService.deleteTodoItem("testuser", 1L, 1L);

        // Then
        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).findById(1L);
        verify(todoItemMapper).deleteById(1L);
    }

    @Test
    void getTodoItemsByStatus_ShouldReturnFilteredItems_WhenValidRequest() {
        // Given
        List<TodoItem> todoItems = Arrays.asList(testTodoItem);
        
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findByTodoListId(1L)).thenReturn(todoItems);

        // When
        List<TodoItemResponse> response = todoItemService.getTodoItemsByStatus("testuser", 1L, TodoItem.TodoStatus.NOT_STARTED);

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, response.get(0).getStatus());

        verify(userMapper).findByUsername("testuser");
        verify(todoListMapper).findById(1L);
        verify(todoItemMapper).findByTodoListId(1L);
    }

    @Test
    void getTodoItemsByStatus_ShouldReturnEmptyList_WhenNoMatchingStatus() {
        // Given
        testTodoItem.setStatus(TodoItem.TodoStatus.COMPLETED);
        List<TodoItem> todoItems = Arrays.asList(testTodoItem);
        
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(todoListMapper.findById(1L)).thenReturn(Optional.of(testTodoList));
        when(todoItemMapper.findByTodoListId(1L)).thenReturn(todoItems);

        // When
        List<TodoItemResponse> response = todoItemService.getTodoItemsByStatus("testuser", 1L, TodoItem.TodoStatus.NOT_STARTED);

        // Then
        assertNotNull(response);
        assertEquals(0, response.size());
    }
}
