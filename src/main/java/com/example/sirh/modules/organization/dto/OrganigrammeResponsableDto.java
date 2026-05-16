package com.example.sirh.modules.organization.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganigrammeResponsableDto {

    private Long agentId;
    private String nomComplet;
    private String matricule;
    /** "ACTIF" or "EXPIRE" */
    private String statut;
}
