package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.FormationInitialeCriteria;
import com.example.sirh.dto.Diplome.FormationInitialeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.FormationInitialeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FormationInitialeService {
    Page<FormationInitialeDto> findAll(FormationInitialeCriteria criteria, Pageable pageable);
    FormationInitialeDto findById(Long id);
    FormationInitialeDto create(FormationInitialeCreateUpdateRequest request);
    FormationInitialeDto update(Long id, FormationInitialeCreateUpdateRequest request);
    void delete(Long id);
}
