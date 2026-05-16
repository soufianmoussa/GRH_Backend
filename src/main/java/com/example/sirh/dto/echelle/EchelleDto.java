package com.example.sirh.dto.echelle;

import com.example.sirh.dto.Diplome.NiveauDiplomeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelleDto {

    private Long id;

    private String echelle;

    private String description;

    private NiveauDiplomeDto niveauDiplome;

}
