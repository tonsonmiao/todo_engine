package com.sleekflow.todoengine.database.mapper;

import com.sleekflow.todoengine.database.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * User MyBatis Mapper interface
 * Provides data access operations for User entity
 */
@Mapper
public interface UserMapper {
    
    /**
     * Insert a new user
     * @param user User entity to insert
     * @return Number of affected rows
     */
    @Insert("INSERT INTO users (username, email, password, full_name, avatar_url, status, created_at, updated_at) " +
            "VALUES (#{username}, #{email}, #{password}, #{fullName}, #{avatarUrl}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    /**
     * Find user by ID
     * @param id User ID
     * @return Optional User entity
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    @Results({
        @Result(property = "fullName", column = "full_name"),
        @Result(property = "avatarUrl", column = "avatar_url")
    })
    Optional<User> findById(Long id);
    
    /**
     * Find user by username
     * @param username Username
     * @return Optional User entity
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    @Results({
        @Result(property = "fullName", column = "full_name"),
        @Result(property = "avatarUrl", column = "avatar_url")
    })
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     * @param email Email address
     * @return Optional User entity
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    @Results({
        @Result(property = "fullName", column = "full_name"),
        @Result(property = "avatarUrl", column = "avatar_url")
    })
    Optional<User> findByEmail(String email);
    
    /**
     * Find users by username or email
     * @param username Username to search
     * @param email Email to search
     * @return List of matching users
     */
    @Select("SELECT * FROM users WHERE username = #{username} OR email = #{email}")
    @Results({
        @Result(property = "fullName", column = "full_name"),
        @Result(property = "avatarUrl", column = "avatar_url")
    })
    List<User> findByUsernameOrEmail(@Param("username") String username, @Param("email") String email);
    
    /**
     * Update user information
     * @param user User entity with updated information
     * @return Number of affected rows
     */
    @Update("UPDATE users SET username = #{username}, email = #{email}, password = #{password}, " +
            "full_name = #{fullName}, avatar_url = #{avatarUrl}, status = #{status}, updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int update(User user);
    
    /**
     * Delete user by ID
     * @param id User ID
     * @return Number of affected rows
     */
    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * Check if username exists
     * @param username Username to check
     * @return True if username exists
     */
    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     * @param email Email to check
     * @return True if email exists
     */
    @Select("SELECT COUNT(*) FROM users WHERE email = #{email}")
    boolean existsByEmail(String email);
}
