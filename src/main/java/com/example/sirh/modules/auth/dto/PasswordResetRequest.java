package com.example.sirh.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 12, message = "Le mot de passe doit contenir au moins 12 caractères")
        String newPassword
) {}
