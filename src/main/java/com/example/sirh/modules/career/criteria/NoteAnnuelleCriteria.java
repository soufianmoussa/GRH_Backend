package com.example.sirh.modules.career.criteria;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class NoteAnnuelleCriteria {




    private String global;
    private String matricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private Integer noteCP;
    private Integer noteEP;
    private Integer noteComport;
}
