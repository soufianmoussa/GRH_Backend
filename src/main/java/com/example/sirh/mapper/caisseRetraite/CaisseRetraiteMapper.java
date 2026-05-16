package com.example.sirh.mapper.caisseRetraite;

import com.example.sirh.dto.caisseRetraite.CaisseRetraiteDto;
import com.example.sirh.entity.caisseRetraite.CaisseRetraite;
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