package com.example.sirh.modules.leave.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JourFerieCreateUpdateRequest {

    @NotNull(message = "La date est obligatoire.")
    private LocalDate date;

    @NotBlank(message = "Le libellé est obligatoire.")
    private String label;

    private String type;

    private Boolean recurring;

    private String countryCode;
}
