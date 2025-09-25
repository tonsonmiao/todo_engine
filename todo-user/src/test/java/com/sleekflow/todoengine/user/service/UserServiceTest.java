package com.sleekflow.todoengine.user.service;

import com.sleekflow.todoengine.common.exception.TodoException;
import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import com.sleekflow.todoengine.security.service.JwtService;
import com.sleekflow.todoengine.user.dto.AuthResponse;
import com.sleekflow.todoengine.user.dto.UserLoginRequest;
import com.sleekflow.todoengine.user.dto.UserRegistrationRequest;
import com.sleekflow.todoengine.user.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * User service unit tests
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserRegistrationRequest registrationRequest;
    private UserLoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .fullName("Test User")
                .status(User.UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        registrationRequest = new UserRegistrationRequest();
        registrationRequest.setUsername("testuser");
        registrationRequest.setEmail("test@example.com");
        registrationRequest.setPassword("password123");
        registrationRequest.setFullName("Test User");

        loginRequest = new UserLoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    void register_ShouldReturnAuthResponse_WhenValidRequest() {
        // Given
        when(userMapper.existsByUsername("testuser")).thenReturn(false);
        when(userMapper.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return null;
        });
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .password("encodedPassword")
                .status(User.UserStatus.ACTIVE)
                .build()));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        // When
        AuthResponse response = userService.register(registrationRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertNotNull(response.getUser());
        assertEquals("testuser", response.getUser().getUsername());

        verify(userMapper).existsByUsername("testuser");
        verify(userMapper).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userMapper).insert(any(User.class));
        verify(jwtService).generateToken(any());
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {
        // Given
        when(userMapper.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.register(registrationRequest);
        });

        assertEquals("USERNAME_EXISTS", exception.getCode());
        assertEquals("Username already exists", exception.getMessage());
        verify(userMapper).existsByUsername("testuser");
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {
        // Given
        when(userMapper.existsByUsername("testuser")).thenReturn(false);
        when(userMapper.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.register(registrationRequest);
        });

        assertEquals("EMAIL_EXISTS", exception.getCode());
        assertEquals("Email already exists", exception.getMessage());
        verify(userMapper).existsByUsername("testuser");
        verify(userMapper).existsByEmail("test@example.com");
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void login_ShouldReturnAuthResponse_WhenValidCredentials() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        // When
        AuthResponse response = userService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertNotNull(response.getUser());
        assertEquals("testuser", response.getUser().getUsername());

        verify(userMapper, times(2)).findByUsername("testuser");
        verify(jwtService).generateToken(any());
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.login(loginRequest);
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void login_ShouldThrowException_WhenUserInactive() {
        // Given
        testUser.setStatus(User.UserStatus.INACTIVE);
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.login(loginRequest);
        });

        assertEquals("USER_INACTIVE", exception.getCode());
        assertEquals("User account has been disabled", exception.getMessage());
    }

    @Test
    void getCurrentUser_ShouldReturnUserResponse_WhenUserFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When
        UserResponse response = userService.getCurrentUser("testuser");

        // Then
        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getFullName());

        verify(userMapper).findByUsername("testuser");
    }

    @Test
    void getCurrentUser_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.getCurrentUser("testuser");
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
    }

    @Test
    void updateProfile_ShouldReturnUpdatedResponse_WhenValidRequest() {
        // Given
        String newDisplayName = "Updated Name";
        String newAvatar = "new-avatar.jpg";
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userMapper.update(any(User.class))).thenReturn(1);

        // When
        UserResponse response = userService.updateProfile("testuser", newDisplayName, newAvatar);

        // Then
        assertNotNull(response);
        assertEquals(newDisplayName, response.getFullName());
        assertEquals(newAvatar, response.getAvatarUrl());

        verify(userMapper).findByUsername("testuser");
        verify(userMapper).update(any(User.class));
    }

    @Test
    void updateProfile_ShouldReturnUpdatedResponse_WhenOnlyDisplayNameProvided() {
        // Given
        String newDisplayName = "Updated Name";
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userMapper.update(any(User.class))).thenReturn(1);

        // When
        UserResponse response = userService.updateProfile("testuser", newDisplayName, null);

        // Then
        assertNotNull(response);
        assertEquals(newDisplayName, response.getFullName());
        assertEquals(testUser.getAvatarUrl(), response.getAvatarUrl());

        verify(userMapper).findByUsername("testuser");
        verify(userMapper).update(any(User.class));
    }

    @Test
    void updateProfile_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userMapper.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        TodoException exception = assertThrows(TodoException.class, () -> {
            userService.updateProfile("testuser", "New Name", null);
        });

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals("User not found", exception.getMessage());
        verify(userMapper).findByUsername("testuser");
        verify(userMapper, never()).update(any(User.class));
    }
}
