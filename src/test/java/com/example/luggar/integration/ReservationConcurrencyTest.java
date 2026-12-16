package com.example.luggar.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ReservationConcurrencyTest extends IntegrationTestBase {

    private static final int REQUESTS = 8;

    @Test
    @DisplayName("Concurrent requests for the last place - only one succeeds")
    void lastPlaceIsTakenOnce() throws Exception {
        String owner = registerAndLogin("OWNER");
        String client = registerAndLogin("CLIENT");
        long locationId = createLocation(owner, 1);
        LocalDateTime from = tomorrow();
        String body = reservationJson(locationId, from, from.plusHours(3), "\"BAG\"");

        CountDownLatch start = new CountDownLatch(1);
        List<Integer> statuses = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUESTS)) {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < REQUESTS; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return send(post("/api/reservation"), client, body)
                            .andReturn().getResponse().getStatus();
                }));
            }
            start.countDown();

            for (Future<Integer> future : futures) {
                statuses.add(future.get());
            }
        }

        assertEquals(1, statuses.stream().filter(s -> s == 201).count(), statuses.toString());
        assertEquals(REQUESTS - 1, statuses.stream().filter(s -> s == 409).count(), statuses.toString());
    }
}
