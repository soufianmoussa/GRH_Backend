package com.example.sirh.modules.onboarding.controller;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.InvitationStatusDto;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.dto.OnboardingInitializeRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingInvitationUpdateRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingRejectRequest;
import com.example.sirh.modules.onboarding.service.AgentInitializationService;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationService;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/onboardings")
@RequiredArgsConstructor
public class AdminOnboardingController {

    private final AgentInitializationService initializationService;
    private final OnboardingService onboardingService;
    private final OnboardingInvitationService invitationService;

    @PostMapping("/initialize")
    public ResponseEntity<OnboardingDetailDto> initialize(@Valid @RequestBody OnboardingInitializeRequest request,
                                                          @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(initializationService.initialize(request, currentUser));
    }

    @GetMapping
    public Page<OnboardingDetailDto> findAll(Pageable pageable) {
        return onboardingService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public OnboardingDetailDto findById(@PathVariable Long id) {
        return onboardingService.findById(id);
    }

    @PostMapping("/{id}/start-assisted")
    public OnboardingDetailDto startAssisted(@PathVariable Long id,
                                             @AuthenticationPrincipal User currentUser) {
        return onboardingService.startAssisted(id, currentUser);
    }

    @PutMapping("/{id}/profile")
    public OnboardingDetailDto updateProfile(@PathVariable Long id,
                                             @Valid @RequestBody AgentCreateRequest request,
                                             @AuthenticationPrincipal User currentUser) {
        return onboardingService.updateProfileAssisted(id, request, currentUser);
    }

    @PostMapping("/{id}/submit")
    public OnboardingDetailDto submit(@PathVariable Long id,
                                      @AuthenticationPrincipal User currentUser) {
        return onboardingService.submit(id, currentUser);
    }

    @PostMapping(value = "/{id}/documents/{documentId}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OnboardingDetailDto uploadDocument(@PathVariable Long id,
                                              @PathVariable Long documentId,
                                              @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal User currentUser) {
        return onboardingService.uploadDocument(id, documentId, file, currentUser);
    }

    @PostMapping("/{id}/documents/{documentId}/validate")
    public OnboardingDetailDto validateDocument(@PathVariable Long id,
                                                @PathVariable Long documentId,
                                                @AuthenticationPrincipal User currentUser) {
        return onboardingService.validateDocument(id, documentId, currentUser);
    }

    @PostMapping("/{id}/documents/{documentId}/reject")
    public OnboardingDetailDto rejectDocument(@PathVariable Long id,
                                              @PathVariable Long documentId,
                                              @Valid @RequestBody OnboardingRejectRequest request,
                                              @AuthenticationPrincipal User currentUser) {
        return onboardingService.rejectDocument(id, documentId, request.reason(), currentUser);
    }

    /** Vérification OCR d'une pièce : extraction Azure puis confrontation à la fiche de l'agent. */
    @PostMapping("/{id}/documents/{documentId}/analyze")
    public OnboardingDetailDto analyzeDocument(@PathVariable Long id,
                                               @PathVariable Long documentId,
                                               @AuthenticationPrincipal User currentUser) {
        return onboardingService.analyzeDocument(id, documentId, currentUser);
    }

    /** Vérification OCR de toutes les pièces du dossier en une passe. */
    @PostMapping("/{id}/documents/analyze")
    public OnboardingDetailDto analyzeAllDocuments(@PathVariable Long id,
                                                   @AuthenticationPrincipal User currentUser) {
        return onboardingService.analyzeAllDocuments(id, currentUser);
    }

    @PostMapping("/{id}/validate")
    public OnboardingDetailDto validateOnboarding(@PathVariable Long id,
                                                  @AuthenticationPrincipal User currentUser) {
        return onboardingService.validateOnboarding(id, currentUser);
    }

    @PostMapping("/{id}/reject")
    public OnboardingDetailDto rejectOnboarding(@PathVariable Long id,
                                                @Valid @RequestBody OnboardingRejectRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        return onboardingService.rejectOnboarding(id, request.reason(), currentUser);
    }

    @PostMapping("/{id}/resend-invitation")
    public InvitationStatusDto resendInvitation(@PathVariable Long id,
                                                @AuthenticationPrincipal User currentUser) {
        return invitationService.resendInvitation(id, currentUser);
    }

    @GetMapping("/{id}/invitation-status")
    public InvitationStatusDto invitationStatus(@PathVariable Long id) {
        return invitationService.getInvitationStatus(id);
    }

    @PutMapping("/{id}/invitation")
    public InvitationStatusDto updateInvitation(@PathVariable Long id,
                                                @Valid @RequestBody OnboardingInvitationUpdateRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        return invitationService.updateInvitationEmail(id, request.email(), currentUser);
    }

    @DeleteMapping("/{id}/invitation")
    public InvitationStatusDto cancelInvitation(@PathVariable Long id,
                                                @AuthenticationPrincipal User currentUser) {
        return invitationService.cancelInvitation(id, currentUser);
    }
}
