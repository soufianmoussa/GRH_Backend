package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.OnboardingAssistantContextDto;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface OnboardingService {
    Page<OnboardingDetailDto> findAll(Pageable pageable);
    OnboardingDetailDto findById(Long id);
    OnboardingDetailDto findMine(User currentUser);

    /**
     * Read-only snapshot of the connected agent's onboarding for the AI assistant
     * (onboarding copilot mode). Scoped to {@code currentUser}'s own agent.
     */
    OnboardingAssistantContextDto describeForAssistant(User currentUser);
    OnboardingDetailDto startAssisted(Long id, User currentUser);
    OnboardingDetailDto updateProfileAssisted(Long id, AgentCreateRequest request, User currentUser);
    OnboardingDetailDto updateMyProfile(AgentCreateRequest request, User currentUser);
    OnboardingDetailDto submit(Long id, User currentUser);
    OnboardingDetailDto submitMine(User currentUser);
    OnboardingDetailDto validateDocument(Long onboardingId, Long documentId, User currentUser);
    OnboardingDetailDto rejectDocument(Long onboardingId, Long documentId, String reason, User currentUser);

    /**
     * Lance la vérification OCR d'une pièce (extraction Azure + confrontation à la fiche agent).
     * Le verdict est consultatif : la validation et le rejet restent manuels.
     */
    OnboardingDetailDto analyzeDocument(Long onboardingId, Long documentId, User currentUser);

    /** Vérifie d'un coup toutes les pièces du dossier, sans échouer sur un document illisible. */
    OnboardingDetailDto analyzeAllDocuments(Long onboardingId, User currentUser);
    OnboardingDetailDto uploadDocument(Long onboardingId, Long documentId, MultipartFile file, User currentUser);
    OnboardingDetailDto uploadMyDocument(Long documentId, MultipartFile file, User currentUser);
    OnboardingDetailDto validateOnboarding(Long id, User currentUser);
    OnboardingDetailDto rejectOnboarding(Long id, String reason, User currentUser);
}
