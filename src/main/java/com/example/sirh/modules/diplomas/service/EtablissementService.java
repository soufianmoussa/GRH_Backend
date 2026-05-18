package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.EtablissementCriteria;
import com.example.sirh.modules.diplomas.dto.EtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.EtablissementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EtablissementService {
    Page<EtablissementDto> findAll(EtablissementCriteria criteria, Pageable pageable);
    EtablissementDto findById(Long id);
    EtablissementDto create(EtablissementCreateUpdateRequest request);
    EtablissementDto update(Long id, EtablissementCreateUpdateRequest request);
    void delete(Long id);
}
