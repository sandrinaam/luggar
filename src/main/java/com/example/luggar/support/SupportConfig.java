package com.example.luggar.support;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(SupportProperties.class)
public class SupportConfig {

    @Bean
    public ChatMemoryRepository supportChatMemoryRepository(SupportProperties properties) {
        return new ExpiringChatMemoryRepository(
                properties.memoryTtl(), properties.maxConversations(), Clock.systemUTC());
    }

    @Bean
    public ChatMemory supportChatMemory(ChatMemoryRepository repository, SupportProperties properties) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(properties.memoryMessages())
                .build();
    }

    @Bean
    public ChatClient supportChatClient(
            ChatClient.Builder builder,
            ChatMemory chatMemory,
            SupportTools supportTools,
            @Value("classpath:prompts/support-system.txt") Resource systemPrompt){
        return builder
                .defaultSystem(systemPrompt)
                .defaultTools(supportTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
