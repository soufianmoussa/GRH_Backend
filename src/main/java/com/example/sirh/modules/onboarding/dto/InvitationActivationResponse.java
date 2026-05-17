package com.example.sirh.modules.onboarding.dto;

public record InvitationActivationResponse(
        boolean activated,
        String message
) {
}
