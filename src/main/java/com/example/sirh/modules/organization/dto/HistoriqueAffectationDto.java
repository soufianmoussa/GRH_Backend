package com.example.sirh.modules.organization.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationDto {

    private Long id;
    private String matricule;
    private LocalDate dateEffet;

    private String ancienneImpBudg;
    private String ancienneLocalite;

    private String nouvelleImpBudg;
    private String nouvelleLocalite;
}