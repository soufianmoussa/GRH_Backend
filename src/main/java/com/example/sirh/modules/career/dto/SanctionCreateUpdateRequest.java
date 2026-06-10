package com.example.sirh.modules.career.dto;

import com.example.sirh.modules.career.enums.SanctionType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

/** Données de création / modification d'une sanction (statut & n° décision gérés par le service). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanctionCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "Le type de sanction est obligatoire")
    private SanctionType sanctionType;

    @NotNull(message = "La date d'effet est obligatoire")
    private LocalDate dateEffet;

    private LocalDate dateFin;

    private LocalDate dateFaute;

    private String motif;

    private Double reductionTraitement;

    private LocalDate dateAmnistie;
}
