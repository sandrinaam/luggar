package com.example.luggar.integration;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class IntegrationTestBase {

    protected static final String PASSWORD = "password123";

    @Autowired
    protected MockMvc mockMvc;

    protected static String uniqueEmail() {
        return UUID.randomUUID() + "@test.bg";
    }

    protected static String userJson(String email, String role) {
        return """
                {"firstName":"Test","lastName":"User","email":"%s","password":"%s","role":"%s"}
                """.formatted(email, PASSWORD, role);
    }

    protected ResultActions send(MockHttpServletRequestBuilder request, String token, String body) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mockMvc.perform(request);
    }

    protected static <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }

    protected ResultActions login(String email, String password) throws Exception {
        return send(post("/api/auth/login"), null,
                "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
    }

    protected String registerAndLogin(String role) throws Exception {
        String email = uniqueEmail();
        send(post("/api/user"), null, userJson(email, role)).andExpect(status().isCreated());
        return read(login(email, PASSWORD).andExpect(status().isOk()), "$.token");
    }

    protected long createLocation(String ownerToken, int capacity) throws Exception {
        ResultActions result = send(post("/api/location"), ownerToken, """
                {"name":"Gergana","address":"Sofia","capacity":%d,"basePrice":10.00}
                """.formatted(capacity)).andExpect(status().isCreated());
        return ((Number) read(result, "$.storageId")).longValue();
    }

    protected static LocalDateTime tomorrow() {
        return LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS);
    }

    protected static String reservationJson(long locationId, LocalDateTime from, LocalDateTime to, String items) {
        return """
                {"storageLocationId":%d,"startTime":"%s","endTime":"%s","items":[%s]}
                """.formatted(locationId, from, to, items);
    }
}
