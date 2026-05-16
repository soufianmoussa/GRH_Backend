package com.example.sirh.dto.gestionOrganisationelle;

import com.example.sirh.enums.TypeUniteStructurelle;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UniteStructurelleDto {

    private Long id;
    private String code;
    private String abreviation;
    private String libelle;
    private TypeUniteStructurelle type;
    private Long parentId;
}