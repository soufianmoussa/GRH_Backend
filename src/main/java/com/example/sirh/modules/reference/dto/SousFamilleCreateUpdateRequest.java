package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SousFamilleCreateUpdateRequest {
    private String sousFamille;
    private String description;
    private Long familleProfessionnelleId;
}
