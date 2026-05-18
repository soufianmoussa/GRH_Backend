package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.NiveauDiplomeCriteria;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NiveauDiplomeService {
    Page<NiveauDiplomeDto> findAll(NiveauDiplomeCriteria criteria, Pageable pageable);
    NiveauDiplomeDto findById(Long id);
    NiveauDiplomeDto create(NiveauDiplomeCreateUpdateRequest request);
    NiveauDiplomeDto update(Long id, NiveauDiplomeCreateUpdateRequest request);
    void delete(Long id);
}
