package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.service.*;

import com.example.sirh.modules.auth.dto.*;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountManagementServiceImpl implements IAccountManagementService {

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final ResponsableUniteRepository responsableUniteRepository;
    private final PasswordEncoder passwordEncoder;
    private final IAuditLogService auditLogService;
    private final IRefreshTokenService refreshTokenService;
    private final PasswordPolicyValidator passwordPolicyValidator;

    @Override
    public List<AccountDTO> getAllAccounts() {
        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountDTO> searchAccounts(
            String search,
            Role role,
            Boolean enabled,
            Boolean locked,
            Boolean linked,
            Pageable pageable) {
        return userRepository.findAll(accountSpecification(search, role, enabled, locked, linked), pageable)
                .map(this::mapToDTO);
    }

    @Override
    @Transactional
    public AccountDTO createAccount(AccountCreationRequest request, String performedBy) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new ConflictException("Ce nom d'utilisateur est déjà utilisé.");
        }

        validateAgentForRoles(request.roles(), request.agentId(), null);
        passwordPolicyValidator.validate(request.password(), request.username());

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRoles(request.roles());
        user.setEnabled(true);
        user.setFailedAttempts(0);
        user.setLockUntil(null);

        if (request.agentId() != null) {
            Agent agent = agentRepository.findById(request.agentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable."));
            user.setAgent(agent);
            user.setMatricule(agent.getMatricule());
        }

        user = userRepository.save(user);
        auditLogService.logAction(performedBy, "ACCOUNT_CREATE", "Création du compte : " + user.getUsername(), null);

        return mapToDTO(user);
    }

    @Override
    @Transactional
    public AccountDTO updateRoles(Long userId, RoleUpdateRequest request, String performedBy) {
        User user = findUserById(userId);
        preventSelfAdminRemoval(user, request.roles(), performedBy);
        preventLastAdminRoleRemoval(user, request.roles());

        Long effectiveAgentId = request.agentId() != null
                ? request.agentId()
                : (user.getAgent() != null ? user.getAgent().getId() : null);

        validateAgentForRoles(request.roles(), effectiveAgentId, user.getId());

        user.setRoles(request.roles());

        if (request.agentId() != null) {
            Agent agent = agentRepository.findById(request.agentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable."));
            user.setAgent(agent);
            user.setMatricule(agent.getMatricule());
        }

        user = userRepository.save(user);
        refreshTokenService.revokeAllUserTokens(user.getId());
        auditLogService.logAction(performedBy, "ACCOUNT_UPDATE_ROLES", "Mise à jour des rôles pour : " + user.getUsername(), null);

        return mapToDTO(user);
    }

    @Override
    @Transactional
    public AccountDTO toggleStatus(Long userId, boolean enabled, String performedBy) {
        User user = findUserById(userId);
        preventSelfDisable(user, enabled, performedBy);
        preventLastAdminDisable(user, enabled);

        user.setEnabled(enabled);

        String action = enabled ? "ACCOUNT_ACTIVATE" : "ACCOUNT_DEACTIVATE";
        if (!enabled) {
            refreshTokenService.revokeAllUserTokens(user.getId());
        }
        auditLogService.logAction(performedBy, action, (enabled ? "Activation" : "Désactivation") + " du compte : " + user.getUsername(), null);

        return mapToDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public AccountDTO unlockAccount(Long userId, String performedBy) {
        User user = findUserById(userId);
        user.setFailedAttempts(0);
        user.setLockUntil(null);

        auditLogService.logAction(performedBy, "ACCOUNT_UNLOCK", "Déverrouillage manuel du compte : " + user.getUsername(), null);

        return mapToDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void resetPassword(Long userId, PasswordResetRequest request, String performedBy) {
        User user = findUserById(userId);
        passwordPolicyValidator.validate(request.newPassword(), user.getUsername());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllUserTokens(user.getId());

        auditLogService.logAction(performedBy, "ACCOUNT_RESET_PWD", "Réinitialisation du mot de passe pour : " + user.getUsername(), null);
    }

    @Override
    @Transactional
    public AccountDTO linkAgent(Long userId, LinkAgentRequest request, String performedBy) {
        User user = findUserById(userId);
        Agent agent = agentRepository.findById(request.agentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable."));

        validateAgentForRoles(user.getRoles(), request.agentId(), user.getId());

        user.setAgent(agent);
        user.setMatricule(agent.getMatricule());

        auditLogService.logAction(performedBy, "ACCOUNT_LINK_AGENT",
                "Liaison du compte : " + user.getUsername() + " à l'agent matricule : " + agent.getMatricule(), null);

        return mapToDTO(userRepository.save(user));
    }

    // ── Private helpers ─────────────────────────────────────────────────

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable."));
    }

    private void validateAgentForRoles(Set<Role> roles, Long agentId, Long currentUserId) {
        if (roles.contains(Role.AGENT) || roles.contains(Role.RESPONSABLE_UNITE)) {
            if (agentId == null) {
                throw new BadRequestException("Un compte avec le rôle AGENT ou RESPONSABLE_UNITE doit être lié à un Agent.");
            }

            boolean agentAlreadyLinked = currentUserId == null
                    ? userRepository.existsByAgentId(agentId)
                    : userRepository.existsByAgentIdAndIdNot(agentId, currentUserId);

            if (agentAlreadyLinked) {
                throw new ConflictException("Cet agent est déjà lié à un autre compte.");
            }
        }

        if (roles.contains(Role.RESPONSABLE_UNITE)
                && !responsableUniteRepository.existsCurrentByAgentId(agentId)) {
            throw new BadRequestException("Le rôle RESPONSABLE_UNITE exige un agent responsable d'unité actif.");
        }
    }

    private void preventSelfDisable(User user, boolean enabled, String performedBy) {
        if (!enabled && user.getUsername().equals(performedBy)) {
            throw new BadRequestException("Vous ne pouvez pas désactiver votre propre compte.");
        }
    }

    private void preventSelfAdminRemoval(User user, Set<Role> requestedRoles, String performedBy) {
        if (user.getUsername().equals(performedBy)
                && user.getRoles().contains(Role.ADMIN)
                && !requestedRoles.contains(Role.ADMIN)) {
            throw new BadRequestException("Vous ne pouvez pas retirer votre propre rôle ADMIN.");
        }
    }

    private void preventLastAdminDisable(User user, boolean enabled) {
        if (!enabled
                && user.isEnabled()
                && user.getRoles().contains(Role.ADMIN)
                && userRepository.countEnabledUsersByRole(Role.ADMIN) <= 1) {
            throw new BadRequestException("Impossible de désactiver le dernier administrateur actif.");
        }
    }

    private void preventLastAdminRoleRemoval(User user, Set<Role> requestedRoles) {
        if (user.isEnabled()
                && user.getRoles().contains(Role.ADMIN)
                && !requestedRoles.contains(Role.ADMIN)
                && userRepository.countEnabledUsersByRole(Role.ADMIN) <= 1) {
            throw new BadRequestException("Impossible de retirer le dernier rôle ADMIN actif.");
        }
    }

    private Specification<User> accountSpecification(
            String search,
            Role role,
            Boolean enabled,
            Boolean locked,
            Boolean linked) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                var agent = root.join("agent", JoinType.LEFT);
                String value = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), value),
                        cb.like(cb.lower(root.get("matricule")), value),
                        cb.like(cb.lower(agent.get("nom")), value),
                        cb.like(cb.lower(agent.get("prenom")), value)
                ));
            }

            if (role != null) {
                var roles = root.joinSet("roles");
                predicates.add(cb.equal(roles, role));
                query.distinct(true);
            }

            if (enabled != null) {
                predicates.add(cb.equal(root.get("enabled"), enabled));
            }

            if (locked != null) {
                Predicate lockPredicate = cb.and(
                        cb.isNotNull(root.get("lockUntil")),
                        cb.greaterThan(root.get("lockUntil"), LocalDateTime.now())
                );
                predicates.add(locked ? lockPredicate : cb.not(lockPredicate));
            }

            if (linked != null) {
                predicates.add(linked
                        ? cb.isNotNull(root.get("agent"))
                        : cb.isNull(root.get("agent")));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private AccountDTO mapToDTO(User user) {
        return new AccountDTO(
                user.getId(),
                user.getUsername(),
                user.getRoles(),
                user.isEnabled(),
                user.getFailedAttempts(),
                user.getLockUntil(),
                user.getAgent() != null ? user.getAgent().getId() : null,
                user.getAgent() != null ? user.getAgent().getNom() + " " + user.getAgent().getPrenom() : null,
                user.getMatricule()
        );
    }
}
