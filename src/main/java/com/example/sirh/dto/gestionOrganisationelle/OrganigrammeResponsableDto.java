package com.example.sirh.dto.gestionOrganisationelle;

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
