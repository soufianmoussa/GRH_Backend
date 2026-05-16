package com.example.sirh.criteria.activitespostes;

import lombok.Data;

@Data
public class PosteTravailCriteria {

    private String global;
    private String designationObjet;
    private String description;

    // FK-based filters (new normalized model)
    private Long familleProfessionnelleId;
    private Long familleEmploiId;
    private Long emploiId;
    private Long activiteId;
}
