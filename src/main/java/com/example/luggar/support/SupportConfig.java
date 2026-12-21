package com.example.luggar.support;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class SupportConfig {

    @Bean
    public ChatMemory supportChatMemory(){
        return MessageWindowChatMemory.builder().maxMessages(10).build();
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
