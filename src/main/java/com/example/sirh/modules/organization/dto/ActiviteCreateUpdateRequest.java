package com.example.sirh.modules.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActiviteCreateUpdateRequest {

    @NotBlank(message = "La désignation de l'activité est obligatoire")
    private String designationObjet;

    private String description;

    private Integer ordreAffichage;

    @NotNull(message = "Le poste de travail est obligatoire pour une activité")
    private Long posteTravailId;
}
