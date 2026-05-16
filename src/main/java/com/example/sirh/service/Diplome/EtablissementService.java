package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.EtablissementCriteria;
import com.example.sirh.dto.Diplome.EtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.EtablissementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EtablissementService {
    Page<EtablissementDto> findAll(EtablissementCriteria criteria, Pageable pageable);
    EtablissementDto findById(Long id);
    EtablissementDto create(EtablissementCreateUpdateRequest request);
    EtablissementDto update(Long id, EtablissementCreateUpdateRequest request);
    void delete(Long id);
}
