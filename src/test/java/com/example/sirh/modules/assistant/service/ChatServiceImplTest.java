package com.example.sirh.modules.assistant.service;

import com.example.sirh.modules.assistant.client.GeminiClient;
import com.example.sirh.modules.assistant.dto.AssistantContextDto;
import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.service.impl.ChatServiceImpl;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    @Mock private GeminiClient geminiClient;
    @Mock private AssistantPromptBuilder promptBuilder;
    @Mock private OnboardingService onboardingService;

    @InjectMocks
    private ChatServiceImpl chatService;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateWithRole(String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                "user", "n/a", List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private ChatRequest onboardingModeRequest() {
        var context = new AssistantContextDto("ADMIN", List.of("ADMIN"), "/mon-onboarding",
                "Mon onboarding", "fr", List.of(), true);
        return new ChatRequest("Où en suis-je ?", List.of(), context);
    }

    @Test
    void doesNotEnrichOnboardingForNonAgent() {
        authenticateWithRole("ADMIN");
        when(promptBuilder.build(any(), isNull())).thenReturn("");
        when(geminiClient.generate(any(), any(), any())).thenReturn("ok");
        when(geminiClient.model()).thenReturn("gemini-test");

        User admin = User.builder().id(1L).username("admin").build();
        chatService.reply(onboardingModeRequest(), admin);

        // Onboarding mode flag is spoofed by a non-AGENT: no onboarding snapshot must be loaded.
        verify(onboardingService, never()).describeForAssistant(any());
        verify(promptBuilder).build(any(), isNull());
    }

    @Test
    void enrichesOnboardingForAgent() {
        authenticateWithRole("AGENT");
        when(onboardingService.describeForAssistant(any())).thenReturn(null);
        when(promptBuilder.build(any(), any())).thenReturn("");
        when(geminiClient.generate(any(), any(), any())).thenReturn("ok");
        when(geminiClient.model()).thenReturn("gemini-test");

        User agentUser = User.builder().id(2L).username("agent").build();
        var context = new AssistantContextDto("AGENT", List.of("AGENT"), "/mon-onboarding/wizard",
                "Formulaire d'intégration", "fr", List.of(), true);
        chatService.reply(new ChatRequest("Que me manque-t-il ?", List.of(), context), agentUser);

        verify(onboardingService).describeForAssistant(eq(agentUser));
    }
}
