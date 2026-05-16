package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.FormationInitialeCriteria;
import com.example.sirh.modules.diplomas.dto.FormationInitialeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.FormationInitialeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FormationInitialeService {
    Page<FormationInitialeDto> findAll(FormationInitialeCriteria criteria, Pageable pageable);
    FormationInitialeDto findById(Long id);
    FormationInitialeDto create(FormationInitialeCreateUpdateRequest request);
    FormationInitialeDto update(Long id, FormationInitialeCreateUpdateRequest request);
    void delete(Long id);
}
