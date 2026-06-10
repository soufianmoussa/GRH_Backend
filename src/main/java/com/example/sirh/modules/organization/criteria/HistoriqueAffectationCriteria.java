package com.example.sirh.modules.organization.criteria;

import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationCriteria {

    private String global;

    private Long agentId;
    private String matricule;

    private Long uniteId;
    private Long posteId;

    private MouvementType type;
    private StatutAffectation statut;
    private String performedBy;

    private LocalDate dateEffetFrom;
    private LocalDate dateEffetTo;

    // -------- legacy text filters (kept for back-compat) --------
    private String ancienneImpBudg;
    private String ancienneLocalite;
    private String nouvelleImpBudg;
    private String nouvelleLocalite;
}
