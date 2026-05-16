package com.example.sirh.dto.FamilleEtEmploi;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmploiCreateUpdateRequest {
    private String emploi;
    private String description;

    // obligatoire pour créer/mettre à jour un emploi
    private Long familleEmploiId;
}
