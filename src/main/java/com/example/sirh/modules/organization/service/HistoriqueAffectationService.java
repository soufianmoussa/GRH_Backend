package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.HistoriqueAffectationCriteria;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface HistoriqueAffectationService {

    Page<HistoriqueAffectationDto> findAll(HistoriqueAffectationCriteria criteria, Pageable pageable);

    HistoriqueAffectationDto findById(Long id);

    HistoriqueAffectationDto create(HistoriqueAffectationCreateUpdateRequest request);

    HistoriqueAffectationDto update(Long id, HistoriqueAffectationCreateUpdateRequest request);

    void delete(Long id);
}