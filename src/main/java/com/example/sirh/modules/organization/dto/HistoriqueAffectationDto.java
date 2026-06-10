package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationDto {

    private Long id;

    private MouvementType type;
    private StatutAffectation statut;

    private LocalDate dateEffet;
    private LocalDateTime createdAt;

    private Long agentId;
    private String matricule;
    private String agentNom;
    private String agentPrenom;

    private Long ancienPosteId;
    private String ancienPosteLibelle;
    private String ancienPosteCodeCourt;

    private Long nouveauPosteId;
    private String nouveauPosteLibelle;
    private String nouveauPosteCodeCourt;

    private Long ancienneUniteId;
    private String ancienneUniteLibelle;

    private Long nouvelleUniteId;
    private String nouvelleUniteLibelle;

    private String motif;
    private String performedBy;

    /** Legacy snapshot fields preserved for back-compat. */
    private String ancienneImpBudg;
    private String ancienneLocalite;
    private String nouvelleImpBudg;
    private String nouvelleLocalite;
}
