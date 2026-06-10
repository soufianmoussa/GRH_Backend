package com.example.sirh.modules.career.dto;

import com.example.sirh.modules.career.enums.ActStatus;
import com.example.sirh.modules.career.enums.SanctionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vue de lecture d'une sanction (liste + détail). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanctionDto {

    private Long id;

    // Agent (dérivés, lecture seule)
    private Long agentId;
    private String matricule;
    private String agentNomComplet;

    // Workflow
    private ActStatus status;
    private String statusLabel;

    // Acte
    private String numeroDecision;
    private LocalDate dateDecision;
    private LocalDate dateEffet;
    private LocalDate dateFin;
    private String motif;

    // Champs propres Sanction
    private SanctionType sanctionType;
    private String sanctionTypeLabel;
    private Integer degre;
    private LocalDate dateFaute;
    private Double reductionTraitement;
    private LocalDate dateAmnistie;

    // Audit / traçabilité
    private String createdBy;
    private LocalDateTime createdAt;
    private String validatedBy;
    private LocalDateTime validatedAt;
    private String rejectionReason;

    private int documentCount;
}
