package com.sleekflow.todoengine.todolist.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.common.util.SnowflakeIdGenerator;
import com.sleekflow.todoengine.database.document.TodoItemDetail;
import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.database.entity.TodoList;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.TodoItemMapper;
import com.sleekflow.todoengine.database.mapper.TodoListMapper;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.database.service.TodoItemHybridService;
import com.sleekflow.todoengine.todolist.dto.TodoItemRequest;
import com.sleekflow.todoengine.todolist.dto.TodoItemResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * TODOs item service implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoItemService implements TodoItemServiceInterface {
    
    private final TodoItemMapper todoItemMapper;
    private final TodoListMapper todoListMapper;
    private final UserMapper userMapper;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final TodoItemHybridService todoItemHybridService;
    
    @Transactional
    public TodoItemResponse createTodoItem(String username, Long listId, TodoItemRequest request) {
        log.info("Creating TODO item: {} in list {} by {}", request.getName(), listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        User assignedUser = null;
        if (request.getAssignedUserId() != null) {
            assignedUser = userMapper.findById(request.getAssignedUserId())
                    .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "Assigned user not found"));
        }
        
        LocalDateTime now = LocalDateTime.now();
        Long itemId = snowflakeIdGenerator.nextId();
        
        // Create relational data for MySQL
        TodoItem todoItem = TodoItem.builder()
                .id(itemId)
                .todoListId(todoList.getId())
                .status(request.getStatus())
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .assigneeId(assignedUser != null ? assignedUser.getId() : null)
                .createdBy(user.getId())
                .createdAt(now)
                .updatedAt(now)
                .build();
        
        // Create detail data for MongoDB
        TodoItemDetail detail = TodoItemDetail.builder()
                .id(itemId)
                .title(request.getName())
                .description(request.getDescription())
                .content(request.getDescription()) // Use description as content for search
                .build();
        
        // Use hybrid service to save both relational and detail data
        todoItemHybridService.createTodoItem(todoItem, detail);
        
        // Create response with complete data
        TodoItemResponse response = TodoItemResponse.fromEntity(todoItem);
        response.setName(detail.getTitle());
        response.setDescription(detail.getDescription());
        response.setAssignedUserName(assignedUser != null ? assignedUser.getFullName() : null);
        
        return response;
    }
    
    public List<TodoItemResponse> getTodoItems(String username, Long listId) {
        return getTodoItems(username, listId, "created_at", "DESC");
    }
    
    public List<TodoItemResponse> getTodoItems(String username, Long listId, String sortBy, String sortOrder) {
        log.info("Getting TODO items: list {} by {} with sort: {} {}", listId, username, sortBy, sortOrder);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        // Validate sort parameters
        if (!isValidSortField(sortBy)) {
            throw new TodoException("INVALID_SORT_FIELD", "Invalid sort field: " + sortBy);
        }
        if (!isValidSortOrder(sortOrder)) {
            throw new TodoException("INVALID_SORT_ORDER", "Invalid sort order: " + sortOrder);
        }
        
        List<TodoItem> todoItems = todoItemMapper.findByTodoListIdWithSort(listId, sortBy, sortOrder);
        
        return todoItems.stream()
                .map(item -> {
                    TodoItemResponse response = TodoItemResponse.fromEntity(item);
                    
                    // Get detail data from MongoDB
                    todoItemHybridService.getCompleteTodoItem(item.getId())
                            .ifPresent(completeItem -> {
                                if (completeItem.getDetail() != null) {
                                    response.setName(completeItem.getDetail().getTitle());
                                    response.setDescription(completeItem.getDetail().getDescription());
                                }
                                
                                // Get assigned user name
                                if (item.getAssigneeId() != null) {
                                    userMapper.findById(item.getAssigneeId())
                                            .ifPresent(assignedUser -> response.setAssignedUserName(assignedUser.getFullName()));
                                }
                            });
                    
                    return response;
                })
                .toList();
    }
    
    private boolean isValidSortField(String sortBy) {
        return sortBy != null && (sortBy.equals("created_at") || sortBy.equals("due_date") || 
                                 sortBy.equals("priority") || sortBy.equals("status"));
    }
    
    private boolean isValidSortOrder(String sortOrder) {
        return sortOrder != null && (sortOrder.equals("ASC") || sortOrder.equals("DESC"));
    }
    
    public TodoItemResponse getTodoItemById(String username, Long listId, Long itemId) {
        log.info("Getting TODO item details: {} in list {} by {}", itemId, listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        TodoItem todoItem = todoItemMapper.findById(itemId)
                .orElseThrow(() -> new TodoException("ITEM_NOT_FOUND", "TODOs item not found"));
        
        // Verify the item belongs to the list
        if (!todoItem.getTodoListId().equals(listId)) {
            throw new TodoException("ITEM_NOT_FOUND", "TODOs item not found in this list");
        }
        
        return TodoItemResponse.fromEntity(todoItem);
    }
    
    @Transactional
    public TodoItemResponse updateTodoItem(String username, Long listId, Long itemId, TodoItemRequest request) {
        log.info("Updating TODO item: {} in list {} by {}", itemId, listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        TodoItem todoItem = todoItemMapper.findById(itemId)
                .orElseThrow(() -> new TodoException("ITEM_NOT_FOUND", "TODOs item not found"));
        
        // Verify the item belongs to the list
        if (!todoItem.getTodoListId().equals(listId)) {
            throw new TodoException("ITEM_NOT_FOUND", "TODOs item not found in this list");
        }
        
        // Note: name and description are stored in MongoDB, not in relational table
        todoItem.setStatus(request.getStatus());
        todoItem.setPriority(request.getPriority());
        todoItem.setDueDate(request.getDueDate());
        
        if (request.getAssignedUserId() != null) {
            User assignedUser = userMapper.findById(request.getAssignedUserId())
                    .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "Assigned user not found"));
            todoItem.setAssigneeId(assignedUser.getId());
        } else {
            todoItem.setAssigneeId(null);
        }
        
        todoItem.setUpdatedAt(LocalDateTime.now());
        todoItemMapper.update(todoItem);
        return TodoItemResponse.fromEntity(todoItem);
    }
    
    @Transactional
    public void deleteTodoItem(String username, Long listId, Long itemId) {
        log.info("Deleting TODO item: {} in list {} by {}", itemId, listId, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        TodoItem todoItem = todoItemMapper.findById(itemId)
                .orElseThrow(() -> new TodoException("ITEM_NOT_FOUND", "TODOs item not found"));
        
        // Verify the item belongs to the list
        if (!todoItem.getTodoListId().equals(listId)) {
            throw new TodoException("ITEM_NOT_FOUND", "TODOs item not found in this list");
        }
        
        todoItemMapper.deleteById(itemId);
    }
    
    public List<TodoItemResponse> getTodoItemsByStatus(String username, Long listId, 
                                                      TodoItem.TodoStatus status) {
        log.info("Getting TODO items by status: list {} status {} by {}", listId, status, username);
        
        User user = userMapper.findByUsername(username)
                .orElseThrow(() -> new TodoException("USER_NOT_FOUND", "User not found"));
        
        TodoList todoList = todoListMapper.findById(listId)
                .orElseThrow(() -> new TodoException("LIST_NOT_FOUND", "TODOs list not found"));
        
        // Check permissions
        if (!todoList.getOwnerId().equals(user.getId()) && !todoList.getIsPublic()) {
            throw new TodoException("ACCESS_DENIED", "Access denied");
        }
        
        List<TodoItem> todoItems = todoItemMapper.findByTodoListId(listId);
        
        return todoItems.stream()
                .filter(item -> item.getStatus() == status)
                .map(item -> {
                    // Get complete item with details from MongoDB
                    Optional<TodoItemHybridService.TodoItemWithDetails> completeItem = 
                            todoItemHybridService.getCompleteTodoItem(item.getId());
                    
                    if (completeItem.isPresent()) {
                        TodoItemHybridService.TodoItemWithDetails itemWithDetails = completeItem.get();
                        TodoItemResponse response = TodoItemResponse.fromEntity(itemWithDetails.getTodoItem());
                        
                        // Set name and description from MongoDB detail
                        if (itemWithDetails.getDetail() != null) {
                            response.setName(itemWithDetails.getDetail().getTitle());
                            response.setDescription(itemWithDetails.getDetail().getDescription());
                        }
                        
                        // Set assigned user name
                        if (itemWithDetails.getTodoItem().getAssigneeId() != null) {
                            Optional<User> assignedUser = userMapper.findById(itemWithDetails.getTodoItem().getAssigneeId());
                            if (assignedUser.isPresent()) {
                                response.setAssignedUserName(assignedUser.get().getFullName());
                            }
                        }
                        
                        return response;
                    } else {
                        // Fallback to basic entity mapping
                        return TodoItemResponse.fromEntity(item);
                    }
                })
                .toList();
    }
}
