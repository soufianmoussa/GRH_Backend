package com.example.sirh.dto.gestionOrganisationelle;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PosteDto {
    private Long id;
    private String codeCourt;
    private LocalDate dateCreation;
    private String libelleDuPoste;

    private Long uniteStructurelleId;
    private String uniteStructurelleLibelle;

    private Long fonctionId;
    private String fonctionLibelle;

    private Long posteTravailId;
    private String posteTravailDesignation;
}
