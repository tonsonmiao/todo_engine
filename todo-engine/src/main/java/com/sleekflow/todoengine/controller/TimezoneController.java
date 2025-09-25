package com.sleekflow.todoengine.controller;

import com.sleekflow.todoengine.common.annotation.UserTimezone;
import com.sleekflow.todoengine.common.dto.ApiResponse;
import com.sleekflow.todoengine.common.dto.TimezoneAwareResponse;
import com.sleekflow.todoengine.common.util.TimezoneUtil;
import com.sleekflow.todoengine.dto.TimezoneConvertRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Timezone demonstration controller
 */
@Slf4j
@RestController
@RequestMapping("/api/timezone")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Timezone", description = "Timezone management and demonstration")
public class TimezoneController {
    
    @GetMapping("/info")
    @Operation(summary = "Get timezone information", 
               description = "Get current timezone information for the user. Example: Use 'Asia/Hong_Kong' for Hong Kong timezone (UTC+8)")
    public ApiResponse<Map<String, Object>> getTimezoneInfo(
            @Parameter(description = "User timezone from header", example = "Asia/Hong_Kong")
            @UserTimezone String userTimezone) {
        
        Map<String, Object> timezoneInfo = new HashMap<>();
        timezoneInfo.put("userTimezone", userTimezone);
        timezoneInfo.put("serverTimezone", TimezoneUtil.SYSTEM_TIMEZONE);
        timezoneInfo.put("currentUTCTime", TimezoneUtil.getCurrentUTCTime());
        timezoneInfo.put("currentUserTime", TimezoneUtil.getCurrentUserTime(userTimezone));
        timezoneInfo.put("timezoneOffset", TimezoneUtil.getTimezoneOffset(userTimezone));
        
        return ApiResponse.success("Timezone information retrieved", timezoneInfo, userTimezone);
    }
    
    @GetMapping("/current-time")
    @Operation(summary = "Get current time", 
               description = "Get current time in user timezone. Example: Use 'Asia/Hong_Kong' for Hong Kong timezone (UTC+8)")
    public TimezoneAwareResponse<Map<String, Object>> getCurrentTime(
            @Parameter(description = "User timezone from header", example = "Asia/Hong_Kong")
            @UserTimezone String userTimezone) {
        
        Instant now = TimezoneUtil.getCurrentUTCTime();
        LocalDateTime userTime = TimezoneUtil.convertToUserTimezone(now, userTimezone);
        
        Map<String, Object> timeData = new HashMap<>();
        timeData.put("utcTime", now);
        timeData.put("userTime", userTime);
        timeData.put("formattedUserTime", TimezoneUtil.formatForUser(now, userTimezone));
        
        return TimezoneAwareResponse.of(timeData, userTimezone);
    }
    
    @PostMapping("/convert")
    @Operation(summary = "Convert timestamp", 
               description = "Convert timestamp between UTC and user timezone. Example: Use 'Asia/Hong_Kong' for Hong Kong timezone (UTC+8)")
    public ApiResponse<Map<String, Object>> convertTimestamp(
            @Parameter(description = "User timezone from header", example = "Asia/Hong_Kong")
            @UserTimezone String userTimezone,
            @RequestBody TimezoneConvertRequest request) {
        
        String timestampStr = request.getTimestamp();
        String direction = request.getDirection(); // "toUser" or "toUTC"
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            if ("toUser".equals(direction)) {
                // Convert UTC to user timezone
                Instant utcTime = Instant.parse(timestampStr);
                LocalDateTime userTime = TimezoneUtil.convertToUserTimezone(utcTime, userTimezone);
                result.put("utcTime", utcTime);
                result.put("userTime", userTime);
                result.put("formattedUserTime", TimezoneUtil.formatForUser(utcTime, userTimezone));
            } else if ("toUTC".equals(direction)) {
                // Convert user timezone to UTC
                LocalDateTime userTime = LocalDateTime.parse(timestampStr);
                Instant utcTime = TimezoneUtil.convertToUTC(userTime, userTimezone);
                result.put("userTime", userTime);
                result.put("utcTime", utcTime);
            } else {
                throw new IllegalArgumentException("Invalid direction. Use 'toUser' or 'toUTC'");
            }
            
            return ApiResponse.success("Timestamp converted successfully", result, userTimezone);
            
        } catch (Exception e) {
            log.error("Error converting timestamp: {}", e.getMessage());
            return ApiResponse.error("CONVERSION_ERROR", "Failed to convert timestamp: " + e.getMessage(), userTimezone);
        }
    }
    
    @GetMapping("/validate")
    @Operation(summary = "Validate timezone", 
               description = "Validate if a timezone string is valid. Example: 'Asia/Hong_Kong' for Hong Kong timezone (UTC+8)")
    public ApiResponse<Map<String, Object>> validateTimezone(
            @Parameter(description = "Timezone string to validate", example = "Asia/Hong_Kong")
            @RequestParam("timezone") String timezone) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("timezone", timezone);
        result.put("isValid", TimezoneUtil.isValidTimezone(timezone));
        
        if (TimezoneUtil.isValidTimezone(timezone)) {
            result.put("offset", TimezoneUtil.getTimezoneOffset(timezone));
        }
        
        return ApiResponse.success("Timezone validation completed", result);
    }
}
