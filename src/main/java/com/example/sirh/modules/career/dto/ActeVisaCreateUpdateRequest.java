package com.example.sirh.modules.career.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActeVisaCreateUpdateRequest {

    @jakarta.validation.constraints.NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate dateEffet;

    private String acte;
    private String typeActe;
    private String imputation;

    private String anneeVisa;
    private String numeroVisa;

    private LocalDate dateEnvoiCED;

    private LocalDate dateAncienneteAdmin;
    private LocalDate dateAncienneteCadre;
    private LocalDate dateAncienneteGrade;
    private LocalDate dateAncienneteEchelon;

    private String corpsActe;
}
