package com.example.sirh.dto.FamilleEtEmploi;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleEmploiCreateUpdateRequest {
    private String famillesEmploi;
    private String description;
}
