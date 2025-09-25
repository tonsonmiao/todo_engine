package com.sleekflow.todoengine.database.mapper;

import com.sleekflow.todoengine.database.entity.TodoList;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * TODOs list MyBatis Mapper interface
 * Provides data access operations for TodoList entity
 */
@Mapper
public interface TodoListMapper {
    
    /**
     * Insert a new TODOs list
     * @param todoList TODOs list entity to insert
     * @return Number of affected rows
     */
    @Insert("INSERT INTO todo_lists (name, description, owner_id, status, is_public, created_at, updated_at) " +
            "VALUES (#{name}, #{description}, #{ownerId}, #{status}, #{isPublic}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TodoList todoList);
    
    /**
     * Find TODOs list by ID
     * @param id TODOs list ID
     * @return Optional TodoList entity
     */
    @Select("SELECT * FROM todo_lists WHERE id = #{id}")
    @Results({
        @Result(property = "ownerId", column = "owner_id"),
        @Result(property = "isPublic", column = "is_public"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    Optional<TodoList> findById(Long id);
    
    /**
     * Find TODOs lists by owner ID
     * @param ownerId Owner user ID
     * @return List of TODOs lists owned by the user
     */
    @Select("SELECT * FROM todo_lists WHERE owner_id = #{ownerId}")
    @Results({
        @Result(property = "ownerId", column = "owner_id"),
        @Result(property = "isPublic", column = "is_public"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoList> findByOwnerId(Long ownerId);
    
    /**
     * Find all public TODOs lists
     * @return List of public TODOs lists
     */
    @Select("SELECT * FROM todo_lists WHERE is_public = true")
    @Results({
        @Result(property = "ownerId", column = "owner_id"),
        @Result(property = "isPublic", column = "is_public"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    List<TodoList> findPublicLists();
    
    /**
     * Update TODOs list information
     * @param todoList TODOs list entity with updated information
     * @return Number of affected rows
     */
    @Update("UPDATE todo_lists SET name = #{name}, description = #{description}, status = #{status}, " +
            "is_public = #{isPublic}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(TodoList todoList);
    
    /**
     * Delete TODOs list by ID
     * @param id TODOs list ID
     * @return Number of affected rows
     */
    @Delete("DELETE FROM todo_lists WHERE id = #{id}")
    int deleteById(Long id);
}
