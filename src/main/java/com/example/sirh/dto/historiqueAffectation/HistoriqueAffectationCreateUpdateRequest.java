package com.example.sirh.dto.historiqueAffectation;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationCreateUpdateRequest {

    private String matricule;
    private LocalDate dateEffet;

    private String ancienneImpBudg;
    private String ancienneLocalite;

    private String nouvelleImpBudg;
    private String nouvelleLocalite;
}