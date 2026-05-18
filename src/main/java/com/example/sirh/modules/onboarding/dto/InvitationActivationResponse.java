package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.auth.dto.AuthResponse;

public record InvitationActivationResponse(
        boolean activated,
        String message,
        AuthResponse auth
) {
}
