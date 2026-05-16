package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.AncienneteCriteria;
import com.example.sirh.modules.career.dto.AncienneteCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AncienneteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AncienneteService {

    Page<AncienneteDto> findAll(AncienneteCriteria criteria, Pageable pageable);

    AncienneteDto findById(Long id);

    AncienneteDto create(AncienneteCreateUpdateRequest request);

    AncienneteDto update(Long id, AncienneteCreateUpdateRequest request);

    void delete(Long id);
}
