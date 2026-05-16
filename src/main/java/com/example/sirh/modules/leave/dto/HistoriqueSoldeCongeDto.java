package com.example.sirh.modules.leave.dto;

import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.leave.enums.TypeOperationSoldeConge;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueSoldeCongeDto {

    private Long id;

    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private Integer annee;
    private LeaveType typeConge;
    private TypeOperationSoldeConge typeOperation;

    private Integer ancienneValeur;
    private Integer variation;
    private Integer nouvelleValeur;

    private String commentaire;
    private LocalDateTime dateOperation;
    private String updatedBy;
}
