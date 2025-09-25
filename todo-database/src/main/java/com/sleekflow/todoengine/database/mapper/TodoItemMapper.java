package com.sleekflow.todoengine.database.mapper;

import com.sleekflow.todoengine.database.entity.TodoItem;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * TODOs item MyBatis Mapper interface
 * Provides data access operations for TodoItem entity
 */
@Mapper
public interface TodoItemMapper {
    
    /**
     * Insert a new TODOs item
     * @param todoItem TODOs item entity to insert
     * @return Number of affected rows
     */
    @Insert("INSERT INTO todo_items (id, todo_list_id, status, priority, due_date, assignee_id, created_by, created_at, updated_at) " +
            "VALUES (#{id}, #{todoListId}, #{status}, #{priority}, #{dueDate}, #{assigneeId}, #{createdBy}, #{createdAt}, #{updatedAt})")
    int insert(TodoItem todoItem);
    
    /**
     * Find TODOs item by ID
     * @param id TODOs item ID
     * @return Optional TodoItem entity
     */
    @Select("SELECT * FROM todo_items WHERE id = #{id}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "assigneeId", column = "assignee_id"),
        @Result(property = "createdBy", column = "created_by"),
        @Result(property = "dueDate", column = "due_date"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    Optional<TodoItem> findById(Long id);
    
    /**
     * Find TODOs items by list ID
     * @param todoListId TODOs list ID
     * @return List of TODOs items in the list
     */
    @Select("SELECT * FROM todo_items WHERE todo_list_id = #{todoListId} ORDER BY created_at DESC")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "assigneeId", column = "assignee_id"),
        @Result(property = "createdBy", column = "created_by"),
        @Result(property = "dueDate", column = "due_date"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoItem> findByTodoListId(Long todoListId);
    
    /**
     * Find TODOs items by assignee ID
     * @param assigneeId Assignee user ID
     * @return List of TODOs items assigned to the user
     */
    @Select("SELECT * FROM todo_items WHERE assignee_id = #{assigneeId} ORDER BY due_date ASC, created_at DESC")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "assigneeId", column = "assignee_id"),
        @Result(property = "createdBy", column = "created_by"),
        @Result(property = "dueDate", column = "due_date"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoItem> findByAssigneeId(Long assigneeId);
    
    /**
     * Update TODOs item information
     * @param todoItem TODOs item entity with updated information
     * @return Number of affected rows
     */
    @Update("UPDATE todo_items SET status = #{status}, priority = #{priority}, due_date = #{dueDate}, " +
            "assignee_id = #{assigneeId}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(TodoItem todoItem);
    
    /**
     * Delete TODOs item by ID
     * @param id TODOs item ID
     * @return Number of affected rows
     */
    @Delete("DELETE FROM todo_items WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * Find todo items by list ID with custom sorting
     * @param todoListId List ID
     * @param sortBy Sort field (created_at, due_date, priority, status)
     * @param sortOrder Sort order (ASC, DESC)
     * @return List of todo items
     */
    @Select("SELECT * FROM todo_items WHERE todo_list_id = #{todoListId} ORDER BY ${sortBy} ${sortOrder}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "assigneeId", column = "assignee_id"),
        @Result(property = "createdBy", column = "created_by"),
        @Result(property = "dueDate", column = "due_date"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoItem> findByTodoListIdWithSort(@Param("todoListId") Long todoListId, 
                                          @Param("sortBy") String sortBy, 
                                          @Param("sortOrder") String sortOrder);
    
    /**
     * Find todo items by assignee ID with custom sorting
     * @param assigneeId Assignee ID
     * @param sortBy Sort field (created_at, due_date, priority, status)
     * @param sortOrder Sort order (ASC, DESC)
     * @return List of todo items
     */
    @Select("SELECT * FROM todo_items WHERE assignee_id = #{assigneeId} ORDER BY ${sortBy} ${sortOrder}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "assigneeId", column = "assignee_id"),
        @Result(property = "createdBy", column = "created_by"),
        @Result(property = "dueDate", column = "due_date"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoItem> findByAssigneeIdWithSort(@Param("assigneeId") Long assigneeId, 
                                          @Param("sortBy") String sortBy, 
                                          @Param("sortOrder") String sortOrder);
}
