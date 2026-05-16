package com.example.sirh.dto.gestionOrganisationelle;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponsableUniteCreateUpdateRequest {

    @NotNull(message = "L'unité est obligatoire")
    private Long uniteId;

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate dateDebut;
    private LocalDate dateFin;
}