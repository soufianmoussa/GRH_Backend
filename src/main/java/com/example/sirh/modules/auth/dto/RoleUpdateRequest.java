package com.example.sirh.modules.auth.dto;

import com.example.sirh.modules.auth.entity.Role;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record RoleUpdateRequest(
        @NotEmpty(message = "Au moins un rôle est requis")
        Set<Role> roles,

        Long agentId
) {}
