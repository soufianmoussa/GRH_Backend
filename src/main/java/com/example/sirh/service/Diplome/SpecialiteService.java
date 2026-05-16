package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.SpecialiteCriteria;
import com.example.sirh.dto.Diplome.SpecialiteCreateUpdateRequest;
import com.example.sirh.dto.Diplome.SpecialiteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SpecialiteService {
    Page<SpecialiteDto> findAll(SpecialiteCriteria criteria, Pageable pageable);
    SpecialiteDto findById(Long id);
    SpecialiteDto create(SpecialiteCreateUpdateRequest request);
    SpecialiteDto update(Long id, SpecialiteCreateUpdateRequest request);
    void delete(Long id);
}
