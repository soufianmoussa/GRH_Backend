package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.criteria.SousFamilleCriteria;
import com.example.sirh.modules.reference.dto.SousFamilleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.SousFamilleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SousFamilleService {

    Page<SousFamilleDto> findAll(SousFamilleCriteria criteria, Pageable pageable);

    SousFamilleDto findById(Long id);

    SousFamilleDto create(SousFamilleCreateUpdateRequest request);

    SousFamilleDto update(Long id, SousFamilleCreateUpdateRequest request);

    void delete(Long id);
}
