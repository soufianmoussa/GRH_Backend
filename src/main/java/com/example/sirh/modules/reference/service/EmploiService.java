package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.criteria.EmploiCriteria;
import com.example.sirh.modules.reference.dto.EmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.EmploiDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmploiService {

    Page<EmploiDto> findAll(EmploiCriteria criteria, Pageable pageable);

    EmploiDto findById(Long id);

    EmploiDto create(EmploiCreateUpdateRequest request);

    EmploiDto update(Long id, EmploiCreateUpdateRequest request);

    void delete(Long id);
}
