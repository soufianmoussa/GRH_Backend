package com.example.sirh.modules.skills.criteria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MesCompetencesCriteria {

    private String global;
    private String matricule;
    private String competence;
    private String type;
    private String niveau;
    private LocalDate dateAcquisition;
    private LocalDate dateDerniereMiseAJour;
}