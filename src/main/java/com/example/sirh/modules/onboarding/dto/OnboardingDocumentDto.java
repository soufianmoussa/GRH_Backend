package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.documents.ocr.DocumentFieldCheck;
import com.example.sirh.modules.documents.ocr.DocumentVerificationStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDocumentDto {
    private Long id;
    /** Pièce agent source : permet au frontend de relier la ligne de revue au dossier de l'agent. */
    private Long agentDocumentId;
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

    // --- Vérification OCR (Azure Document Intelligence) ---
    private DocumentVerificationStatus verificationStatus;
    private BigDecimal confidenceScore;
    private LocalDateTime analyzedAt;
    /** Détail ligne à ligne de la confrontation document / fiche agent. */
    private List<DocumentFieldCheck> verificationChecks;
    /** Message lisible : synthèse du verdict, ou cause de l'échec d'analyse. */
    private String verificationMessage;
    /** Vrai si la décision manuelle de l'administrateur contredit le verdict automatique. */
    private boolean manualOverride;
    /** Faux quand le type de document ne se prête à aucune vérification automatique (photo). */
    private boolean verifiable;
}
