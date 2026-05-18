package com.example.sirh.modules.leave.dto;

import com.example.sirh.modules.leave.enums.LeaveType;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SoldeCongeDto {

    private Long id;

    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private Integer annee;
    private LeaveType typeConge;

    private Integer joursBase;
    private Integer joursReportes;
    private Integer joursAjustement;

    private LocalDate ouvertLe;
    private Boolean premierAnneeEligible;
}
