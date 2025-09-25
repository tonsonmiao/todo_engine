package com.sleekflow.todoengine.collaboration.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.TodoListPermission;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoListPermissionMapper;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.collaboration.dto.PermissionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Collaboration service implementation
 * Handles TODOs list sharing and permission management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollaborationService implements CollaborationServiceInterface {
    
    /** Permission data access mapper */
    private final TodoListPermissionMapper permissionMapper;
    
    /** TODOs list data access mapper */
    private final TodoListMapper todoListMapper;
    
    /** User data access mapper */
    private final UserMapper userMapper;
    
    /**
     * Share TODOs list with another user
     * @param username Username of the list owner
     * @param listId TODOs list ID
     * @param request Permission request
     */
    @Transactional
    public void shareTodoList(String username, Long listId, PermissionRequest request) {
        log.info("Share TODOs list: {} to user {} by {}", listId, request.getUserId(), username);
        
        User owner = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(owner.getId())) {
            throw new TodoException("LIST_NOT_FOUND", "TODOs list not found or no permission");
        }
        
        // Check if permission already exists
        if (permissionMapper.findByTodoListIdAndUserId(listId, request.getUserId()).isPresent()) {
            throw new TodoException("PERMISSION_EXISTS", "User already has permission for this list");
        }
        
        TodoListPermission permission = TodoListPermission.builder()
                .todoListId(listId)
                .userId(request.getUserId())
                .permission(request.getPermission())
                .grantedBy(owner.getId())
                .createdAt(java.time.LocalDateTime.now())
                .build();
        
        permissionMapper.insert(permission);
    }
    
    @Transactional
    public void updatePermission(String username, Long listId, Long userId, PermissionRequest request) {
        log.info("Update permission: list {} user {} by {}", listId, userId, username);
        
        User owner = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(owner.getId())) {
            throw new TodoException("LIST_NOT_FOUND", "TODOs list not found or no permission");
        }
        
        TodoListPermission permission = permissionMapper.findByTodoListIdAndUserId(listId, userId)
                .orElseThrow(() -> new TodoException("PERMISSION_NOT_FOUND", "Permission not found"));
        
        permission.setPermission(request.getPermission());
        permissionMapper.update(permission);
    }
    
    @Transactional
    public void removePermission(String username, Long listId, Long userId) {
        log.info("Remove permission: list {} user {} by {}", listId, userId, username);
        
        User owner = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(owner.getId())) {
            throw new TodoException("LIST_NOT_FOUND", "TODOs list not found or no permission");
        }
        
        permissionMapper.deleteById(permissionMapper.findByTodoListIdAndUserId(listId, userId)
                .orElseThrow(() -> new TodoException("PERMISSION_NOT_FOUND", "Permission not found")).getId());
    }
    
    public List<TodoListPermission> getListPermissions(String username, Long listId) {
        log.info("Get list permissions: list {} by {}", listId, username);
        
        User owner = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check ownership
        if (!todoList.getOwnerId().equals(owner.getId())) {
            throw new TodoException("LIST_NOT_FOUND", "TODOs list not found or no permission");
        }
        
        return permissionMapper.findByTodoListId(listId);
    }
    
    public boolean hasPermission(String username, Long listId, TodoListPermission.PermissionType requiredPermission) {
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Owner has all permissions
        if (todoList.getOwnerId().equals(user.getId())) {
            return true;
        }
        
        // Public list, read-only permission
        if (todoList.getIsPublic() && requiredPermission == TodoListPermission.PermissionType.READ) {
            return true;
        }
        
        // Check user permissions
        return permissionMapper.findByTodoListIdAndUserId(listId, user.getId())
                .map(permission -> hasRequiredPermission(permission.getPermission(), requiredPermission))
                .orElse(false);
    }
    
    private boolean hasRequiredPermission(TodoListPermission.PermissionType userPermission, 
                                        TodoListPermission.PermissionType requiredPermission) {
        switch (requiredPermission) {
            case READ:
                return true; // All permissions include read permission
            case WRITE:
                return userPermission == TodoListPermission.PermissionType.WRITE || 
                       userPermission == TodoListPermission.PermissionType.ADMIN;
            case ADMIN:
                return userPermission == TodoListPermission.PermissionType.ADMIN;
            default:
                return false;
        }
    }
}
