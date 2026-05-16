package com.example.sirh.service.demandesConges.impl;

import com.example.sirh.dto.demandesConges.TypeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.TypeCongeDto;
import com.example.sirh.entity.demandesConges.TypeCongeEntity;
import com.example.sirh.exception.ConflictException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.demandesConges.TypeCongeMapper;
import com.example.sirh.repository.demandesConges.TypeCongeRepository;
import com.example.sirh.service.demandesConges.TypeCongeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeCongeServiceImpl implements TypeCongeService {

    private final TypeCongeRepository repository;
    private final TypeCongeMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<TypeCongeDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeCongeDto> findActive() {
        return repository.findByActiveTrue().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TypeCongeDto findById(Long id) {
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, id=" + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public TypeCongeDto findByCode(String code) {
        return mapper.toDto(repository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, code=" + code)));
    }

    @Override
    @Transactional
    public TypeCongeDto create(TypeCongeCreateUpdateRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new ConflictException("Un type de congé avec le code '" + request.getCode() + "' existe déjà.");
        }
        TypeCongeEntity entity = mapper.toEntity(request);
        applyDefaults(entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public TypeCongeDto update(Long id, TypeCongeCreateUpdateRequest request) {
        TypeCongeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, id=" + id));

        // Check code uniqueness if changed
        if (!entity.getCode().equals(request.getCode()) && repository.existsByCode(request.getCode())) {
            throw new ConflictException("Un type de congé avec le code '" + request.getCode() + "' existe déjà.");
        }

        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Type de congé introuvable, id=" + id);
        }
        repository.deleteById(id);
    }

    private void applyDefaults(TypeCongeEntity entity) {
        if (entity.getDeductible() == null) entity.setDeductible(false);
        if (entity.getRequiresAttachment() == null) entity.setRequiresAttachment(false);
        if (entity.getRequiresMedicalCertificate() == null) entity.setRequiresMedicalCertificate(false);
        if (entity.getActive() == null) entity.setActive(true);
        if (entity.getCountsWorkingDaysOnly() == null) entity.setCountsWorkingDaysOnly(true);
        if (entity.getRequiresApproval() == null) entity.setRequiresApproval(true);
        if (entity.getDefaultBaseDays() == null) entity.setDefaultBaseDays(0);
    }
}
