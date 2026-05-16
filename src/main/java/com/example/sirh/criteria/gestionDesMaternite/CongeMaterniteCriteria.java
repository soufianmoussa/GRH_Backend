package com.example.sirh.criteria.gestionDesMaternite;

import com.example.sirh.enums.CategorieNaissance;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CongeMaterniteCriteria {

    private String global;

    private String matricule;
    private CategorieNaissance categorieNaissance;

    private LocalDate dateDebutFrom;
    private LocalDate dateDebutTo;

    private LocalDate dateFinFrom;
    private LocalDate dateFinTo;
}
