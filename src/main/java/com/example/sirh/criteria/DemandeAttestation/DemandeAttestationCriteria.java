package com.example.sirh.criteria.DemandeAttestation;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class DemandeAttestationCriteria {

    private String global;
    private String matricule;
    private String type;
    private String numero;
    private String statut;
    private LocalDate dateCreation;
}
