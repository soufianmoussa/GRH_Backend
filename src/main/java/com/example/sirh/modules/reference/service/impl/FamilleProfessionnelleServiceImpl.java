package com.example.sirh.modules.reference.service.impl;

import com.example.sirh.modules.reference.criteria.FamilleProfessionnelleCriteria;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleDto;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.FamilleProfessionnelleMapper;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.modules.reference.service.FamilleProfessionnelleService;
import com.example.sirh.modules.reference.specification.FamilleProfessionnelleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FamilleProfessionnelleServiceImpl implements FamilleProfessionnelleService {

    private final FamilleProfessionnelleRepository repository;
    private final FamilleProfessionnelleMapper mapper;

    @Override
    public Page<FamilleProfessionnelleDto> findAll(FamilleProfessionnelleCriteria criteria, Pageable pageable) {
        return repository.findAll(FamilleProfessionnelleSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public FamilleProfessionnelleDto findById(Long id) {
        FamilleProfessionnelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FamilleProfessionnelle not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public FamilleProfessionnelleDto create(FamilleProfessionnelleCreateUpdateRequest request) {
        if (request.getFamille() == null || request.getFamille().trim().isEmpty()) {
            throw new BadRequestException("famille is required");
        }

        if (repository.existsByFamilleIgnoreCase(request.getFamille().trim())) {
            throw new ConflictException("Famille déjà existante : " + request.getFamille());
        }

        FamilleProfessionnelleEntity entity = mapper.toEntity(request);
        entity.setFamille(request.getFamille().trim());

        if (entity.getDescription() != null) {
            entity.setDescription(entity.getDescription().trim());
        }

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public FamilleProfessionnelleDto update(Long id, FamilleProfessionnelleCreateUpdateRequest request) {
        FamilleProfessionnelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FamilleProfessionnelle not found id=" + id));

        if (request.getFamille() != null && !request.getFamille().trim().isEmpty()) {
            String newName = request.getFamille().trim();

            if (!newName.equalsIgnoreCase(entity.getFamille())
                    && repository.existsByFamilleIgnoreCase(newName)) {
                throw new ConflictException("Famille déjà existante : " + newName);
            }
        }

        mapper.updateEntityFromRequest(request, entity);

        if (entity.getFamille() != null) entity.setFamille(entity.getFamille().trim());
        if (entity.getDescription() != null) entity.setDescription(entity.getDescription().trim());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("FamilleProfessionnelle not found id=" + id);
        }
        repository.deleteById(id);
    }
}
