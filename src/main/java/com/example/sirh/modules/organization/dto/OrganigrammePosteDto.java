package com.example.sirh.modules.organization.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganigrammePosteDto {

    private Long id;
    private String codeCourt;
    private String libelle;
    private String fonction;
    private String occupant;
    /** "OCCUPE" or "VACANT" */
    private String statut;
}
