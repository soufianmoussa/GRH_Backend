package com.example.sirh.modules.documents.dto;

import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.ocr.DocumentFieldCheck;
import com.example.sirh.modules.documents.ocr.DocumentVerificationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoredFileDto {

    private Long id;
    private String originalFileName;
    private String contentType;
    private Long size;
    private LocalDateTime uploadedAt;
    private FileCategory fileCategory;
    private Long agentId;
    private Long demandeCongeId;
    private Long demandeModificationId;
    private Long diplomeId;
    private Long formationId;
    private Long agentDocumentId;
    private Long administrativeActId;
    private String url;

    // --- Vérification OCR (Azure Document Intelligence) ---
    /** Verdict de la confrontation du document aux données attendues. */
    private DocumentVerificationStatus verificationStatus;
    /** Détail ligne à ligne présenté au valideur. */
    private List<DocumentFieldCheck> verificationChecks;
    private String verificationMessage;
    private BigDecimal verificationConfidence;
    private LocalDateTime verifiedAt;
}
