package com.example.sirh.criteria.famille_professionnelle;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SousFamilleCriteria {
    private String global;
    private Long familleProfessionnelleId;
}
