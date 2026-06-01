package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.agent.dto.AgentFullDto;
import com.example.sirh.modules.agent.dto.MatriculeDto;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDetailDto {
    private Long id;
    private AgentFullDto agent;
    private MatriculeDto matricule;
    private OnboardingCompletionMode completionMode;
    private OnboardingStatus status;
    private OnboardingStepType currentStep;
    private int progressPercent;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime validatedAt;
    private LocalDateTime rejectedAt;
    private Long createdById;
    private Long submittedById;
    private Long validatedById;
    private Long rejectedById;
    private String rejectionReason;
    private List<OnboardingStepDto> steps;
    private List<OnboardingDocumentDto> documents;
    private List<OnboardingActionLogDto> actionLogs;
}
