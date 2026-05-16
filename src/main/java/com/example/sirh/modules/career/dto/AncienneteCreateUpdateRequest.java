package com.example.sirh.modules.career.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AncienneteCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate admin;
    private LocalDate cadre;
    private LocalDate grade;
    private LocalDate echelon;
}
