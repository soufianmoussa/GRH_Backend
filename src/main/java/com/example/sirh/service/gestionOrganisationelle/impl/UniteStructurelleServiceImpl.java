package com.example.sirh.service.gestionOrganisationelle.impl;

import com.example.sirh.criteria.gestionOrganisationelle.UniteStructurelleCriteria;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleDto;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionOrganisationelle.UniteStructurelleMapper;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.service.gestionOrganisationelle.UniteStructurelleService;
import com.example.sirh.specification.gestionOrganisationelle.UniteStructurelleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UniteStructurelleServiceImpl implements UniteStructurelleService {

    private final UniteStructurelleRepository repository;
    private final UniteStructurelleMapper mapper;

    @Override
    public Page<UniteStructurelleDto> findAll(UniteStructurelleCriteria criteria, Pageable pageable) {
        return repository.findAll(UniteStructurelleSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public UniteStructurelleDto findById(Long id) {
        UniteStructurelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unité Structurelle introuvable avec l'id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public UniteStructurelleDto create(UniteStructurelleCreateUpdateRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new BadRequestException("Ce code existe déjà");
        }

        UniteStructurelleEntity entity = mapper.toEntity(request);

        assignParentIfExists(entity, request.getParentId());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public UniteStructurelleDto update(Long id, UniteStructurelleCreateUpdateRequest request) {
        UniteStructurelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unité Structurelle introuvable avec l'id=" + id));

        if (repository.existsByCodeAndIdNot(request.getCode(), id)) {
            throw new BadRequestException("Ce code existe déjà");
        }

        mapper.updateEntityFromRequest(request, entity);

        assignParentIfExists(entity, request.getParentId());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Unité Structurelle introuvable avec l'id=" + id);
        }
        // Note: You might want to handle what happens to children units when a parent is deleted.
        repository.deleteById(id);
    }

    private void assignParentIfExists(UniteStructurelleEntity entity, Long parentId) {
        if (parentId != null) {
            UniteStructurelleEntity parent = repository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Unité Structurelle introuvable avec l'id=" + parentId));

            // Prevent self-referencing loop
            if (entity.getId() != null && entity.getId().equals(parentId)) {
                throw new BadRequestException("Une unité structurelle ne peut pas être son propre parent.");
            }
            entity.setParent(parent);
        } else {
            entity.setParent(null);
        }
    }
}