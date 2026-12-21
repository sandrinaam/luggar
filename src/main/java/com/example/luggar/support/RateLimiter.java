package com.example.luggar.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {
    private static final int CLEANUP_THRESHOLD = 10_000;

    private static class Bucket {
        double tokens;
        long lastRefill;

        public Bucket(double tokens, long lastRefill) {
            this.tokens = tokens;
            this.lastRefill = lastRefill;
        }
    }

    private final int capacity;
    private final long periodMillis;
    private final double refillPerMilli;
    private final Clock clock;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Autowired
    public RateLimiter(@Value("${luggar.support.rate-limit.capacity:10}") int capacity,
                       @Value("${luggar.support.rate-limit.period-seconds:60}") int periodSeconds){
        this(capacity, periodSeconds, Clock.systemUTC());
    }

    RateLimiter(int capacity, long periodSeconds, Clock clock) {
        this.capacity = capacity;
        this.periodMillis = periodSeconds * 1000L;
        this.refillPerMilli = (double) capacity /periodMillis;
        this.clock = clock;
    }

    public boolean tryAcquire(String key){
        long now = clock.millis();
        removeIdleBucketsIfTooMany(now);

        Bucket bucket = buckets.computeIfAbsent(key, k -> new Bucket(capacity,now));
        synchronized (bucket){
            double refilled = bucket.tokens + (now - bucket.lastRefill) * refillPerMilli;
            bucket.tokens = Math.min(capacity, refilled);
            bucket.lastRefill = now;

            if (bucket.tokens >= 1){
                bucket.tokens -= 1;
                return true;
            }
            return false;
        }
    }

    public int retryAfterSeconds(){
        return (int) Math.ceil(periodMillis /1000.0 / capacity);
    }

    private void removeIdleBucketsIfTooMany(long now){
        if(buckets.size() > CLEANUP_THRESHOLD){
            buckets.entrySet().removeIf(e -> now - e.getValue().lastRefill > periodMillis);
        }
    }
}
