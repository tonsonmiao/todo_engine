package com.sleekflow.todoengine.security.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

/**
 * JwtService unit tests
 */
class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Set JWT secret key using reflection
        ReflectionTestUtils.setField(jwtService, "secretKey", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 86400000L);
        
        userDetails = User.builder()
                .username("testuser")
                .password("password123")
                .authorities(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Test JWT token generation")
    void testGenerateToken() {
        // When
        String token = jwtService.generateToken(userDetails);
        
        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."), "JWT token should contain dot separators");
    }

    @Test
    @DisplayName("Test JWT token generation for different users")
    void testGenerateToken_DifferentUsers() {
        // Given
        UserDetails user1 = User.builder()
                .username("user1")
                .password("password1")
                .authorities(new ArrayList<>())
                .build();
        
        UserDetails user2 = User.builder()
                .username("user2")
                .password("password2")
                .authorities(new ArrayList<>())
                .build();
        
        // When
        String token1 = jwtService.generateToken(user1);
        String token2 = jwtService.generateToken(user2);
        
        // Then
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2, "Different users should generate different tokens");
    }

    @Test
    @DisplayName("Test username extraction")
    void testExtractUsername() {
        // Given
        String token = jwtService.generateToken(userDetails);
        
        // When
        String username = jwtService.extractUsername(token);
        
        // Then
        assertEquals("testuser", username);
    }

    @Test
    @DisplayName("Test token validation")
    void testIsTokenValid() {
        // Given
        String token = jwtService.generateToken(userDetails);
        
        // When
        boolean isValid = jwtService.isTokenValid(token, userDetails);
        
        // Then
        assertTrue(isValid, "Generated token should be valid");
    }

    @Test
    @DisplayName("Test token validation with wrong user")
    void testIsTokenValid_WrongUser() {
        // Given
        String token = jwtService.generateToken(userDetails);
        UserDetails wrongUser = User.builder()
                .username("wronguser")
                .password("password123")
                .authorities(new ArrayList<>())
                .build();
        
        // When
        boolean isValid = jwtService.isTokenValid(token, wrongUser);
        
        // Then
        assertFalse(isValid, "Token for wrong user should be invalid");
    }

    @Test
    @DisplayName("Test token validation with invalid token")
    void testIsTokenValid_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";
        
        // When & Then
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid(invalidToken, userDetails);
        }, "Invalid token should throw exception");
    }

    @Test
    @DisplayName("Test token validation with empty token")
    void testIsTokenValid_EmptyToken() {
        // When & Then
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid("", userDetails);
        }, "Empty token should throw exception");
    }

    @Test
    @DisplayName("Test token validation with null token")
    void testIsTokenValid_NullToken() {
        // When & Then
        assertThrows(Exception.class, () -> {
            jwtService.isTokenValid(null, userDetails);
        }, "Null token should throw exception");
    }

    @Test
    @DisplayName("Test username extraction with invalid token")
    void testExtractUsername_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";
        
        // When & Then
        assertThrows(Exception.class, () -> {
            jwtService.extractUsername(invalidToken);
        });
    }

    @Test
    @DisplayName("Test token format")
    void testTokenFormat() {
        // When
        String token = jwtService.generateToken(userDetails);
        
        // Then
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT token should contain 3 parts");
        assertFalse(parts[0].isEmpty(), "Header part should not be empty");
        assertFalse(parts[1].isEmpty(), "Payload part should not be empty");
        assertFalse(parts[2].isEmpty(), "Signature part should not be empty");
    }

    @Test
    @DisplayName("Test token consistency across multiple generations")
    void testTokenConsistency() throws InterruptedException {
        // When
        String token1 = jwtService.generateToken(userDetails);
        Thread.sleep(1000); // Wait 1 second to ensure different timestamps
        String token2 = jwtService.generateToken(userDetails);
        
        // Then
        assertNotEquals(token1, token2, "Tokens should be different each time (due to timestamp)");
        
        // But usernames should be the same
        String username1 = jwtService.extractUsername(token1);
        String username2 = jwtService.extractUsername(token2);
        assertEquals(username1, username2);
    }
}