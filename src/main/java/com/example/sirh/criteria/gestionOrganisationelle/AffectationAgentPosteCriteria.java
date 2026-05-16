package com.example.sirh.criteria.gestionOrganisationelle;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class AffectationAgentPosteCriteria {

    private String global;
    private String agentNom;
    private String agentMatricule;
    private String posteLibelle;
    private String statut;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebutFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebutTo;
}
