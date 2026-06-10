package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.service.*;

import com.example.sirh.modules.auth.dto.AuthResponse;
import com.example.sirh.modules.auth.dto.LoginRequest;
import com.example.sirh.modules.auth.dto.RefreshTokenRequest;
import com.example.sirh.modules.auth.dto.RegisterRequest;
import com.example.sirh.modules.auth.entity.RefreshToken;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.auth.security.JwtUtil;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.AccountLockedException;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.InvalidCredentialsException;
import com.example.sirh.shared.exception.InvalidRefreshTokenException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final IRefreshTokenService refreshTokenService;
    private final ITokenBlacklistService tokenBlacklistService;
    private final IAuditLogService auditLogService;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final OnboardingProcessRepository onboardingProcessRepository;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User user = userRepository.findByUsername(request.username()).orElse(null);

        if (user != null && !user.isAccountNonLocked()) {
            auditLogService.logAction(user.getUsername(), "LOGIN_BLOCKED", "Compte verrouillé", httpRequest);
            throw new AccountLockedException("Compte verrouillé, veuillez réessayer plus tard.");
        }

        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (org.springframework.security.core.AuthenticationException e) {
            handleFailedLogin(user, request.username(), httpRequest);
            throw new InvalidCredentialsException("Identifiants invalides.");
        }

        if (user == null) {
            throw new InvalidCredentialsException("Identifiants invalides.");
        }

        resetFailedAttempts(user);

        String token = jwtUtil.generateToken(user, user.getMatricule());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
        List<String> roleNames = extractRoleNames(user);

        auditLogService.logAction(user.getUsername(), "LOGIN_SUCCESS", "Connexion réussie", httpRequest);

        Long agentId = user.getAgent() != null ? user.getAgent().getId() : null;
        return new AuthResponse(token, refreshToken.getToken(), user.getUsername(), roleNames, user.getMatricule(), agentId, onboardingStatus(user));
    }

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Ce nom d'utilisateur est déjà pris.");
        }
        passwordPolicyValidator.validate(request.password(), request.username());

        Agent agent = resolveAgentForRoles(request.roles(), request.matricule());

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .roles(request.roles())
                .matricule(request.matricule())
                .agent(agent)
                .build();

        return userRepository.save(user);
    }

    @Override
    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + username));
    }

    @Override
    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword, HttpServletRequest httpRequest) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            auditLogService.logAction(username, "PWD_CHANGE_FAILED", "Mot de passe actuel incorrect", httpRequest);
            throw new BadRequestException("Le mot de passe actuel est incorrect.");
        }
        passwordPolicyValidator.validate(newPassword, username);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditLogService.logAction(username, "PWD_CHANGE", "Mot de passe modifié", httpRequest);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        // Le refresh token est à usage unique : on vérifie l'ancien, on le supprime, puis on en
        // émet un nouveau (rotation). Cela limite la fenêtre de rejeu et permet, à terme, la
        // détection de vol (un token déjà tourné devient introuvable -> 401).
        RefreshToken current = refreshTokenService.findByToken(request.refreshToken())
                .map(refreshTokenService::verifyExpiration)
                .orElseThrow(() -> new InvalidRefreshTokenException("Token de rafraîchissement invalide."));

        User user = current.getUser();
        refreshTokenService.deleteToken(current);
        RefreshToken rotated = refreshTokenService.createRefreshToken(user.getId());

        String token = jwtUtil.generateToken(user, user.getMatricule());
        List<String> roleNames = extractRoleNames(user);
        auditLogService.logAction(user.getUsername(), "REFRESH", "Token rafraîchi", httpRequest);
        Long agentId = user.getAgent() != null ? user.getAgent().getId() : null;
        return new AuthResponse(token, rotated.getToken(), user.getUsername(), roleNames, user.getMatricule(), agentId, onboardingStatus(user));
    }

    @Override
    @Transactional
    public void logout(String username, HttpServletRequest httpRequest) {
        // Blacklist the current access token so it cannot be reused after logout
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            tokenBlacklistService.blacklist(authHeader.substring(7));
        }

        userRepository.findByUsername(username).ifPresent(user -> {
            refreshTokenService.revokeAllUserTokens(user.getId());
            auditLogService.logAction(username, "LOGOUT", "Déconnexion réussie", httpRequest);
        });
    }

    // ── Private helpers ─────────────────────────────────────────────────

    private void handleFailedLogin(User user, String username, HttpServletRequest httpRequest) {
        if (user != null) {
            user.setFailedAttempts(user.getFailedAttempts() + 1);
            if (user.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
                user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
            }
            userRepository.save(user);
            auditLogService.logAction(user.getUsername(), "LOGIN_FAILED", "Échec d'authentification", httpRequest);
        } else {
            auditLogService.logAction(username, "LOGIN_FAILED", "Utilisateur non trouvé", httpRequest);
        }
    }

    private void resetFailedAttempts(User user) {
        user.setFailedAttempts(0);
        user.setLockUntil(null);
        userRepository.save(user);
    }

    private Agent resolveAgentForRoles(java.util.Set<Role> roles, String matricule) {
        boolean needsAgent = roles.contains(Role.AGENT) || roles.contains(Role.RESPONSABLE_UNITE);

        if (!needsAgent) {
            return null;
        }

        if (matricule == null || matricule.isBlank()) {
            throw new BadRequestException("Le matricule est obligatoire pour les rôles AGENT ou RESPONSABLE_UNITE.");
        }

        return agentRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun agent trouvé avec le matricule : " + matricule));
    }

    private List<String> extractRoleNames(User user) {
        return user.getRoles().stream()
                .map(Role::name)
                .toList();
    }

    private String onboardingStatus(User user) {
        if (user.getAgent() == null) {
            return null;
        }
        return onboardingProcessRepository.findByAgent_Id(user.getAgent().getId())
                .map(process -> process.getStatus().name())
                .orElse(null);
    }
}
