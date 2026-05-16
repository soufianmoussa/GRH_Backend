package com.example.sirh.dto.demandesConges;

import com.example.sirh.enums.LeaveType;
import com.example.sirh.enums.TypeOperationSoldeConge;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjustSoldeRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "L'année est obligatoire")
    private Integer annee;

    @NotNull(message = "Le type de congé est obligatoire")
    private LeaveType typeConge;

    @NotNull(message = "Le type d'opération est obligatoire")
    private TypeOperationSoldeConge typeOperation;

    @NotNull(message = "Le nombre de jours est obligatoire")
    @Min(value = 1, message = "Le nombre de jours doit être supérieur à 0")
    private Integer nombreJours;

    private String commentaire;
}
