package com.example.sirh.service.historiqueAffectation;

import com.example.sirh.criteria.historiqueAffectation.HistoriqueAffectationCriteria;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface HistoriqueAffectationService {

    Page<HistoriqueAffectationDto> findAll(HistoriqueAffectationCriteria criteria, Pageable pageable);

    HistoriqueAffectationDto findById(Long id);

    HistoriqueAffectationDto create(HistoriqueAffectationCreateUpdateRequest request);

    HistoriqueAffectationDto update(Long id, HistoriqueAffectationCreateUpdateRequest request);

    void delete(Long id);
}