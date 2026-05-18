package com.example.sirh.modules.training.criteria;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FormationCriteria {

    private String global;
    private String matricule;
    private String intituleStage;
    private String intituleFormation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
}
