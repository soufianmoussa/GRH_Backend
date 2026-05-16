package com.example.sirh.service.ActeVisa;

import com.example.sirh.criteria.ActeVisa.ActeVisaCriteria;
import com.example.sirh.dto.ActeVisa.ActeVisaCreateUpdateRequest;
import com.example.sirh.dto.ActeVisa.ActeVisaDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActeVisaService {

    Page<ActeVisaDto> findAll(ActeVisaCriteria criteria, Pageable pageable);

    ActeVisaDto findById(Long id);

    ActeVisaDto create(ActeVisaCreateUpdateRequest request);

    ActeVisaDto update(Long id, ActeVisaCreateUpdateRequest request);

    void delete(Long id);
}
