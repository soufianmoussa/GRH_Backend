package com.example.sirh.modules.auth.dto;

import com.example.sirh.modules.auth.entity.Role;
import java.time.LocalDateTime;
import java.util.Set;

public record AccountDTO(
        Long id,
        String username,
        Set<Role> roles,
        boolean enabled,
        int failedAttempts,
        LocalDateTime lockUntil,
        Long agentId,
        String agentName,
        String matricule
) {}
