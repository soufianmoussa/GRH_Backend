package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.NotBlank;

public record InvitationValidationRequest(
        @NotBlank(message = "Le jeton d'invitation est obligatoire")
        String token
) {
}
