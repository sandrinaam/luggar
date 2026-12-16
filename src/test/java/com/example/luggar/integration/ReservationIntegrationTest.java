package com.example.luggar.integration;

import com.example.luggar.user.User;
import com.example.luggar.user.UserRepository;
import com.example.luggar.user.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReservationIntegrationTest extends IntegrationTestBase {

    private String owner;
    private String client;
    private long locationId;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws Exception {
        owner = registerAndLogin("OWNER");
        client = registerAndLogin("CLIENT");
        locationId = createLocation(owner, 2);
    }

    private ResultActions reserve(String items) throws Exception {
        return send(post("/api/reservation"), client,
                reservationJson(locationId, tomorrow(), tomorrow().plusHours(3), items));
    }

    private long createReservation() throws Exception {
        return ((Number) read(reserve("\"BAG\"").andExpect(status().isCreated()), "$.reservationId")).longValue();
    }

    private ResultActions action(long id, String action, String token) throws Exception {
        return send(patch("/api/reservation/" + id + "/" + action), token, null);
    }

    @Test
    @DisplayName("New reservation: PENDING with price and fee")
    void create() throws Exception {
        reserve("\"BAG\", \"SUITCASE\"")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationStatus").value("PENDING"))
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.price").value(15.0))
                .andExpect(jsonPath("$.totalPrice").value(16.5))
                .andExpect(jsonPath("$.qrCode").isNotEmpty());
    }

    @Test
    @DisplayName("No available space -> 409")
    void capacityExceeded() throws Exception {
        reserve("\"BAG\", \"BAG\"").andExpect(status().isCreated());

        reserve("\"BAG\"").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Canceled reservation, frees a space")
    void cancelFreesSpace() throws Exception {
        ResultActions full = reserve("\"BAG\", \"BAG\"").andExpect(status().isCreated());
        long id = ((Number) read(full, "$.reservationId")).longValue();

        action(id, "cancel", client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("CANCELLED"));

        reserve("\"BAG\"").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("End before start -> 400")
    void endBeforeStart() throws Exception {
        send(post("/api/reservation"), client,
                reservationJson(locationId, tomorrow(), tomorrow().minusHours(1), "\"BAG\""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Beginning in the past -> 400")
    void startInThePast() throws Exception {
        send(post("/api/reservation"), client,
                reservationJson(locationId, tomorrow().minusDays(3), tomorrow(), "\"BAG\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.startTime").exists());
    }

    @Test
    @DisplayName("Full cycle: payment, check-in, complete")
    void fullLifecycle() throws Exception {
        LocalDateTime soon = LocalDateTime.now().plusMinutes(5);
        ResultActions created = send(post("/api/reservation"), client,
                reservationJson(locationId, soon, soon.plusHours(3), "\"BAG\""))
                .andExpect(status().isCreated());
        long id = ((Number) read(created, "$.reservationId")).longValue();

        action(id, "pay", client).andExpect(jsonPath("$.paymentStatus").value("PAID"));
        action(id, "check-in", owner).andExpect(jsonPath("$.reservationStatus").value("ACTIVE"));
        action(id, "complete", owner).andExpect(jsonPath("$.reservationStatus").value("COMPLETED"));
        action(id, "cancel", client).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Wrong action order -> 409")
    void invalidTransitions() throws Exception {
        long id = createReservation();

        action(id, "check-in", owner).andExpect(status().isConflict());
        action(id, "complete", owner).andExpect(status().isConflict());
        action(id, "pay", client).andExpect(status().isOk());
        action(id, "pay", client).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("No access if user/owner doesn't own the reservation")
    void strangersAreRejected() throws Exception {
        long id = createReservation();
        String otherClient = registerAndLogin("CLIENT");
        String otherOwner = registerAndLogin("OWNER");

        send(get("/api/reservation/" + id), otherClient, null).andExpect(status().isForbidden());
        action(id, "pay", otherClient).andExpect(status().isForbidden());
        action(id, "check-in", otherOwner).andExpect(status().isForbidden());
        action(id, "check-in", client).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Client gets QR as PNG")
    void qrImage() throws Exception {
        long id = createReservation();

        send(get("/api/reservation/" + id + "/qr-image"), client, null)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("Availability shows the remaining space")
    void availability() throws Exception {
        reserve("\"BAG\"").andExpect(status().isCreated());

        send(get("/api/location/" + locationId + "/availability")
                .param("from", tomorrow().toString())
                .param("to", tomorrow().plusHours(3).toString()), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(2))
                .andExpect(jsonPath("$.freeSpace").value(1));
    }

    @Test
    @DisplayName("Check-in too early -> 409")
    void checkInTooEarly() throws Exception {
        long id = createReservation();
        action(id, "pay", client).andExpect(status().isOk());

        action(id, "check-in", owner).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Admin sees all reservations and QR codes")
    void adminSeesEverything() throws Exception {
        long id = createReservation();

        String email = uniqueEmail();
        send(post("/api/user"), null, userJson(email, "CLIENT")).andExpect(status().isCreated());
        User user = userRepository.findByEmail(email).orElseThrow();
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        String admin = read(login(email, PASSWORD), "$.token");

        send(get("/api/reservation"), admin, null).andExpect(status().isOk());
        send(get("/api/reservation/" + id + "/qr-image"), admin, null).andExpect(status().isOk());
        send(get("/api/reservation"), client, null).andExpect(status().isForbidden());
    }
}
