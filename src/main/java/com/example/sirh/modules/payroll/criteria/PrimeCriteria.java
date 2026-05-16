package com.example.sirh.modules.payroll.criteria;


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
