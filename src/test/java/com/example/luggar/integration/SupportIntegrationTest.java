package com.example.luggar.integration;

import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SupportIntegrationTest extends IntegrationTestBase {

    @MockitoBean(answers = Answers.RETURNS_DEEP_STUBS)
    private ChatClient chatClient;

    @Test
    void guestGetsModelReply() throws Exception {
        when(chatClient.prompt().user(anyString()).advisors(any(Consumer.class))
                .toolContext(anyMap()).call().content())
                .thenReturn("Hello from Luggar!");

        send(post("/api/support/chat"), null, "{\"message\":\"Hi\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Hello from Luggar!"))
                .andExpect(jsonPath("$.conversationId").isNotEmpty());
    }

    @Test
    void returns503WhenModelIsDown() throws Exception {
        when(chatClient.prompt().user(anyString()).advisors(any(Consumer.class))
                .toolContext(anyMap()).call().content())
                .thenThrow(new RuntimeException("Connection refused"));

        send(post("/api/support/chat"), null, "{\"message\":\"Hi\"}")
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value(
                        "The support assistant is temporarily unavailable. Please try again later."));
    }

    @Test
    void rejectsBlankMessage() throws Exception {
        send(post("/api/support/chat"), null, "{\"message\":\"\"}")
                .andExpect(status().isBadRequest());
    }
}