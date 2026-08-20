package com.example.sirh.modules.onboarding.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", nullable = false)
    private OnboardingProcess process;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 40)
    private AgentDocumentType documentType;

    /**
     * Pièce agent dont cette ligne est la projection de revue. Clé d'idempotence du pont
     * ({@code OnboardingSubmissionValidator#syncOnboardingDocuments}) : une pièce agent ne
     * peut alimenter qu'une seule ligne par dossier, ce qui empêche les doublons côté admin.
     * {@code null} uniquement pour la ligne CIN semée à l'initialisation, tant qu'aucun
     * scan n'a été téléversé.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_document_id")
    private AgentDocumentEntity agentDocument;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false)
    @Builder.Default
    private boolean required = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private OnboardingDocumentStatus status = OnboardingDocumentStatus.PENDING_REVIEW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stored_file_id")
    private StoredFile storedFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "extracted_data_json", columnDefinition = "TEXT")
    private String extractedDataJson;

    @Column(name = "confidence_score", precision = 5, scale = 4)
    private BigDecimal confidenceScore;

    @Column(name = "verification_status", length = 40)
    private String verificationStatus;

    @Column(name = "verification_errors_json", columnDefinition = "TEXT")
    private String verificationErrorsJson;

    /** Horodatage de la dernière analyse OCR réussie (null = jamais analysé). */
    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt;

    @Column(name = "manual_override", nullable = false)
    @Builder.Default
    private boolean manualOverride = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "overridden_by_id")
    private User overriddenBy;

    @Column(name = "overridden_at")
    private LocalDateTime overriddenAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
