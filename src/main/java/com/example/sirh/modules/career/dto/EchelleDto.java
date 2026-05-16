package com.example.sirh.modules.career.dto;

import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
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
