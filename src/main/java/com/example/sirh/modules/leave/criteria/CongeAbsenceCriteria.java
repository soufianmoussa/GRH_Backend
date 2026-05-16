package com.example.sirh.modules.leave.criteria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CongeAbsenceCriteria {

    private String global;

    private String matricule;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String categorieAbsence;
}
