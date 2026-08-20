package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.ocr.DocumentFieldCheck;
import com.example.sirh.modules.documents.ocr.DocumentVerificationStatus;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeModificationDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;
    private TypeModification type;
    private StatutModification statut;
    private String payload;
    private LocalDateTime dateCreation;
    private LocalDateTime dateTraitement;
    private String traitePar;
    private String commentaireAdmin;
    private List<DocumentInfo> documents;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DocumentInfo {
        private Long id;
        private String originalFileName;
        private String contentType;
        private Long size;
        private String url;
        private FileCategory fileCategory;

        // --- Vérification OCR (Azure Document Intelligence) ---
        /** Verdict global de la confrontation document / valeurs demandées. */
        private DocumentVerificationStatus verificationStatus;
        /** Détail ligne à ligne présenté à l'administrateur. */
        private List<DocumentFieldCheck> verificationChecks;
        /** Synthèse lisible du verdict, ou cause de l'échec d'analyse. */
        private String verificationMessage;
        /** Confiance Azure [0..1] sur l'extraction. */
        private BigDecimal verificationConfidence;
        private LocalDateTime verifiedAt;
    }
}
