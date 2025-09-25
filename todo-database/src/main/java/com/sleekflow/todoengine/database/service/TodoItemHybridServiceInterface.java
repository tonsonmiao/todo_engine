package com.sleekflow.todoengine.database.service;

import com.sleekflow.todoengine.database.document.TodoItemDetail;
import com.sleekflow.todoengine.database.entity.TodoItem;

import java.util.List;
import java.util.Optional;

/**
 * TodoItem hybrid service interface
 * Defines methods for managing TODOs items with hybrid storage (MySQL + MongoDB)
 */
public interface TodoItemHybridServiceInterface {
    
    /**
     * Create TODOs item with both relational and detail data
     * @param todoItem Relational data for MySQL
     * @param detail Detail data for MongoDB
     * @return Created TODOs item
     */
    TodoItem createTodoItem(TodoItem todoItem, TodoItemDetail detail);
    
    /**
     * Get complete TODOs item with detail data
     * @param itemId Item ID
     * @return Complete TODOs item with detail
     */
    Optional<TodoItemHybridService.TodoItemWithDetails> getCompleteTodoItem(Long itemId);
    
    /**
     * Update TODOs item detail
     * @param itemId Item ID
     * @param detail Updated detail data
     * @return Updated TODOs item
     */
    TodoItem updateTodoItemDetail(Long itemId, TodoItemDetail detail);
    
    /**
     * Delete TODOs item and its detail
     * @param itemId Item ID
     */
    void deleteTodoItem(Long itemId);
    
    /**
     * Search TODOs items by content
     * @param content Search content
     * @return List of TODOs items
     */
    List<TodoItem> searchTodoItems(String content);
}
