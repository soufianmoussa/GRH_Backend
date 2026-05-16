package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UniteStructurelleCreateUpdateRequest {

    @NotBlank(message = "Le code ne peut pas être vide")
    private String code;

    private String abreviation;

    @NotBlank(message = "Le libellé ne peut pas être vide")
    private String libelle;

    @NotNull(message = "Le type ne peut pas être nul")
    private TypeUniteStructurelle type;

    private Long parentId;
}