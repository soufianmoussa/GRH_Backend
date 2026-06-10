package com.example.sirh.modules.assistant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload for a chatbot turn.
 *
 * @param message the user's new question (required).
 * @param history previous turns for conversational context (optional, capped to
 *                avoid abusive payloads and to stay within the free-tier quota).
 */
public record ChatRequest(
        @NotBlank(message = "Le message ne peut pas être vide.")
        @Size(max = 4000, message = "Le message ne peut pas dépasser 4000 caractères.")
        String message,

        @Valid
        @Size(max = 20, message = "L'historique de conversation est limité à 20 messages.")
        List<ChatMessageDto> history,

        /** Navigation context (current role/screen, accessible screens). Optional. */
        @Valid
        AssistantContextDto context
) {
    public List<ChatMessageDto> safeHistory() {
        return history == null ? List.of() : history;
    }
}
