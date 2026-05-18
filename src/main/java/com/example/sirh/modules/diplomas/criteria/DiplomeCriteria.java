package com.example.sirh.modules.diplomas.criteria;

import lombok.Data;
import java.time.LocalDate;
import java.util.Set;

@Data
public class DiplomeCriteria {

    private String global;
    private String matricule;
    private Set<String> allowedMatricules;
    private LocalDate dateObtention;

    private String typeEtab;
    private String formationInitiale;
    private String niveau;
    private String etablissement;
    private String codePays;
    private String specialite;
    private String mention;
}
