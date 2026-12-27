package com.oota.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Slows down password guessing: five failures lock that email and address pair for five minutes. */
@Component
public class LoginAttempts {
    private static final int LIMIT = 5;
    private static final Duration LOCK = Duration.ofMinutes(5);

    private record Entry(int failures, Instant last) { }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    public void check(String key) {
        entries.values().removeIf(e -> e.last().plus(LOCK).isBefore(Instant.now()));
        Entry entry = entries.get(key);
        if (entry != null && entry.failures() >= LIMIT) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed attempts. Try again in five minutes.");
        }
    }

    public void failed(String key) {
        entries.merge(key, new Entry(1, Instant.now()), (old, one) -> new Entry(old.failures() + 1, one.last()));
    }

    public void clear() { entries.clear(); }

    public void succeeded(String key) { entries.remove(key); }
}
