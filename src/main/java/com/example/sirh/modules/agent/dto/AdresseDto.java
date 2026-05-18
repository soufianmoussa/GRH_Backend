package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.TypeAdresse;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdresseDto {
    private Long id;

    @NotNull(message = "Type d'adresse obligatoire")
    private TypeAdresse type;

    private String adresse;
    private String codePostal;
    private String localite;
    private String ville;
    private String pays;
    private String telephone;
}
