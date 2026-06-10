package com.example.sirh.modules.assistant.service.impl;

import com.example.sirh.modules.assistant.client.GeminiClient;
import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;
import com.example.sirh.modules.assistant.service.AssistantPromptBuilder;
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
    private final AssistantPromptBuilder promptBuilder;

    @Override
    public ChatResponse reply(ChatRequest request) {
        String username = resolveCurrentUsername();

        // Ground the assistant in the live navigation context (role re-derived from
        // the JWT inside the builder — the client's claimed role is only a hint).
        String dynamicContext = promptBuilder.build(request.context());

        // Log metadata only — never the prompt content, to avoid leaking PII into logs.
        log.info("Assistant request from user={} historySize={} screensInContext={}",
                username, request.safeHistory().size(),
                request.context() == null ? 0 : request.context().safeAccessibleScreens().size());

        String reply = geminiClient.generate(request.message(), request.safeHistory(), dynamicContext);

        log.debug("Assistant replied to user={} ({} chars)", username, reply.length());
        return new ChatResponse(reply, geminiClient.model());
    }

    private String resolveCurrentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymous";
    }
}
