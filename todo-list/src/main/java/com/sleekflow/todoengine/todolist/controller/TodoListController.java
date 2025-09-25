package com.sleekflow.todoengine.todolist.controller;

import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.todolist.dto.TodoListRequest;
import com.sleekflow.todoengine.todolist.dto.TodoListResponse;
import com.sleekflow.todoengine.todolist.service.TodoListServiceInterface;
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
 * TODOs list controller
 */
@Slf4j
@RestController
@RequestMapping("/api/todo-lists")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "TODOs List Management", description = "CRUD operations for TODOs lists")
public class TodoListController {
    
    private final TodoListServiceInterface todoListService;
    
    @PostMapping
    @Operation(summary = "Create TODOs List", description = "Create a new TODOs list")
    public ResponseEntity<ApiResponse<TodoListResponse>> createTodoList(
            Authentication authentication,
            @Valid @RequestBody TodoListRequest request) {
        String username = authentication.getName();
        TodoListResponse response = todoListService.createTodoList(username, request);
        return ResponseEntity.ok(ApiResponse.success("Created successfully", response));
    }
    
    @GetMapping
    @Operation(summary = "Get TODOs Lists", description = "Get user's TODOs lists")
    public ResponseEntity<ApiResponse<List<TodoListResponse>>> getTodoLists(
            Authentication authentication) {
        String username = authentication.getName();
        List<TodoListResponse> response = todoListService.getTodoLists(username);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{listId}")
    @Operation(summary = "Get TODOs List Details", description = "Get detailed information of a TODOs list by ID")
    public ResponseEntity<ApiResponse<TodoListResponse>> getTodoListById(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId) {
        String username = authentication.getName();
        TodoListResponse response = todoListService.getTodoListById(username, listId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{listId}")
    @Operation(summary = "Update TODOs List", description = "Update TODOs list information")
    public ResponseEntity<ApiResponse<TodoListResponse>> updateTodoList(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId,
            @Valid @RequestBody TodoListRequest request) {
        String username = authentication.getName();
        TodoListResponse response = todoListService.updateTodoList(username, listId, request);
        return ResponseEntity.ok(ApiResponse.success("Updated successfully", response));
    }
    
    @DeleteMapping("/{listId}")
    @Operation(summary = "Delete TODOs List", description = "Delete the specified TODOs list")
    public ResponseEntity<ApiResponse<Void>> deleteTodoList(
            Authentication authentication,
            @Parameter(description = "List ID") @PathVariable("listId") Long listId) {
        String username = authentication.getName();
        todoListService.deleteTodoList(username, listId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Deleted successfully", null));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search TODOs Lists", description = "Search public TODOs lists by keyword")
    public ResponseEntity<ApiResponse<List<TodoListResponse>>> searchTodoLists(
            @Parameter(description = "Search keyword") @RequestParam("keyword") String keyword) {
        List<TodoListResponse> response = todoListService.searchTodoLists(keyword);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
