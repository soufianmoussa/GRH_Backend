package com.example.sirh.modules.payroll.service;

import com.example.sirh.modules.payroll.criteria.PrimeCriteria;
import com.example.sirh.modules.payroll.dto.PrimeCreateUpdateRequest;
import com.example.sirh.modules.payroll.dto.PrimeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PrimeService {

    Page<PrimeDto> findAll(PrimeCriteria criteria, Pageable pageable);

    PrimeDto findById(Long id);

    PrimeDto create(PrimeCreateUpdateRequest request);

    PrimeDto update(Long id, PrimeCreateUpdateRequest request);

    void delete(Long id);
}
