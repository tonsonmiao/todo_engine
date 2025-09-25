package com.sleekflow.todoengine.database.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

/**
 * User entity unit tests
 */
class UserTest {

    @Test
    @DisplayName("Test user entity creation")
    void testUserCreation() {
        // Given
        String username = "testuser";
        String email = "test@example.com";
        String password = "password123";
        String displayName = "Test User";

        // When
        User user = User.builder()
                .username(username)
                .email(email)
                .password(password)
                .fullName(displayName)
                .status(User.UserStatus.ACTIVE)
                .build();

        // Then
        assertNotNull(user);
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
        assertEquals(displayName, user.getFullName());
        assertEquals(User.UserStatus.ACTIVE, user.getStatus());
    }

    @Test
    @DisplayName("Test user status enum")
    void testUserStatusEnum() {
        // When & Then
        assertEquals("ACTIVE", User.UserStatus.ACTIVE.name());
        assertEquals("INACTIVE", User.UserStatus.INACTIVE.name());
        assertEquals("SUSPENDED", User.UserStatus.SUSPENDED.name());
    }

    @Test
    @DisplayName("Test user creation time auto-setting")
    void testUserCreationTime() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        LocalDateTime beforeSave = LocalDateTime.now();
        // Simulate save operation (in real scenario, set by JPA automatically)
        user.setCreatedAt(LocalDateTime.now());
        LocalDateTime afterSave = LocalDateTime.now();

        // Then
        assertNotNull(user.getCreatedAt());
        assertTrue(user.getCreatedAt().isAfter(beforeSave.minusSeconds(1)));
        assertTrue(user.getCreatedAt().isBefore(afterSave.plusSeconds(1)));
    }

    @Test
    @DisplayName("Test user update time auto-setting")
    void testUserUpdateTime() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        LocalDateTime beforeUpdate = LocalDateTime.now();
        user.setUpdatedAt(LocalDateTime.now());
        LocalDateTime afterUpdate = LocalDateTime.now();

        // Then
        assertNotNull(user.getUpdatedAt());
        assertTrue(user.getUpdatedAt().isAfter(beforeUpdate.minusSeconds(1)));
        assertTrue(user.getUpdatedAt().isBefore(afterUpdate.plusSeconds(1)));
    }

    @Test
    @DisplayName("Test user status change")
    void testUserStatusChange() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        user.setStatus(User.UserStatus.INACTIVE);

        // Then
        assertEquals(User.UserStatus.INACTIVE, user.getStatus());
    }

    @Test
    @DisplayName("Test user info update")
    void testUserInfoUpdate() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .fullName("Test User")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        user.setFullName("Updated User");
        user.setEmail("updated@example.com");

        // Then
        assertEquals("Updated User", user.getFullName());
        assertEquals("updated@example.com", user.getEmail());
    }

    @Test
    @DisplayName("Test user password update")
    void testUserPasswordUpdate() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        user.setPassword("newpassword");

        // Then
        assertEquals("newpassword", user.getPassword());
    }

    @Test
    @DisplayName("Test user toString method")
    void testUserToString() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .fullName("Test User")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When
        String userString = user.toString();

        // Then
        assertNotNull(userString);
        assertTrue(userString.contains("testuser"));
        assertTrue(userString.contains("test@example.com"));
        assertTrue(userString.contains("Test User"));
        assertTrue(userString.contains("ACTIVE"));
    }

    @Test
    @DisplayName("Test user equals and hashCode")
    void testUserEqualsAndHashCode() {
        // Given
        User user1 = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        User user2 = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .status(User.UserStatus.ACTIVE)
                .build();

        // When & Then
        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }
}