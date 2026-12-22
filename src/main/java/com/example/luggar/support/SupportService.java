package com.example.luggar.support;

import com.example.luggar.common.Command;
import com.example.luggar.security.CurrentUser;
import com.example.luggar.support.dto.SupportRequest;
import com.example.luggar.support.dto.SupportResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class SupportService implements Command<SupportRequest, SupportResponse> {

    private final ChatClient chatClient;
    private final CurrentUser currentUser;

    public SupportService(ChatClient chatClient, CurrentUser currentUser) {
        this.chatClient = chatClient;
        this.currentUser = currentUser;
    }

    @Override
    public ResponseEntity<SupportResponse> execute(SupportRequest request) {
        String conversationId = request.conversationId() != null
                ? request.conversationId()
                : UUID.randomUUID().toString();


        Map<String, Object> toolContext = currentUser.findId()
                .<Map<String, Object>>map(id -> Map.of("userId", id))
                .orElse(Map.of());

        String reply = chatClient.prompt()
                .user(request.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolContext(toolContext)
                .call()
                .content();

        return ResponseEntity.ok(new SupportResponse(reply, conversationId));
    }
}