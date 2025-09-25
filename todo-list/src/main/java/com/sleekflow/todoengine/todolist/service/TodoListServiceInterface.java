package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.todolist.dto.TodoListRequest;
import com.sleekflow.todoengine.todolist.dto.TodoListResponse;

import java.util.List;

/**
 * TodoList service interface
 */
public interface TodoListServiceInterface {
    
    /**
     * Create a new TODOs list
     * @param username Username
     * @param request TODOs list request
     * @return Created TODOs list response
     */
    TodoListResponse createTodoList(String username, TodoListRequest request);
    
    /**
     * Get TODOs list by ID
     * @param username Username
     * @param listId List ID
     * @return TODOs list response
     */
    TodoListResponse getTodoListById(String username, Long listId);
    
    /**
     * Get all TODOs lists for user
     * @param username Username
     * @return List of TODOs list responses
     */
    List<TodoListResponse> getTodoLists(String username);
    
    /**
     * Search TODOs lists by keyword
     * @param keyword Search keyword
     * @return List of TODOs list responses
     */
    List<TodoListResponse> searchTodoLists(String keyword);
    
    /**
     * Update TODOs list
     * @param username Username
     * @param listId List ID
     * @param request TODOs list request
     * @return Updated TODOs list response
     */
    TodoListResponse updateTodoList(String username, Long listId, TodoListRequest request);
    
    /**
     * Delete TODOs list
     * @param username Username
     * @param listId List ID
     */
    void deleteTodoList(String username, Long listId);
}
