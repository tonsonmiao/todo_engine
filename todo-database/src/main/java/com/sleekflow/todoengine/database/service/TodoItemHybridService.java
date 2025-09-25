package com.sleekflow.todoengine.database.service;

import com.sleekflow.todoengine.database.document.TodoItemDetail;
import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.database.repository.TodoItemDetailRepository;
import com.sleekflow.todoengine.database.mapper.TodoItemMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Hybrid storage service implementation for TODOs items
 * MySQL stores relational data, MongoDB stores details and extended fields
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoItemHybridService implements TodoItemHybridServiceInterface {
    
    private final TodoItemMapper todoItemMapper;
    private final TodoItemDetailRepository todoItemDetailRepository;
    
    /**
     * Create TODOs item with both relational and detail data
     * @param todoItem Relational data for MySQL
     * @param detail Detail data for MongoDB
     * @return Created TODOs item
     */
    @Transactional
    public TodoItem createTodoItem(TodoItem todoItem, TodoItemDetail detail) {
        // Save relational data to MySQL
        todoItemMapper.insert(todoItem);
        
        // Set the same ID for MongoDB document
        detail.setId(todoItem.getId());
        detail.setCreatedAt(Instant.now());
        detail.setUpdatedAt(Instant.now());
        detail.setVersion(1);
        
        // Save detail data to MongoDB
        todoItemDetailRepository.save(detail);
        
        // Return the todoItem with all fields properly set
        log.info("Created TODOs item with ID: {} in both MySQL and MongoDB", todoItem.getId());
        return todoItem;
    }
    
    /**
     * Get complete TODOs item with details
     * @param id TODOs item ID
     * @return Complete TODOs item with details
     */
    public Optional<TodoItemWithDetails> getCompleteTodoItem(Long id) {
        Optional<TodoItem> todoItem = todoItemMapper.findById(id);
        Optional<TodoItemDetail> detail = todoItemDetailRepository.findById(id);

        return todoItem.map(item -> TodoItemWithDetails.builder()
                .todoItem(item)
                .detail(detail.orElse(null))
                .build());

    }
    
    /**
     * Update TODOs item relational data
     * @param todoItem Updated relational data
     * @return Updated TODOs item
     */
    @Transactional
    public TodoItem updateTodoItem(TodoItem todoItem) {
        todoItemMapper.update(todoItem);
        return todoItem;
    }
    
    /**
     * Update TODOs item detail data
     * @param detail Updated detail data
     * @return Updated detail
     */
    @Transactional
    public TodoItemDetail updateTodoItemDetail(TodoItemDetail detail) {
        detail.setUpdatedAt(Instant.now());
        if (detail.getVersion() != null) {
            detail.setVersion(detail.getVersion() + 1);
        } else {
            detail.setVersion(1);
        }
        return todoItemDetailRepository.save(detail);
    }
    
    /**
     * Update both relational and detail data
     * @param todoItem Updated relational data
     * @param detail Updated detail data
     * @return Updated complete TODOs item
     */
    @Transactional
    public TodoItemWithDetails updateCompleteTodoItem(TodoItem todoItem, TodoItemDetail detail) {
        // Update relational data
        todoItemMapper.update(todoItem);
        TodoItem updatedItem = todoItem;
        
        // Update detail data
        detail.setId(updatedItem.getId());
        detail.setUpdatedAt(Instant.now());
        if (detail.getVersion() != null) {
            detail.setVersion(detail.getVersion() + 1);
        } else {
            detail.setVersion(1);
        }
        TodoItemDetail updatedDetail = todoItemDetailRepository.save(detail);
        
        return TodoItemWithDetails.builder()
                .todoItem(updatedItem)
                .detail(updatedDetail)
                .build();
    }
    
    /**
     * Delete TODOs item from both storages
     * @param id TODOs item ID
     */
    @Transactional
    public void deleteTodoItem(Long id) {
        // Delete from MySQL (cascade will handle related data)
        todoItemMapper.deleteById(id);
        
        // Delete from MongoDB
        todoItemDetailRepository.deleteById(id);
        
        log.info("Deleted TODOs item with ID: {} from both MySQL and MongoDB", id);
    }
    
    /**
     * Search TODOs items by content in MongoDB
     * @param searchText Text to search for
     * @return List of TODOs item IDs
     */
    public List<Long> searchTodoItemsByContent(String searchText) {
        List<TodoItemDetail> details = todoItemDetailRepository.findByContentContaining(searchText);
        return details.stream()
                .map(TodoItemDetail::getId)
                .toList();
    }
    
    /**
     * Find TODOs items by tags
     * @param tags List of tags
     * @return List of TODOs item IDs
     */
    public List<Long> findTodoItemsByTags(List<String> tags) {
        List<TodoItemDetail> details = todoItemDetailRepository.findByAnyTag(tags);
        return details.stream()
                .map(TodoItemDetail::getId)
                .toList();
    }
    
    /**
     * Find TODOs items by custom field
     * @param fieldName Custom field name
     * @param fieldValue Custom field value
     * @return List of TODOs item IDs
     */
    public List<Long> findTodoItemsByCustomField(String fieldName, Object fieldValue) {
        List<TodoItemDetail> details = todoItemDetailRepository.findByCustomField(fieldName, fieldValue);
        return details.stream()
                .map(TodoItemDetail::getId)
                .toList();
    }
    
    /**
     * Check if TODOs item detail exists
     * @param id TODOs item ID
     * @return true if exists, false otherwise
     */
    public boolean existsDetail(Long id) {
        return todoItemDetailRepository.existsById(id);
    }
    
    /**
     * Wrapper class for complete TODOs item data
     */
    /**
     * Update TODOs item detail
     * @param itemId Item ID
     * @param detail Updated detail data
     * @return Updated TODOs item
     */
    public TodoItem updateTodoItemDetail(Long itemId, TodoItemDetail detail) {
        log.info("Updating TODO item detail: {}", itemId);
        
        // Update detail in MongoDB
        detail.setId(itemId);
        detail.setUpdatedAt(Instant.now());
        todoItemDetailRepository.save(detail);
        
        // Get updated TodoItem from MySQL
        return todoItemMapper.findById(itemId)
                .orElseThrow(() -> new RuntimeException("TODO item not found: " + itemId));
    }
    
    /**
     * Search TODOs items by content
     * @param content Search content
     * @return List of TODOs items
     */
    public List<TodoItem> searchTodoItems(String content) {
        log.info("Searching TODO items by content: {}", content);
        
        // For now, return empty list as the repository method doesn't exist
        // This can be implemented later when the repository method is added
        return List.of();
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TodoItemWithDetails {
        private TodoItem todoItem;
        private TodoItemDetail detail;
    }
}
