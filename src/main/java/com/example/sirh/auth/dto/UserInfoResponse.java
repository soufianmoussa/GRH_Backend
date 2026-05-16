package com.example.sirh.auth.dto;

import java.util.List;

public record UserInfoResponse(
        Long id,
        String username,
        List<String> roles,
        String matricule,
        Long agentId
) {}
