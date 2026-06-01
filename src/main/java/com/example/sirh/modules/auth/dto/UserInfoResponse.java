package com.example.sirh.modules.auth.dto;

import java.util.List;

public record UserInfoResponse(
        Long id,
        String username,
        List<String> roles,
        String matricule,
        Long agentId,
        String onboardingStatus
) {}
