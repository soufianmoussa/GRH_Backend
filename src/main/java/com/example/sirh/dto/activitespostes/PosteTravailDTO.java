package com.example.sirh.dto.activitespostes;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PosteTravailDTO {

    private Long id;
    private String designationObjet;
    private String description;

    // --- FK references (new normalized model) ---
    private Long familleProfessionnelleId;
    private String familleProfessionnelleLibelle;

    private Long familleEmploiId;
    private String familleEmploiLibelle;

    private Long emploiId;
    private String emploiLibelle;

    // --- Activites ---
    private List<Long> activiteIds;
}
