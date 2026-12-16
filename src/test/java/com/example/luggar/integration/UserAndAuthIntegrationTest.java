package com.example.luggar.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserAndAuthIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Registration turns 201 without password")
    void register() throws Exception {
        send(post("/api/user"), null, userJson(uniqueEmail(), "CLIENT"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CLIENT"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("Email already exists -> 409")
    void duplicateEmail() throws Exception {
        String body = userJson(uniqueEmail(), "CLIENT");
        send(post("/api/user"), null, body).andExpect(status().isCreated());

        send(post("/api/user"), null, body).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Register as  ADMIN -> 403")
    void registerAsAdmin() throws Exception {
        send(post("/api/user"), null, userJson(uniqueEmail(), "ADMIN")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Invalid data -> 400 with error in field")
    void invalidData() throws Exception {
        send(post("/api/user"), null, userJson("not-an-email", "CLIENT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").exists());
    }

    @Test
    @DisplayName("Wrong password -> 401")
    void wrongPassword() throws Exception {
        String email = uniqueEmail();
        send(post("/api/user"), null, userJson(email, "CLIENT")).andExpect(status().isCreated());

        login(email, "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Without token or with invalid token -> 401")
    void missingOrInvalidToken() throws Exception {
        send(get("/api/user/me"), null, null).andExpect(status().isUnauthorized());
        send(get("/api/user/me"), "invalid.token.value", null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Client doesn't have access to list with users")
    void clientCannotListUsers() throws Exception {
        send(get("/api/user"), registerAndLogin("CLIENT"), null).andExpect(status().isForbidden());
    }
}
