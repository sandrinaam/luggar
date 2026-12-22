package com.example.luggar.support;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "luggar.support")
public record SupportProperties(
        @Valid @DefaultValue RateLimit rateLimit,
        @DefaultValue("10") @Positive int memoryMessages,
        @DefaultValue("30m") Duration memoryTtl,
        @DefaultValue("1000") @Positive int maxConversations) {

    public record RateLimit(
            @DefaultValue("10") @Positive int capacity,
            @DefaultValue("60") @Positive long periodSeconds) {
    }
}