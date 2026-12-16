package com.example.luggar.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StorageLocationIntegrationTest extends IntegrationTestBase {

    private static final String UPDATE = """
            {"name":"New name","address":"Plovdiv","capacity":99,"basePrice":12.00}
            """;

    @Test
    @DisplayName("The location can be seen without logging in in your profile")
    void publicRead() throws Exception {
        long id = createLocation(registerAndLogin("OWNER"), 5);

        send(get("/api/location/" + id), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(5));
    }

    @Test
    @DisplayName("Client doesn't have access to create location")
    void clientCannotCreate() throws Exception {
        send(post("/api/location"), registerAndLogin("CLIENT"), """
                {"name":"Gergana","address":"Sofia","capacity":5,"basePrice":10.00}
                """).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Capacity is 0 -> 400")
    void zeroCapacity() throws Exception {
        send(post("/api/location"), registerAndLogin("OWNER"), """
                {"name":"Gergana","address":"Sofia","capacity":0,"basePrice":10.00}
                """).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Capacity doesn't change by editing")
    void capacityIsImmutable() throws Exception {
        String owner = registerAndLogin("OWNER");
        long id = createLocation(owner, 5);

        send(put("/api/location/" + id), owner, UPDATE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New name"))
                .andExpect(jsonPath("$.capacity").value(5));
    }

    @Test
    @DisplayName("Another owner doesn't have access to deleting and editing locations")
    void otherOwnerIsRejected() throws Exception {
        long id = createLocation(registerAndLogin("OWNER"), 5);
        String other = registerAndLogin("OWNER");

        send(put("/api/location/" + id), other, UPDATE).andExpect(status().isForbidden());
        send(delete("/api/location/" + id), other, null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Non-existing location -> 404")
    void notFound() throws Exception {
        send(get("/api/location/999999999"), null, null).andExpect(status().isNotFound());
    }
}
