package com.sleekflow.todoengine.common.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * TimezoneUtil unit tests
 */
class TimezoneUtilTest {

    @Test
    @DisplayName("Test get current time - Hong Kong timezone")
    void testGetCurrentTime_HongKong() {
        // Given
        String timezone = "Asia/Hong_Kong";
        
        // When
        LocalDateTime result = TimezoneUtil.getCurrentUserTime(timezone);
        
        // Then
        assertNotNull(result);
        // Verify time is within reasonable range (within 1 hour of current time)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(result.isAfter(now.minusHours(1)));
        assertTrue(result.isBefore(now.plusHours(1)));
    }

    @Test
    @DisplayName("Test get current time - UTC timezone")
    void testGetCurrentTime_UTC() {
        // Given
        String timezone = "UTC";
        
        // When
        LocalDateTime result = TimezoneUtil.getCurrentUserTime(timezone);
        
        // Then
        assertNotNull(result);
        // UTC time should be close to system time
        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));
        assertTrue(result.isAfter(now.minusMinutes(1)));
        assertTrue(result.isBefore(now.plusMinutes(1)));
    }

    @Test
    @DisplayName("Test convert UTC to user timezone")
    void testConvertUtcToUserTimezone() {
        // Given
        Instant utcTime = Instant.parse("2024-12-31T15:30:00Z");
        String userTimezone = "Asia/Hong_Kong";
        
        // When
        LocalDateTime result = TimezoneUtil.convertToUserTimezone(utcTime, userTimezone);
        
        // Then
        assertNotNull(result);
        // Hong Kong time should be UTC+8, so it should be 23:30
        assertEquals(23, result.getHour());
        assertEquals(30, result.getMinute());
        assertEquals(31, result.getDayOfMonth());
        assertEquals(12, result.getMonthValue());
        assertEquals(2024, result.getYear());
    }

    @Test
    @DisplayName("Test convert user timezone to UTC")
    void testConvertUserTimezoneToUtc() {
        // Given
        LocalDateTime userTime = LocalDateTime.of(2024, 12, 31, 23, 30, 0);
        String userTimezone = "Asia/Hong_Kong";
        
        // When
        Instant result = TimezoneUtil.convertToUTC(userTime, userTimezone);
        
        // Then
        assertNotNull(result);
        // Hong Kong time 23:30 converted to UTC should be 15:30
        ZonedDateTime utcTime = result.atZone(ZoneId.of("UTC"));
        assertEquals(15, utcTime.getHour());
        assertEquals(30, utcTime.getMinute());
        assertEquals(31, utcTime.getDayOfMonth());
        assertEquals(12, utcTime.getMonthValue());
        assertEquals(2024, utcTime.getYear());
    }

    @Test
    @DisplayName("Test validate timezone validity - Valid timezone")
    void testIsValidTimezone_Valid() {
        // Given
        String validTimezone = "Asia/Hong_Kong";
        
        // When
        boolean result = TimezoneUtil.isValidTimezone(validTimezone);
        
        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("Test validate timezone validity - Invalid timezone")
    void testIsValidTimezone_Invalid() {
        // Given
        String invalidTimezone = "Invalid/Timezone";
        
        // When
        boolean result = TimezoneUtil.isValidTimezone(invalidTimezone);
        
        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("Test get timezone info")
    void testGetTimezoneInfo() {
        // Given
        String timezone = "Asia/Hong_Kong";
        
        // When
        double offset = TimezoneUtil.getTimezoneOffset(timezone);
        String result = timezone + " (UTC" + (offset >= 0 ? "+" : "") + offset + ")";
        
        // Then
        assertNotNull(result);
        assertTrue(result.contains("Asia/Hong_Kong"));
        assertTrue(result.contains("UTC+8"));
    }

    @Test
    @DisplayName("Test null timezone handling")
    void testNullTimezone() {
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            TimezoneUtil.getCurrentUserTime(null);
        });
        
        assertFalse(TimezoneUtil.isValidTimezone(null));
    }

    @Test
    @DisplayName("Test empty string timezone handling")
    void testEmptyTimezone() {
        // When & Then
        assertThrows(DateTimeException.class, () -> {
            TimezoneUtil.getCurrentUserTime("");
        });
        
        assertFalse(TimezoneUtil.isValidTimezone(""));
    }
}
