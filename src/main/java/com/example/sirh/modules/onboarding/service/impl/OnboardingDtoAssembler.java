package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.mapper.MatriculeMapper;
import com.example.sirh.modules.agent.service.AgentCreationService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.onboarding.dto.*;
import com.example.sirh.modules.onboarding.entity.*;
import com.example.sirh.modules.documents.ocr.DocumentVerificationStatus;
import com.example.sirh.modules.onboarding.repository.OnboardingActionLogRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingStepRepository;
import com.example.sirh.modules.onboarding.service.OnboardingDocumentOcrService;
import com.example.sirh.modules.onboarding.service.OnboardingStepService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OnboardingDtoAssembler {

    private final AgentCreationService agentCreationService;
    private final MatriculeMapper matriculeMapper;
    private final OnboardingStepRepository stepRepository;
    private final OnboardingDocumentRepository documentRepository;
    private final OnboardingActionLogRepository actionLogRepository;
    private final MinioStorageService minioStorageService;
    private final OnboardingStepService onboardingStepService;
    private final OnboardingDocumentOcrService ocrService;
    private final ObjectMapper objectMapper;

    public OnboardingDetailDto toDetail(OnboardingProcess process) {
        return OnboardingDetailDto.builder()
                .id(process.getId())
                .agent(agentCreationService.findFullById(process.getAgent().getId()))
                .matricule(matriculeMapper.toDto(process.getMatricule()))
                .completionMode(process.getCompletionMode())
                .status(process.getStatus())
                .currentStep(process.getCurrentStep())
                .progressPercent(onboardingStepService.computeProgressPercent(process.getId()))
                .startedAt(process.getStartedAt())
                .submittedAt(process.getSubmittedAt())
                .validatedAt(process.getValidatedAt())
                .rejectedAt(process.getRejectedAt())
                .createdById(process.getCreatedBy() != null ? process.getCreatedBy().getId() : null)
                .submittedById(process.getSubmittedBy() != null ? process.getSubmittedBy().getId() : null)
                .validatedById(process.getValidatedBy() != null ? process.getValidatedBy().getId() : null)
                .rejectedById(process.getRejectedBy() != null ? process.getRejectedBy().getId() : null)
                .rejectionReason(process.getRejectionReason())
                .steps(stepRepository.findByProcess_IdOrderByIdAsc(process.getId()).stream().map(this::toStepDto).toList())
                .documents(documentRepository.findByProcess_IdOrderByIdAsc(process.getId()).stream().map(this::toDocumentDto).toList())
                .actionLogs(actionLogRepository.findByProcess_IdOrderByCreatedAtDesc(process.getId()).stream().map(this::toActionLogDto).toList())
                .build();
    }

    private OnboardingStepDto toStepDto(OnboardingStep step) {
        return OnboardingStepDto.builder()
                .id(step.getId())
                .stepType(step.getStepType())
                .status(step.getStatus())
                .completedById(step.getCompletedBy() != null ? step.getCompletedBy().getId() : null)
                .completedAt(step.getCompletedAt())
                .build();
    }

    private OnboardingDocumentDto toDocumentDto(OnboardingDocument document) {
        var builder = OnboardingDocumentDto.builder()
                .id(document.getId())
                .agentDocumentId(document.getAgentDocument() != null ? document.getAgentDocument().getId() : null)
                .documentType(document.getDocumentType())
                .title(document.getTitle())
                .required(document.isRequired())
                .status(document.getStatus())
                .uploadedById(document.getUploadedBy() != null ? document.getUploadedBy().getId() : null)
                .uploadedAt(document.getUploadedAt())
                .reviewedById(document.getReviewedBy() != null ? document.getReviewedBy().getId() : null)
                .reviewedAt(document.getReviewedAt())
                .rejectionReason(document.getRejectionReason())
                .verificationStatus(parseVerificationStatus(document.getVerificationStatus()))
                .confidenceScore(document.getConfidenceScore())
                .analyzedAt(document.getAnalyzedAt())
                .verificationChecks(ocrService.readChecks(document))
                .verificationMessage(readVerificationMessage(document))
                .verifiable(ocrService.isVerifiable(document))
                .manualOverride(document.isManualOverride());

        if (document.getStoredFile() != null) {
            var file = document.getStoredFile();
            builder.storedFileId(file.getId())
                    .fileName(file.getOriginalFileName())
                    .fileContentType(file.getContentType())
                    .fileSize(file.getSize())
                    .fileUrl(minioStorageService.getPresignedUrl(file.getBucketName(), file.getObjectName()));
        }
        return builder.build();
    }

    /** La colonne est un VARCHAR historique : une valeur inconnue ne doit pas casser la lecture. */
    private DocumentVerificationStatus parseVerificationStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return DocumentVerificationStatus.valueOf(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** Synthèse lisible enregistrée avec les données extraites lors de la dernière analyse. */
    private String readVerificationMessage(OnboardingDocument document) {
        String json = document.getExtractedDataJson();
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            var node = objectMapper.readTree(json).get("message");
            return node == null || node.isNull() ? null : node.asText();
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private OnboardingActionLogDto toActionLogDto(OnboardingActionLog log) {
        return OnboardingActionLogDto.builder()
                .id(log.getId())
                .actorUserId(log.getActorUser() != null ? log.getActorUser().getId() : null)
                .action(log.getAction())
                .metadataJson(log.getMetadataJson())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
