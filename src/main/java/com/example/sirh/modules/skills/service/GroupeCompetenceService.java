package com.example.sirh.modules.skills.service;

import com.example.sirh.modules.skills.criteria.GroupeCompetenceCriteria;
import com.example.sirh.modules.skills.dto.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.GroupeCompetenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GroupeCompetenceService {

    Page<GroupeCompetenceDto> findAll(GroupeCompetenceCriteria criteria, Pageable pageable);

    GroupeCompetenceDto findById(Long id);

    GroupeCompetenceDto create(GroupeCompetenceCreateUpdateRequest request);

    GroupeCompetenceDto update(Long id, GroupeCompetenceCreateUpdateRequest request);

    void delete(Long id);
}