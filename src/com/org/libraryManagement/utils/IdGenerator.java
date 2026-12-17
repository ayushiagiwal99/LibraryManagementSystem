package com.org.libraryManagement.utils;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static IdGenerator instance;
    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    public static IdGenerator getInstance() {
        if (instance == null) {
            synchronized (IdGenerator.class) {
                if (instance == null) {
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    public String nextId(String prefix) {
        String cleanPrefix = normalizePrefix(prefix);
        int nextNumber = counters
                .computeIfAbsent(cleanPrefix, key -> new AtomicInteger(0))
                .incrementAndGet();
        return String.format("%s-%04d", cleanPrefix, nextNumber);
    }

    private String normalizePrefix(String prefix) {
        Objects.requireNonNull(prefix, "ID prefix must not be null");
        String cleaned = prefix.trim().toUpperCase();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("ID prefix must not be blank");
        }
        return cleaned;
    }
}
