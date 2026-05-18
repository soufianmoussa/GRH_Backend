package com.example.sirh.modules.career.service.impl;


import com.example.sirh.modules.career.criteria.EchelonCriteria;
import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.mapper.EchelonMapper;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.career.service.EchelonService;
import com.example.sirh.modules.career.specification.EchelonSpecification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EchelonServiceImpl implements EchelonService {

    private final EchelonRepository repository;
    private final EchelonMapper mapper;
    private final EchelleRepository echelleRepository;

    @Override
    public Page<EchelonDto> findAll(EchelonCriteria criteria, Pageable pageable) {
        return repository.findAll(EchelonSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public EchelonDto findById(Long id) {
        EchelonEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Echelon not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public EchelonDto create(EchelonCreateUpdateRequest request) {
        EchelonEntity entity = mapper.toEntity(request);
        if (request.getEchelleId() != null) {
            entity.setEchelle(echelleRepository.findById(request.getEchelleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Echelle not found with id=" + request.getEchelleId())));
        }
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public EchelonDto update(Long id, EchelonCreateUpdateRequest request) {
        EchelonEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Echelon not found with id=" + id));

        mapper.updateEntityFromRequest(request, entity);
        if (request.getEchelleId() != null) {
            entity.setEchelle(echelleRepository.findById(request.getEchelleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Echelle not found with id=" + request.getEchelleId())));
        } else {
            entity.setEchelle(null);
        }
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Echelon not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
