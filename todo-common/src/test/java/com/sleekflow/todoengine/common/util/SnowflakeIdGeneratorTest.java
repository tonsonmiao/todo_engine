package com.sleekflow.todoengine.common.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

/**
 * SnowflakeIdGenerator unit tests
 */
class SnowflakeIdGeneratorTest {

    @Test
    @DisplayName("Test unique ID generation")
    void testGenerateId_Unique() {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();
        Set<Long> generatedIds = new HashSet<>();
        int count = 1000;

        // When
        for (int i = 0; i < count; i++) {
            Long id = generator.nextId();
            generatedIds.add(id);
        }

        // Then
        assertEquals(count, generatedIds.size(), "All generated IDs should be unique");
    }

    @Test
    @DisplayName("Test generated ID is not null")
    void testGenerateId_NotNull() {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();

        // When
        Long id = generator.nextId();

        // Then
        assertNotNull(id);
        assertTrue(id > 0, "Generated ID should be greater than 0");
    }

    @Test
    @DisplayName("Test ID generation is incremental")
    void testGenerateId_Incremental() {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();

        // When
        Long id1 = generator.nextId();
        Long id2 = generator.nextId();
        Long id3 = generator.nextId();

        // Then
        assertTrue(id2 > id1, "Second ID should be greater than first ID");
        assertTrue(id3 > id2, "Third ID should be greater than second ID");
    }

    @Test
    @DisplayName("Test concurrent ID generation uniqueness")
    void testGenerateId_Concurrent() throws InterruptedException {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();
        Set<Long> generatedIds = new HashSet<>();
        int threadCount = 10;
        int idsPerThread = 100;
        Thread[] threads = new Thread[threadCount];

        // When
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    synchronized (generatedIds) {
                        generatedIds.add(generator.nextId());
                    }
                }
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Then
        assertEquals(threadCount * idsPerThread, generatedIds.size(), 
                "Generated IDs should be unique in concurrent environment");
    }

    @Test
    @DisplayName("Test ID length reasonableness")
    void testGenerateId_Length() {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();

        // When
        Long id = generator.nextId();

        // Then
        // Snowflake ID is typically a 64-bit long integer
        assertTrue(id > 0, "ID should be greater than 0");
        assertTrue(id < Long.MAX_VALUE, "ID should be less than Long.MAX_VALUE");
    }

    @Test
    @DisplayName("Test performance of multiple ID generation")
    void testGenerateId_Performance() {
        // Given
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator();
        int count = 10000;
        long startTime = System.currentTimeMillis();

        // When
        for (int i = 0; i < count; i++) {
            generator.nextId();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Then
        assertTrue(duration < 1000, "Generating 10000 IDs should complete within 1 second");
        System.out.println("Generated " + count + " IDs in " + duration + "ms");
    }
}