package com.example.sirh.modules.leave.dto;

import com.example.sirh.modules.leave.enums.LeaveType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InitializeSoldeRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "L'année est obligatoire")
    private Integer annee;

    @NotNull(message = "Le type de congé est obligatoire")
    private LeaveType typeConge;

    @NotNull(message = "Le nombre de jours de base est obligatoire")
    @Min(value = 0, message = "Le nombre de jours doit être positif")
    private Integer joursBase;

    private String commentaire;

    /** Indique si l'agent est éligible à son premier exercice (au prorata). */
    private Boolean premierAnneeEligible;
}
