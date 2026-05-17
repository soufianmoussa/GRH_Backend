package com.example.sirh.modules.career.service.impl;

import com.example.sirh.modules.career.dto.GradeCreateUpdateRequest;
import com.example.sirh.modules.career.dto.GradeDto;
import com.example.sirh.modules.career.entity.GradeEntity;
import com.example.sirh.modules.career.mapper.GradeMapper;
import com.example.sirh.modules.career.repository.GradeRepository;
import com.example.sirh.modules.career.service.GradeService;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {

    private final GradeRepository repository;
    private final GradeMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<GradeDto> findAll(String search, Boolean active, Pageable pageable) {
        return repository.findAll(specification(search, active), pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public GradeDto findById(Long id) {
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade introuvable id=" + id)));
    }

    @Override
    @Transactional
    public GradeDto create(GradeCreateUpdateRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new ConflictException("Un grade existe deja avec ce code");
        }
        GradeEntity entity = mapper.toEntity(request);
        entity.setActive(request.getActive() == null || request.getActive());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public GradeDto update(Long id, GradeCreateUpdateRequest request) {
        GradeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade introuvable id=" + id));
        if (request.getCode() != null && repository.existsByCodeAndIdNot(request.getCode(), id)) {
            throw new ConflictException("Un grade existe deja avec ce code");
        }
        mapper.updateEntityFromRequest(request, entity);
        if (request.getActive() != null) {
            entity.setActive(request.getActive());
        }
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Grade introuvable id=" + id);
        }
        repository.deleteById(id);
    }

    private Specification<GradeEntity> specification(String search, Boolean active) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String value = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("code")), value),
                        cb.like(cb.lower(root.get("libelle")), value),
                        cb.like(cb.lower(root.get("cadre")), value),
                        cb.like(cb.lower(root.get("corps")), value)
                ));
            }
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
