package com.sleekflow.todoengine.database.mapper;

import com.sleekflow.todoengine.database.entity.TodoListPermission;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * TODOs list permission MyBatis Mapper interface
 * Provides data access operations for TodoListPermission entity
 */
@Mapper
public interface TodoListPermissionMapper {
    
    /**
     * Insert a new permission
     * @param permission Permission entity to insert
     * @return Number of affected rows
     */
    @Insert("INSERT INTO todo_list_permissions (todo_list_id, user_id, permission_type, granted_by, created_at) " +
            "VALUES (#{todoListId}, #{userId}, #{permission}, #{grantedBy}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TodoListPermission permission);
    
    /**
     * Find permission by ID
     * @param id Permission ID
     * @return Optional TodoListPermission entity
     */
    @Select("SELECT * FROM todo_list_permissions WHERE id = #{id}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "permission", column = "permission_type"),
        @Result(property = "grantedBy", column = "granted_by"),
        @Result(property = "createdAt", column = "created_at")
    })
    Optional<TodoListPermission> findById(Long id);
    
    /**
     * Find permission by TODOs list ID and user ID
     * @param todoListId TODOs list ID
     * @param userId User ID
     * @return Optional TodoListPermission entity
     */
    @Select("SELECT * FROM todo_list_permissions WHERE todo_list_id = #{todoListId} AND user_id = #{userId}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "permission", column = "permission_type"),
        @Result(property = "grantedBy", column = "granted_by"),
        @Result(property = "createdAt", column = "created_at")
    })
    Optional<TodoListPermission> findByTodoListIdAndUserId(@Param("todoListId") Long todoListId, @Param("userId") Long userId);
    
    /**
     * Find all permissions for a TODOs list
     * @param todoListId TODOs list ID
     * @return List of permissions for the list
     */
    @Select("SELECT * FROM todo_list_permissions WHERE todo_list_id = #{todoListId}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "permission", column = "permission_type"),
        @Result(property = "grantedBy", column = "granted_by"),
        @Result(property = "createdAt", column = "created_at")
    })
    List<TodoListPermission> findByTodoListId(Long todoListId);
    
    /**
     * Find permission by TODOs list ID, user ID and permission type
     * @param todoListId TODOs list ID
     * @param userId User ID
     * @param permissionType Permission type
     * @return Optional TodoListPermission entity
     */
    @Select("SELECT * FROM todo_list_permissions WHERE todo_list_id = #{todoListId} AND user_id = #{userId} AND permission_type = #{permissionType}")
    @Results({
        @Result(property = "todoListId", column = "todo_list_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "permission", column = "permission_type"),
        @Result(property = "grantedBy", column = "granted_by"),
        @Result(property = "createdAt", column = "created_at")
    })
    Optional<TodoListPermission> findByTodoListIdAndUserIdAndPermission(@Param("todoListId") Long todoListId, @Param("userId") Long userId, @Param("permissionType") TodoListPermission.PermissionType permissionType);
    
    /**
     * Update permission
     * @param permission Permission entity with updated information
     * @return Number of affected rows
     */
    @Update("UPDATE todo_list_permissions SET permission_type = #{permission} WHERE id = #{id}")
    int update(TodoListPermission permission);
    
    /**
     * Delete permission by ID
     * @param id Permission ID
     * @return Number of affected rows
     */
    @Delete("DELETE FROM todo_list_permissions WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * Delete permission by TODOs list ID and user ID
     * @param todoListId TODOs list ID
     * @param userId User ID
     * @return Number of affected rows
     */
    @Delete("DELETE FROM todo_list_permissions WHERE todo_list_id = #{todoListId} AND user_id = #{userId}")
    int deleteByTodoListIdAndUserId(@Param("todoListId") Long todoListId, @Param("userId") Long userId);
}
