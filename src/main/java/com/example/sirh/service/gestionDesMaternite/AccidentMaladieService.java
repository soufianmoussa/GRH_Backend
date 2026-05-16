package com.example.sirh.service.gestionDesMaternite;

import com.example.sirh.criteria.gestionDesMaternite.AccidentMaladieCriteria;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccidentMaladieService {

    Page<AccidentMaladieDto> findAll(AccidentMaladieCriteria criteria, Pageable pageable);

    AccidentMaladieDto findById(Long id);

    AccidentMaladieDto create(AccidentMaladieCreateUpdateRequest request);

    AccidentMaladieDto update(Long id, AccidentMaladieCreateUpdateRequest request);

    void delete(Long id);
}
