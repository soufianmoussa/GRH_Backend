package com.example.sirh.dto.Echelon;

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
