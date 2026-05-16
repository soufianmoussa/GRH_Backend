package com.example.sirh.modules.skills.mapper;


import com.example.sirh.modules.skills.dto.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.GroupeCompetenceDto;
import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GroupeCompetenceMapper {

    GroupeCompetenceDto toDto(GroupeCompetenceEntity entity);

    GroupeCompetenceEntity toEntity(GroupeCompetenceCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(GroupeCompetenceCreateUpdateRequest request,
                                 @MappingTarget GroupeCompetenceEntity entity);
}
