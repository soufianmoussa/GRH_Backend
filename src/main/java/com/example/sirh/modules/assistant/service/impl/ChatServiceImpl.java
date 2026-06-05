package com.example.sirh.modules.assistant.service.impl;

import com.example.sirh.modules.assistant.client.GeminiClient;
import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;
import com.example.sirh.modules.assistant.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final GeminiClient geminiClient;

    @Override
    public ChatResponse reply(ChatRequest request) {
        String username = resolveCurrentUsername();
        // Log metadata only — never the prompt content, to avoid leaking PII into logs.
        log.info("Assistant request from user={} historySize={}",
                username, request.safeHistory().size());

        String reply = geminiClient.generate(request.message(), request.safeHistory());

        log.debug("Assistant replied to user={} ({} chars)", username, reply.length());
        return new ChatResponse(reply, geminiClient.model());
    }

    private String resolveCurrentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymous";
    }
}
