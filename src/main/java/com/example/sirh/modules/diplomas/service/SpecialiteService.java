package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.SpecialiteCriteria;
import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SpecialiteService {
    Page<SpecialiteDto> findAll(SpecialiteCriteria criteria, Pageable pageable);
    SpecialiteDto findById(Long id);
    SpecialiteDto create(SpecialiteCreateUpdateRequest request);
    SpecialiteDto update(Long id, SpecialiteCreateUpdateRequest request);
    void delete(Long id);
}
