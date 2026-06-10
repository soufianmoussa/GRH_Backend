package com.example.sirh.modules.organization.mapper;

import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationTimelineDto;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface HistoriqueAffectationMapper {

    @Mapping(target = "agentId",                source = "agent.id")
    @Mapping(target = "agentNom",               source = "agentNomSnapshot")
    @Mapping(target = "agentPrenom",            source = "agentPrenomSnapshot")
    @Mapping(target = "ancienPosteId",          source = "ancienPoste.id")
    @Mapping(target = "ancienPosteLibelle",     source = "ancienPoste.libelleDuPoste")
    @Mapping(target = "ancienPosteCodeCourt",   source = "ancienPoste.codeCourt")
    @Mapping(target = "nouveauPosteId",         source = "nouveauPoste.id")
    @Mapping(target = "nouveauPosteLibelle",    source = "nouveauPoste.libelleDuPoste")
    @Mapping(target = "nouveauPosteCodeCourt",  source = "nouveauPoste.codeCourt")
    @Mapping(target = "ancienneUniteId",        source = "ancienneUnite.id")
    @Mapping(target = "ancienneUniteLibelle",   source = "ancienneUnite.libelle")
    @Mapping(target = "nouvelleUniteId",        source = "nouvelleUnite.id")
    @Mapping(target = "nouvelleUniteLibelle",   source = "nouvelleUnite.libelle")
    HistoriqueAffectationDto toDto(HistoriqueAffectationEntity entity);

    @Mapping(target = "ancienPosteLibelle",     source = "ancienPoste.libelleDuPoste")
    @Mapping(target = "nouveauPosteLibelle",    source = "nouveauPoste.libelleDuPoste")
    @Mapping(target = "ancienneUniteLibelle",   source = "ancienneUnite.libelle")
    @Mapping(target = "nouvelleUniteLibelle",   source = "nouvelleUnite.libelle")
    HistoriqueAffectationTimelineDto toTimelineDto(HistoriqueAffectationEntity entity);

    @Mapping(target = "id",                ignore = true)
    @Mapping(target = "type",              ignore = true)
    @Mapping(target = "statut",            ignore = true)
    @Mapping(target = "performedBy",       ignore = true)
    @Mapping(target = "motif",             ignore = true)
    @Mapping(target = "agent",             ignore = true)
    @Mapping(target = "ancienPoste",       ignore = true)
    @Mapping(target = "nouveauPoste",      ignore = true)
    @Mapping(target = "ancienneUnite",     ignore = true)
    @Mapping(target = "nouvelleUnite",     ignore = true)
    @Mapping(target = "agentNomSnapshot",  ignore = true)
    @Mapping(target = "agentPrenomSnapshot", ignore = true)
    @Mapping(target = "createdAt",         ignore = true)
    HistoriqueAffectationEntity toEntity(HistoriqueAffectationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",                ignore = true)
    @Mapping(target = "type",              ignore = true)
    @Mapping(target = "statut",            ignore = true)
    @Mapping(target = "performedBy",       ignore = true)
    @Mapping(target = "motif",             ignore = true)
    @Mapping(target = "agent",             ignore = true)
    @Mapping(target = "ancienPoste",       ignore = true)
    @Mapping(target = "nouveauPoste",      ignore = true)
    @Mapping(target = "ancienneUnite",     ignore = true)
    @Mapping(target = "nouvelleUnite",     ignore = true)
    @Mapping(target = "agentNomSnapshot",  ignore = true)
    @Mapping(target = "agentPrenomSnapshot", ignore = true)
    @Mapping(target = "createdAt",         ignore = true)
    void updateEntityFromRequest(HistoriqueAffectationCreateUpdateRequest request,
                                 @MappingTarget HistoriqueAffectationEntity entity);
}
