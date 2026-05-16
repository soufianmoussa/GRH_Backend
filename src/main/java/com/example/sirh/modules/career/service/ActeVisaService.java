package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.ActeVisaCriteria;
import com.example.sirh.modules.career.dto.ActeVisaCreateUpdateRequest;
import com.example.sirh.modules.career.dto.ActeVisaDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActeVisaService {

    Page<ActeVisaDto> findAll(ActeVisaCriteria criteria, Pageable pageable);

    ActeVisaDto findById(Long id);

    ActeVisaDto create(ActeVisaCreateUpdateRequest request);

    ActeVisaDto update(Long id, ActeVisaCreateUpdateRequest request);

    void delete(Long id);
}
