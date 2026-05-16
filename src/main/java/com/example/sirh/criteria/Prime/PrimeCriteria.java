package com.example.sirh.criteria.Prime;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PrimeCriteria {


    private String global;
    private String matricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private String codeCentre;
    private String temoinGeneral;
}
