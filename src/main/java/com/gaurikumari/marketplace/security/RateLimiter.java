package com.gaurikumari.marketplace.security;

import com.gaurikumari.marketplace.exception.TooManyRequestsException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class RateLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private static final class Bucket {
        final Deque<Long> hits = new ArrayDeque<>();
        volatile long windowMs;
    }

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void check(String key, int maxRequests, Duration window) {
        long now = System.currentTimeMillis();
        long windowMs = window.toMillis();

        Bucket bucket = buckets.computeIfAbsent(key, k -> new Bucket());
        synchronized (bucket) {
            bucket.windowMs = windowMs;
            while (!bucket.hits.isEmpty() && now - bucket.hits.peekFirst() >= windowMs) {
                bucket.hits.pollFirst();
            }
            if (bucket.hits.size() >= maxRequests) {
                long waitMs = windowMs - (now - bucket.hits.peekFirst());
                throw new TooManyRequestsException(Math.max(1, (waitMs + 999) / 1000));
            }
            bucket.hits.addLast(now);
        }

        if (buckets.size() > CLEANUP_THRESHOLD) {
            cleanup(now);
        }
    }

    // Drop buckets whose newest hit is already older than their window
    private void cleanup(long now) {
        buckets.entrySet().removeIf(entry -> {
            Bucket bucket = entry.getValue();
            synchronized (bucket) {
                return bucket.hits.isEmpty() || now - bucket.hits.peekLast() >= bucket.windowMs;
            }
        });
    }

}