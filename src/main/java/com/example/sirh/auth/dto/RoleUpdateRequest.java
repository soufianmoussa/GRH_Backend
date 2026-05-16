package com.example.sirh.auth.dto;

import com.example.sirh.auth.entity.Role;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record RoleUpdateRequest(
        @NotEmpty(message = "Au moins un rôle est requis")
        Set<Role> roles,

        Long agentId
) {}
