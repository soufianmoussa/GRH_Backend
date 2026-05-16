package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.StatutAffectation;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffectationAgentPosteDto {

    private Long id;

    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private Long posteId;
    private String posteLibelle;
    private String posteCodeCourt;

    private String uniteLibelle;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutAffectation statut;
    private String motif;
}
