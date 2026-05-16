package com.example.sirh.modules.agent.criteria;

import com.example.sirh.modules.agent.enums.SituationFamiliale;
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
