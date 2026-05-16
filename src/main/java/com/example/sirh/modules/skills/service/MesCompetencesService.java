package com.example.sirh.modules.skills.service;

import com.example.sirh.modules.skills.criteria.MesCompetencesCriteria;
import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MesCompetencesService {

    Page<MesCompetencesDto> findAll(MesCompetencesCriteria criteria, Pageable pageable);

    MesCompetencesDto findById(Long id);

    MesCompetencesDto create(MesCompetencesCreateUpdateRequest request);

    MesCompetencesDto update(Long id, MesCompetencesCreateUpdateRequest request);

    void delete(Long id);
}