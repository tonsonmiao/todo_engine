package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.todolist.dto.TodoItemRequest;
import com.sleekflow.todoengine.todolist.dto.TodoItemResponse;

import java.util.List;

/**
 * TodoItem service interface
 */
public interface TodoItemServiceInterface {
    
    /**
     * Create a new TODOs item
     * @param username Username
     * @param listId List ID
     * @param request TODOs item request
     * @return Created TODOs item response
     */
    TodoItemResponse createTodoItem(String username, Long listId, TodoItemRequest request);
    
    /**
     * Get TODOs items by list ID
     * @param username Username
     * @param listId List ID
     * @return List of TODOs item responses
     */
    List<TodoItemResponse> getTodoItems(String username, Long listId);
    
    /**
     * Get TODOs items by list ID with sorting
     * @param username Username
     * @param listId List ID
     * @param sortBy Sort field
     * @param sortOrder Sort order
     * @return List of TODOs item responses
     */
    List<TodoItemResponse> getTodoItems(String username, Long listId, String sortBy, String sortOrder);
    
    /**
     * Get TODOs item by ID
     * @param username Username
     * @param listId List ID
     * @param itemId Item ID
     * @return TODOs item response
     */
    TodoItemResponse getTodoItemById(String username, Long listId, Long itemId);
    
    /**
     * Update TODOs item
     * @param username Username
     * @param listId List ID
     * @param itemId Item ID
     * @param request TODOs item request
     * @return Updated TODOs item response
     */
    TodoItemResponse updateTodoItem(String username, Long listId, Long itemId, TodoItemRequest request);
    
    /**
     * Delete TODOs item
     * @param username Username
     * @param listId List ID
     * @param itemId Item ID
     */
    void deleteTodoItem(String username, Long listId, Long itemId);
    
    /**
     * Get TODOs items by status
     * @param username Username
     * @param listId List ID
     * @param status Status
     * @return List of TODOs item responses
     */
    List<TodoItemResponse> getTodoItemsByStatus(String username, Long listId, TodoItem.TodoStatus status);
}
