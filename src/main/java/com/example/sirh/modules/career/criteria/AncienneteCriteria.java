package com.example.sirh.modules.career.criteria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AncienneteCriteria {


    private String global;
    private String matricule;

    private LocalDate admin;
    private LocalDate cadre;
    private LocalDate grade;
    private LocalDate echelon;
}
