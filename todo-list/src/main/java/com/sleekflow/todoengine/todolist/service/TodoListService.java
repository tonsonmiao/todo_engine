package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.todolist.dto.TodoListRequest;
import com.sleekflow.todoengine.todolist.dto.TodoListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TODOs list service implementation
 * Handles TODOs list creation, retrieval, and management operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoListService implements TodoListServiceInterface {
    
    /** TODOs list data access mapper */
    private final TodoListMapper todoListMapper;
    
    /** User data access mapper */
    private final UserMapper userMapper;
    
    /**
     * Create a new TODOs list
     * @param username Username of the list owner
     * @param request TODOs list creation request
     * @return Created TODOs list response
     */
    @Transactional
    public TodoListResponse createTodoList(String username, TodoListRequest request) {
        log.info("Creating TODO list: {} by {}", request.getName(), username);
        
        User owner = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        LocalDateTime now = LocalDateTime.now();
        TodoList todoList = TodoList.builder()
                .name(request.getName())
                .description(request.getDescription())
                .ownerId(owner.getId())
                .isPublic(request.getIsPublic())
                .status(TodoList.TodoListStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
        
        todoListMapper.insert(todoList);
        return TodoListResponse.fromEntity(todoList);
    }
    
    /**
     * Get all TODOs lists for a user
     * @param username Username
     * @return List of TODOs list responses
     */
    public List<TodoListResponse> getTodoLists(String username) {
        log.info("Getting TODO lists for user: {}", username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        List<TodoList> todoLists = todoListMapper.findByOwnerId(user.getId());
        
        return todoLists.stream()
                .map(TodoListResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get TODOs list by ID with permission check
     * @param username Username requesting access
     * @param listId TODOs list ID
     * @return TODOs list response
     */
    public TodoListResponse getTodoListById(String username, Long listId) {
        log.info("Getting TODO list details: {} by {}", listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions: owner or public list
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        return TodoListResponse.fromEntity(todoList);
    }
    
    /**
     * Update TODOs list information
     * @param username Username of the list owner
     * @param listId TODOs list ID
     * @param request Update request
     * @return Updated TODOs list response
     */
    @Transactional
    public TodoListResponse updateTodoList(String username, Long listId, TodoListRequest request) {
        log.info("Updating TODO list: {} by {}", listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(user.getId())) {
            throw new TodoException("ACCESS_DENIED", "No permission to update this list");
        }
        
        todoList.setName(request.getName());
        todoList.setDescription(request.getDescription());
        todoList.setIsPublic(request.getIsPublic());
        todoList.setUpdatedAt(LocalDateTime.now());
        
        todoListMapper.update(todoList);
        return TodoListResponse.fromEntity(todoList);
    }
    
    @Transactional
    public void deleteTodoList(String username, Long listId) {
        log.info("Deleting TODO list: {} by {}", listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(user.getId())) {
            throw new TodoException("ACCESS_DENIED", "No permission to delete this list");
        }
        
        todoList.setStatus(TodoList.TodoListStatus.DELETED);
        todoList.setUpdatedAt(LocalDateTime.now());
        todoListMapper.update(todoList);
    }
    
    public List<TodoListResponse> searchTodoLists(String keyword) {
        log.info("Searching TODO lists: {}", keyword);
        
        // For now, return all public lists (simplified search)
        // In a real implementation, you would add a search method to TodoListMapper
        List<TodoList> todoLists = todoListMapper.findByOwnerId(null); // This would need to be updated with a proper search method
        
        return todoLists.stream()
                .filter(list -> list.getIsPublic() && list.getName().toLowerCase().contains(keyword.toLowerCase()))
                .map(TodoListResponse::fromEntity)
                .toList();
    }
}
