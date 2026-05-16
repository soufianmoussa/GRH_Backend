package com.example.sirh.criteria.PretsFinanciers;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PretFinancierCriteria {

    private String global;

    private String matricule;
    private String typePret;
    private String conditions;
    private String numeroDossier;

    private LocalDate dateOctroi;
    private LocalDate dateFin;
}
