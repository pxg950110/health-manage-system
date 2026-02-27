package com.health.common.trace;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 雪花算法ID生成器测试
 */
class SnowflakeIdGeneratorTest {

    @Test
    void testSingletonInstance() {
        SnowflakeIdGenerator instance1 = SnowflakeIdGenerator.getInstance();
        SnowflakeIdGenerator instance2 = SnowflakeIdGenerator.getInstance();
        
        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }

    @Test
    void testNextId() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        long id1 = generator.nextId();
        long id2 = generator.nextId();
        
        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertNotEquals(id1, id2);
        assertTrue(id2 > id1);
    }

    @Test
    void testNextIdHex() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        String hex1 = generator.nextIdHex();
        String hex2 = generator.nextIdHex();
        
        assertNotNull(hex1);
        assertNotNull(hex2);
        assertTrue(hex1.length() > 0);
        assertNotEquals(hex1, hex2);
    }

    @Test
    void testNextTraceId() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        String traceId1 = generator.nextTraceId();
        String traceId2 = generator.nextTraceId();
        
        assertNotNull(traceId1);
        assertTrue(traceId1.startsWith("trace-"));
        assertNotEquals(traceId1, traceId2);
    }

    @Test
    void testNextTraceId32() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        String traceId = generator.nextTraceId32();
        
        assertNotNull(traceId);
        assertEquals(16, traceId.length());
        assertTrue(traceId.matches("[0-9a-f]+"));
    }

    @Test
    void testUniqueness() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        Set<Long> ids = new HashSet<>();
        
        int count = 10000;
        for (int i = 0; i < count; i++) {
            long id = generator.nextId();
            assertFalse(ids.contains(id), "Duplicate ID found: " + id);
            ids.add(id);
        }
        
        assertEquals(count, ids.size());
    }

    @Test
    void testConcurrency() throws InterruptedException {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        Set<Long> ids = new HashSet<>();
        
        int threadCount = 10;
        int idsPerThread = 1000;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < idsPerThread; j++) {
                        long id = generator.nextId();
                        synchronized (ids) {
                            ids.add(id);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        
        int expectedCount = threadCount * idsPerThread;
        assertEquals(expectedCount, ids.size(), 
            String.format("Expected %d unique IDs, but got %d", expectedCount, ids.size()));
    }

    @Test
    void testParseTimestamp() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        long before = System.currentTimeMillis();
        long id = generator.nextId();
        long after = System.currentTimeMillis();
        
        long parsedTimestamp = SnowflakeIdGenerator.parseTimestamp(id);
        
        assertTrue(parsedTimestamp >= before);
        assertTrue(parsedTimestamp <= after);
    }

    @Test
    void testParseDatacenterId() {
        long datacenterId = 3;
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance(1, datacenterId);
        
        long id = generator.nextId();
        long parsedDatacenterId = SnowflakeIdGenerator.parseDatacenterId(id);
        
        assertEquals(datacenterId, parsedDatacenterId);
    }

    @Test
    void testParseWorkerId() {
        long workerId = 5;
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance(workerId, 1);
        
        long id = generator.nextId();
        long parsedWorkerId = SnowflakeIdGenerator.parseWorkerId(id);
        
        assertEquals(workerId, parsedWorkerId);
    }

    @Test
    void testParseSequence() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        long id = generator.nextId();
        long sequence = SnowflakeIdGenerator.parseSequence(id);
        
        assertTrue(sequence >= 0);
        assertTrue(sequence < 4096); // 12位最大值
    }

    @Test
    void testParseId() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        
        long id = generator.nextId();
        String info = SnowflakeIdGenerator.parseId(id);
        
        assertNotNull(info);
        assertTrue(info.contains("ID:"));
        assertTrue(info.contains("Timestamp:"));
        assertTrue(info.contains("Datacenter:"));
        assertTrue(info.contains("Worker:"));
        assertTrue(info.contains("Sequence:"));
        
        System.out.println(info);
    }

    @Test
    void testPerformance() {
        SnowflakeIdGenerator generator = SnowflakeIdGenerator.getInstance();
        int count = 100000;
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < count; i++) {
            generator.nextId();
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        double idsPerMs = count / (double) duration;
        
        System.out.printf("Generated %d IDs in %d ms (%.2f IDs/ms)%n", 
                         count, duration, idsPerMs);
        
        // 应该每毫秒至少生成1000个ID
        assertTrue(idsPerMs > 1000, "Performance too slow: " + idsPerMs + " IDs/ms");
    }

    @Test
    void testInvalidWorkerId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new SnowflakeIdGenerator(-1, 1);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new SnowflakeIdGenerator(32, 1);
        });
    }

    @Test
    void testInvalidDatacenterId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new SnowflakeIdGenerator(1, -1);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new SnowflakeIdGenerator(1, 32);
        });
    }
}
