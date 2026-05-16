package com.example.sirh.dto.ServiceAnterieur;


import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceAnterieurDto {

    private Long id;

    private Long agentId;
    private String agentMatricule;
    private String agentNom;
    private String agentPrenom;
    private LocalDate dateDebut;
    private LocalDate finValidite;

    private String localite;
    private String codePays;

    private String activite;
    private String typeContrat;
    private String serviceValidable;
    private String grade;
}
