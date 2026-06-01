package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDocumentDto {
    private Long id;
    private AgentDocumentType documentType;
    private String title;
    private boolean required;
    private OnboardingDocumentStatus status;
    private Long storedFileId;
    private String fileName;
    private String fileContentType;
    private Long fileSize;
    private String fileUrl;
    private Long uploadedById;
    private LocalDateTime uploadedAt;
    private Long reviewedById;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
    private String verificationStatus;
    private BigDecimal confidenceScore;
    private boolean manualOverride;
}
