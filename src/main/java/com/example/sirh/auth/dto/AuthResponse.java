package com.example.sirh.auth.dto;

import java.util.List;

public record AuthResponse(
        String token,
        String refreshToken,
        String username,
        List<String> roles,
        String matricule,
        Long agentId
) {}
