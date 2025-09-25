package com.sleekflow.todoengine.common.interceptor;

import com.sleekflow.todoengine.common.util.TimezoneUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Timezone interceptor to extract user timezone from request headers
 * Handles timezone information for multi-timezone support in the TODOs Engine application
 */
@Slf4j
@Component
public class TimezoneInterceptor implements HandlerInterceptor {
    
    /** Timezone header name in HTTP requests */
    public static final String TIMEZONE_HEADER = "X-User-Timezone";
    
    /** Request attribute name for storing timezone */
    public static final String TIMEZONE_ATTRIBUTE = "userTimezone";
    
    /**
     * Pre-handle method to extract and process timezone information
     * @param request HTTP request
     * @param response HTTP response
     * @param handler Handler object
     * @return true to continue processing
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        // Extract timezone from header
        String timezoneHeader = request.getHeader(TIMEZONE_HEADER);
        String userTimezone = TimezoneUtil.getUserTimezone(timezoneHeader);
        
        // Set timezone in request attributes for use in controllers
        request.setAttribute(TIMEZONE_ATTRIBUTE, userTimezone);
        
        // Add timezone info to response headers for debugging
        response.setHeader("X-Server-Timezone", TimezoneUtil.SYSTEM_TIMEZONE);
        response.setHeader("X-User-Timezone", userTimezone);
        
        log.debug("Request timezone: {} -> {}", timezoneHeader, userTimezone);
        
        return true;
    }
}
