package com.example.sirh.modules.organization.criteria;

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

    /** Inclure les postes archivés dans les résultats (défaut : false). */
    private Boolean includeArchived;
}
