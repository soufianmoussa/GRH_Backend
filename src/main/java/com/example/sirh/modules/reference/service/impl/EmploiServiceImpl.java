package com.example.sirh.modules.reference.service.impl;

import com.example.sirh.modules.reference.criteria.EmploiCriteria;
import com.example.sirh.modules.reference.dto.EmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.EmploiDto;
import com.example.sirh.modules.reference.entity.EmploiEntity;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.EmploiMapper;
import com.example.sirh.modules.reference.repository.EmploiRepository;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.reference.service.EmploiService;
import com.example.sirh.modules.reference.specification.EmploiSpecification;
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
