package com.testable;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class CacheManager {

    static final class Entry {
        final String value;
        final Instant expiresAt;

        Entry(String value, Instant expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    private final Map<String, Entry> backing = new LinkedHashMap<>();
    private String lastEvictStrategy;

    public void put(String key, String value, Instant expiresAt) {
        backing.put(key, new Entry(value, expiresAt));
    }

    public String get(String key) {
        if (key == null) {
            return null;
        }
        Entry e = backing.get(key);
        if (e == null) {
            return null;
        }
        if (Instant.now().isAfter(e.expiresAt)) {
            backing.remove(key);
            return null;
        }
        return e.value;
    }

    public String evict(String strategy) {
        lastEvictStrategy = strategy;
        return switch (strategy) {
            case "LRU" -> {
                if (!backing.isEmpty()) {
                    String first = backing.keySet().iterator().next();
                    backing.remove(first);
                    yield "evicted:" + first;
                }
                yield "noop";
            }
            case "LFU" -> "lfu";
            case "FIFO" -> "fifo";
            case "TTL" -> {
                backing.entrySet().removeIf(en -> Instant.now().isAfter(en.getValue().expiresAt));
                yield "ttl_sweep";
            }
            default -> "unknown_strategy";
        };
    }

    public String getLastEvictStrategy() {
        return lastEvictStrategy;
    }
}
