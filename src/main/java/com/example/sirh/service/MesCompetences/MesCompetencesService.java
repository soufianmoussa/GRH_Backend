package com.example.sirh.service.MesCompetences;

import com.example.sirh.criteria.MesCompetences.MesCompetencesCriteria;
import com.example.sirh.dto.MesCompetences.MesCompetencesCreateUpdateRequest;
import com.example.sirh.dto.MesCompetences.MesCompetencesDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MesCompetencesService {

    Page<MesCompetencesDto> findAll(MesCompetencesCriteria criteria, Pageable pageable);

    MesCompetencesDto findById(Long id);

    MesCompetencesDto create(MesCompetencesCreateUpdateRequest request);

    MesCompetencesDto update(Long id, MesCompetencesCreateUpdateRequest request);

    void delete(Long id);
}