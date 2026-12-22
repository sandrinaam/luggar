package com.example.luggar.support;

import com.example.luggar.common.exception.SupportUnavailableException;
import com.example.luggar.security.CurrentUser;
import com.example.luggar.support.dto.SupportRequest;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupportServiceTest {

    private ChatClient mockClient() {
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(chatClient.prompt().user(anyString()).advisors(any(Consumer.class))
                .toolContext(anyMap()).call().content())
                .thenReturn("Hello!");
        return chatClient;
    }

    @Test
    void returnsModelReplyAndNewConversationId() {
        var response = new SupportService(mockClient(), mock(CurrentUser.class))
                .execute(new SupportRequest("Hi", null));

        assertThat(response.getBody().reply()).isEqualTo("Hello!");
        assertThat(response.getBody().conversationId()).isNotBlank();
    }

    @Test
    void keepsTheGivenConversationId() {
        String id = "3f2b8c1e-5d4a-4b7e-9c1a-0e6f2a7d8b90";

        var response = new SupportService(mockClient(), mock(CurrentUser.class))
                .execute(new SupportRequest("Hi", id));

        assertThat(response.getBody().conversationId()).isEqualTo(id);
    }


    @Test
    void throwsSupportUnavailableWhenModelFails() {
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(chatClient.prompt().user(anyString()).advisors(any(Consumer.class))
                .toolContext(anyMap()).call().content())
                .thenThrow(new RuntimeException("Connection refused"));

        var service = new SupportService(chatClient, mock(CurrentUser.class));

        assertThatThrownBy(() -> service.execute(new SupportRequest("Hi", null)))
                .isInstanceOf(SupportUnavailableException.class);
    }
}
