package com.example.sirh.modules.career.service;


import com.example.sirh.modules.career.criteria.AvancementCriteria;
import com.example.sirh.modules.career.dto.AvancementCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AvancementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AvancementService {

    Page<AvancementDto> findAll(AvancementCriteria criteria, Pageable pageable);

    Page<AvancementDto> findMine(Pageable pageable);

    AvancementDto findById(Long id);

    AvancementDto create(AvancementCreateUpdateRequest request);

    AvancementDto update(Long id, AvancementCreateUpdateRequest request);

    void delete(Long id);
}
