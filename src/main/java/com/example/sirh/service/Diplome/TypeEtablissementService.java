package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.TypeEtablissementCriteria;
import com.example.sirh.dto.Diplome.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.TypeEtablissementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TypeEtablissementService {
    Page<TypeEtablissementDto> findAll(TypeEtablissementCriteria criteria, Pageable pageable);
    TypeEtablissementDto findById(Long id);
    TypeEtablissementDto create(TypeEtablissementCreateUpdateRequest request);
    TypeEtablissementDto update(Long id, TypeEtablissementCreateUpdateRequest request);
    void delete(Long id);
}
