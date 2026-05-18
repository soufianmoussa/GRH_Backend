package com.example.sirh.modules.career.dto;


import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvancementDto {

    private Long id;

    private Long agentId;
    private String agentMatricule;
    private String agentNom;
    private String agentPrenom;
    private LocalDate dateEffet;

    private String echelle;
    private String echelon;

    private String motif;

    private String indemResidence;
    private String indemSujestion;
    private String indemTechnicite;
    private String indemEncadrement;
    private String allocAdmin;
}
