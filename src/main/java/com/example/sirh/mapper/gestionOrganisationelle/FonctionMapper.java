package com.example.sirh.mapper.gestionOrganisationelle;
import com.example.sirh.dto.gestionOrganisationelle.FonctionCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.FonctionDto;
import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FonctionMapper {

    FonctionDto toDto(FonctionEntity entity);

    FonctionEntity toEntity(FonctionCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(FonctionCreateUpdateRequest request, @MappingTarget FonctionEntity entity);
}
