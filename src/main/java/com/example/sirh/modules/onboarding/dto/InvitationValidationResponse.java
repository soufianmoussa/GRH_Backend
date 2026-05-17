package com.example.sirh.modules.onboarding.dto;

import java.time.LocalDateTime;

public record InvitationValidationResponse(
        boolean valid,
        String email,
        LocalDateTime expiresAt,
        String onboardingStatus
) {
}
