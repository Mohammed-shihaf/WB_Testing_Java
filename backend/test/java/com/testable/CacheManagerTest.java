package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;

class CacheManagerTest {

    private final CacheManager cache = new CacheManager();

    @Test
    void getNullKey() {
        assertNull(cache.get(null));
    }

    @Test
    void getMiss() {
        assertNull(cache.get("nope"));
    }

    @Test
    void getExpired() {
        cache.put("k", "v", Instant.now().minus(1, ChronoUnit.HOURS));
        assertNull(cache.get("k"));
    }

    @Test
    void getHit() {
        cache.put("k", "v", Instant.now().plus(1, ChronoUnit.HOURS));
        assertEquals("v", cache.get("k"));
    }

    @Test
    void evictLruAndTtlAndDefault() {
        cache.put("a", "1", Instant.now().plus(1, ChronoUnit.HOURS));
        cache.put("b", "2", Instant.now().plus(1, ChronoUnit.HOURS));
        assertEquals("evicted:a", cache.evict("LRU"));

        cache.put("old", "x", Instant.now().minus(1, ChronoUnit.MINUTES));
        assertEquals("ttl_sweep", cache.evict("TTL"));

        assertEquals("unknown_strategy", cache.evict("CUSTOM"));
    }
}
