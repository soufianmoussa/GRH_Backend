package com.example.sirh.service.famille_professionnelle.impl;

import com.example.sirh.criteria.famille_professionnelle.FamilleProfessionnelleCriteria;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleDto;
import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ConflictException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.famille_professionnelle.FamilleProfessionnelleMapper;
import com.example.sirh.repository.famille_professionnelle.FamilleProfessionnelleRepository;
import com.example.sirh.service.famille_professionnelle.FamilleProfessionnelleService;
import com.example.sirh.specification.famille_professionnelle.FamilleProfessionnelleSpecification;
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
