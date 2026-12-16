package com.example.luggar.support;

import com.example.luggar.common.Command;
import com.example.luggar.support.dto.SupportRequest;
import com.example.luggar.support.dto.SupportResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class SupportService implements Command<SupportRequest, SupportResponse> {

    private final ChatClient chatClient;

    public SupportService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public ResponseEntity<SupportResponse> execute(SupportRequest request) {
        String reply = chatClient.prompt().user(request.message()).call().content();
        return ResponseEntity.ok(new SupportResponse(reply));
    }
}