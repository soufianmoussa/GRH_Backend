package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.criteria.AccidentMaladieCriteria;
import com.example.sirh.modules.leave.dto.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.AccidentMaladieDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccidentMaladieService {

    Page<AccidentMaladieDto> findAll(AccidentMaladieCriteria criteria, Pageable pageable);

    AccidentMaladieDto findById(Long id);

    AccidentMaladieDto create(AccidentMaladieCreateUpdateRequest request);

    AccidentMaladieDto update(Long id, AccidentMaladieCreateUpdateRequest request);

    void delete(Long id);
}
