package com.sleekflow.todoengine.security.service;

import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * CustomUserDetailsService unit tests
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .fullName("Test User")
                .status(User.UserStatus.ACTIVE)
                .build();
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserFoundByUsername() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("testuser");

        // Then
        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));

        verify(userMapper).findByUsername("testuser");
        verify(userMapper, never()).findByEmail(anyString());
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserFoundByEmail() {
        // Given
        when(userMapper.findByUsername("test@example.com")).thenReturn(Optional.empty());
        when(userMapper.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("test@example.com");

        // Then
        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());

        verify(userMapper).findByUsername("test@example.com");
        verify(userMapper).findByEmail("test@example.com");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("nonexistent")).thenReturn(Optional.empty());
        when(userMapper.findByEmail("nonexistent")).thenReturn(Optional.empty());

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("nonexistent");
        });

        assertEquals("User not found: nonexistent", exception.getMessage());
        verify(userMapper).findByUsername("nonexistent");
        verify(userMapper).findByEmail("nonexistent");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenUserInactive() {
        // Given
        testUser.setStatus(User.UserStatus.INACTIVE);
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("testuser");
        });

        assertEquals("User account is inactive: testuser", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenUserSuspended() {
        // Given
        testUser.setStatus(User.UserStatus.SUSPENDED);
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("testuser");
        });

        assertEquals("User account is inactive: testuser", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserActive() {
        // Given
        testUser.setStatus(User.UserStatus.ACTIVE);
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("testuser");

        // Then
        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
        verify(userMapper).findByUsername("testuser");
    }
}
