package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.GradeCreateUpdateRequest;
import com.example.sirh.modules.career.dto.GradeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GradeService {
    Page<GradeDto> findAll(String search, Boolean active, Pageable pageable);
    GradeDto findById(Long id);
    GradeDto create(GradeCreateUpdateRequest request);
    GradeDto update(Long id, GradeCreateUpdateRequest request);
    void delete(Long id);
}
