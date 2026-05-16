package com.example.sirh.service.FamilleEtEmploi;

import com.example.sirh.criteria.FamilleEtEmploi.EmploiCriteria;
import com.example.sirh.dto.FamilleEtEmploi.EmploiCreateUpdateRequest;
import com.example.sirh.dto.FamilleEtEmploi.EmploiDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmploiService {

    Page<EmploiDto> findAll(EmploiCriteria criteria, Pageable pageable);

    EmploiDto findById(Long id);

    EmploiDto create(EmploiCreateUpdateRequest request);

    EmploiDto update(Long id, EmploiCreateUpdateRequest request);

    void delete(Long id);
}
