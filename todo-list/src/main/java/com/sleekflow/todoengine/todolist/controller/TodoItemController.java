package com.sleekflow.todoengine.todolist.controller;

import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.todolist.dto.TodoItemRequest;
import com.sleekflow.todoengine.todolist.dto.TodoItemResponse;
import com.sleekflow.todoengine.todolist.service.TodoItemServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * TODOs item controller
 */
@Slf4j
@RestController
@RequestMapping("/api/todo-lists/{listId}/items")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "TODOs Item Management", description = "CRUD operations for TODOs items")
public class TodoItemController {
    
    private final TodoItemServiceInterface todoItemService;
    
    @PostMapping
    @Operation(summary = "Create TODOs Item", description = "Create a new TODOs item in the specified list")
    public ResponseEntity<ApiResponse<TodoItemResponse>> createTodoItem(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Valid @RequestBody TodoItemRequest request) {
        String username = authentication.getName();
        TodoItemResponse response = todoItemService.createTodoItem(username, listId, request);
        return ResponseEntity.ok(ApiResponse.success("Created successfully", response));
    }
    
    @GetMapping
    @Operation(summary = "Get TODOs Items", description = "Get TODOs items in the specified list with optional sorting")
    public ResponseEntity<ApiResponse<List<TodoItemResponse>>> getTodoItems(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "Sort field (created_at, due_date, priority, status)") 
            @RequestParam(value = "sortBy", required = false, defaultValue = "created_at") String sortBy,
            @Parameter(description = "Sort order (ASC, DESC)") 
            @RequestParam(value = "sortOrder", required = false, defaultValue = "DESC") String sortOrder) {
        String username = authentication.getName();
        List<TodoItemResponse> response = todoItemService.getTodoItems(username, listId, sortBy, sortOrder);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{itemId}")
    @Operation(summary = "Get TODOs Item Details", description = "Get detailed information of a TODOs item by ID")
    public ResponseEntity<ApiResponse<TodoItemResponse>> getTodoItemById(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "Item ID") @PathVariable("itemId") Long itemId) {
        String username = authentication.getName();
        TodoItemResponse response = todoItemService.getTodoItemById(username, listId, itemId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{itemId}")
    @Operation(summary = "Update TODOs Item", description = "Update TODOs item information")
    public ResponseEntity<ApiResponse<TodoItemResponse>> updateTodoItem(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "Item ID") @PathVariable("itemId") Long itemId,
            @Valid @RequestBody TodoItemRequest request) {
        String username = authentication.getName();
        TodoItemResponse response = todoItemService.updateTodoItem(username, listId, itemId, request);
        return ResponseEntity.ok(ApiResponse.success("Updated successfully", response));
    }
    
    @DeleteMapping("/{itemId}")
    @Operation(summary = "Delete TODOs Item", description = "Delete the specified TODOs item")
    public ResponseEntity<ApiResponse<Void>> deleteTodoItem(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "Item ID") @PathVariable("itemId") Long itemId) {
        String username = authentication.getName();
        todoItemService.deleteTodoItem(username, listId, itemId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Deleted successfully", null));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get TODOs Items by Status", description = "Filter TODOs items by status")
    public ResponseEntity<ApiResponse<List<TodoItemResponse>>> getTodoItemsByStatus(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Parameter(description = "Status") @PathVariable("status") TodoItem.TodoStatus status) {
        String username = authentication.getName();
        List<TodoItemResponse> response = todoItemService.getTodoItemsByStatus(username, listId, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
