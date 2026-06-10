package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.UniteStructurelleCriteria;
import com.example.sirh.modules.organization.dto.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.UniteStructurelleDto;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.mapper.UniteStructurelleMapper;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.modules.organization.service.UniteStructurelleService;
import com.example.sirh.modules.organization.specification.UniteStructurelleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UniteStructurelleServiceImpl implements UniteStructurelleService {

    private final UniteStructurelleRepository repository;
    private final AffectationAgentPosteRepository affectationRepository;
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

    @Override
    public UniteStructurelleDto archive(Long id) {
        UniteStructurelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unité Structurelle introuvable avec l'id=" + id));

        if (entity.getDateArchive() != null) {
            throw new BadRequestException("Cette unité est déjà archivée.");
        }
        if (repository.existsByParentIdAndDateArchiveIsNull(id)) {
            throw new BadRequestException("Impossible d'archiver : cette unité possède des sous-unités actives.");
        }
        if (affectationRepository.existsByPoste_UniteStructurelle_IdAndStatut(id, StatutAffectation.ACTIVE)) {
            throw new BadRequestException("Impossible d'archiver : des postes de cette unité sont encore occupés.");
        }

        entity.setDateArchive(LocalDate.now());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public UniteStructurelleDto restore(Long id) {
        UniteStructurelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unité Structurelle introuvable avec l'id=" + id));
        entity.setDateArchive(null);
        return mapper.toDto(repository.save(entity));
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