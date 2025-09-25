package com.sleekflow.todoengine.common.util;

import org.springframework.stereotype.Component;

/**
 * Snowflake ID Generator
 * 
 * Snowflake ID structure:
 * 1 bit (sign bit) + 41 bits (timestamp) + 10 bits (machine ID) + 12 bits (sequence)
 * Total: 64 bits
 * 
 * This implementation supports up to 1024 machines and 4096 IDs per millisecond per machine
 */
@Component
public class SnowflakeIdGenerator {
    
    // Start timestamp (2020-01-01 00:00:00 UTC)
    private static final long START_TIMESTAMP = 1577836800000L;
    
    // Machine ID bits (10 bits)
    private static final long MACHINE_ID_BITS = 10L;
    
    // Sequence bits (12 bits)
    private static final long SEQUENCE_BITS = 12L;
    
    // Maximum values
    private static final long MAX_MACHINE_ID = ~(-1L << MACHINE_ID_BITS);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);
    
    // Bit shifts
    private static final long MACHINE_ID_SHIFT = SEQUENCE_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + MACHINE_ID_BITS;
    
    private final long machineId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;
    
    /**
     * Constructor with machine ID
     * @param machineId Machine ID (0-1023)
     */
    public SnowflakeIdGenerator(long machineId) {
        if (machineId > MAX_MACHINE_ID || machineId < 0) {
            throw new IllegalArgumentException("Machine ID must be between 0 and " + MAX_MACHINE_ID);
        }
        this.machineId = machineId;
    }
    
    /**
     * Default constructor using system property or environment variable
     */
    public SnowflakeIdGenerator() {
        String machineIdStr = System.getProperty("snowflake.machine.id", 
                                                System.getenv("SNOWFLAKE_MACHINE_ID"));
        long id = 0L;
        if (machineIdStr != null) {
            try {
                id = Long.parseLong(machineIdStr);
            } catch (NumberFormatException e) {
                // Use default value 0
            }
        }
        this.machineId = id;
    }
    
    /**
     * Generate next snowflake ID
     * @return Snowflake ID
     */
    public synchronized long nextId() {
        long currentTimestamp = getCurrentTimestamp();
        
        if (currentTimestamp < lastTimestamp) {
            throw new RuntimeException("Clock moved backwards. Refusing to generate id for " + 
                                     (lastTimestamp - currentTimestamp) + " milliseconds");
        }
        
        if (currentTimestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0L) {
                currentTimestamp = getNextTimestamp();
            }
        } else {
            sequence = 0L;
        }
        
        lastTimestamp = currentTimestamp;
        
        return ((currentTimestamp - START_TIMESTAMP) << TIMESTAMP_SHIFT) |
               (machineId << MACHINE_ID_SHIFT) |
               sequence;
    }
    
    /**
     * Get current timestamp in milliseconds
     * @return Current timestamp
     */
    private long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }
    
    /**
     * Get next timestamp until it's different from last timestamp
     * @return Next timestamp
     */
    private long getNextTimestamp() {
        long timestamp = getCurrentTimestamp();
        while (timestamp <= lastTimestamp) {
            timestamp = getCurrentTimestamp();
        }
        return timestamp;
    }
    
    /**
     * Parse snowflake ID to get timestamp
     * @param id Snowflake ID
     * @return Timestamp
     */
    public static long getTimestamp(long id) {
        return (id >> TIMESTAMP_SHIFT) + START_TIMESTAMP;
    }
    
    /**
     * Parse snowflake ID to get machine ID
     * @param id Snowflake ID
     * @return Machine ID
     */
    public static long getMachineId(long id) {
        return (id >> MACHINE_ID_SHIFT) & MAX_MACHINE_ID;
    }
    
    /**
     * Parse snowflake ID to get sequence
     * @param id Snowflake ID
     * @return Sequence
     */
    public static long getSequence(long id) {
        return id & MAX_SEQUENCE;
    }
}
