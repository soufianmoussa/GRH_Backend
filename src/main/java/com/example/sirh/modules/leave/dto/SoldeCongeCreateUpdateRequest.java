package com.example.sirh.modules.leave.dto;

import com.example.sirh.modules.leave.enums.LeaveType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SoldeCongeCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "L'année est obligatoire")
    private Integer annee;

    @NotNull(message = "Le type de congé est obligatoire")
    private LeaveType typeConge;

    @NotNull(message = "Les jours de base sont obligatoires")
    private Integer joursBase;

    private Integer joursReportes;
    private Integer joursAjustement;

    private LocalDate ouvertLe;
    private Boolean premierAnneeEligible;
}
