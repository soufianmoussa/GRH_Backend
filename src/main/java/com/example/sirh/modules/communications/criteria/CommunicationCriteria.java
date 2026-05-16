package com.example.sirh.modules.communications.criteria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CommunicationCriteria {


    private String global;
    private String matricule;
    private LocalDate dateRecrutement;

    private String email;
    private String telephoneDomicile;
    private String fax;
    private String gsm;
}
