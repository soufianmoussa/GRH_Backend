package com.example.sirh.service.DemandeAttestation.impl;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.criteria.DemandeAttestation.DemandeAttestationCriteria;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
import com.example.sirh.mapper.DemandeAttestation.DemandeAttestationMapper;
import com.example.sirh.repository.DemandeAttestation.DemandeAttestationRepository;
import com.example.sirh.service.DemandeAttestation.DemandeAttestationService;
import com.example.sirh.specification.DemandeAttestation.DemandeAttestationSpecification;
import com.example.sirh.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class DemandeAttestationServiceImpl implements DemandeAttestationService {

    private final DemandeAttestationRepository repository;
    private final DemandeAttestationMapper mapper;
    private final ISecurityScopeService scopeService;

    @Override
    public Page<DemandeAttestationDto> findAll(DemandeAttestationCriteria criteria, Pageable pageable) {
        Set<String> allowed = scopeService.allowedMatricules();
        if (allowed == null) {
            return repository.findAll(DemandeAttestationSpecification.build(criteria), pageable)
                    .map(mapper::toDto);
        }
        return repository.findByMatriculeIn(allowed, pageable)
                .map(mapper::toDto);
    }

    @Override
    public DemandeAttestationDto findById(Long id) {
        DemandeAttestationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DemandeAttestation not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        return mapper.toDto(entity);
    }

    @Override
    public DemandeAttestationDto create(DemandeAttestationCreateUpdateRequest request) {
        DemandeAttestationEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public DemandeAttestationDto update(Long id, DemandeAttestationCreateUpdateRequest request) {
        DemandeAttestationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DemandeAttestation not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        DemandeAttestationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DemandeAttestation not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        repository.delete(entity);
    }
}
