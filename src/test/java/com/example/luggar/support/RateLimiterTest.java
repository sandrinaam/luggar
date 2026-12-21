package com.example.luggar.support;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterTest {

    static class MutableClock extends Clock{
        private long millis = 0;

        void advanceSeconds(long s){
            millis += s * 1000;
        }

        @Override
        public java.time.ZoneId getZone(){
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone){
            return this;
        }

        @Override
        public Instant instant(){
            return Instant.ofEpochMilli(millis);
        }
    }

    @Test
    void allowsRequestsUpToCapacityThenBlocks(){
        RateLimiter limiter = new RateLimiter(3, 60, new MutableClock());

        assertThat(limiter.tryAcquire("1.1.1.1")).isTrue();
        assertThat(limiter.tryAcquire("1.1.1.1")).isTrue();
        assertThat(limiter.tryAcquire("1.1.1.1")).isTrue();
        assertThat(limiter.tryAcquire("1.1.1.1")).isFalse();
    }

    @Test
    void limitsEachIpSeparately() {
        RateLimiter limiter = new RateLimiter(1, 60, new MutableClock());

        assertThat(limiter.tryAcquire("1.1.1.1")).isTrue();
        assertThat(limiter.tryAcquire("1.1.1.1")).isFalse();
        assertThat(limiter.tryAcquire("2.2.2.2")).isTrue();
    }

    @Test
    void refillsOverTime() {
        MutableClock clock = new MutableClock();
        RateLimiter limiter = new RateLimiter(2, 60, clock);

        limiter.tryAcquire("1.1.1.1");
        limiter.tryAcquire("1.1.1.1");
        assertThat(limiter.tryAcquire("1.1.1.1")).isFalse();

        clock.advanceSeconds(30); // 30 s = 1 token back (2 tokens per 60 s)
        assertThat(limiter.tryAcquire("1.1.1.1")).isTrue();
        assertThat(limiter.tryAcquire("1.1.1.1")).isFalse();
    }
}
