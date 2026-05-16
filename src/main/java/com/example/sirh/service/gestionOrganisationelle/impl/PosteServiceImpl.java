package com.example.sirh.service.gestionOrganisationelle.impl;

import com.example.sirh.criteria.gestionOrganisationelle.PosteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.PosteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import com.example.sirh.entity.activitespostes.PosteTravail;
import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import com.example.sirh.entity.gestionOrganisationelle.PosteEntity;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.mapper.gestionOrganisationelle.PosteMapper;
import com.example.sirh.repository.activitespostes.PosteTravailRepository;
import com.example.sirh.repository.gestionOrganisationelle.FonctionRepository;
import com.example.sirh.repository.gestionOrganisationelle.PosteRepository;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.service.gestionOrganisationelle.PosteService;
import com.example.sirh.specification.gestionOrganisationelle.PosteSpecification;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PosteServiceImpl implements PosteService {

    private final PosteRepository repository;
    private final UniteStructurelleRepository uniteStructurelleRepository;
    private final FonctionRepository fonctionRepository;
    private final PosteTravailRepository posteTravailRepository;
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
    public List<PosteDto> findAllNoPagination() {
        return repository.findAll().stream()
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
