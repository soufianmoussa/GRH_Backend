package com.example.sirh.service.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.FamilleProfessionnelleCriteria;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FamilleProfessionnelleService {

    Page<FamilleProfessionnelleDto> findAll(FamilleProfessionnelleCriteria criteria, Pageable pageable);

    FamilleProfessionnelleDto findById(Long id);

    FamilleProfessionnelleDto create(FamilleProfessionnelleCreateUpdateRequest request);

    FamilleProfessionnelleDto update(Long id, FamilleProfessionnelleCreateUpdateRequest request);

    void delete(Long id);
}
