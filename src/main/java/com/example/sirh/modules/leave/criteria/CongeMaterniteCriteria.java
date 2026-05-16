package com.example.sirh.modules.leave.criteria;

import com.example.sirh.modules.leave.enums.CategorieNaissance;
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
