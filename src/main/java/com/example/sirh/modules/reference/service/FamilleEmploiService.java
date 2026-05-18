package com.example.sirh.modules.reference.service;


import com.example.sirh.modules.reference.criteria.FamilleEmploiCriteria;
import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FamilleEmploiService {

    Page<FamilleEmploiDto> findAll(FamilleEmploiCriteria criteria, Pageable pageable);

    FamilleEmploiDto findById(Long id);

    FamilleEmploiDto create(FamilleEmploiCreateUpdateRequest request);

    FamilleEmploiDto update(Long id, FamilleEmploiCreateUpdateRequest request);

    void delete(Long id);
}
