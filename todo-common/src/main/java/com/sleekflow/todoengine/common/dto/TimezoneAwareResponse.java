package com.sleekflow.todoengine.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sleekflow.todoengine.common.util.TimezoneUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response wrapper that includes timezone information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimezoneAwareResponse<T> {
    
    @JsonProperty("data")
    private T data;
    
    @JsonProperty("timezone")
    private TimezoneInfo timezone;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimezoneInfo {
        @JsonProperty("user_timezone")
        private String userTimezone;
        
        @JsonProperty("server_timezone")
        private String serverTimezone;
        
        @JsonProperty("server_time")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
        private Instant serverTime;
        
        @JsonProperty("user_time")
        private String userTime;
    }
    
    /**
     * Create timezone-aware response
     * @param data Response data
     * @param userTimezone User timezone
     * @return TimezoneAwareResponse
     */
    public static <T> TimezoneAwareResponse<T> of(T data, String userTimezone) {
        Instant now = TimezoneUtil.getCurrentUTCTime();
        String userTime = TimezoneUtil.formatForUser(now, userTimezone);
        
        TimezoneInfo timezoneInfo = TimezoneInfo.builder()
                .userTimezone(userTimezone)
                .serverTimezone(TimezoneUtil.SYSTEM_TIMEZONE)
                .serverTime(now)
                .userTime(userTime)
                .build();
        
        return TimezoneAwareResponse.<T>builder()
                .data(data)
                .timezone(timezoneInfo)
                .build();
    }
}
