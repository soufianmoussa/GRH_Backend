package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.service.*;

import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SecurityScopeServiceImpl implements ISecurityScopeService {

    private final AffectationAgentPosteRepository affectationRepo;

    @Override
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw new ForbiddenScopeException("Utilisateur non authentifié.");
        }
        return user;
    }

    @Override
    public boolean isAdmin() {
        return currentUser().hasRole(Role.ADMIN);
    }

    @Override
    public boolean isResponsable() {
        return currentUser().hasRole(Role.RESPONSABLE_UNITE);
    }

    @Override
    public boolean isAgent() {
        return currentUser().hasRole(Role.AGENT);
    }

    @Override
    public String currentMatricule() {
        String mat = currentUser().getMatricule();
        if (mat == null || mat.isBlank()) {
            throw new ForbiddenScopeException("Aucun matricule associé à cet utilisateur.");
        }
        return mat;
    }

    @Override
    public Long currentAgentId() {
        var agent = currentUser().getAgent();
        if (agent == null) {
            throw new ForbiddenScopeException("Aucun agent associé à cet utilisateur.");
        }
        return agent.getId();
    }

    @Override
    public Set<String> allowedMatricules() {
        if (isAdmin()) return null;

        String own = currentMatricule();

        if (isResponsable()) {
            Set<String> allowed = new HashSet<>();
            allowed.add(own);
            allowed.addAll(affectationRepo.findActiveMatriculesInUnitsManagedBy(
                    currentAgentId(), LocalDate.now()));
            return allowed;
        }

        return Set.of(own);
    }

    @Override
    public Set<Long> allowedAgentIds() {
        if (isAdmin()) return null;

        Long ownId = currentAgentId();

        if (isResponsable()) {
            Set<Long> allowed = new HashSet<>();
            allowed.add(ownId);
            allowed.addAll(affectationRepo.findActiveAgentIdsInUnitsManagedBy(
                    ownId, LocalDate.now()));
            return allowed;
        }

        return Set.of(ownId);
    }

    @Override
    public void requireOwnershipByMatricule(String matricule) {
        if (isAdmin()) return;

        Set<String> allowed = allowedMatricules();
        if (allowed != null && !allowed.contains(matricule)) {
            throw new ForbiddenScopeException("Accès refusé : données hors de votre périmètre.");
        }
    }

    @Override
    public void requireOwnershipByAgentId(Long agentId) {
        if (isAdmin()) return;

        Set<Long> allowed = allowedAgentIds();
        if (allowed != null && !allowed.contains(agentId)) {
            throw new ForbiddenScopeException("Accès refusé : données hors de votre périmètre.");
        }
    }

}
