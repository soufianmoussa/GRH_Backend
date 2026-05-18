package com.example.sirh.modules.finance.mapper;

import com.example.sirh.modules.finance.dto.CaisseRetraiteDto;
import com.example.sirh.modules.finance.entity.CaisseRetraite;
import org.springframework.stereotype.Component;

@Component
public class CaisseRetraiteMapper {

    public CaisseRetraiteDto toDto(CaisseRetraite entity) {
        return CaisseRetraiteDto.builder()
                .id(entity.getId())
                .matricule(entity.getMatricule())
                .dateAffiliation(entity.getDateAffiliation())
                .caisseCotisation(entity.getCaisseCotisation())
                .numeroAssurance(entity.getNumeroAssurance())
                .build();
    }

    public CaisseRetraite toEntity(CaisseRetraiteDto dto) {
        return CaisseRetraite.builder()
                .id(dto.getId())
                .matricule(dto.getMatricule())
                .dateAffiliation(dto.getDateAffiliation())
                .caisseCotisation(dto.getCaisseCotisation())
                .numeroAssurance(dto.getNumeroAssurance())
                .build();
    }
}