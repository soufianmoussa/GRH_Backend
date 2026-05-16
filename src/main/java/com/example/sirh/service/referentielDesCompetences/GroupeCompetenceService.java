package com.example.sirh.service.referentielDesCompetences;

import com.example.sirh.criteria.referentielDesCompetences.GroupeCompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GroupeCompetenceService {

    Page<GroupeCompetenceDto> findAll(GroupeCompetenceCriteria criteria, Pageable pageable);

    GroupeCompetenceDto findById(Long id);

    GroupeCompetenceDto create(GroupeCompetenceCreateUpdateRequest request);

    GroupeCompetenceDto update(Long id, GroupeCompetenceCreateUpdateRequest request);

    void delete(Long id);
}