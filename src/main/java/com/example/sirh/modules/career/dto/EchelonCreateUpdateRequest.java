package com.example.sirh.modules.career.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelonCreateUpdateRequest {

    @NotBlank(message = "L'echelon est obligatoire")
    private String echelon;

    private String description;

    private Long echelleId;
}
