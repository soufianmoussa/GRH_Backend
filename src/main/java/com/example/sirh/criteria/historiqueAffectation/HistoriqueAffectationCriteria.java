package com.example.sirh.criteria.historiqueAffectation;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationCriteria {

    private String matricule;

    private LocalDate dateEffetFrom;
    private LocalDate dateEffetTo;

    private String ancienneImpBudg;
    private String ancienneLocalite;

    private String nouvelleImpBudg;
    private String nouvelleLocalite;

    private String global;
}