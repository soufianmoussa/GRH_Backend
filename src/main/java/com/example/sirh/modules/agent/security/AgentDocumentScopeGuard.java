package com.example.sirh.modules.agent.security;

import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Centralises ownership checks for {@code /api/agent-documents/**}.
 * <p>The endpoint is open to AGENT and ADMIN; this guard ensures an agent can only
 * touch documents that belong to their own agent record, while admins bypass the
 * ownership check. Validation/rejection are restricted to admins.</p>
 */
@Component
@RequiredArgsConstructor
public class AgentDocumentScopeGuard {

    private final AgentDocumentRepository repository;

    /** Returns the currently authenticated user, or null when none. */
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }

    /** True if the current user holds the ADMIN role. */
    public boolean isCurrentUserAdmin() {
        User user = currentUser();
        return user != null && user.hasRole(Role.ADMIN);
    }

    /** Throws if the current user is an agent trying to access another agent's data. */
    public void assertCanAccessAgent(Long agentId) {
        User user = currentUser();
        if (user == null) {
            throw new ForbiddenScopeException("Authentification requise");
        }
        if (user.hasRole(Role.ADMIN)) {
            return;
        }
        if (user.getAgent() == null || !user.getAgent().getId().equals(agentId)) {
            throw new ForbiddenScopeException("Vous ne pouvez acceder qu'a vos propres documents");
        }
    }

    /** Loads the document by id and asserts the current user is allowed to access it. */
    public AgentDocumentEntity loadAndAssertCanAccess(Long documentId) {
        AgentDocumentEntity entity = repository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + documentId));
        assertCanAccessAgent(entity.getAgent().getId());
        return entity;
    }

    /** Throws if the current user is not an admin (validate / reject). */
    public void assertCurrentUserIsAdmin() {
        if (!isCurrentUserAdmin()) {
            throw new ForbiddenScopeException("Reserve a l'administration");
        }
    }
}
