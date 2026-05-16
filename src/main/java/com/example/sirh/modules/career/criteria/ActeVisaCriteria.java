package com.example.sirh.modules.career.criteria;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ActeVisaCriteria {

    private String global;

    private String matricule;

    private LocalDate dateEffet;

    private String acte;
    private String typeActe;
    private String imputation;

    private String anneeVisa;
    private String numeroVisa;

    private LocalDate dateEnvoiCED;
}
