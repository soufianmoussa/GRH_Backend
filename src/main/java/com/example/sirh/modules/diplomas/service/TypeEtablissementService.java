package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.TypeEtablissementCriteria;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TypeEtablissementService {
    Page<TypeEtablissementDto> findAll(TypeEtablissementCriteria criteria, Pageable pageable);
    TypeEtablissementDto findById(Long id);
    TypeEtablissementDto create(TypeEtablissementCreateUpdateRequest request);
    TypeEtablissementDto update(Long id, TypeEtablissementCreateUpdateRequest request);
    void delete(Long id);
}
