package com.sleekflow.todoengine.todolist.controller;

import com.sleekflow.todoengine.todolist.dto.TodoListRequest;
import com.sleekflow.todoengine.todolist.dto.TodoListResponse;
import com.sleekflow.todoengine.todolist.service.TodoListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TodoListController unit tests
 */
@ExtendWith(MockitoExtension.class)
class TodoListControllerTest {

    @Mock
    private TodoListService todoListService;

    @Mock
    private org.springframework.security.core.Authentication authentication;

    @InjectMocks
    private TodoListController todoListController;

    private TodoListRequest todoListRequest;
    private TodoListResponse todoListResponse;

    @BeforeEach
    void setUp() {
        todoListRequest = new TodoListRequest();
        todoListRequest.setName("Test List");
        todoListRequest.setDescription("Test Description");
        todoListRequest.setIsPublic(false);

        todoListResponse = TodoListResponse.builder()
                .id(1L)
                .name("Test List")
                .description("Test Description")
                .isPublic(false)
                .ownerId(1L)
                .build();
    }

    @Test
    void createTodoList_ShouldReturnSuccess_WhenValidRequest() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.createTodoList("testuser", todoListRequest)).thenReturn(todoListResponse);

        // When
        ResponseEntity<?> response = todoListController.createTodoList(authentication, todoListRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).createTodoList("testuser", todoListRequest);
    }

    @Test
    void createTodoList_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.createTodoList("testuser", todoListRequest))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.createTodoList(authentication, todoListRequest);
        });
    }

    @Test
    void getTodoLists_ShouldReturnLists_WhenValidRequest() {
        // Given
        List<TodoListResponse> todoLists = Arrays.asList(todoListResponse);
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.getTodoLists("testuser")).thenReturn(todoLists);

        // When
        ResponseEntity<?> response = todoListController.getTodoLists(authentication);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).getTodoLists("testuser");
    }

    @Test
    void getTodoLists_ShouldReturnEmptyList_WhenNoLists() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.getTodoLists("testuser")).thenReturn(Arrays.asList());

        // When
        ResponseEntity<?> response = todoListController.getTodoLists(authentication);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).getTodoLists("testuser");
    }

    @Test
    void getTodoLists_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.getTodoLists("testuser"))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.getTodoLists(authentication);
        });
    }

    @Test
    void getTodoListById_ShouldReturnList_WhenValidId() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.getTodoListById("testuser", 1L)).thenReturn(todoListResponse);

        // When
        ResponseEntity<?> response = todoListController.getTodoListById(authentication, 1L);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).getTodoListById("testuser", 1L);
    }

    @Test
    void getTodoListById_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.getTodoListById("testuser", 1L))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.getTodoListById(authentication, 1L);
        });
    }

    @Test
    void updateTodoList_ShouldReturnSuccess_WhenValidRequest() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.updateTodoList("testuser", 1L, todoListRequest)).thenReturn(todoListResponse);

        // When
        ResponseEntity<?> response = todoListController.updateTodoList(authentication, 1L, todoListRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).updateTodoList("testuser", 1L, todoListRequest);
    }

    @Test
    void updateTodoList_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        when(todoListService.updateTodoList("testuser", 1L, todoListRequest))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.updateTodoList(authentication, 1L, todoListRequest);
        });
    }

    @Test
    void deleteTodoList_ShouldReturnSuccess_WhenValidId() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doNothing().when(todoListService).deleteTodoList("testuser", 1L);

        // When
        ResponseEntity<?> response = todoListController.deleteTodoList(authentication, 1L);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).deleteTodoList("testuser", 1L);
    }

    @Test
    void deleteTodoList_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(authentication.getName()).thenReturn("testuser");
        doThrow(new RuntimeException("Service error")).when(todoListService)
                .deleteTodoList("testuser", 1L);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.deleteTodoList(authentication, 1L);
        });
    }

    @Test
    void searchTodoLists_ShouldReturnResults_WhenValidKeyword() {
        // Given
        List<TodoListResponse> searchResults = Arrays.asList(todoListResponse);
        when(todoListService.searchTodoLists("test")).thenReturn(searchResults);

        // When
        ResponseEntity<?> response = todoListController.searchTodoLists("test");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).searchTodoLists("test");
    }

    @Test
    void searchTodoLists_ShouldReturnEmptyList_WhenNoResults() {
        // Given
        when(todoListService.searchTodoLists("nonexistent")).thenReturn(Arrays.asList());

        // When
        ResponseEntity<?> response = todoListController.searchTodoLists("nonexistent");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(todoListService).searchTodoLists("nonexistent");
    }

    @Test
    void searchTodoLists_ShouldThrowException_WhenServiceThrowsException() {
        // Given
        when(todoListService.searchTodoLists("test"))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            todoListController.searchTodoLists("test");
        });
    }

    @Test
    void createTodoList_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        when(todoListService.createTodoList(anyString(), any(TodoListRequest.class))).thenReturn(todoListResponse);

        // When
        todoListController.createTodoList(authentication, todoListRequest);

        // Then
        verify(todoListService).createTodoList("differentuser", todoListRequest);
    }

    @Test
    void getTodoLists_ShouldExtractUsernameFromAuthentication() {
        // Given
        List<TodoListResponse> todoLists = Arrays.asList(todoListResponse);
        when(authentication.getName()).thenReturn("differentuser");
        when(todoListService.getTodoLists(anyString())).thenReturn(todoLists);

        // When
        todoListController.getTodoLists(authentication);

        // Then
        verify(todoListService).getTodoLists("differentuser");
    }

    @Test
    void getTodoListById_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        when(todoListService.getTodoListById(anyString(), anyLong())).thenReturn(todoListResponse);

        // When
        todoListController.getTodoListById(authentication, 1L);

        // Then
        verify(todoListService).getTodoListById("differentuser", 1L);
    }

    @Test
    void updateTodoList_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        when(todoListService.updateTodoList(anyString(), anyLong(), any(TodoListRequest.class))).thenReturn(todoListResponse);

        // When
        todoListController.updateTodoList(authentication, 1L, todoListRequest);

        // Then
        verify(todoListService).updateTodoList("differentuser", 1L, todoListRequest);
    }

    @Test
    void deleteTodoList_ShouldExtractUsernameFromAuthentication() {
        // Given
        when(authentication.getName()).thenReturn("differentuser");
        doNothing().when(todoListService).deleteTodoList(anyString(), anyLong());

        // When
        todoListController.deleteTodoList(authentication, 1L);

        // Then
        verify(todoListService).deleteTodoList("differentuser", 1L);
    }
}
