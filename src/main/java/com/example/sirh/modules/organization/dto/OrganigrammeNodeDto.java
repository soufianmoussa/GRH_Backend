package com.example.sirh.modules.organization.dto;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganigrammeNodeDto {

    private Long id;
    private String code;
    private String abreviation;
    private String libelle;
    private TypeUniteStructurelle type;
    private Long parentId;

    private OrganigrammeResponsableDto responsable;

    @Builder.Default
    private List<OrganigrammePosteDto> postes = new ArrayList<>();

    @Builder.Default
    private List<OrganigrammeNodeDto> children = new ArrayList<>();
}
