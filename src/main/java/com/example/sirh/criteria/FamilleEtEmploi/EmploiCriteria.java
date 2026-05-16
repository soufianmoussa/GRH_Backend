package com.example.sirh.criteria.FamilleEtEmploi;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmploiCriteria {
    private String global;
    private Long familleEmploiId;
}
