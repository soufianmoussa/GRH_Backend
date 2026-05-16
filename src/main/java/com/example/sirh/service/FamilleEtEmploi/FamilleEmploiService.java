package com.example.sirh.service.FamilleEtEmploi;


import com.example.sirh.criteria.FamilleEtEmploi.FamilleEmploiCriteria;
import com.example.sirh.dto.FamilleEtEmploi.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.dto.FamilleEtEmploi.FamilleEmploiDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FamilleEmploiService {

    Page<FamilleEmploiDto> findAll(FamilleEmploiCriteria criteria, Pageable pageable);

    FamilleEmploiDto findById(Long id);

    FamilleEmploiDto create(FamilleEmploiCreateUpdateRequest request);

    FamilleEmploiDto update(Long id, FamilleEmploiCreateUpdateRequest request);

    void delete(Long id);
}
