package com.example.sirh.criteria.SituationActuelle;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SituationActuelleCriteria {

    private String global;
    private String matricule;
    private Integer ordre;
    private String structure;
    private String fonction;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String observation;
}