package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleEmploiCreateUpdateRequest {
    private String famillesEmploi;
    private String description;
}
