package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.criteria.SituationActuelleCriteria;
import com.example.sirh.modules.agent.dto.SituationActuelleCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.SituationActuelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SituationActuelleService {

    Page<SituationActuelleDto> findAll(SituationActuelleCriteria criteria, Pageable pageable);

    SituationActuelleDto findById(Long id);

    SituationActuelleDto create(SituationActuelleCreateUpdateRequest request);

    SituationActuelleDto update(Long id, SituationActuelleCreateUpdateRequest request);

    void delete(Long id);
}