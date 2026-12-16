package com.example.luggar.support;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class SupportConfig {

    @Bean
    public ChatClient supportChatClient(
            ChatClient.Builder builder,
            @Value("classpath:prompts/support-system.txt") Resource systemPrompt){
        return builder.defaultSystem(systemPrompt).build();
    }
}
