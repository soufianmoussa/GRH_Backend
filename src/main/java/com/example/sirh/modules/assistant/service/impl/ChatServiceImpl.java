package com.example.sirh.modules.assistant.service.impl;

import com.example.sirh.modules.assistant.client.GeminiClient;
import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;
import com.example.sirh.modules.assistant.service.AssistantPromptBuilder;
import com.example.sirh.modules.assistant.service.ChatService;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.OnboardingAssistantContextDto;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final GeminiClient geminiClient;
    private final AssistantPromptBuilder promptBuilder;
    private final OnboardingService onboardingService;

    @Override
    public ChatResponse reply(ChatRequest request, User currentUser) {
        String username = resolveCurrentUsername();

        // Onboarding copilot mode: enrich the prompt with the connected agent's own onboarding
        // state — but only for a real AGENT (role re-checked from the JWT). The client's
        // onboardingMode flag is a hint; the data is loaded server-side, scoped to this agent.
        OnboardingAssistantContextDto onboarding = null;
        boolean onboardingMode = request.context() != null && request.context().isOnboardingMode();
        if (onboardingMode && currentUser != null && hasAgentRole()) {
            try {
                onboarding = onboardingService.describeForAssistant(currentUser);
            } catch (RuntimeException ex) {
                // No agent / no onboarding process: fall back to the generic assistant.
                log.warn("Onboarding context unavailable for assistant (user={}): {}", username, ex.getMessage());
            }
        }

        // Ground the assistant in the live navigation context (role re-derived from
        // the JWT inside the builder — the client's claimed role is only a hint).
        String dynamicContext = promptBuilder.build(request.context(), onboarding);

        // Log metadata only — never the prompt content, to avoid leaking PII into logs.
        log.info("Assistant request from user={} historySize={} screensInContext={} onboardingMode={}",
                username, request.safeHistory().size(),
                request.context() == null ? 0 : request.context().safeAccessibleScreens().size(),
                onboarding != null);

        String reply = geminiClient.generate(request.message(), request.safeHistory(), dynamicContext);

        log.debug("Assistant replied to user={} ({} chars)", username, reply.length());
        return new ChatResponse(reply, geminiClient.model());
    }

    private String resolveCurrentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymous";
    }

    /** True when the JWT carries the AGENT authority (with or without the {@code ROLE_} prefix). */
    private boolean hasAgentRole() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .anyMatch("AGENT"::equalsIgnoreCase);
    }
}
