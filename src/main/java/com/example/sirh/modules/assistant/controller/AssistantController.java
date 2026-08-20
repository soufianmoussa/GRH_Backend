package com.example.sirh.modules.assistant.controller;

import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;
import com.example.sirh.modules.assistant.service.ChatService;
import com.example.sirh.modules.auth.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST entry point for the in-app AI assistant.
 *
 * <p>Secured by the global JWT filter chain: any authenticated user (AGENT,
 * RESPONSABLE_UNITE, ADMIN) may chat. The Gemini API key stays server-side and
 * is never returned to the client.
 */
@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class AssistantController {

    private final ChatService chatService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request,
                                             @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(chatService.reply(request, currentUser));
    }
}
