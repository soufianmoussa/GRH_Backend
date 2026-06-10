package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import lombok.*;

import java.time.LocalDate;

/**
 * Lightweight projection used to render an agent's full chronological
 * movement timeline in the audit center detail panel.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationTimelineDto {

    private Long id;
    private MouvementType type;
    private StatutAffectation statut;
    private LocalDate dateEffet;

    private String ancienPosteLibelle;
    private String nouveauPosteLibelle;
    private String ancienneUniteLibelle;
    private String nouvelleUniteLibelle;

    private String motif;
    private String performedBy;
}
