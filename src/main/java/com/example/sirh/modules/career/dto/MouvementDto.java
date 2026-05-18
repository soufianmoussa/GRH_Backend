package com.example.sirh.modules.career.dto;

import com.example.sirh.modules.career.enums.TypeActe;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementDto {

    private Long id;
    private Long agentId;
    private String matricule;  // derived from agent, read-only
    private String agentNomComplet;  // derived: agent nom + prenom
    private LocalDate dateEffet;
    private String acte;
    private TypeActe typeActe;
    private LocalDate dateFinPrevisionnelle;
}