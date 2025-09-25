package com.sleekflow.todoengine.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * Timezone utility class for handling user timezone conversions
 * Provides methods for converting between UTC and user timezones
 */
public class TimezoneUtil {
    
    /** Default timezone constant */
    public static final String DEFAULT_TIMEZONE = "UTC";
    
    /** System timezone constant */
    public static final String SYSTEM_TIMEZONE = TimeZone.getDefault().getID();
    
    /** Common timezone patterns for display formatting */
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Get user timezone from request header
     * @param timezoneHeader Timezone header value
     * @return User timezone or default timezone
     */
    public static String getUserTimezone(String timezoneHeader) {
        if (timezoneHeader == null || timezoneHeader.trim().isEmpty()) {
            return DEFAULT_TIMEZONE;
        }
        
        try {
            // Validate timezone
            ZoneId.of(timezoneHeader);
            return timezoneHeader;
        } catch (Exception e) {
            // Return default timezone if invalid
            return DEFAULT_TIMEZONE;
        }
    }
    
    /**
     * Convert UTC timestamp to user timezone
     * @param utcTimestamp UTC timestamp
     * @param userTimezone User timezone
     * @return LocalDateTime in user timezone
     */
    public static LocalDateTime convertToUserTimezone(Instant utcTimestamp, String userTimezone) {
        if (utcTimestamp == null) {
            return null;
        }
        
        ZoneId userZoneId = ZoneId.of(userTimezone);
        return LocalDateTime.ofInstant(utcTimestamp, userZoneId);
    }
    
    /**
     * Convert user timezone timestamp to UTC
     * @param userTimestamp LocalDateTime in user timezone
     * @param userTimezone User timezone
     * @return UTC Instant
     */
    public static Instant convertToUTC(LocalDateTime userTimestamp, String userTimezone) {
        if (userTimestamp == null) {
            return null;
        }
        
        ZoneId userZoneId = ZoneId.of(userTimezone);
        return userTimestamp.atZone(userZoneId).toInstant();
    }
    
    /**
     * Format timestamp for display in user timezone
     * @param utcTimestamp UTC timestamp
     * @param userTimezone User timezone
     * @return Formatted string
     */
    public static String formatForUser(Instant utcTimestamp, String userTimezone) {
        if (utcTimestamp == null) {
            return null;
        }
        
        LocalDateTime userTime = convertToUserTimezone(utcTimestamp, userTimezone);
        return userTime.format(DISPLAY_FORMATTER);
    }
    
    /**
     * Parse user input timestamp to UTC
     * @param userTimestampString User input timestamp string
     * @param userTimezone User timezone
     * @return UTC Instant
     */
    public static Instant parseUserTimestamp(String userTimestampString, String userTimezone) {
        if (userTimestampString == null || userTimestampString.trim().isEmpty()) {
            return null;
        }
        
        try {
            LocalDateTime userTime = LocalDateTime.parse(userTimestampString, DISPLAY_FORMATTER);
            return convertToUTC(userTime, userTimezone);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid timestamp format: " + userTimestampString, e);
        }
    }
    
    /**
     * Get current time in user timezone
     * @param userTimezone User timezone
     * @return Current LocalDateTime in user timezone
     */
    public static LocalDateTime getCurrentUserTime(String userTimezone) {
        ZoneId userZoneId = ZoneId.of(userTimezone);
        return LocalDateTime.now(userZoneId);
    }
    
    /**
     * Get current UTC time
     * @return Current UTC Instant
     */
    public static Instant getCurrentUTCTime() {
        return Instant.now();
    }
    
    /**
     * Check if timezone is valid
     * @param timezone Timezone string
     * @return true if valid, false otherwise
     */
    public static boolean isValidTimezone(String timezone) {
        if (timezone == null || timezone.trim().isEmpty()) {
            return false;
        }
        
        try {
            ZoneId.of(timezone);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get timezone offset in hours
     * @param timezone Timezone string
     * @return Offset in hours
     */
    public static double getTimezoneOffset(String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZoneOffset offset = zoneId.getRules().getOffset(Instant.now());
            return offset.getTotalSeconds() / 3600.0;
        } catch (Exception e) {
            return 0.0;
        }
    }
}
