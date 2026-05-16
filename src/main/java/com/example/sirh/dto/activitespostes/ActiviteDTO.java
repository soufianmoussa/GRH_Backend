package com.example.sirh.dto.activitespostes;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActiviteDTO {

    private Long id;
    private String designationObjet;
    private String description;
    private Integer ordreAffichage;

    private Long posteTravailId;
    private String posteTravailDesignation;
}
