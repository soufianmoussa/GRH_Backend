package com.example.sirh.modules.communications.dto;


import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunicationDto {

    private Long id;

    private Long agentId;
    private String agentMatricule;
    private String agentNom;
    private String agentPrenom;
    private LocalDate dateRecrutement;

    private String email;
    private String telephoneDomicile;
    private String fax;
    private String gsm;
}
