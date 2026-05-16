package com.example.sirh.modules.reference.service.impl;

import com.example.sirh.modules.reference.criteria.FamilleEmploiCriteria;
import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.FamilleEmploiMapper;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.reference.service.FamilleEmploiService;
import com.example.sirh.modules.reference.specification.FamilleEmploiSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FamilleEmploiServiceImpl implements FamilleEmploiService {

    private final FamilleEmploiRepository repository;
    private final FamilleEmploiMapper mapper;

    @Override
    public Page<FamilleEmploiDto> findAll(FamilleEmploiCriteria criteria, Pageable pageable) {
        return repository.findAll(FamilleEmploiSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public FamilleEmploiDto findById(Long id) {
        FamilleEmploiEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FamilleEmploi not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public FamilleEmploiDto create(FamilleEmploiCreateUpdateRequest request) {

        if (request.getFamillesEmploi() == null || request.getFamillesEmploi().trim().isEmpty()) {
            throw new BadRequestException("famillesEmploi is required");
        }

        if (repository.existsByFamillesEmploiIgnoreCase(request.getFamillesEmploi().trim())) {
            throw new ConflictException("Famille déjà existante : " + request.getFamillesEmploi());
        }

        FamilleEmploiEntity entity = mapper.toEntity(request);
        entity.setFamillesEmploi(request.getFamillesEmploi().trim());

        if (entity.getDescription() != null) {
            entity.setDescription(entity.getDescription().trim());
        }

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public FamilleEmploiDto update(Long id, FamilleEmploiCreateUpdateRequest request) {

        FamilleEmploiEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FamilleEmploi not found id=" + id));

        if (request.getFamillesEmploi() != null && !request.getFamillesEmploi().trim().isEmpty()) {
            String newName = request.getFamillesEmploi().trim();

            if (!newName.equalsIgnoreCase(entity.getFamillesEmploi())
                    && repository.existsByFamillesEmploiIgnoreCase(newName)) {
                throw new ConflictException("Famille déjà existante : " + newName);
            }
        }

        mapper.updateEntityFromRequest(request, entity);

        // trim propre
        if (entity.getFamillesEmploi() != null) entity.setFamillesEmploi(entity.getFamillesEmploi().trim());
        if (entity.getDescription() != null) entity.setDescription(entity.getDescription().trim());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("FamilleEmploi not found id=" + id);
        }
        repository.deleteById(id);
    }
}
