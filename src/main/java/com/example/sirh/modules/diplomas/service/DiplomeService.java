package com.example.sirh.modules.diplomas.service;

import com.example.sirh.modules.diplomas.criteria.DiplomeCriteria;
import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DiplomeService {

    Page<DiplomeDto> findAll(DiplomeCriteria criteria, Pageable pageable);

    DiplomeDto findById(Long id);

    List<DiplomeDto> findByMatricule(String matricule);

    DiplomeDto create(DiplomeCreateUpdateRequest request);

    DiplomeDto update(Long id, DiplomeCreateUpdateRequest request);

    void delete(Long id);

    DiplomeDto uploadScan(Long diplomeId, MultipartFile file);

    void deleteScan(Long diplomeId);
}
