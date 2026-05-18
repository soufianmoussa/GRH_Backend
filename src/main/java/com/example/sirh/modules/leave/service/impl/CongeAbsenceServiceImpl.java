package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.criteria.CongeAbsenceCriteria;
import com.example.sirh.modules.leave.dto.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeAbsenceDto;
import com.example.sirh.modules.leave.entity.CongeAbsence;
import com.example.sirh.modules.leave.mapper.CongeAbsenceMapper;
import com.example.sirh.modules.leave.repository.CongeAbsenceRepository;
import com.example.sirh.modules.leave.service.CongeAbsenceService;
import com.example.sirh.modules.leave.service.WorkingDaysCalculator;
import com.example.sirh.modules.leave.specification.CongeAbsenceSpecification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CongeAbsenceServiceImpl implements CongeAbsenceService {

    private final CongeAbsenceRepository repository;
    private final CongeAbsenceMapper mapper;
    private final WorkingDaysCalculator workingDaysCalculator;

    @Override
    public Page<CongeAbsenceDto> findAll(CongeAbsenceCriteria criteria, Pageable pageable) {
        return repository.findAll(CongeAbsenceSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public CongeAbsenceDto findById(Long id) {
        CongeAbsence entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CongeAbsence not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public CongeAbsenceDto create(CongeAbsenceCreateUpdateRequest request) {
        CongeAbsence entity = mapper.toEntity(request);
        // Server-side duree computation — overrides any client-sent value
        int duree = workingDaysCalculator.calculateWorkingDays(entity.getDateDebut(), entity.getDateFin());
        entity.setDuree(duree);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public CongeAbsenceDto update(Long id, CongeAbsenceCreateUpdateRequest request) {
        CongeAbsence entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CongeAbsence not found with id=" + id));

        mapper.updateEntityFromRequest(request, entity);
        // Recompute duree after updating dates
        int duree = workingDaysCalculator.calculateWorkingDays(entity.getDateDebut(), entity.getDateFin());
        entity.setDuree(duree);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("CongeAbsence not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
