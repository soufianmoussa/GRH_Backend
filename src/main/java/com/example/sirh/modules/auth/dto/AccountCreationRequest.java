package com.example.sirh.modules.auth.dto;

import com.example.sirh.modules.auth.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record AccountCreationRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, message = "Le mot de passe doit contenir au moins 12 caractères")
        String password,

        @NotEmpty(message = "Au moins un rôle est requis")
        Set<Role> roles,

        Long agentId
) {}
