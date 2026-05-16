package com.example.sirh.service.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.SousFamilleCriteria;
import com.example.sirh.dto.famille_professionnelle.SousFamilleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.SousFamilleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SousFamilleService {

    Page<SousFamilleDto> findAll(SousFamilleCriteria criteria, Pageable pageable);

    SousFamilleDto findById(Long id);

    SousFamilleDto create(SousFamilleCreateUpdateRequest request);

    SousFamilleDto update(Long id, SousFamilleCreateUpdateRequest request);

    void delete(Long id);
}
