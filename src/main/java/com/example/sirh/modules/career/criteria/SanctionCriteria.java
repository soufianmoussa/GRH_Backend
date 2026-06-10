package com.example.sirh.modules.career.criteria;

import com.example.sirh.modules.career.enums.ActStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

/** Filtres de recherche des sanctions (liste + dashboard). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanctionCriteria {

    private String global;          // matricule, n° décision ou motif
    private String matricule;
    private Long agentId;
    private ActStatus status;
    private LocalDate dateEffetFrom;
    private LocalDate dateEffetTo;
    private Set<Long> agentIds;     // injecté par le scoping de sécurité
}
