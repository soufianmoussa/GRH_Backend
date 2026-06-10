package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.TypeAdresse;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdresseDto {
    private Long id;

    @NotNull(message = "Type d'adresse obligatoire")
    private TypeAdresse type;

    // Longueurs alignées sur les colonnes agent_adresse (V8) → messages précis par champ.
    @Size(max = 255, message = "maximum 255 caractères autorisés")
    private String adresse;

    @Size(max = 10, message = "maximum 10 caractères autorisés")
    private String codePostal;

    @Size(max = 80, message = "maximum 80 caractères autorisés")
    private String localite;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String ville;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String pays;

    @Size(max = 20, message = "maximum 20 caractères autorisés")
    private String telephone;
}
