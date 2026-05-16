package com.example.sirh.modules.finance.service;


import com.example.sirh.modules.finance.criteria.PretFinancierCriteria;
import com.example.sirh.modules.finance.dto.PretFinancierCreateUpdateRequest;
import com.example.sirh.modules.finance.dto.PretFinancierDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PretFinancierService {

    Page<PretFinancierDto> findAll(PretFinancierCriteria criteria, Pageable pageable);

    PretFinancierDto findById(Long id);

    PretFinancierDto create(PretFinancierCreateUpdateRequest request);

    PretFinancierDto update(Long id, PretFinancierCreateUpdateRequest request);

    void delete(Long id);
}
