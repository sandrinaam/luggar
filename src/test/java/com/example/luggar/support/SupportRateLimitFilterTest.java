package com.example.luggar.support;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class SupportRateLimitFilterTest {

    // fixed clock: no time passes, so no tokens are refilled
    private final RateLimiter limiter = new RateLimiter(2, 60,
            Clock.fixed(Instant.parse("2026-12-22T10:00:00Z"), ZoneOffset.UTC));
    private final SupportRateLimitFilter filter = new SupportRateLimitFilter(limiter);

    private MockHttpServletResponse call(String method, String uri, String ip) throws Exception {
        var request = new MockHttpServletRequest(method, uri);
        request.setRemoteAddr(ip);
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void allowsRequestsUnderTheLimit() throws Exception {
        assertThat(call("POST", "/api/support/chat", "1.1.1.1").getStatus()).isEqualTo(200);
        assertThat(call("POST", "/api/support/chat", "1.1.1.1").getStatus()).isEqualTo(200);
    }

    @Test
    void returns429WithRetryAfterWhenLimitIsExceeded() throws Exception {
        call("POST", "/api/support/chat", "1.1.1.1");
        call("POST", "/api/support/chat", "1.1.1.1");

        var response = call("POST", "/api/support/chat", "1.1.1.1");

        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader("Retry-After")).isNotBlank();
        assertThat(response.getContentAsString()).contains("\"error\"");
    }

    @Test
    void limitsEachIpSeparately() throws Exception {
        call("POST", "/api/support/chat", "1.1.1.1");
        call("POST", "/api/support/chat", "1.1.1.1");

        assertThat(call("POST", "/api/support/chat", "2.2.2.2").getStatus()).isEqualTo(200);
    }

    @Test
    void doesNotLimitOtherEndpoints() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertThat(call("GET", "/api/location", "1.1.1.1").getStatus()).isEqualTo(200);
        }
    }
}