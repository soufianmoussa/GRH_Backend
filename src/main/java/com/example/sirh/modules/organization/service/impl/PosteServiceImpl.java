package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.PosteCriteria;
import com.example.sirh.modules.organization.dto.PosteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.PosteDto;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.modules.organization.entity.FonctionEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.mapper.PosteMapper;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.modules.organization.repository.FonctionRepository;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.modules.organization.service.PosteService;
import com.example.sirh.modules.organization.specification.PosteSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PosteServiceImpl implements PosteService {

    private final PosteRepository repository;
    private final UniteStructurelleRepository uniteStructurelleRepository;
    private final FonctionRepository fonctionRepository;
    private final PosteTravailRepository posteTravailRepository;
    private final AffectationAgentPosteRepository affectationRepository;
    private final PosteMapper mapper;

    @Override
    public Page<PosteDto> findAll(PosteCriteria criteria, Pageable pageable) {
        return repository.findAll(PosteSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public PosteDto findById(Long id) {
        PosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poste introuvable, id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public PosteDto create(PosteCreateUpdateRequest request) {
        if (repository.existsByCodeCourt(request.getCodeCourt())) {
            throw new BadRequestException("Ce code court existe déjà");
        }
        PosteEntity entity = mapper.toEntity(request);
        resolveRelations(entity, request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public PosteDto update(Long id, PosteCreateUpdateRequest request) {
        PosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poste introuvable, id=" + id));
        if (repository.existsByCodeCourtAndIdNot(request.getCodeCourt(), id)) {
            throw new BadRequestException("Ce code court existe déjà");
        }
        mapper.updateEntity(request, entity);
        resolveRelations(entity, request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Poste introuvable, id=" + id);
        }
        repository.deleteById(id);
    }

    @Override
    public PosteDto archive(Long id) {
        PosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poste introuvable, id=" + id));
        if (entity.getDateArchive() != null) {
            throw new BadRequestException("Ce poste est déjà archivé.");
        }
        if (affectationRepository.findByPosteIdAndStatut(id, StatutAffectation.ACTIVE).isPresent()) {
            throw new BadRequestException("Impossible d'archiver : ce poste est actuellement occupé.");
        }
        entity.setDateArchive(LocalDate.now());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public PosteDto restore(Long id) {
        PosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poste introuvable, id=" + id));
        entity.setDateArchive(null);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public List<PosteDto> findAllNoPagination() {
        return repository.findAll().stream()
                .filter(p -> p.getDateArchive() == null)
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    private void resolveRelations(PosteEntity entity, PosteCreateUpdateRequest request) {
        // Unite structurelle
        if (request.getUniteStructurelleId() != null) {
            UniteStructurelleEntity unite = uniteStructurelleRepository
                    .findById(request.getUniteStructurelleId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Unité structurelle introuvable, id=" + request.getUniteStructurelleId()));
            entity.setUniteStructurelle(unite);
        } else {
            entity.setUniteStructurelle(null);
        }

        // Fonction
        if (request.getFonctionId() != null) {
            FonctionEntity fonction = fonctionRepository
                    .findById(request.getFonctionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Fonction introuvable, id=" + request.getFonctionId()));
            entity.setFonction(fonction);
        } else {
            entity.setFonction(null);
        }

        // Poste de travail
        if (request.getPosteTravailId() != null) {
            PosteTravail pt = posteTravailRepository
                    .findById(request.getPosteTravailId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Poste de travail introuvable, id=" + request.getPosteTravailId()));
            entity.setPosteTravail(pt);
        } else {
            entity.setPosteTravail(null);
        }
    }
}
