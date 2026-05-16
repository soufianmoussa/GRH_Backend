package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.FonctionCriteria;
import com.example.sirh.modules.organization.dto.FonctionCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.FonctionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FonctionService {
    Page<FonctionDto> findAll(FonctionCriteria criteria, Pageable pageable);
    FonctionDto findById(Long id);
    FonctionDto create(FonctionCreateUpdateRequest request);
    FonctionDto update(Long id, FonctionCreateUpdateRequest request);
    void delete(Long id);
}
