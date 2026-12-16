package com.example.luggar.support;

import com.example.luggar.support.dto.SupportRequest;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SupportServiceTest {

    @Test
    void returnsModelReply(){
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(chatClient.prompt().user("Hi").call().content()).thenReturn("Hello!");

        var response = new SupportService(chatClient).execute(new SupportRequest("Hi"));

        assertThat(response.getBody().reply()).isEqualTo("Hello!");
    }
}
