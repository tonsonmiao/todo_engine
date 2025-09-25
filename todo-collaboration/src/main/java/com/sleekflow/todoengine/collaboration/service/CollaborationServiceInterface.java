package com.sleekflow.todoengine.collaboration.service;

import com.sleekflow.todoengine.collaboration.dto.PermissionRequest;
import com.sleekflow.todoengine.database.entity.TodoListPermission;

import java.util.List;

/**
 * Collaboration service interface
 */
public interface CollaborationServiceInterface {
    
    /**
     * Share TODOs list with user
     * @param username Username
     * @param listId List ID
     * @param request Permission request
     */
    void shareTodoList(String username, Long listId, PermissionRequest request);
    
    /**
     * Update user permission for TODOs list
     * @param username Username
     * @param listId List ID
     * @param userId User ID
     * @param request Permission request
     */
    void updatePermission(String username, Long listId, Long userId, PermissionRequest request);
    
    /**
     * Remove user permission for TODOs list
     * @param username Username
     * @param listId List ID
     * @param userId User ID
     */
    void removePermission(String username, Long listId, Long userId);
    
    /**
     * Get list permissions
     * @param username Username
     * @param listId List ID
     * @return List of permissions
     */
    List<TodoListPermission> getListPermissions(String username, Long listId);
}
