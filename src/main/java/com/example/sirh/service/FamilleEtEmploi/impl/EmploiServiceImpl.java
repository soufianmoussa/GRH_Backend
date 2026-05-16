package com.example.sirh.service.FamilleEtEmploi.impl;

import com.example.sirh.criteria.FamilleEtEmploi.EmploiCriteria;
import com.example.sirh.dto.FamilleEtEmploi.EmploiCreateUpdateRequest;
import com.example.sirh.dto.FamilleEtEmploi.EmploiDto;
import com.example.sirh.entity.FamilleEtEmploi.EmploiEntity;
import com.example.sirh.entity.FamilleEtEmploi.FamilleEmploiEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ConflictException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.FamilleEtEmploi.EmploiMapper;
import com.example.sirh.repository.FamilleEtEmploi.EmploiRepository;
import com.example.sirh.repository.FamilleEtEmploi.FamilleEmploiRepository;
import com.example.sirh.service.FamilleEtEmploi.EmploiService;
import com.example.sirh.specification.FamilleEtEmploi.EmploiSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmploiServiceImpl implements EmploiService {

    private final EmploiRepository repository;
    private final FamilleEmploiRepository familleRepository;
    private final EmploiMapper mapper;

    @Override
    public Page<EmploiDto> findAll(EmploiCriteria criteria, Pageable pageable) {
        return repository.findAll(EmploiSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public EmploiDto findById(Long id) {
        EmploiEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emploi not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public EmploiDto create(EmploiCreateUpdateRequest request) {

        if (request.getEmploi() == null || request.getEmploi().trim().isEmpty()) {
            throw new BadRequestException("emploi is required");
        }
        if (request.getFamilleEmploiId() == null) {
            throw new BadRequestException("familleEmploiId is required");
        }

        FamilleEmploiEntity famille = familleRepository.findById(request.getFamilleEmploiId())
                .orElseThrow(() -> new ResourceNotFoundException("FamilleEmploi not found id=" + request.getFamilleEmploiId()));

        String emploiName = request.getEmploi().trim();

        if (repository.existsByEmploiIgnoreCaseAndFamilleEmploiId(emploiName, famille.getId())) {
            throw new ConflictException("Emploi déjà existant dans cette famille : " + emploiName);
        }

        EmploiEntity entity = mapper.toEntity(request);
        entity.setEmploi(emploiName);

        if (entity.getDescription() != null) {
            entity.setDescription(entity.getDescription().trim());
        }

        entity.setFamilleEmploi(famille);

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public EmploiDto update(Long id, EmploiCreateUpdateRequest request) {

        EmploiEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emploi not found id=" + id));

        if (request.getFamilleEmploiId() == null) {
            throw new BadRequestException("familleEmploiId is required");
        }

        FamilleEmploiEntity famille = familleRepository.findById(request.getFamilleEmploiId())
                .orElseThrow(() -> new ResourceNotFoundException("FamilleEmploi not found id=" + request.getFamilleEmploiId()));

        if (request.getEmploi() != null && !request.getEmploi().trim().isEmpty()) {
            String newEmploi = request.getEmploi().trim();

            if (!newEmploi.equalsIgnoreCase(entity.getEmploi())
                    && repository.existsByEmploiIgnoreCaseAndFamilleEmploiId(newEmploi, famille.getId())) {
                throw new ConflictException("Emploi déjà existant dans cette famille : " + newEmploi);
            }
        }

        mapper.updateEntityFromRequest(request, entity);

        // trim
        if (entity.getEmploi() != null) entity.setEmploi(entity.getEmploi().trim());
        if (entity.getDescription() != null) entity.setDescription(entity.getDescription().trim());

        entity.setFamilleEmploi(famille);

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Emploi not found id=" + id);
        }
        repository.deleteById(id);
    }
}
