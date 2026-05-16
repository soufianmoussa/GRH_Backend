package com.example.sirh.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
    @NotBlank(message = "Le token de rafraîchissement est requis")
    String refreshToken
) {}
