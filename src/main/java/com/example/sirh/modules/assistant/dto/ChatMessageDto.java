package com.example.sirh.modules.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A single turn in the conversation history sent by the frontend.
 *
 * @param role    either {@code "user"} or {@code "model"} (Gemini's naming).
 * @param content the textual content of the turn.
 */
public record ChatMessageDto(
        @NotBlank(message = "Le rôle du message est obligatoire.")
        @Pattern(regexp = "user|model", message = "Le rôle doit être 'user' ou 'model'.")
        String role,

        @NotBlank(message = "Le contenu du message ne peut pas être vide.")
        @Size(max = 4000, message = "Un message de l'historique ne peut pas dépasser 4000 caractères.")
        String content
) {
}
