package com.example.sirh.modules.leave.dto;

import com.example.sirh.modules.leave.enums.LeaveType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentSoldeSummaryDto {

    private Long agentId;
    private String matricule;
    private String nom;
    private String prenom;

    private Long uniteStructurelleId;
    private String uniteStructurelle;
    private String fonction;

    private Integer annee;

    /** Total solde (joursBase + joursReportes + joursAjustement) par type de congé. */
    private Map<LeaveType, Integer> soldesParType;

    /** Detail entries by type (id, joursBase, joursReportes, joursAjustement, ouvertLe). */
    private Map<LeaveType, SoldeCongeDto> detailsParType;

    private LocalDateTime dateDerniereMiseAJour;
}
