package com.example.sirh.service.Prime;

import com.example.sirh.criteria.Prime.PrimeCriteria;
import com.example.sirh.dto.Prime.PrimeCreateUpdateRequest;
import com.example.sirh.dto.Prime.PrimeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PrimeService {

    Page<PrimeDto> findAll(PrimeCriteria criteria, Pageable pageable);

    PrimeDto findById(Long id);

    PrimeDto create(PrimeCreateUpdateRequest request);

    PrimeDto update(Long id, PrimeCreateUpdateRequest request);

    void delete(Long id);
}
