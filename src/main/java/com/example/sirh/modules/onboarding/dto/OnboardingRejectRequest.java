package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.NotBlank;

public record OnboardingRejectRequest(
        @NotBlank(message = "Le motif est obligatoire")
        String reason
) {}
