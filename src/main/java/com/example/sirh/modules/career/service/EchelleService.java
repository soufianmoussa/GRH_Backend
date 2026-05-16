package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.EchelleCriteria;
import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EchelleService {

    Page<EchelleDto> findAll(EchelleCriteria criteria, Pageable pageable);

    EchelleDto findById(Long id);

    EchelleDto create(EchelleCreateUpdateRequest request);

    EchelleDto update(Long id, EchelleCreateUpdateRequest request);

    void delete(Long id);

}
