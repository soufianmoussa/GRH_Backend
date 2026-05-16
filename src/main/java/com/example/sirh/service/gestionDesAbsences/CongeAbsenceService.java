package com.example.sirh.service.gestionDesAbsences;

import com.example.sirh.criteria.gestionDesAbsences.CongeAbsenceCriteria;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CongeAbsenceService {

    Page<CongeAbsenceDto> findAll(CongeAbsenceCriteria criteria, Pageable pageable);

    CongeAbsenceDto findById(Long id);

    CongeAbsenceDto create(CongeAbsenceCreateUpdateRequest request);

    CongeAbsenceDto update(Long id, CongeAbsenceCreateUpdateRequest request);

    void delete(Long id);
}
