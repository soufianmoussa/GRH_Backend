package com.example.sirh.service.Diplome;

import com.example.sirh.criteria.Diplome.DiplomeCriteria;
import com.example.sirh.dto.Diplome.DiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.DiplomeDto;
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
