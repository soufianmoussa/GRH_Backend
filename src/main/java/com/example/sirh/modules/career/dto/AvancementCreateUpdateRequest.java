package com.example.sirh.modules.career.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvancementCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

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
