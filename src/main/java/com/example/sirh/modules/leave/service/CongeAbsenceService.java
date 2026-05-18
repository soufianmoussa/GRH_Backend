package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.criteria.CongeAbsenceCriteria;
import com.example.sirh.modules.leave.dto.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeAbsenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CongeAbsenceService {

    Page<CongeAbsenceDto> findAll(CongeAbsenceCriteria criteria, Pageable pageable);

    CongeAbsenceDto findById(Long id);

    CongeAbsenceDto create(CongeAbsenceCreateUpdateRequest request);

    CongeAbsenceDto update(Long id, CongeAbsenceCreateUpdateRequest request);

    void delete(Long id);
}
