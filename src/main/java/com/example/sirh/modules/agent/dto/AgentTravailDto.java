package com.example.sirh.modules.agent.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Vue "Travail" d'un agent : informations professionnelles dérivées de l'affectation
 * active (poste + unité) et mini-organigramme de l'unité (supérieur + collègues).
 *
 * Tous les champs sont nullables : un agent sans affectation active renvoie un DTO
 * avec {@code affectationActive == false} et les autres champs à null / liste vide.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentTravailDto {

    private boolean affectationActive;

    // Informations professionnelles (dérivées de l'affectation active)
    private Long posteId;
    private String posteLibelle;
    private String posteCodeCourt;
    private Long uniteId;
    private String uniteLibelle;
    private String uniteType;
    private LocalDate dateDebutAffectation;

    // Mini organigramme
    private AgentSummary superieur;
    private AgentSummary agent;
    private List<AgentSummary> collegues;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AgentSummary {
        private Long id;
        private String nom;
        private String prenom;
        private String matricule;
        private String posteLibelle;
    }
}
