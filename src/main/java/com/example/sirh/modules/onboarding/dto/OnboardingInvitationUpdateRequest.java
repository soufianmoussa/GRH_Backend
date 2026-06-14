package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Requête de correction d'une invitation d'onboarding NON encore activée.
 * Permet à l'Admin de rectifier l'email du destinataire (qui est aussi l'identifiant de connexion)
 * sans recréer un dossier, évitant ainsi les doublons.
 */
public record OnboardingInvitationUpdateRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'a pas un format valide")
        String email
) {
}
