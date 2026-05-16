package com.example.sirh.dto.famille_professionnelle;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SousFamilleCreateUpdateRequest {
    private String sousFamille;
    private String description;
    private Long familleProfessionnelleId;
}
