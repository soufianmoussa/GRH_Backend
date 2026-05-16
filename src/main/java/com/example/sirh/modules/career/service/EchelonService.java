package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.EchelonCriteria;
import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EchelonService {

    Page<EchelonDto> findAll(EchelonCriteria criteria, Pageable pageable);

    EchelonDto findById(Long id);

    EchelonDto create(EchelonCreateUpdateRequest request);

    EchelonDto update(Long id, EchelonCreateUpdateRequest request);

    void delete(Long id);
}
