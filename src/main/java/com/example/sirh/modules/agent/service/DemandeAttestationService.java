package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.criteria.DemandeAttestationCriteria;
import com.example.sirh.modules.agent.dto.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.DemandeAttestationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DemandeAttestationService {

    Page<DemandeAttestationDto> findAll(DemandeAttestationCriteria criteria, Pageable pageable);

    DemandeAttestationDto findById(Long id);

    DemandeAttestationDto create(DemandeAttestationCreateUpdateRequest request);

    DemandeAttestationDto update(Long id, DemandeAttestationCreateUpdateRequest request);

    void delete(Long id);
}
