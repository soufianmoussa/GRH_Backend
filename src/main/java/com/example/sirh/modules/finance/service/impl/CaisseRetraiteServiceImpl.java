package com.example.sirh.modules.finance.service.impl;

import com.example.sirh.modules.finance.criteria.CaisseRetraiteCriteria;
import com.example.sirh.modules.finance.dto.CaisseRetraiteDto;
import com.example.sirh.modules.finance.entity.CaisseRetraite;
import com.example.sirh.modules.finance.mapper.CaisseRetraiteMapper;
import com.example.sirh.modules.finance.repository.CaisseRetraiteRepository;
import com.example.sirh.modules.finance.service.CaisseRetraiteService;
import com.example.sirh.modules.finance.specification.CaisseRetraiteSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CaisseRetraiteServiceImpl implements CaisseRetraiteService {

    private final CaisseRetraiteRepository repository;
    private final CaisseRetraiteMapper mapper;

    @Override
    public List<CaisseRetraiteDto> findAll(CaisseRetraiteCriteria criteria) {
        return repository.findAll(CaisseRetraiteSpecification.build(criteria))
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public CaisseRetraiteDto findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Caisse not found"));
    }

    @Override
    public CaisseRetraiteDto save(CaisseRetraiteDto dto) {
        if (repository.existsByMatricule(dto.getMatricule())) {
            throw new BadRequestException("Ce matricule existe déjà");
        }
        CaisseRetraite entity = mapper.toEntity(dto);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public CaisseRetraiteDto update(Long id, CaisseRetraiteDto dto) {
        CaisseRetraite entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Caisse not found"));

        entity.setMatricule(dto.getMatricule());
        entity.setDateAffiliation(dto.getDateAffiliation());
        entity.setCaisseCotisation(dto.getCaisseCotisation());
        entity.setNumeroAssurance(dto.getNumeroAssurance());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Caisse not found");
        }
        repository.deleteById(id);
    }
}