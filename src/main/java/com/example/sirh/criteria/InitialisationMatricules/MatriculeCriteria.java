package com.example.sirh.criteria.InitialisationMatricules;

import com.example.sirh.enums.SituationFamiliale;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MatriculeCriteria {

    private String global;
    private String matricule;
    private LocalDate dateRecrutement;

    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String statut;
    private String typeContrat;

    private SituationFamiliale situation;
}
