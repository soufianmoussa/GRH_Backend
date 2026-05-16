package com.example.sirh.mapper.referentielDesCompetences;


import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GroupeCompetenceMapper {

    GroupeCompetenceDto toDto(GroupeCompetenceEntity entity);

    GroupeCompetenceEntity toEntity(GroupeCompetenceCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(GroupeCompetenceCreateUpdateRequest request,
                                 @MappingTarget GroupeCompetenceEntity entity);
}
