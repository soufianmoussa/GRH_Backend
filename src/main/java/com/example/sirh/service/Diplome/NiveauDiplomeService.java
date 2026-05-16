package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.NiveauDiplomeCriteria;
import com.example.sirh.dto.Diplome.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.NiveauDiplomeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NiveauDiplomeService {
    Page<NiveauDiplomeDto> findAll(NiveauDiplomeCriteria criteria, Pageable pageable);
    NiveauDiplomeDto findById(Long id);
    NiveauDiplomeDto create(NiveauDiplomeCreateUpdateRequest request);
    NiveauDiplomeDto update(Long id, NiveauDiplomeCreateUpdateRequest request);
    void delete(Long id);
}
