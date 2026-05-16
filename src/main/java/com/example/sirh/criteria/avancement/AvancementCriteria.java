package com.example.sirh.criteria.avancement;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AvancementCriteria {


    private String global;

    private String matricule;
    private LocalDate dateEffet;

    private String echelle;
    private String echelon;

    private String motif;
}
