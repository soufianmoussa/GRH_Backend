package com.example.sirh.dto.demandesConges;

import com.example.sirh.enums.LeaveStatus;
import com.example.sirh.enums.LeaveType;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeCongeDto {

    private Long id;

    // Agent info (flattened — no nested object)
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private LeaveType type;
    private LeaveStatus statut;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer duree;
    private LocalDate dateCreation;
    private String commentaire;
}
