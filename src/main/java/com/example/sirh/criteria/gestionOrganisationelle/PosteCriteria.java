package com.example.sirh.criteria.gestionOrganisationelle;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PosteCriteria {
    private String global;
    private String codeCourt;
    private String libelleDuPoste;
    private Long uniteStructurelleId;
    private Long fonctionId;
    private Long posteTravailId;
}
