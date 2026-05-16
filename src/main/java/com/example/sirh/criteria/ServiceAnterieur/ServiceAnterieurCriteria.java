package com.example.sirh.criteria.ServiceAnterieur;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ServiceAnterieurCriteria {


    private String global;
    private String matricule;

    private LocalDate dateDebut;
    private LocalDate finValidite;

    private String localite;
    private String codePays;

    private String activite;
    private String typeContrat;
    private String serviceValidable;
    private String grade;
}
