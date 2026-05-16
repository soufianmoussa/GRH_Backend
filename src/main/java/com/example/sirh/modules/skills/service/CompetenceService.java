package com.example.sirh.modules.skills.service;


import com.example.sirh.modules.skills.criteria.CompetenceCriteria;
import com.example.sirh.modules.skills.dto.CompetenceCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.CompetenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompetenceService {

    Page<CompetenceDto> findAll(CompetenceCriteria criteria, Pageable pageable);

    CompetenceDto findById(Long id);

    CompetenceDto create(CompetenceCreateUpdateRequest request);

    CompetenceDto update(Long id, CompetenceCreateUpdateRequest request);

    void delete(Long id);
}
