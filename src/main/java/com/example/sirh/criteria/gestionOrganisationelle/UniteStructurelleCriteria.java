package com.example.sirh.criteria.gestionOrganisationelle;

import com.example.sirh.enums.TypeUniteStructurelle;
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
}