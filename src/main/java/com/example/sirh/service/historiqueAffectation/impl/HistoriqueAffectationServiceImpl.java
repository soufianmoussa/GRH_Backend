package com.example.sirh.service.historiqueAffectation.impl;

import com.example.sirh.criteria.historiqueAffectation.HistoriqueAffectationCriteria;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationDto;
import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.historiqueAffectation.HistoriqueAffectationMapper;
import com.example.sirh.repository.historiqueAffectation.HistoriqueAffectationRepository;
import com.example.sirh.service.historiqueAffectation.HistoriqueAffectationService;
import com.example.sirh.specification.historiqueAffectation.HistoriqueAffectationSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HistoriqueAffectationServiceImpl implements HistoriqueAffectationService {

    private final HistoriqueAffectationRepository repository;
    private final HistoriqueAffectationMapper mapper;

    @Override
    public Page<HistoriqueAffectationDto> findAll(HistoriqueAffectationCriteria criteria, Pageable pageable) {
        return repository.findAll(HistoriqueAffectationSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public HistoriqueAffectationDto findById(Long id) {
        HistoriqueAffectationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HistoriqueAffectation not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public HistoriqueAffectationDto create(HistoriqueAffectationCreateUpdateRequest request) {
        if (request.getMatricule() == null || request.getMatricule().trim().isEmpty()) {
            throw new BadRequestException("Matricule est obligatoire");
        }
        if (request.getDateEffet() == null) {
            throw new BadRequestException("Date d'effet est obligatoire");
        }

        // éviter doublon matricule + dateEffet (logique métier courante)
        if (repository.existsByMatriculeIgnoreCaseAndDateEffet(request.getMatricule(), request.getDateEffet())) {
            throw new BadRequestException("Historique déjà existant pour ce matricule et cette date d'effet");
        }

        HistoriqueAffectationEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public HistoriqueAffectationDto update(Long id, HistoriqueAffectationCreateUpdateRequest request) {
        HistoriqueAffectationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HistoriqueAffectation not found id=" + id));

        String newMatricule = request.getMatricule() != null ? request.getMatricule() : entity.getMatricule();
        var newDateEffet = request.getDateEffet() != null ? request.getDateEffet() : entity.getDateEffet();

        boolean changedKey =
                !newMatricule.equalsIgnoreCase(entity.getMatricule())
                        || !newDateEffet.equals(entity.getDateEffet());

        if (changedKey && repository.existsByMatriculeIgnoreCaseAndDateEffetAndIdNot(newMatricule, newDateEffet, id)) {
            throw new BadRequestException("Historique déjà existant pour ce matricule et cette date d'effet");
        }

        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("HistoriqueAffectation not found id=" + id);
        }
        repository.deleteById(id);
    }
}