package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.FonctionCriteria;
import com.example.sirh.dto.gestionOrganisationelle.FonctionCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.FonctionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FonctionService {
    Page<FonctionDto> findAll(FonctionCriteria criteria, Pageable pageable);
    FonctionDto findById(Long id);
    FonctionDto create(FonctionCreateUpdateRequest request);
    FonctionDto update(Long id, FonctionCreateUpdateRequest request);
    void delete(Long id);
}
