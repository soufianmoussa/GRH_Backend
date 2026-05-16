package com.example.sirh.modules.career.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentEchelonDto {

    private Long id;
    private String matricule;
    private EchelonDto echelon;

}
