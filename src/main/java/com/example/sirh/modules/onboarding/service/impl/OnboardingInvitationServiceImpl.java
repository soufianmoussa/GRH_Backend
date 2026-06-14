package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.auth.dto.AuthResponse;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.entity.RefreshToken;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.auth.security.JwtUtil;
import com.example.sirh.modules.auth.service.IRefreshTokenService;
import com.example.sirh.modules.auth.service.PasswordPolicyValidator;
import com.example.sirh.modules.onboarding.dto.*;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingInvitationStatus;
import com.example.sirh.modules.onboarding.event.OnboardingInvitationEmailQueuedEvent;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationOutboxRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationService;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationTokenService;
import com.example.sirh.modules.onboarding.service.OnboardingStepService;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationDispatch;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OnboardingInvitationServiceImpl implements OnboardingInvitationService {

    private static final Set<OnboardingInvitationStatus> ACTIVE_STATUSES = Set.of(OnboardingInvitationStatus.PENDING);

    private final OnboardingInvitationRepository invitationRepository;
    private final OnboardingInvitationOutboxRepository outboxRepository;
    private final OnboardingProcessRepository processRepository;
    private final UserRepository userRepository;
    private final OnboardingInvitationTokenService tokenService;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final IRefreshTokenService refreshTokenService;
    private final OnboardingAuditService auditService;
    private final OnboardingStepService stepService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${onboarding.invitation.expiration-hours:48}")
    private long expirationHours;

    @Override
    @Transactional
    public OnboardingInvitationDispatch createInvitation(OnboardingProcess process, User invitedUser, String email, User createdBy) {
        revokePendingInvitations(process, createdBy, "INVITATION_REVOKE_PREVIOUS");
        int resendCount = invitationRepository.countByProcess_Id(process.getId());
        String rawToken = generateUniqueToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(expirationHours);

        OnboardingInvitation invitation = invitationRepository.save(OnboardingInvitation.builder()
                .process(process)
                .user(invitedUser)
                .tokenHash(tokenService.hashToken(rawToken))
                .status(OnboardingInvitationStatus.PENDING)
                .expiresAt(expiresAt)
                .resendCount(resendCount)
                .createdBy(createdBy)
                .build());

        OnboardingInvitationOutbox outbox = outboxRepository.save(OnboardingInvitationOutbox.builder()
                .process(process)
                .agent(process.getAgent())
                .user(invitedUser)
                .invitation(invitation)
                .email(email)
                .token(invitation.getTokenHash())
                .subject("Activation de votre espace SIRH")
                .payloadJson(buildPayload(email, expiresAt))
                .status("PENDING")
                .build());

        auditService.log(process, createdBy, resendCount == 0 ? "INVITATION_CREATED" : "INVITATION_RESENT",
                "{\"invitationId\":" + invitation.getId() + "}");
        eventPublisher.publishEvent(new OnboardingInvitationEmailQueuedEvent(
                outbox.getId(),
                invitation.getId(),
                email,
                rawToken,
                expiresAt
        ));
        return new OnboardingInvitationDispatch(invitation, rawToken);
    }

    @Override
    @Transactional
    public InvitationStatusDto resendInvitation(Long onboardingId, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        User agentUser = userRepository.findByAgentId(process.getAgent().getId()).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Compte agent introuvable pour ce dossier"));
        OnboardingInvitationDispatch dispatch = createInvitation(process, agentUser, agentUser.getUsername(), currentUser);
        auditService.log(process, currentUser, "INVITATION_RESEND_REQUESTED",
                "{\"invitationId\":" + dispatch.invitation().getId() + "}");
        return toStatus(dispatch.invitation());
    }

    @Override
    @Transactional
    public InvitationStatusDto cancelInvitation(Long onboardingId, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        OnboardingInvitation latest = invitationRepository.findFirstByProcess_IdOrderByCreatedAtDesc(onboardingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation introuvable pour ce dossier"));
        if (latest.getStatus() == OnboardingInvitationStatus.USED) {
            throw new BadRequestException("Cette invitation a deja ete activee et ne peut pas etre annulee");
        }
        // Révoque toutes les invitations encore en attente du dossier (trace dans l'audit log).
        revokePendingInvitations(process, currentUser, "INVITATION_CANCELLED");
        return toStatus(invitationRepository.findFirstByProcess_IdOrderByCreatedAtDesc(onboardingId).orElse(latest));
    }

    @Override
    @Transactional
    public InvitationStatusDto updateInvitationEmail(Long onboardingId, String email, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        OnboardingInvitation latest = invitationRepository.findFirstByProcess_IdOrderByCreatedAtDesc(onboardingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation introuvable pour ce dossier"));
        if (latest.getStatus() == OnboardingInvitationStatus.USED) {
            throw new BadRequestException("Cette invitation a deja ete activee : l'email ne peut plus etre modifie");
        }

        User agentUser = userRepository.findByAgentId(process.getAgent().getId()).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Compte agent introuvable pour ce dossier"));

        String newEmail = email == null ? "" : email.trim();
        String previousEmail = agentUser.getUsername();
        if (!newEmail.equalsIgnoreCase(previousEmail) && userRepository.existsByUsername(newEmail)) {
            throw new BadRequestException("Cet email est deja utilise par un autre compte");
        }

        // L'email est aussi l'identifiant de connexion (username) du compte agent.
        agentUser.setUsername(newEmail);
        userRepository.save(agentUser);
        auditService.log(process, currentUser, "INVITATION_UPDATED",
                "{\"from\":\"" + maskEmail(previousEmail) + "\",\"to\":\"" + maskEmail(newEmail) + "\"}");

        // Réémet une invitation vers l'email corrigé (révoque l'ancienne, envoie un nouveau lien).
        OnboardingInvitationDispatch dispatch = createInvitation(process, agentUser, newEmail, currentUser);
        return toStatus(dispatch.invitation());
    }

    @Override
    @Transactional
    public InvitationStatusDto getInvitationStatus(Long onboardingId) {
        OnboardingInvitation invitation = invitationRepository.findFirstByProcess_IdOrderByCreatedAtDesc(onboardingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation introuvable pour ce dossier"));
        markExpiredIfNeeded(invitation);
        return toStatus(invitation);
    }

    @Override
    @Transactional
    public InvitationValidationResponse validate(InvitationValidationRequest request) {
        OnboardingInvitation invitation = findPendingInvitationByToken(request.token());
        markExpiredOrThrow(invitation, "INVITATION_VALIDATE_EXPIRED");
        auditService.log(invitation.getProcess(), null, "INVITATION_VALIDATE_SUCCESS", null);
        return new InvitationValidationResponse(
                true,
                maskEmail(invitation.getUser().getUsername()),
                invitation.getExpiresAt(),
                invitation.getProcess().getStatus().name()
        );
    }

    @Override
    @Transactional
    public InvitationActivationResponse activate(InvitationActivationRequest request) {
        OnboardingInvitation invitation = findPendingInvitationByToken(request.token());
        markExpiredOrThrow(invitation, "INVITATION_ACTIVATE_EXPIRED");

        User user = invitation.getUser();
        if (!request.password().equals(request.confirmPassword())) {
            auditService.log(invitation.getProcess(), user, "INVITATION_ACTIVATION_FAILED",
                    "{\"reason\":\"PASSWORD_CONFIRMATION_MISMATCH\"}");
            throw new BadRequestException("Les mots de passe ne correspondent pas");
        }
        try {
            passwordPolicyValidator.validate(request.password(), user.getUsername());
        } catch (BadRequestException ex) {
            auditService.log(invitation.getProcess(), user, "INVITATION_ACTIVATION_FAILED",
                    "{\"reason\":\"PASSWORD_POLICY\"}");
            throw ex;
        }
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        userRepository.save(user);

        invitation.setStatus(OnboardingInvitationStatus.USED);
        invitation.setUsedAt(LocalDateTime.now());
        stepService.markCompleted(invitation.getProcess(), OnboardingStepType.ACCOUNT_ACTIVATION, user);
        stepService.markInProgress(invitation.getProcess(), OnboardingStepType.PROFILE);
        auditService.log(invitation.getProcess(), user, "INVITATION_ACTIVATION_SUCCESS",
                "{\"invitationId\":" + invitation.getId() + "}");
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
        AuthResponse auth = new AuthResponse(
                jwtUtil.generateToken(user, user.getMatricule()),
                refreshToken.getToken(),
                user.getUsername(),
                user.getRoles().stream().map(Enum::name).toList(),
                user.getMatricule(),
                user.getAgent() != null ? user.getAgent().getId() : null,
                invitation.getProcess().getStatus().name()
        );
        return new InvitationActivationResponse(true, "Compte active avec succes", auth);
    }

    private OnboardingProcess findProcess(Long onboardingId) {
        return processRepository.findById(onboardingId)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding introuvable id=" + onboardingId));
    }

    private OnboardingInvitation findPendingInvitationByToken(String rawToken) {
        String tokenHash = tokenService.hashToken(rawToken);
        OnboardingInvitation invitation = invitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invitation invalide ou expiree"));
        if (invitation.getStatus() != OnboardingInvitationStatus.PENDING) {
            auditService.log(invitation.getProcess(), null, "INVITATION_USE_REJECTED",
                    "{\"status\":\"" + invitation.getStatus() + "\"}");
            throw new BadRequestException("Invitation invalide ou expiree");
        }
        return invitation;
    }

    private void revokePendingInvitations(OnboardingProcess process, User actor, String action) {
        List<OnboardingInvitation> activeInvitations =
                invitationRepository.findByProcess_IdAndStatusIn(process.getId(), ACTIVE_STATUSES);
        LocalDateTime now = LocalDateTime.now();
        for (OnboardingInvitation invitation : activeInvitations) {
            invitation.setStatus(OnboardingInvitationStatus.REVOKED);
            invitation.setRevokedAt(now);
            auditService.log(process, actor, action, "{\"invitationId\":" + invitation.getId() + "}");
        }
    }

    private void markExpiredOrThrow(OnboardingInvitation invitation, String action) {
        if (markExpiredIfNeeded(invitation)) {
            auditService.log(invitation.getProcess(), null, action, "{\"invitationId\":" + invitation.getId() + "}");
            throw new BadRequestException("Invitation invalide ou expiree");
        }
    }

    private boolean markExpiredIfNeeded(OnboardingInvitation invitation) {
        if (invitation.getStatus() == OnboardingInvitationStatus.PENDING
                && invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus(OnboardingInvitationStatus.EXPIRED);
            return true;
        }
        return false;
    }

    private String generateUniqueToken() {
        for (int i = 0; i < 10; i++) {
            String token = tokenService.generateToken();
            if (!invitationRepository.existsByTokenHash(tokenService.hashToken(token))) {
                return token;
            }
        }
        throw new IllegalStateException("Unable to generate a unique onboarding invitation token");
    }

    private InvitationStatusDto toStatus(OnboardingInvitation invitation) {
        return new InvitationStatusDto(
                invitation.getStatus(),
                maskEmail(invitation.getUser().getUsername()),
                invitation.getExpiresAt(),
                invitation.getUsedAt(),
                invitation.getRevokedAt(),
                invitation.getLastSentAt(),
                invitation.getResendCount(),
                invitation.getId() == null ? 0 : outboxRepository.countByInvitation_Id(invitation.getId())
        );
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "";
        }
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        if (local.length() <= 2) {
            return local.charAt(0) + "***" + email.substring(at);
        }
        return local.substring(0, 2) + "***" + email.substring(at);
    }

    private String buildPayload(String email, LocalDateTime expiresAt) {
        return "{\"email\":\"" + sanitizeJson(email)
                + "\",\"template\":\"ONBOARDING_INVITATION\",\"expiresAt\":\"" + expiresAt + "\"}";
    }

    private String sanitizeJson(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "'");
    }
}
