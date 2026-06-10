package com.example.sirh.modules.organization.criteria;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UniteStructurelleCriteria {

    private String global;
    private String code;
    private String abreviation;
    private String libelle;
    private TypeUniteStructurelle type;
    private Long parentId;

    /** Inclure les unités archivées dans les résultats (défaut : false). */
    private Boolean includeArchived;
}