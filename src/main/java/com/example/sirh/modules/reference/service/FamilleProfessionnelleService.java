package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.criteria.FamilleProfessionnelleCriteria;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FamilleProfessionnelleService {

    Page<FamilleProfessionnelleDto> findAll(FamilleProfessionnelleCriteria criteria, Pageable pageable);

    FamilleProfessionnelleDto findById(Long id);

    FamilleProfessionnelleDto create(FamilleProfessionnelleCreateUpdateRequest request);

    FamilleProfessionnelleDto update(Long id, FamilleProfessionnelleCreateUpdateRequest request);

    void delete(Long id);
}
