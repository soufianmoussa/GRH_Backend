package com.example.sirh.modules.diplomas.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EtablissementDto {
    private Long id;
    private String code;
    private String libelle;
    private TypeEtablissementDto typeEtab;
}
