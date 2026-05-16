package com.example.sirh.service.SituationActuelle;

import com.example.sirh.criteria.SituationActuelle.SituationActuelleCriteria;
import com.example.sirh.dto.SituationActuelle.SituationActuelleCreateUpdateRequest;
import com.example.sirh.dto.SituationActuelle.SituationActuelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SituationActuelleService {

    Page<SituationActuelleDto> findAll(SituationActuelleCriteria criteria, Pageable pageable);

    SituationActuelleDto findById(Long id);

    SituationActuelleDto create(SituationActuelleCreateUpdateRequest request);

    SituationActuelleDto update(Long id, SituationActuelleCreateUpdateRequest request);

    void delete(Long id);
}