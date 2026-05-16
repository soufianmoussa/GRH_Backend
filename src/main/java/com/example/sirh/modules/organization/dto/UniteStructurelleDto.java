package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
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