package com.example.sirh.modules.reference.service.impl;

import com.example.sirh.modules.reference.criteria.SousFamilleCriteria;
import com.example.sirh.modules.reference.dto.SousFamilleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.SousFamilleDto;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.modules.reference.entity.SousFamilleEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.SousFamilleMapper;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.modules.reference.repository.SousFamilleRepository;
import com.example.sirh.modules.reference.service.SousFamilleService;
import com.example.sirh.modules.reference.specification.SousFamilleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SousFamilleServiceImpl implements SousFamilleService {

    private final SousFamilleRepository repository;
    private final FamilleProfessionnelleRepository familleRepository;
    private final SousFamilleMapper mapper;

    @Override
    public Page<SousFamilleDto> findAll(SousFamilleCriteria criteria, Pageable pageable) {
        return repository.findAll(SousFamilleSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public SousFamilleDto findById(Long id) {
        SousFamilleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SousFamille not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public SousFamilleDto create(SousFamilleCreateUpdateRequest request) {

        if (request.getSousFamille() == null || request.getSousFamille().trim().isEmpty()) {
            throw new BadRequestException("sousFamille is required");
        }
        if (request.getFamilleProfessionnelleId() == null) {
            throw new BadRequestException("familleProfessionnelleId is required");
        }

        FamilleProfessionnelleEntity famille = familleRepository.findById(request.getFamilleProfessionnelleId())
                .orElseThrow(() -> new ResourceNotFoundException("FamilleProfessionnelle not found id=" + request.getFamilleProfessionnelleId()));

        String sousFamilleName = request.getSousFamille().trim();

        if (repository.existsBySousFamilleIgnoreCaseAndFamilleProfessionnelleId(sousFamilleName, famille.getId())) {
            throw new ConflictException("Sous-famille déjà existante dans cette famille : " + sousFamilleName);
        }

        SousFamilleEntity entity = mapper.toEntity(request);
        entity.setSousFamille(sousFamilleName);

        if (entity.getDescription() != null) {
            entity.setDescription(entity.getDescription().trim());
        }

        entity.setFamilleProfessionnelle(famille);

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public SousFamilleDto update(Long id, SousFamilleCreateUpdateRequest request) {

        SousFamilleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SousFamille not found id=" + id));

        if (request.getFamilleProfessionnelleId() == null) {
            throw new BadRequestException("familleProfessionnelleId is required");
        }

        FamilleProfessionnelleEntity famille = familleRepository.findById(request.getFamilleProfessionnelleId())
                .orElseThrow(() -> new ResourceNotFoundException("FamilleProfessionnelle not found id=" + request.getFamilleProfessionnelleId()));

        if (request.getSousFamille() != null && !request.getSousFamille().trim().isEmpty()) {
            String newSousFamille = request.getSousFamille().trim();

            if (!newSousFamille.equalsIgnoreCase(entity.getSousFamille())
                    && repository.existsBySousFamilleIgnoreCaseAndFamilleProfessionnelleId(newSousFamille, famille.getId())) {
                throw new ConflictException("Sous-famille déjà existante dans cette famille : " + newSousFamille);
            }
        }

        mapper.updateEntityFromRequest(request, entity);

        if (entity.getSousFamille() != null) entity.setSousFamille(entity.getSousFamille().trim());
        if (entity.getDescription() != null) entity.setDescription(entity.getDescription().trim());

        entity.setFamilleProfessionnelle(famille);

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SousFamille not found id=" + id);
        }
        repository.deleteById(id);
    }
}
