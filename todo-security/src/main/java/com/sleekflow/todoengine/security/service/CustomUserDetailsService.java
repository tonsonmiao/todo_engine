package com.sleekflow.todoengine.security.service;

import com.sleekflow.todoengine.database.entity.User;
import com.sleekflow.todoengine.database.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * Custom UserDetailsService for Spring Security authentication
 * This service is separate from UserService to avoid circular dependencies
 * Handles user authentication for Spring Security framework
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    /** User data access mapper */
    private final UserMapper userMapper;
    
    /**
     * Load user details by username for Spring Security authentication
     * @param username Username or email to load
     * @return UserDetails object for Spring Security
     * @throws UsernameNotFoundException If user is not found or inactive
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for username: {}", username);
        
        User user = userMapper.findByUsername(username)
                .or(() -> userMapper.findByEmail(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        // Check if user is active
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new UsernameNotFoundException("User account is inactive: " + username);
        }
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
