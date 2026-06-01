package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvitationActivationRequest(
        @NotBlank(message = "Le jeton d'invitation est obligatoire")
        String token,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, message = "Le mot de passe doit contenir au moins 12 caracteres")
        String password,

        @NotBlank(message = "La confirmation du mot de passe est obligatoire")
        String confirmPassword
) {
}
