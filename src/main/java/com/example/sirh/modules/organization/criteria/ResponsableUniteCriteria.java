package com.example.sirh.modules.organization.criteria;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ResponsableUniteCriteria {

    private String global; // Search by Agent name or Unite libelle
    private Long uniteId;
    private Long agentId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private TypeUniteStructurelle typeUnite;
}