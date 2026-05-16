package com.example.sirh.modules.reference.mapper;

import com.example.sirh.modules.reference.dto.DistinctionHonorifiqueDto;
import com.example.sirh.modules.reference.entity.DistinctionHonorifique;
import org.springframework.stereotype.Component;

@Component
public class DistinctionHonorifiqueMapper {

    public DistinctionHonorifiqueDto toDto(DistinctionHonorifique entity) {
        return DistinctionHonorifiqueDto.builder()
                .id(entity.getId())
                .matricule(entity.getMatricule())
                .dateEffet(entity.getDateEffet())
                .distinction(entity.getDistinction())
                .build();
    }

    public DistinctionHonorifique toEntity(DistinctionHonorifiqueDto dto) {
        return DistinctionHonorifique.builder()
                .id(dto.getId())
                .matricule(dto.getMatricule())
                .dateEffet(dto.getDateEffet())
                .distinction(dto.getDistinction())
                .build();
    }

}
