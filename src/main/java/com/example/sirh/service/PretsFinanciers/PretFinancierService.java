package com.example.sirh.service.PretsFinanciers;


import com.example.sirh.criteria.PretsFinanciers.PretFinancierCriteria;
import com.example.sirh.dto.PretsFinanciers.PretFinancierCreateUpdateRequest;
import com.example.sirh.dto.PretsFinanciers.PretFinancierDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PretFinancierService {

    Page<PretFinancierDto> findAll(PretFinancierCriteria criteria, Pageable pageable);

    PretFinancierDto findById(Long id);

    PretFinancierDto create(PretFinancierCreateUpdateRequest request);

    PretFinancierDto update(Long id, PretFinancierCreateUpdateRequest request);

    void delete(Long id);
}
