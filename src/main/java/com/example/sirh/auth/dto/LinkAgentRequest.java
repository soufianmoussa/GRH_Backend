package com.example.sirh.auth.dto;

import jakarta.validation.constraints.NotNull;

public record LinkAgentRequest(
        @NotNull(message = "L'identifiant de l'agent est obligatoire")
        Long agentId
) {}
