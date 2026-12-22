package com.example.luggar.support;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SupportPropertiesTest {

    @EnableConfigurationProperties(SupportProperties.class)
    static class TestConfig {}

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(TestConfig.class);

    @Test
    void usesDefaultsWhenNothingIsConfigured() {
        runner.run(context -> {
            SupportProperties props = context.getBean(SupportProperties.class);
            assertThat(props.rateLimit().capacity()).isEqualTo(10);
            assertThat(props.rateLimit().periodSeconds()).isEqualTo(60);
            assertThat(props.memoryMessages()).isEqualTo(10);
            assertThat(props.memoryTtl()).isEqualTo(java.time.Duration.ofMinutes(30));
            assertThat(props.maxConversations()).isEqualTo(1000);
        });
    }

    @Test
    void bindsConfiguredValues() {
        runner.withPropertyValues(
                        "luggar.support.rate-limit.capacity=3",
                        "luggar.support.rate-limit.period-seconds=30",
                        "luggar.support.memory-messages=6")
                .run(context -> {
                    SupportProperties props = context.getBean(SupportProperties.class);
                    assertThat(props.rateLimit().capacity()).isEqualTo(3);
                    assertThat(props.rateLimit().periodSeconds()).isEqualTo(30);
                    assertThat(props.memoryMessages()).isEqualTo(6);
                });
    }

    @Test
    void failsToStartWhenCapacityIsNotPositive() {
        runner.withPropertyValues("luggar.support.rate-limit.capacity=0")
                .run(context -> assertThat(context).hasFailed());
    }
}