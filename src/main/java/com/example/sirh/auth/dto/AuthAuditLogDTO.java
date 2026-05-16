package com.example.sirh.auth.dto;

import java.time.LocalDateTime;

public record AuthAuditLogDTO(
        Long id,
        String username,
        String action,
        String ipAddress,
        LocalDateTime timestamp,
        String details
) {}
