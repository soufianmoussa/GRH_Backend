package com.example.sirh.service.DemandeAttestation;

import com.example.sirh.criteria.DemandeAttestation.DemandeAttestationCriteria;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DemandeAttestationService {

    Page<DemandeAttestationDto> findAll(DemandeAttestationCriteria criteria, Pageable pageable);

    DemandeAttestationDto findById(Long id);

    DemandeAttestationDto create(DemandeAttestationCreateUpdateRequest request);

    DemandeAttestationDto update(Long id, DemandeAttestationCreateUpdateRequest request);

    void delete(Long id);
}
